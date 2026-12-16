'use strict';

const Module = require('node:module');
const origLoad = Module._load;
Module._load = function (request, parent, isMain) {
  if (request === 'firebase-functions/v2/https') {
    return { onRequest: (_opts, handler) => handler };
  }
  if (request === 'firebase-admin') {
    return { apps: [{}], initializeApp: () => {}, app: () => ({}), auth: () => ({ verifyIdToken: async () => null }) };
  }
  if (request === 'firebase-admin/firestore') {
    return { getFirestore: () => ({}), FieldValue: { serverTimestamp: () => 'SERVER_TS' } };
  }
  if (request === 'googleapis') {
    return { google: {} };
  }
  return origLoad.apply(this, arguments);
};

const test = require('node:test');
const assert = require('node:assert/strict');
const { _internal } = require('./index.js');

test('1. Channel ID and Video ID validators reject malformed or injection strings', () => {
  assert.equal(_internal.isValidChannelId('UC_x5XG1OV2P6uZZ5FSM9Ttw'), true);
  assert.equal(_internal.isValidChannelId('invalid-channel'), false);
  assert.equal(_internal.isValidChannelId('UCshort'), false);
  assert.equal(_internal.isValidVideoId('dQw4w9WgXcQ'), true);
  assert.equal(_internal.isValidVideoId('https://youtube.com/results?search_query=palani'), false);
  assert.equal(_internal.isValidVideoId(''), false);
});

test('2. Google Play subscription states map accurately including PAUSED, ON_HOLD, and CANCELLED', () => {
  assert.equal(_internal.mapSubscriptionState('SUBSCRIPTION_STATE_ACTIVE'), 'ACTIVE');
  assert.equal(_internal.mapSubscriptionState('SUBSCRIPTION_STATE_IN_GRACE_PERIOD'), 'GRACE_PERIOD');
  assert.equal(_internal.mapSubscriptionState('SUBSCRIPTION_STATE_CANCELED'), 'CANCELLED_UNTIL_EXPIRY');
  assert.equal(_internal.mapSubscriptionState('SUBSCRIPTION_STATE_PAUSED'), 'PAUSED');
  assert.equal(_internal.mapSubscriptionState('SUBSCRIPTION_STATE_ON_HOLD'), 'ON_HOLD');
  assert.equal(_internal.mapSubscriptionState('SUBSCRIPTION_STATE_EXPIRED'), 'EXPIRED');
  assert.equal(_internal.mapSubscriptionState('UNKNOWN_STATE'), 'REVOKED');
});

test('3. Google Play one-time in-app purchases map ACTIVE, REFUNDED, and REVOKED cleanly', () => {
  assert.equal(_internal.mapInAppPurchaseState(0), 'ACTIVE');
  assert.equal(_internal.mapInAppPurchaseState(1), 'REFUNDED');
  assert.equal(_internal.mapInAppPurchaseState(2), 'REFUNDED');
  assert.equal(_internal.mapInAppPurchaseState(99), 'REVOKED');
});

test('4. 60-second discovery TTL cache returns hits within window and expires cleanly', () => {
  _internal.clearInternalCachesForTest();
  const ch = 'UC_x5XG1OV2P6uZZ5FSM9Ttw';
  const payload = { status: 'RECORDED', videoId: 'dQw4w9WgXcQ' };
  _internal.setCachedDiscovery(ch, payload, 10000);
  assert.deepEqual(_internal.getCachedDiscovery(ch, 50000), payload);
  assert.equal(_internal.getCachedDiscovery(ch, 75001), null);
});

test('5. Per-UID discovery rate limiter allows 20 req/min and blocks the 21st request', () => {
  _internal.clearInternalCachesForTest();
  const uid = 'devotee_rate_test';
  const t0 = 100000;
  for (let i = 0; i < 20; i++) {
    const res = _internal.checkRateLimit(uid, t0 + i * 100);
    assert.equal(res.allowed, true);
  }
  const blocked = _internal.checkRateLimit(uid, t0 + 2500);
  assert.equal(blocked.allowed, false);
  assert.ok(blocked.retryAfterSec >= 1);

  const recovered = _internal.checkRateLimit(uid, t0 + 61000);
  assert.equal(recovered.allowed, true);
});
