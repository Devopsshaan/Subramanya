# Murugan Bhakti 3.0 — Licensed & Built-In Asset Manifest

## 1. Built-In Application Visual Assets (`app/src/main/res/drawable/`)
All static visual artworks bundled with the APK were generated specifically for Murugan Bhakti with authentic Dravidian temple architectural styling:

| Resource Name | Usage | Origin / License |
| :--- | :--- | :--- |
| `img_launcher_icon_1797411542649.jpg` | Adaptive launcher icon foreground | Project-generated original asset |
| `img_hero_murugan_temple_1797411539352.jpg` | Home screen monumental Rajagopuram hero & Arupadai Veedu backdrop | Project-generated original asset |
| `img_arupadai_palani_1797411543242.jpg` | Palani hilltop shrine & pilgrimage banner | Project-generated original asset |
| `img_sanctum_vel_darshan_1797411544777.jpg` | Illuminated Vel sanctum darshan & 2D fallback backdrop | Project-generated original asset |
| `img_devotional_cinema_1797411545272.jpg` | Devotional cinema poster art | Project-generated original asset |
| `shanmukha_peacock_sanctum_1797415739243.jpg` | Shanmukha six-headed sanctum & peacock darshan | Project-generated original asset (3.0) |
| `tiruchendur_seashore_gopuram_1797415740113.jpg` | Tiruchendur seashore Rajagopuram & coastal pilgrimage art | Project-generated original asset (3.0) |

## 2. Procedural 3D & Synthesized Audio Assets
- **3D Virtual Temple (`app/src/main/assets/temple3d.html`)**: 100% custom procedural WebGL 1 (GLSL ES 1.00) architectural geometry (octagonal granite mandapam pillars, 7-tier Rajagopuram, Kodimaram + fluttering flag, sculpted Peacock / Mayil, sacred Vel + Shanmukha Prabhavali arch, animated Theppakulam water ripples, drifting clouds, circling birds, and swaying palms). Zero external CDN fetches, zero unverified third-party glTF dependencies.
- **Devotional Audio Engine (`app/src/main/java/com/example/audio/TempleAudioEngine.kt`)**: Synthesized tanpura Shruti drone (`AudioTrack` PCM), bronze temple bell, and on-device multilingual `TextToSpeech` chant playback.

## 3. Classical Scripture Texts & Corpus
- **Classical Works**: Public-domain traditional verses from *Kanda Sashti Kavasam* (Devaraya Swamigal), *Thiruppugazh* (Saint Arunagirinathar), *Subramanya Bhujangam* (Adi Shankaracharya), and *Tirumurugatruppadai* (Sangam Poet Nakkeerar), paired with original 6-language educational summaries in `MuruganCatalog.kt` and `HinduKnowledgeCorpus.kt`.

## 4. Production Assets Requiring External Licensing / Studio Provisioning
To upgrade from built-in procedural/storyboard media to licensed commercial broadcast streams:
1. **Photorealistic PBR glTF 2.0 / 3D Temple Meshes**: Commissioned architectural meshes + KTX2 textures hosted on a private CDN.
2. **Licensed Devotional Cinema HLS/DASH Streams**: Studio-recorded 4K devotional films and licensed bhajan/recitation studio masters served over signed CloudFront/Cloud CDN URLs.
3. **Authorized Temple Live Video Feeds**: Official YouTube Data API v3 live broadcast verification or direct HR&CE temple RTMP/HLS partnerships.
