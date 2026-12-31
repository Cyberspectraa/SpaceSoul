# SpaceSoul design standard — v1
Owner direction, 2026-12-29: nothing in the mod should feel like generic AI-generated art, interface or writing. Every feature must feel intentionally designed as part of one Minecraft mod. The following initial numerical standards are contributor-selected defaults based on the current approved ships and atlas; the owner may refine them. This document is normative for new/revised presentation work, not evidence that every legacy asset already complies.

## 1. Identity and priorities
- Minecraft first, space exploration second: readable pixel art, native interaction conventions, physical objects and believable proportions. Avoid generic futuristic dashboard templates, random greebles, excessive glow, glass cards, unnecessary gradients, decorative text and arbitrary ornament.
- Form follows function. Every button, vent, latch, panel, seat and display must have an identifiable purpose or credible structural role. No disconnected/floating details. A cargo ship should look different from a scout without appearing to come from another mod.
- Use approved assets and shared components before designing anything new. Do not redraw approved hulls to enforce a style rule. Planetary geology, natural life and materials keep distinct environmental identities; the technology palette is not a universal planet palette.
- Original authored assets and documented provenance. Do not ship generated illustrations, image-generator textures, generated audio, stock AI art or unreviewed concept images. Concept images, if requested, are references only, not finished assets. Authored code-based pixel patterns and procedural terrain/sky are acceptable, with source and deliberate art review. Never misrepresent AI-assisted work as human-made.

## 2. Fixed technology palette
Hex values are sRGB reference colours, not requirements that every pixel be identical. Use named shared constants instead of separate per-screen variants. Use the same palette in ship meshes, equipment, menus and future machines where the material/semantic role matches.

| Token | Hex | Use |
|---|---|---|
| hull | #D4D5D5 | painted light armour |
| hull edge | #A4A9AD | bevels, secondary metal |
| dark metal | #414851 | exposed structure |
| frame | #232B35 | seams, frames, recesses |
| deck | #56606A | nonslip flooring |
| glass | #597B91 | tinted glazing |
| utility accent | #F18B29 | Nomad, utility marking |
| scout accent | #4E8BAA | Swift-style blue identification default for new matching assets |
| screen | #102D35 | cockpit screen background |
| scanline | #0B222A | restrained display texture |
| display title | #E9BD77 | headings, information labels |
| display text | #A9F1FA | live readout |
| display focus | #9CF2DF | selected/interactive |
| UI background | #1B2935 | large custom navigation surfaces |
| UI inset | #111B24 | recessed panel |
| UI border | #506678 | edges, not decoration |
| UI text | #E8F1F7 | primary labels |
| UI secondary | #9BB4C5 | secondary information |
| UI selected | #92DCE6 | active selection |
| safe | #69B95B | nominal/low risk |
| caution | #E4A044 | hazard/action needed |
| critical | #D85A50 | extreme risk/error |

Current ship screen tokens match ShipStyle.java. Atlas colours are derived from DestinationAtlas. The scout accent is a new default, not an assertion of exact existing texture pixels. Natural materials (wood, minerals, ice, vegetation, soil) have their own purpose-specific palettes. Choose 3–5 related shades for each material; shade with coherent hue/value steps, not independent random RGB. Keep status colours semantic; add text or icons so colour is not the only cue. User-configurable ship paint may vary without changing the base material/status system.

## 3. Typography and language
- In game use Minecraft's native font renderer and the active resource-pack font (including localization and Unicode support). Do not bundle a separate futuristic font, anti-aliased graphic text or rasterized text on UI textures.
- Use normal native font size (9 GUI-pixel line height) for labels, title distinguished by position and colour, not oversized fonts. Default line pitch 12 GUI pixels; compact data rows may use 10–11 if readable. Uppercase reserved for short instrument labels or established acronyms (NAV, COMMS, HOLD, VTOL). Ordinary menus and descriptions use sentence case.
- Consistent units: m, km, m/s, g, °C; show appropriate precision and unit. Align comparable numbers, avoid redundant labels and verbose notifications. Labels should name real functions rather than vague sci-fi phrases. Use translation keys for new player-facing text where feasible; leave room for longer translations.

## 4. UI layout and interaction
All measurements below are Minecraft scaled GUI pixels, not physical screen pixels or ship model units.
- Base spacing grid: 4 px. Default inset 8 px, outer margin 12 px (8 on compact screens), 4 px between related controls, 8 between groups, 12 between sections, 16 between major regions. Native inventory and widget geometry takes precedence over a forced grid.
- Use native 20 px high buttons with at least 4 px separation. Pixel-aligned 1 px borders; up to 2 px bevels where appropriate. Square corners, no pill-shaped controls or floating cards. Native inventory grids, sliders, buttons, tooltips and keybind labels wherever practical.
- One primary action per view, predictable Back/Done, consistent hover/focus/disabled states. No extra keybind for a function an existing cockpit control or menu can handle. Use the actual remapped key names.
- Cockpit screens are physical displays, not a duplicate floating HUD. Shared background, scanlines, text colours, interaction highlights and communications portrait conventions; use actual data, not static fake text. Fit text within screen bounds, keep sightline clear. Distinguish world-space display size from GUI pixels.
- Reuse common widgets and presentation helpers; new shared values should live in one UI style class or equivalent source when implementing a UI change. No parallel UI frameworks. Migrate existing screens incrementally with regression tests, not an unrequested blanket restyle.
- Review smallest usable GUI scale/window, default GUI scale, wide and narrow layouts, long labels and keyboard interaction. No overlap, truncation of essential information, offscreen buttons or inaccessible actions.

### CRT spacecraft displays — owner direction
The owner explicitly prefers CRT-style screens. This supersedes the former bright teal/amber spacecraft display treatment for future rebuild visuals; existing display colour tokens above are historical until the revised palette is reviewed. The direction is approved, not the exact shades or a model replacement.
- Use one shared physical CRT design: recessed slightly convex glass in a substantial squared bezel, dark phosphor background, monochrome native Minecraft text, simple lines and symbols. Controls and mounting have a credible purpose. Avoid modern holographic cards, multicolour neon and excessive bloom.
- Proposed first sample: muted green phosphor on nearly black green, with dimmer same-hue secondary text and inverse-video focus. Warm amber monochrome may be compared as an alternative, not mixed into every display. Status words/icons convey warnings even without colour. Final swatches require owner review.
- Subtle static scanlines and restrained pixel-edge glow only; no persistent flicker, rolling distortion, flashing refresh bands or chromatic aberration. Text remains sharp, within the bezel and readable at normal seated distance; don't bend or distort glyphs for effect.
- Use a common display renderer and style tokens for Nomad, Swift and future ship/service terminals; physical geometry and hit targets follow the model. Real navigation, speed, life support and communication data only. Communications can use a low-rate monochrome/dithered portrait. Keep ordinary Minecraft inventory and menus native rather than applying CRT effects globally.
- Bounded render work, no per-display postprocessing pipeline or mandatory shader dependency; cached screen geometry and low-rate noncritical refresh. Check daylight, dark cabin, first-person and alternate GUI scale, small text, interaction and low-end FPS. Preview the design at gameplay size before replacing existing assets.

## 5. Texture workflow
- Normal blocks/items: original 16x16 sprites/tiles, transparent pixel edges where needed, nearest-neighbour sampling, no anti-aliasing or photorealistic noise. Clusters, intentional seams, readable silhouettes, consistent top-left sprite highlights. Use native resource-pack conventions. Derived vanilla ores use existing documented build pipeline.
- Custom geometry: UV-map real texture atlases at roughly 16 texels per metre for ordinary hull surfaces, 16–32 for small meaningful detail if needed. Allow larger atlases for UV packing (not increased per-face resolution). Preserve existing approved atlas sizes; use explicit UVs, padded islands and no texture stretching or bleeding. Test actual sampling in game. Keep text live, not painted into static display texture.
- Prefer coherent material shapes and deliberate details (painted panel edges, darker joints, simple worn corners), not indiscriminate noise or high-resolution AI-looking textures. Shared materials should use shared source motifs and colours; no separate arbitrary palette per ship. Emissive pixels reserved for actual lights and displays.

## 6. Models, physical fit and animation
- Owner requires actual interactive 3D HTML model previews only (2026-12-30). No AI-generated concept images, photos, renders or mock screenshots in lieu of real geometry; do not invoke image generation for SpaceSoul model design/review. Retain editable sources and verify the working browser viewer. Any externally researched reference is for internal design guidance, not a replacement preview.
- Swift uses stripe-free neutral material treatment: no blue or ochre decorative stripes; preserve approved hull and shared CRTs. Nomad unaffected by this revision.
- The existing Blockbench/Blender rule in AGENTS.md remains mandatory. Supply an editable .bbmodel for every non-cube custom asset, retain .blend if used, textures, export provenance and actual animation pivots. If the application cannot be accessed, disclose the blocker; a scripted conversion alone is not evidence of using the required application. Preview in rotatable HTML when owner review is needed, not an image in place of a model.
- Furniture scale (ART-09): actual native Minecraft bed and chest dimensions and block footprints, as well as comparable familiar furnishings; no miniature models to fit a cramped hull. Preserve opening sweeps, walkable access, interactions and safe spawn space. A single chest body is 14/16 block wide/deep/high, on a one-block placement pitch; bed footprint 1×2 blocks, 9/16 high. Use native model dimensions when a real vanilla object differs from a full cube. Custom mounts may add space, not shrink furniture. Refit the hull if required.
- Scale: 16 model units = 1 Minecraft block = 1 metre. Size objects around a 0.6 x 1.8 m vanilla player; check seated pose, actual eye, hand reach, equipment/armour and walking clearance. Keep cube planets.
- Use shared hard-surface vocabulary: simple facets, broad planar panels, consistent structural frames, limited visible fasteners. Maintain hull-specific silhouette and role. Physical controls are attached to a console; seat has a mount; doors connect to hinges; engines have clearance and actual effect origins.
- Animated assemblies use meaningful pivots and interpolation driven by actual state. Check the entire sweep, not just endpoints. No clipping, gaps, z-fighting, disconnected panels or collision shapes that block visible open space. All visible interactive furniture should do something or be clearly labeled nonfunctional prototype.
- Retain separate editable sources, generated runtime data and validation scripts; verify actual export against approved geometry. No misleading claims of authoring application use or in-game validation.

### State-driven motion and pilot grips
Follow [animation, effects and sound](animation-effects-audio.md), ART-06. Pilot hands visibly grip and follow physical animated controls, using model-relative seat/grip anchors and actual flight commands. Preserve camera free-look, player proportions, vanilla interaction and render state isolation. Meaningful animations for doors, machines, equipment, creatures and events are part of feature completion; no arbitrary decoration.

## 7. Effects and sound

The owner has approved ART-07 and ART-08. Follow [animation, effects and sound](animation-effects-audio.md) for original custom particles, performance and immersive real-recording sourcing rules. Atmosphere, vacuum and internal cabin feedback must be distinguishable. Use licensed recordings, not generated audio; existing vanilla cues remain appropriate as fallback and native interactions.
- Use shared restrained effect language, vanilla animated fire where approved, original pixel/mesh effects as needed, smooth fades. Effects correspond to motion, weather or real subsystem state; no permanent meaningless glow, excessive sparks or screen clutter.
- Respect particle settings, distance, visibility and per-frame budgets. Reuse textures, cached geometry and renderer helpers; avoid per-tick allocation or scanning every ship/planet.
- Audio: existing vanilla sounds or recorded/licensed audio with provenance in docs/audio-credits.md, never generated audio. Consistent engine start/stop, power-based volume/pitch, positional audio and sensible loop caps. Different craft may have different weight/tone but same feedback language.

## 8. Mandatory review before handoff
For each visual feature, check:
- [ ] Existing related designs and shared palette/components reviewed; no unnecessary new style or duplicate system.
- [ ] Native font, spacing, readable hierarchy, semantic colours and actual UI interaction tested where applicable.
- [ ] Original pixel/UV sources and permissions recorded; no generated final artwork/audio.
- [ ] Scale, attachments, collision, pivot sweeps and source-to-runtime match checked for models.
- [ ] Real game state drives screens/animations, no fake indicators presented as functionality.
- [ ] Performance bounded, client/server separation and multiplayer implications considered.
- [ ] Compare with at least one existing relevant SpaceSoul asset and vanilla Minecraft at normal gameplay scale.
- [ ] Inspect in-game at normal and low lighting/GUI scale where feasible; explicitly report anything not tested.
- [ ] Major departures, new palettes and visual replacements require owner review before integration; minor corrections stay within this standard.

Record changes and exceptions in the changelog/asset notes. Automated geometry, resource and compile tests complement visual inspection; they do not prove visual quality. Treat this standard as a living reference with deliberate owner-approved revisions, not a reason to rebuild working features.

## Native Minecraft furniture and fire — owner clarification
For familiar vanilla furniture (including Nomad chests and beds) prefer the actual Minecraft model layers and resource identifiers instead of imitated pixel textures or redistributing extracted art. Preserve native footprints and function. Main and vectoring ship thruster visuals use the animated vanilla fire sprite with custom clearance/thrust response, retaining separate custom ground/weather/speed effects. Avoid coincident opposite-facing duplicate surfaces under no-cull rendering; audit coplanar exterior overlaps, repair deliberate joins without silently redesigning hulls. Seated avatar shares hull bank/pitch render transform, not just yaw. Actual camera free-look remains independent. Reference-only vanilla asset browser: https://github.com/InventivetalentDev/minecraft-assets (choose version 1.20.1).

## Landing flare art clarification
Owner prefers a shortened vanilla-stick-like red silhouette over separate decorative Swift/Nomad designs. Keep simple, original four-shade 16x16 red art with transparent padding; names convey which hull is summoned. Do not add colored bands, metal caps or painted flames unless requested. Projectile particles already communicate ignition.

## Ship registration markings (owner location approval)
Swift uses existing grey rectangle on the snout, Nomad lower rear corner (rear-right selected below engine). Keep physical name and registration in native blocky font, subdued ink, ordinary illumination, no floating label; class/owner in console. Fit text to actual panel, don't enlarge ship geometry to fit a label. Exact in-game readability pending.

## Human suits and familiar modding techniques
Use owner-supplied 64x64 space outfit skin, no generated replacement or helmet. Keep black hardware shades, vary pale cloth and blue-purple accents with restrained palette pairs. Preserve transparency and pixel detail, use standard wide/slim PlayerModel UV layout and existing layered faces. For new entities prefer ordinary Minecraft/Forge model layers, named articulated parts, pixel textures, registered renderers, synchronized entity data, SavedData and NBT, Forge events and common ray/shape checks before introducing custom systems or dependencies. Existing precise ship selection and custom mesh rendering retained. All creature visual review through animated rotatable HTML, no generated images.
