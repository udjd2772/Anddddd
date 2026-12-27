# Anddddd — Android isometric action RPG

Native Kotlin/Android project for an original martial-arts action RPG inspired by high-level gameplay patterns observed in the supplied *풍운 1* footage.

## Current gameplay foundation
- Landscape isometric exploration with six authored story chapters and distinct themed regions.
- Original Canvas-drawn maps, structures, vegetation, props, dialogue portraits, HUD, and combat effects.
- Animated player and enemies with movement, weapon attacks, hit reactions, and health bars.
- Real-time pursuit/attack AI, melee and energy skills, cooldowns, mana, potions, damage values, particles, experience, levels, and currency.
- Chapter objectives, dialogue progression, local save persistence, and optional cheat switches.
- Touch movement pad, attack/skill/potion controls, quest and inventory panels.

## Build
GitHub Actions builds a debug APK on pushes to `main` and manual dispatch. The APK is uploaded as `anddddd-debug-apk`.

CI compilation alone does not verify gameplay. Device testing and further art, audio, collision, balancing, and story work remain. See `docs/VIDEO_REFERENCE_ANALYSIS.md` and `docs/IMPLEMENTATION_PHASE_02.md`.

All prototype art and writing are original; protected sprites, music, and extensive original dialogue are not copied.
