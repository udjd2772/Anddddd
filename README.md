# Anddddd — Android isometric action RPG prototype

Android implementation workspace for a story-driven isometric martial-arts RPG inspired by the gameplay presentation in the user-provided 풍운 1 reference video.

## Current scope
- Landscape Android app.
- Isometric tile-like world and exploration prototype.
- Dialogue panel with portrait area.
- Real-time attack feedback.
- Touch-to-move input.
- Separate cheat menu: invulnerability, resource restoration, story unlock, and skill cooldown bypass.

The current visuals are original geometric placeholders, not extracted game assets and not a finished recreation.

## Build
GitHub Actions builds a debug APK on every push to main and on manual dispatch. The APK is uploaded as the anddddd-debug-apk workflow artifact.

## Verification
A successful Gradle build means only that the APK compiled. Device launch, touch behavior, gameplay, and fidelity to the reference must be verified separately. See docs/VIDEO_REFERENCE_ANALYSIS.md.
