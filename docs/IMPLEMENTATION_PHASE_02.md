# Current implementation baseline — 2026-12-28

## Runtime and presentation

- Native Android application written in Kotlin with a custom Canvas-based GameView.
- Portrait orientation is declared in AndroidManifest.xml and must also be requested by MainActivity.
- The game view composes a 540×960 virtual portrait canvas, scales it to the available display, and places the isometric battlefield between the top status/quest panel and lower action controls.
- Immersive fullscreen/navigation-bar behavior is enabled. Insets, cutouts, and device-specific aspect ratios still require physical-device checks.

## Implemented gameplay

- Six original story chapters with regional palettes, environments, dialogue, objectives, enemy waves, bosses, and chapter transitions.
- Turn-based flow: one valid player action, one enemy phase, then the next player action. Tap movement advances one tile and consumes one turn; real-time enemy pursuit and automatic combat are not intended.
- Terrain and actor-occupancy checks are shared by rendering and movement validation.
- Enemy approach uses bounded breadth-first search and moves one tile per enemy phase. Ranged and guarding enemy roles have distinct first-pass behavior.
- Boss ultimate attacks display a battlefield telegraph before the boss resolves the attack on a later enemy phase.
- Basic attack, skills, defense, healing items, HP/MP, experience, level progression, currency, chapter completion, and cheat settings are implemented.
- Local save values are persisted when the activity pauses.

## Graphics and assets

- The battlefield uses an isometric tile view with procedurally rendered terrain, structures, vegetation, dialogue/UI panels, and combat effects.
- The hero uses app/src/main/assets/hero_sprites.png, a 4×4 direction/action concept sheet.
- Enemies and bosses still use the vector fallback. Production-quality dedicated character sheets, portraits, and regional tile sets remain outstanding.
- The visual reference notes are documented in docs/VIDEO_FRAME_ANALYSIS.md and docs/ART_DIRECTION.md. Sampled reference frames do not establish every animation frame or the full original game's rules.

## Build and cache strategy

- GitHub Actions uses gradle/actions/setup-gradle@v4 to retain Gradle User Home dependency and tooling caches.
- The build command enables Gradle's task output build cache with --build-cache.
- CI runs asset/configuration checks before assembleDebug, then uploads the APK as a run-specific artifact.
- Avoid routine clean builds: incremental execution and cache reuse are the default. When diagnosing a suspected stale/corrupt cache, run a one-off build without the affected cache or invalidate it rather than silently reusing a suspect artifact.
- Cache hits are performance optimizations only; each CI run still validates the checked-out source and packages a fresh APK artifact.

## Current verification state

- The repository's latest recorded CI run before this update (2026-12-27, run 68) completed successfully: PNG validation, debug APK build, and artifact upload all passed.
- A source mismatch was found during the 2026-12-28 review: AndroidManifest.xml declared portrait while MainActivity forced landscape. This update aligns the runtime request with the manifest and adds a CI regression check.
- CI success confirms code compilation and packaging, not on-device correctness or release readiness. Install and test on real devices before declaring the portrait layout, touch mapping, animations, and progression complete.

## Remaining work

1. Verify portrait layout and tap-coordinate alignment on small, tall, and cutout-equipped Android devices.
2. Add automated tests for turn consumption, invalid actions, enemy phase ordering, boss telegraph resolution, occupancy, and save/restore.
3. Replace enemy/boss vector fallbacks with dedicated directional sprite sheets and build richer region tiles/portraits.
4. Expand combat feedback, sound, accessibility, balancing, and story progression.
5. Produce and test a signed release build after debug builds and gameplay checks are stable.
