# Anddddd — Android turn-based martial-arts RPG

Native Kotlin/Android game prototype inspired by high-level visual and gameplay patterns observed in the supplied *풍운 1* reference material. The implementation uses original code, art, and writing; it does not copy protected game sprites, music, or dialogue.

## Current gameplay foundation

- Portrait-first Android layout using a 540×960 virtual canvas, with fullscreen immersive presentation.
- Six original story chapters and themed regions: village, forest, ruined monastery, snow pass, dragon-vein cavern, and fortress.
- Isometric tile field with turn-based one-tile movement and terrain/occupancy checks.
- Player action phase followed by a deterministic enemy phase; enemies use bounded BFS pathfinding to approach without crossing blocked tiles or occupied cells.
- Distinct first-pass enemy roles: melee/boss, ranged attacker, and guarding enemy. Boss ultimate uses a warning/telegraph before resolving.
- Original Canvas-rendered maps, structures, vegetation, HUD, dialogue panels, and combat effects.
- Dedicated 4×4 hero sprite sheet; enemies and bosses currently use the vector-rendered fallback.
- Attacks, skills, mana, potions, damage feedback, experience, levels, currency, chapter progression, and local save persistence.
- Inventory, quest, settings, and optional cheat panels adapted for portrait touch controls.

## Build and verification

GitHub Actions builds a debug APK on pushes to main and manual dispatch. The workflow validates PNG assets and Android orientation configuration before building, uses Gradle dependency/build caches, and uploads the APK as anddddd-debug-apk.

CI verifies asset integrity and APK compilation/package creation. It does not replace Android-device testing of touch mapping, screen insets, visual quality, save/restore, combat balance, or full story progression.

## Known limitations

- The hero sheet is a temporary concept asset. Enemy/boss sprites, detailed portraits, and production-quality region tile sets remain to be created.
- The current environments and most character artwork are procedurally drawn placeholders, not frame-matched original assets.
- The reference analysis is based on sampled frames and available still references; it is not a claim of exhaustive frame-by-frame recreation.
- Portrait sizing and interactions still require real-device verification across aspect ratios and Android versions.

See docs/VIDEO_FRAME_ANALYSIS.md, docs/ART_DIRECTION.md, docs/TURN_BASED_COMBAT.md, and docs/BUILD_CACHE_POLICY.md.
