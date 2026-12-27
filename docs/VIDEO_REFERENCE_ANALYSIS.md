# Video reference analysis — 풍운 1

Source: user-uploaded file "풍운1 게임스토리 한번에보기(통합).mp4".

## Inspection record
- MP4 / H.264, 450,261,621 bytes (about 450 MB).
- Duration: about 8,865 seconds (2 h 27 min 45 sec).
- Frame size: 480 × 360.
- Review: representative frames sampled across the opening, middle, and later portions; not a frame-by-frame transcript.

## Directly observed
1. Fixed isometric / oblique top-down maps with tile-like ground surfaces.
2. Interior and exterior environments: rooms, furnished buildings, courtyards, streets, forest paths, caves, and a lava-like area.
3. Small animated characters move through the same world space as scenery.
4. Story dialogue uses a large character portrait and a framed text panel.
5. Combat occurs on the exploration map. Visible effects include flame/projectile bursts, smoke or dust clouds, and floating damage numbers.
6. Scene changes and short text interludes separate story sections.

## Implementation direction
- Landscape Android app.
- 2D isometric world renderer with tile layers, collision, depth sorting, and map transitions.
- Character states: idle, walk, attack, hit, and defeat.
- Dialogue controller with portrait, text, and advance input.
- Real-time combat with skill effects, hit detection, damage numbers, and resource costs.
- Touch input for movement, interaction, and skill activation.
- Separate cheat menu: invulnerability, resource restoration, story unlock, and skill cooldown bypass.

## Evidence limits
The sampled footage supports the presentation and gameplay elements above. It does not establish exact original source code, internal data formats, complete control mapping, inventory rules, save format, or every progression rule. These require more footage or documented design decisions.

## Asset policy
The first prototype uses newly drawn geometric placeholders, not extracted game assets. Do not redistribute original sprites, portraits, music, dialogue text, or other protected assets from the video. Use original or properly licensed assets while retaining the high-level presentation and interaction patterns.

## Prototype status
This is an initial visual/input prototype, not a complete recreation. A successful Android build proves compilation only; device launch, touch behavior, gameplay, and reference fidelity must be checked separately.
