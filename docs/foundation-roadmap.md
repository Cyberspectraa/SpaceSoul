# SpaceSoul foundation and extension plan

For current approved scope and order, see [feature-roadmap.md](feature-roadmap.md). The entries below record historical development decisions.
Owner delegated the foundation release on 2026-12-25. This is a playable-test milestone, not a final version.

Implemented source for 0.2.0-alpha.1: shared surfaces, all rocky major planets + Moon, craftable Core, guided travel/atlas, exposure shield, gravity, planetary resources and building blocks, advancement progression, sourced audio, static resource validation.

Priority after runtime validation:
1. Fix any startup/worldgen, landing, movement, sound and rendering bugs. Validate Survival loop end to end; dedicated multiplayer test with two players. Existing per-player offsets are not isolated space instances; do not call space construction multiplayer-safe.
2. Coordinate and terrain architecture: map landing coordinates to six cube faces, support safe exits, geography and meaningful scale, real crater/canyon/volcanic generation, more biome and resource variation. Maintain existing world IDs and migrate safely.
3. Add lunar ice, proper resource processing, tools/armor and habitat pressure/life-support when there is a gameplay reason beyond the Core. Preserve simple solo flight.
4. Add gas/ice giant atmospheric exploration, selected major moons (Phobos/Deimos, Galilean moons, Titan, Enceladus, Triton), rings and dwarf planets. No fake gas giant ground.
5. Space structures, stations, improved multiplayer coordinate ownership, procedural extrasolar systems, eclipses, improved renderer/LOD, audio variety from credited sources. Rockets remain optional/deferred until owner chooses.
6. Expand accessibility, configuration, documentation, compatibility, automated Forge runtime tests and release polish.

No generated audio. Use recorded/public-domain or appropriately licensed sound effects with original attribution, never assume third-party reuse rights. See audio-credits.md. No new dependency beyond Forge for players.

## Approved 0.3 plan
Owner approved seamless exploration, improved flight/camera, interactive atlas and advanced terrain. Milestone 1 implements natural departure/descent, transition fades, remembered sites, projected atlas, single-waypoint routing and cosmetic trail. This is a deliberately testable first release, not all of 0.3. After owner verifies flight and transitions, next milestones focus on multi-biome planetary terrain with crater/canyon features, six-face coordinate architecture, reliable multiplayer isolation and player pose/visual refinement. Preserve existing surface IDs; do not overwrite generated chunks. True seamless dimension loading is not claimed.

## Expanded exploration brought forward (0.3.0-alpha.3)
Owner requested 0.5 Solar System expansion alongside next 0.3 milestone and clean uncluttered vanilla-like UI. Implemented source for nine additional moons plus Pluto, twenty new materials, twenty new regional biomes for those worlds and four additional existing-world regions. Two registered custom controls (B/V), native atlas with contextual Travel/Land, optional minimap/speed. Keep 0.3 version because the full 0.4 technology and 0.5 expansion are not complete. Next validate all worlds/transition/UI, improve actual geological features, asteroid belt mining and gas giant atmospheric travel. Six-face mapping, complete multiplayer isolation, stations, real methane lakes, volcanoes, geysers, underground oceans remain unimplemented. No additional overlapping control or survival systems.

## Living universe UI
Use small coloured square hazard icons with numeric I/II/III equivalents and concise text/hover explanations. Shaded cube glyphs use actual model orientation and live position, not generated art; size exaggerated for readability and ring bands match the shared geometry. No new keybinds or permanent alert panels. Keep event warnings contextual and unobtrusive.

## Alpha.5 atmospheric exploration milestone
Owner requested roomier atlas, meaningful giant interiors, transition cutscenes, throwable rock, terrain/event improvements and multiplayer. Implemented flight-only atmospheres, cinematic receiving-screen render, analytic craters and revised terrain, wind/haze effects, rock skipping, isolated local space sectors and dedicated startup/chunk smoke test. Future work: shared astronomical sector rendezvous and persistent space entities/stations; actual altitude pressure model, moving cloud/wind fields, fluid methane lakes, geology/vent blocks, six-face surface mapping, better camera animation and new gameplay progression. Existing audio/vanilla visual rules and two keybinds retained.

## Alpha.9 cinematic transit and interiors
Owner approved dedicated giant and Sun interiors, actual player-flight cinematic during dimension loading and contextual autopilot arrival. Sun protected plasma zone, depth-based interior renderer for five bodies, third-person skin surrogate scene, optional automatic entry, five advancements and new CI checks. Preserve two keys, cube bodies, original art and sourced audio. Further improve client visuals after owner testing; shared-space multiplayer, persistent asteroids, realistic atmospheric physics, true live-camera transition and six-face mapping remain future work.

## Alpha.13 owner direction
Sun directly traversable in space, not a separate gameplay dimension; old registry is migration-only. Remove rejected scripted cutscene, use ordinary dimension loading until a better in-world approach is approved. Atlas uses live positions with less obstructive schematic spacing. Candidate next milestones: shared space-sector rendezvous, persistent asteroid mining, comets, geological discoveries, Core upgrades. No commitment until owner chooses.

## 0.4.0-alpha.1: Small Bodies & Underground Discoveries
Owner selected physical asteroids, comets and alien cave systems. Initial shared asteroid chunk frames, three mineable compositions, moving fictional comet flyby, caves on eight worlds. Use existing materials until new resource progression is designed. Physical belt field, persistent comet excavation, natural asteroid approach/collision, shared free-flight sectors and cave-specific formations/resources remain follow-up work. Do not imply full asteroid mining across the decorative belt.

## 0.4.0-alpha.2 onward
Owner expands scope to No Man's Sky-inspired procedural universe with accurate Milky Way starting location, comfortable travel, survival and deep-space life. See [universe roadmap](universe-roadmap.md) for current authoritative architecture and gameplay direction. First named mineable asteroid belt field, solar heat and nominal Sol address implemented; full procedural universe is not implemented. Prioritize address and travel architecture, then life support and region-based generation; avoid per-planet runtime dimension registration.

## Alpha.3 owner approval
All universe roadmap milestones 0.4–1.0 approved. Annular belt regions, typed travel intents, persisted Sol region IDs and adaptive approach speed are initial 0.4 implementation. See universe-roadmap.md. Existing field remapped to cell 38 with chunks preserved. Finish robust shared region transfer and scalable catalogue before 0.5/0.6; no claim of completed universe.
