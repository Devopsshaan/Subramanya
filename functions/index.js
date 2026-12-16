'use strict';

/**
 * Murugan Bhakti 4.2 — Secure Server-Side Backend (Firebase Cloud Functions v2)
 *
 * Keeps all sensitive credentials strictly on the server:
 * - YOUTUBE_DATA_API_KEY (Cloud Secret Manager / env) -> YouTube Live, Upcoming & Recorded discovery
 * - GOOGLE_PLAY_SERVICE_ACCOUNT_JSON -> Google Play Developer API receipt verification
 * - FIRESTORE_DATABASE_ID -> Named Firestore database ID matching firebase_applet_config.xml
 *
 * Deploy with:
 *   firebase deploy --only functions
 */

const { onRequest } = require('firebase-functions/v2/https');
const admin = require('firebase-admin');
const { getFirestore, FieldValue } = require('firebase-admin/firestore');
const { google } = require('googleapis');

if (!admin.apps.length) {
  admin.initializeApp();
}

const FIRESTORE_DB_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  'ai-studio-android-muruganb-703a9de2-9631-496f-8b98-bcb9011c776a';
const PACKAGE_NAME = 'com.aistudio.muruganbhakti.vkmrqp';
const CHANNEL_ID_REGEX = /^UC[A-Za-z0-9_-]{22}$/;
const VIDEO_ID_REGEX = /^[A-Za-z0-9_-]{11}$/;

const DISCOVERY_CACHE_TTL_MS = 60 * 1000;
const RATE_LIMIT_WINDOW_MS = 60 * 1000;
const RATE_LIMIT_MAX_REQUESTS = 20;

const discoveryCache = new Map();
const uidRateWindows = new Map();

const PRODUCT_TO_PLAN = {
  murugan_devotee_plus_monthly: 'MONTHLY',
  murugan_devotee_plus_annual: 'ANNUAL',
  murugan_family_sanctum_annual: 'FAMILY',
  murugan_scripture_learning_pass: 'LEARNING_PASS'
};

function isValidChannelId(channelId) {
  return typeof channelId === 'string' && CHANNEL_ID_REGEX.test(channelId.trim());
}

function isValidVideoId(videoId) {
  return typeof videoId === 'string' && VIDEO_ID_REGEX.test(videoId.trim());
}

function mapSubscriptionState(googlePlayState) {
  switch (googlePlayState) {
    case 'SUBSCRIPTION_STATE_ACTIVE':
      return 'ACTIVE';
    case 'SUBSCRIPTION_STATE_IN_GRACE_PERIOD':
      return 'GRACE_PERIOD';
    case 'SUBSCRIPTION_STATE_CANCELED':
      return 'CANCELLED_UNTIL_EXPIRY';
    case 'SUBSCRIPTION_STATE_PAUSED':
      return 'PAUSED';
    case 'SUBSCRIPTION_STATE_ON_HOLD':
      return 'ON_HOLD';
    case 'SUBSCRIPTION_STATE_EXPIRED':
      return 'EXPIRED';
    default:
      return 'REVOKED';
  }
}

function mapInAppPurchaseState(purchaseState) {
  if (purchaseState === 0) return 'ACTIVE';
  if (purchaseState === 1 || purchaseState === 2) return 'REFUNDED';
  return 'REVOKED';
}

function checkRateLimit(uid, nowMs = Date.now()) {
  const key = String(uid || 'anonymous');
  const prev = uidRateWindows.get(key) || [];
  const fresh = prev.filter((ts) => nowMs - ts < RATE_LIMIT_WINDOW_MS);
  if (fresh.length >= RATE_LIMIT_MAX_REQUESTS) {
    uidRateWindows.set(key, fresh);
    return { allowed: false, remaining: 0, retryAfterSec: Math.ceil((RATE_LIMIT_WINDOW_MS - (nowMs - fresh[0])) / 1000) };
  }
  fresh.push(nowMs);
  uidRateWindows.set(key, fresh);
  return { allowed: true, remaining: RATE_LIMIT_MAX_REQUESTS - fresh.length, retryAfterSec: 0 };
}

function getCachedDiscovery(channelId, nowMs = Date.now()) {
  const entry = discoveryCache.get(channelId);
  if (!entry) return null;
  if (nowMs - entry.cachedAt > DISCOVERY_CACHE_TTL_MS) {
    discoveryCache.delete(channelId);
    return null;
  }
  return entry.payload;
}

function setCachedDiscovery(channelId, payload, nowMs = Date.now()) {
  discoveryCache.set(channelId, { payload, cachedAt: nowMs });
}

function clearInternalCachesForTest() {
  discoveryCache.clear();
  uidRateWindows.clear();
}

function getNamedDb() {
  return getFirestore(admin.app(), FIRESTORE_DB_ID);
}

async function verifyBearerToken(req) {
  const authHeader = req.headers.authorization || '';
  if (!authHeader.startsWith('Bearer ')) {
    return null;
  }
  const idToken = authHeader.slice('Bearer '.length).trim();
  if (!idToken) return null;
  try {
    return await admin.auth().verifyIdToken(idToken);
  } catch (_) {
    return null;
  }
}

/**
 * 1. Secure YouTube Data API v3 Live, Upcoming & Recorded Discovery Endpoint
 *
 * GET /discoverLiveDarshan?channelId=UC...
 * Authorization: Bearer <Firebase ID Token>
 *
 * Never exposes YOUTUBE_DATA_API_KEY to mobile clients.
 * Enforces per-UID rate limiting (20 req/min) and 60s TTL caching to protect API quota.
 * Never labels recorded videos as LIVE.
 */
exports.discoverLiveDarshan = onRequest(
  { region: 'asia-south1', secrets: ['YOUTUBE_DATA_API_KEY'] },
  async (req, res) => {
    if (req.method !== 'GET') {
      return res.status(405).json({ error: 'Method not allowed' });
    }
    const decoded = await verifyBearerToken(req);
    if (!decoded) {
      return res.status(401).json({ error: 'Firebase Authentication required' });
    }

    const limit = checkRateLimit(decoded.uid);
    if (!limit.allowed) {
      res.set('Retry-After', String(limit.retryAfterSec));
      return res.status(429).json({
        status: 'SOURCE_UNAVAILABLE',
        message: 'Too many discovery requests. Please wait a moment and try again.'
      });
    }

    const channelId = String(req.query.channelId || '').trim();
    if (!isValidChannelId(channelId)) {
      return res.status(400).json({ error: 'Invalid official YouTube channelId format (expected UC...)' });
    }

    const cached = getCachedDiscovery(channelId);
    if (cached) {
      return res.status(200).json({ ...cached, cached: true });
    }

    const apiKey = process.env.YOUTUBE_DATA_API_KEY;
    if (!apiKey) {
      return res.status(503).json({
        status: 'SOURCE_UNAVAILABLE',
        message: 'Server YOUTUBE_DATA_API_KEY secret is not configured yet.'
      });
    }

    try {
      const youtube = google.youtube({ version: 'v3', auth: apiKey });

      // Step A: Query active LIVE broadcasts
      const liveResp = await youtube.search.list({
        part: ['snippet'],
        channelId,
        eventType: 'live',
        type: ['video'],
        maxResults: 1
      });
      const liveItem = (liveResp.data.items || [])[0];
      if (liveItem && liveItem.id && isValidVideoId(liveItem.id.videoId || '')) {
        const payload = {
          status: 'LIVE',
          videoId: liveItem.id.videoId,
          scheduledStartNote: liveItem.snippet?.title || 'Live Darshan',
          message: 'Verified LIVE broadcast via server YouTube Data API v3.'
        };
        setCachedDiscovery(channelId, payload);
        await getNamedDb().collection('live_channel_status').doc(channelId).set(
          {
            templeName: liveItem.snippet?.channelTitle || channelId,
            youtubeChannelId: channelId,
            verifiedVideoId: payload.videoId,
            status: 'LIVE',
            scheduledStartNote: payload.scheduledStartNote.slice(0, 140),
            officialPortalUrl: `https://www.youtube.com/channel/${channelId}`,
            verifiedBy: 'server_youtube_v3',
            updatedAt: FieldValue.serverTimestamp()
          },
          { merge: true }
        );
        return res.status(200).json(payload);
      }

      // Step B: Query UPCOMING scheduled broadcasts
      const upcomingResp = await youtube.search.list({
        part: ['snippet'],
        channelId,
        eventType: 'upcoming',
        type: ['video'],
        maxResults: 1
      });
      const upcomingItem = (upcomingResp.data.items || [])[0];
      if (upcomingItem && upcomingItem.id && isValidVideoId(upcomingItem.id.videoId || '')) {
        const payload = {
          status: 'UPCOMING',
          videoId: upcomingItem.id.videoId,
          scheduledStartNote: upcomingItem.snippet?.title || 'Scheduled broadcast',
          message: 'Scheduled UPCOMING broadcast verified via YouTube Data API v3.'
        };
        setCachedDiscovery(channelId, payload);
        await getNamedDb().collection('live_channel_status').doc(channelId).set(
          {
            templeName: upcomingItem.snippet?.channelTitle || channelId,
            youtubeChannelId: channelId,
            verifiedVideoId: payload.videoId,
            status: 'UPCOMING',
            scheduledStartNote: payload.scheduledStartNote.slice(0, 140),
            officialPortalUrl: `https://www.youtube.com/channel/${channelId}`,
            verifiedBy: 'server_youtube_v3',
            updatedAt: FieldValue.serverTimestamp()
          },
          { merge: true }
        );
        return res.status(200).json(payload);
      }

      // Step C: Query latest RECORDED official video (strictly labeled RECORDED, never LIVE)
      const recordedResp = await youtube.search.list({
        part: ['snippet'],
        channelId,
        type: ['video'],
        order: 'date',
        maxResults: 1
      });
      const recordedItem = (recordedResp.data.items || [])[0];
      if (recordedItem && recordedItem.id && isValidVideoId(recordedItem.id.videoId || '')) {
        const payload = {
          status: 'RECORDED',
          videoId: recordedItem.id.videoId,
          scheduledStartNote: recordedItem.snippet?.title || 'Recorded Temple Archive',
          message: 'No live stream active right now; latest official recorded archive available.'
        };
        setCachedDiscovery(channelId, payload);
        await getNamedDb().collection('live_channel_status').doc(channelId).set(
          {
            templeName: recordedItem.snippet?.channelTitle || channelId,
            youtubeChannelId: channelId,
            verifiedVideoId: payload.videoId,
            status: 'RECORDED',
            scheduledStartNote: payload.scheduledStartNote.slice(0, 140),
            officialPortalUrl: `https://www.youtube.com/channel/${channelId}`,
            verifiedBy: 'server_youtube_v3',
            updatedAt: FieldValue.serverTimestamp()
          },
          { merge: true }
        );
        return res.status(200).json(payload);
      }

      // Step D: Honestly report OFFLINE when no live, upcoming, or recent broadcast exists
      const offlinePayload = {
        status: 'OFFLINE',
        videoId: '',
        scheduledStartNote: '',
        message: 'Channel verified: currently offline.'
      };
      setCachedDiscovery(channelId, offlinePayload);
      await getNamedDb().collection('live_channel_status').doc(channelId).set(
        {
          templeName: channelId,
          youtubeChannelId: channelId,
          verifiedVideoId: '',
          status: 'OFFLINE',
          scheduledStartNote: 'No active or scheduled live broadcast right now',
          officialPortalUrl: `https://www.youtube.com/channel/${channelId}`,
          verifiedBy: 'server_youtube_v3',
          updatedAt: FieldValue.serverTimestamp()
        },
        { merge: true }
      );
      return res.status(200).json(offlinePayload);
    } catch (err) {
      console.error('YouTube discovery error:', err);
      return res.status(502).json({
        status: 'SOURCE_UNAVAILABLE',
        message: 'Unable to query YouTube Data API v3 right now.'
      });
    }
  }
);

/**
 * 2. Zero-Trust Google Play Billing Receipt Verification Endpoint
 *
 * POST /verifyPlayPurchase
 * Authorization: Bearer <Firebase ID Token>
 * Body: { productId: string, purchaseToken: string, purchaseType: "SUBS" | "INAPP" }
 *
 * Verifies the purchase directly with Google Play Developer API (`androidpublisher` v3),
 * writes the authoritative read-only entitlement to `/users/{uid}/entitlements/{productId}`,
 * and appends an immutable ledger entry to `/users/{uid}/subscription_history/{eventId}`.
 */
exports.verifyPlayPurchase = onRequest(
  { region: 'asia-south1', secrets: ['GOOGLE_PLAY_SERVICE_ACCOUNT_JSON'] },
  async (req, res) => {
    if (req.method !== 'POST') {
      return res.status(405).json({ error: 'Method not allowed' });
    }
    const decoded = await verifyBearerToken(req);
    if (!decoded) {
      return res.status(401).json({ error: 'Firebase Authentication required' });
    }

    const { productId, purchaseToken, purchaseType } = req.body || {};
    const planId = PRODUCT_TO_PLAN[String(productId || '')];
    if (!planId || !purchaseToken || typeof purchaseToken !== 'string' || purchaseToken.length < 16) {
      return res.status(400).json({ error: 'Invalid productId or purchaseToken' });
    }
    const cleanType = purchaseType === 'INAPP' ? 'INAPP' : 'SUBS';

    const saJson = process.env.GOOGLE_PLAY_SERVICE_ACCOUNT_JSON;
    if (!saJson) {
      return res.status(503).json({
        verified: false,
        error: 'Google Play Developer API service account secret not configured on server.'
      });
    }

    try {
      const credentials = JSON.parse(saJson);
      const auth = new google.auth.GoogleAuth({
        credentials,
        scopes: ['https://www.googleapis.com/auth/androidpublisher']
      });
      const androidPublisher = google.androidpublisher({ version: 'v3', auth });

      let entitlementStatus = 'INACTIVE';
      let expiresAtMillis = 0;
      let autoRenewing = false;

      if (cleanType === 'SUBS') {
        const subResp = await androidPublisher.purchases.subscriptionsv2.get({
          packageName: PACKAGE_NAME,
          token: purchaseToken
        });
        const sub = subResp.data || {};
        const state = sub.subscriptionState || 'SUBSCRIPTION_STATE_UNSPECIFIED';
        const lineItem = (sub.lineItems || [])[0] || {};
        expiresAtMillis = lineItem.expiryTime ? Date.parse(lineItem.expiryTime) : 0;
        autoRenewing = Boolean(lineItem.autoRenewingPlan && lineItem.autoRenewingPlan.autoRenewEnabled);
        entitlementStatus = mapSubscriptionState(state);

        if (sub.acknowledgementState !== 'ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED' && entitlementStatus === 'ACTIVE') {
          await androidPublisher.purchases.subscriptions.acknowledge({
            packageName: PACKAGE_NAME,
            subscriptionId: productId,
            token: purchaseToken
          });
        }
      } else {
        const prodResp = await androidPublisher.purchases.products.get({
          packageName: PACKAGE_NAME,
          productId,
          token: purchaseToken
        });
        const prod = prodResp.data || {};
        entitlementStatus = mapInAppPurchaseState(prod.purchaseState);
        if (entitlementStatus === 'ACTIVE' && prod.acknowledgementState === 0) {
          await androidPublisher.purchases.products.acknowledge({
            packageName: PACKAGE_NAME,
            productId,
            token: purchaseToken
          });
        }
      }

      const entitlementDoc = {
        planId,
        productId,
        purchaseType: cleanType,
        status: entitlementStatus,
        provider: 'GOOGLE_PLAY',
        verifiedServerSide: true,
        autoRenewing,
        expiresAtMillis,
        updatedAt: FieldValue.serverTimestamp()
      };

      const userRef = getNamedDb().collection('users').doc(decoded.uid);
      await userRef.collection('entitlements').doc(productId).set(entitlementDoc, { merge: true });
      await userRef.collection('subscription_history').add({
        planId,
        productId,
        purchaseType: cleanType,
        status: entitlementStatus,
        provider: 'GOOGLE_PLAY',
        autoRenewing,
        expiresAtMillis,
        recordedAt: FieldValue.serverTimestamp()
      });

      return res.status(200).json({
        verified: true,
        entitlement: { ...entitlementDoc, updatedAt: Date.now() }
      });
    } catch (err) {
      console.error('Play Billing verification failed:', err);
      return res.status(502).json({ verified: false, error: 'Google Play verification failed' });
    }
  }
);

exports._internal = {
  isValidChannelId,
  isValidVideoId,
  mapSubscriptionState,
  mapInAppPurchaseState,
  checkRateLimit,
  getCachedDiscovery,
  setCachedDiscovery,
  clearInternalCachesForTest,
  PRODUCT_TO_PLAN
};
