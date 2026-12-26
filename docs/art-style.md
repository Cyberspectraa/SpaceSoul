# SpaceSoul art direction

Owner request: items must look like vanilla Minecraft and not like AI-generated illustrations.

- Item sprites are explicit 16x16 pixel art with transparent backgrounds, readable silhouettes, small deliberately chosen palettes, restrained highlights and dark coloured outlines. Texture files use nearest-neighbor pixels, not antialiasing, gradients or photographic noise.
- Use consistent top-left light and restrained colour saturation. Materials should be recognizable at inventory scale. Test on both light and dark GUI backgrounds.
- Block textures remain 16x16 and tile without prominent seams; use recognizable clusters and deliberate details, not independent random pixels where avoidable.
- No generated illustrations or high-resolution AI art for ordinary mod item/block assets. Pixel patterns may be authored directly in code, as in tools/item-sprites.json; this is not a claim of human-artist provenance. Keep original asset source and inspect sprites in-game.
- Use vanilla visual language, not copied third-party textures without permission. Audio remains sourced, not generated.
- The two existing standalone items (Soul Core and titanium ingot) have been revised in 0.3.0-alpha.1; existing block palettes are not all redrawn in this milestone.

## Interface direction (owner-approved)
Use vanilla Minecraft's native font, native buttons, simple inventory-like bevels, restrained colours, small contextual status text, no oversized glowing sci-fi cards, repetitive labels or persistent control sheets. One atlas is the primary navigation interface. Only B and V custom keys in alpha.3; optional settings belong inside the screen. New block textures use explicit clustered 8x8 motifs assembled into 16x16 patterns with restrained shading, not independent random noise or image-generation tools. Source palettes/motifs in tools/expanded-textures.json and tools/expanded-texture-motifs.json.

## Living Solar System (alpha.4)
Owner requested square ring geometry, more accurate live 3D atlas, hazard icons, planetary weather and space events. Initial implementation: four giant ring systems, shared celestial sky rendering, sampled orbital tracks, relative risk rating, timed atmospheric/geological/space events, particles/fog/conditional warnings and visual main belt encounters. Next prioritize runtime testing, actual geological vents and meteor sites, persistent asteroid mining and safe sector architecture, true weather cycles, atmospheric exploration and shield progression. See planetary-events.md. No extra custom keybinds or generated audio.

## Alpha.7 visual polish
Original stepped world-space pixel/mesh weather shapes, restrained palettes and no ordinary dust/smoke placeholders. Fade event intensity and individual lifetimes; respect particle settings. Native atlas model-size slider, independent of orbit position/zoom, smaller default glyphs and corner markers.

## Alpha.8 weather rendering direction
Atmospheric effects may use soft-edged original alpha textures rather than rigid pixel squares; retain vanilla-style pixel art for items/blocks. Keep weather anchored to world coordinates, not camera-facing directional ribbons. Use fixed texture sections with angle-dependent opacity, subtle variation, near/far fades, and depth-tested rendering. Texture source in tools/weather-texture-source.js; no third-party image assets or external renderer dependency.

## 0.5 atlas refresh
Dark steel-blue, pixel-aligned bevels and native font, restrained cyan selected/hover accents, risk strips with text tooltips, no extra decorative panels at small sizes. Live schematic orbit map with mild perspective; selected preview uses existing cached space materials, fixed portrait lighting, slowly turning view and square rings. Use actual Minecraft models rather than generated art. Original 16x16 oxygen canister texture source in tools/oxygen-canister-sprite.json. Atmospheric haze varies with daylight and storm envelope; no replacement of existing stable weather renderer.

## 0.5 alpha.2 refinements
Use actual projected cube faces and interpolated material colors for near approaches, retaining pixel-style distant cubes and in-world blocks. Adaptive mesh, no coarse angular cells. Atmosphere Disc is an original low-profile pixel sprite (tools/atmosphere-disc-sprite.json) and subtle transparent cyan field, not a copied licensed film prop. Chest-slot equipment; third-person standing/crouch approximation, no intrusive first-person bubble. No oxygen gauge. Terrain should emphasize broad plausible plains and shallow craters, not arbitrary giant cliff mazes.

## 0.5 alpha.4 — Character field and planetary surfaces
Use a native player render layer attached to animated torso, faint rear device echo instead of a wall-visible x-ray, and a slightly expanded translucent humanoid shell following actual limb poses. No detached rounded bubble, no global render-state depth bypass, no first-person full-screen overlay. Repaint sixteen frequently visible surface materials with full-size original 16x16 clustered motifs (source tools/planet-surface-art.json), small palette steps and subdued contrast; other textures unchanged. Keep cube planets and original near-body smoothing. For caves use native vanilla entrance/noodle density functions, planet-specific cheese chambers and cave carvers, without importing overworld vegetation, water or Earth-like biomes. Preserve dry alien geology.

## 0.5 alpha.7 — Ore continuity and inventory
Owner requests actual vanilla mineral patterns with planetary host-rock backgrounds. At build time derive only mineral pixels from official Minecraft 1.20.1 stone/ore assets and overlay on existing host sprite. Gold/copper/iron keep original colours, ilmenite is a blue-gray iron-pattern variant (no vanilla equivalent). Build manifest tools/ore-textures.json, generator tools/ore-textures.gradle; no full original vanilla PNGs in source. New ore variants should use same method, not invent redundant minerals or alter drops solely for appearance. Three native creative tabs (Planetary Blocks, Construction, Equipment & Resources), no separate tab per planet; revisit grouping only as item catalogue expands.

## 0.5 alpha.9 — Ore and ring correction
Only chromatic changed mineral pixels from vanilla ore sprites survive the mask (RGB channel spread >=8); neutral gray shading around deposits is replaced by exact planetary host pixels. Raw ilmenite is a blue-gray recolor of official raw iron, with normal ore loot and titanium smelting. Square ring edges are fitted to true outer radial extents including corners, not treated as circular radii; preserve clearance from planet and nearby moon. Jupiter's dusty rings much fainter than Saturn's, edge-on dimming, observer-relative direction projection and shared atlas geometry. Final client visuals remain to be tested.

## Lanterns Space footage direction (reference only)
See [video review](lanterns-video-reference.md). Aim for coherent original galactic sky with dust lanes, shared illumination, cube-only atmosphere envelopes and stellar corona, regional planetary material variation and scattered geology. Do not copy sky images, shaders, models or palettes from the supplied mod. Retain airless skies on airless bodies and real astronomical anchor. Close terrain transfer needs an actual readiness system and camera continuity, not a scripted loading cutscene.

## 0.5 alpha.10 — Celestial Foundations
Use one camera-relative angular cube mesh for all opaque planetary bodies and shared Earth cloud/atmosphere layers; screen-space detail based on framebuffer/projection, logarithmic near-eye cuts and interpolated vertex materials. Bounded per-face grids and point representation for unresolved disks. Shared directional illumination, atlas portrait key light remains a presentation choice. Original procedural galactic band with brighter core direction, subdued cool clouds and dark dust lanes; alpha-blended stars with small halos only on sparse bright points. Cached once on GPU; sky orientation fixed in astronomical frame, Earth uses local reference-face transform. Approximate artistic galaxy direction, no catalogued real star positions. No third-party shader, texture or model copied. Full stellar corona/atmosphere shader pass, eclipse attenuation and dynamic terrain shadows deferred to later visual slice.
