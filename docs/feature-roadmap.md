# SpaceSoul — owner-approved feature roadmap

Approved selection: 2026-12-26. This document is the authoritative active scope and recommended dependency order for all 43 selected features. Existing partial systems require refinement, not duplication. Earlier conflicting milestone descriptions are historical. These are plans, not claims of completed gameplay or fixed release dates.

## Design constraints
- Minecraft Java 1.20.1 Forge, Java 17; original vanilla-compatible pixel art, cube-shaped planets, one metre per block edge. No imported assets or generated audio. Preserve Sol and its approximate Milky Way / Orion Spur anchor; distinguish scientific inspiration from fictional life.
- Personal flight is retained while the modular spacecraft transport prototype is designed. Its eventual role relative to ships remains to be agreed. Soul Core and Atmosphere Disc retain distinct roles; no compulsory rockets, no oxygen canister or consumable reserve revival, no scripted loading cutscene. Keep B/V controls and uncluttered atlas. Asteroid/comet destinations and automatic encounters remain retired; old saves preserved.
- Modular reusable spacecraft were subsequently approved as the new transport direction on 2026-12-27; see [spacecraft design proposal](modular-spacecraft.md). Other previously unselected stations, habitats, airlocks, satellites, structures/dungeons, outposts, ruins and equipment upgrade trees remain deferred unless approved. The original 43 selected features remain in scope.
- Preserve generated chunks, registry IDs and player builds. Code compilation alone does not verify client visuals, gameplay or multiplayer. Keep each alpha independently testable.

## Transport dependency refinement (2026-12-28)
The owner further requires a cargo-oriented Nomad and walkable in-flight cabins. See [ship interior specification](ship-interiors.md). Transport reliability and stable ship-owned coordinates, inventories and occupant frames now precede moving cabin gameplay and modular expansion; no change to the 43 selected planetary/universe features. New hulls and independent NPC traffic build on that common foundation. This is a planning amendment, not a gameplay release.

## Fleet and capital carrier extension (2026-12-28)
Owner additionally requests late-game fleets and massive carriers housing NPCs and players, unable to land or manually cruise like small ships, travelling galaxy-to-galaxy and deploying ordinary exploration craft. See [fleet/carrier specification](fleet-carriers.md). This is approved additional transport scope, not a change to the original 43 selected features. Foundation work follows ship interiors and shared coordinates, then docking, crew/fleet identity and galactic navigation; actual intergalactic carrier jumps belong in 0.9. No current gameplay version change.

## 0.5A — Planetary art and atmosphere (8 selected features)

| Feature | Implementation direction |
| --- | --- |
| More Minecraft-like planetary textures | Extend original clustered pixel art to remaining materials; consistent surface and orbital palettes. |
| Regional terrain and biomes | Shared regional climate/geology sampling; distinguish plains, highlands, basins and volcanic/ice regions. |
| Surface rock formations | Seeded sparse outcrops and rock clusters using local materials. |
| Geological strata | Regional material layers shared by surfaces, caves and ores. |
| Dynamic sunlight and shadows | One celestial illumination calculation for sky, terrain and models. Start with vanilla-compatible light approximation; full dynamic shadows require feasibility testing. |
| Auroras | Animated luminous ribbons controlled by magnetism, latitude and stellar activity. |
| Volumetric-looking clouds | Bounded layered cloud rendering with depth, atmospheric colour and weather. |
| Eclipses | Calculate occlusion from shared orbit positions and body geometry, attenuate illumination rather than inventing an independent timer. |

**Dependency and acceptance:** First verify alpha.4 in-game. Pilot on Moon and Mars, compare fresh terrain and existing textures, then expand. Preserve flatter plains/craters and native caves. Test orbit/surface lighting, FPS, GUI scales and shader fallback.

## 0.5B — Geological exploration (10 selected features)

| Feature | Implementation direction |
| --- | --- |
| Volcanoes | Seeded mountains, vents and lava channels; local eruption state. |
| Cryovolcanoes | Same vent framework with cold fluid, ice and vapour, appropriate to icy bodies. |
| Geysers | Periodic pressure-driven vent variant with bounded effects. |
| Lava tubes | Refine native cave geometry with long volcanic passages on suitable worlds. |
| Polar ice caps | Climate/latitude-dependent ice regions. Initial geography may be approximate until six-face mapping is solved. |
| Subsurface oceans | Pilot one icy world with bounded crust/ocean depth zones, fluid and pressure; avoid uncontrolled fluid updates. |
| Crystal caverns | Rare formations in the existing cave system. |
| Rare mineral deposits | Regional seeded veins tied to strata and useful recipes. |
| Ice fissures | Extend existing fracture terrain into traversable features with cave/ocean access where appropriate. |
| Hydrothermal vents | Underwater variant of geological vent system, after ocean pilot. |

**Dependency and acceptance:** Order: formations/strata/veins, lava tubes/crystals/fissures, polar regions, hot and cold vents, one ocean pilot, hydrothermal vents. Test persistence, safe landing, cave continuity and generation cost. No global fluid or eruption simulation.

## 0.5C — Equipment and science (6 selected features)

| Feature | Implementation direction |
| --- | --- |
| Environmental scanner | Read atmosphere, gravity, temperature, pressure, radiation and local conditions from shared profiles. |
| Geological scanner | Bounded local searches for mineral formations and geology; shared scanner infrastructure, separate mode or item as justified. No omniscient ore X-ray. |
| Magnetic boots | Contact-based adhesion on eligible metal surfaces in low/zero gravity; normal flight unaffected. |
| Radiation shielding | Extend environmental protection with radiation-specific capability, clear warnings and limits; no second mandatory suit or oxygen timer. |
| Exploration journal | Persistent records keyed by stable discovery IDs; atlas or item access, not permanent HUD clutter. |
| Research system | Analyse discoveries and samples for knowledge and useful recipes. One journal-backed progression path, no repetitive XP grind. |

**Dependency and acceptance:** Define discovery data early alongside geology. Add scanners, journal and research before major progression. Radiation hazards require protection and warnings first. Test boots, exposure and multiplayer persistence.

## 0.6 — Beyond the Solar System (4 selected features)

| Feature | Implementation direction |
| --- | --- |
| Procedural planets | Reproducible physical properties, terrain, weather and geology from same modules as Sol. |
| Procedural star systems | Lazily seed stars, orbits, moons and planets with plausible constraints; reserve real named systems. |
| Binary stars | Multiple light sources and barycentric orbits in the same system model. |
| Interstellar travel | Hierarchical atlas, predictable travel times, braking, safe cancel/exit and shared transfers; no compulsory ship. |

**Dependency and acceptance:** Prerequisites: finish shared free-flight frames and safe server-owned region transfers, stable galaxy/system/body IDs and data-driven snapshots, generator versions and persistent region/chunk storage. Investigate six-face mapping; do not claim all faces or seamless loading before testing. Start with one neighbouring system, then generated neighbourhood and binary support. Verify return journeys, mining/builds across restart and two-player travel. Never register a permanent dimension for every possible world or use one huge metre-scale double.

## 0.7 — Alien Worlds (7 selected features)

| Feature | Implementation direction |
| --- | --- |
| Alien plants | Original environment-constrained vegetation with distinct silhouettes and useful materials. |
| Alien ecosystems | Shared habitat, climate, food and spawn rules; bounded local interactions. |
| Passive alien creatures | Species suited to local atmosphere, gravity and terrain. |
| Hostile planetary creatures | Habitat-specific threats, readable behaviour and safe arrival areas. |
| Alien cave creatures | Underground habitat variants of shared species/AI system. |
| Aquatic alien creatures | Water/pressure-adapted species after ocean pilot, swimming AI. |
| Tameable companions | Selected suitable species support bonding, following and safe cross-world persistence; no universal taming. |

**Dependency and acceptance:** Begin with one fictional ecosystem, then cave and aquatic variants, then companions. No fictional life on the real Moon or other known barren bodies by default. Use species discovery records and bounded spawn/AI budgets; test persistence, multiplayer and companion recovery.

## 0.8 — Galactic Frontiers (6 selected features)

| Feature | Implementation direction |
| --- | --- |
| Procedural galaxies | Seeded spiral, elliptical and irregular structures, lazy cells and star catalogues; preserve Milky Way anchor. |
| Black holes | Compact-object gravity/hazard fields, lensing, accretion discs where appropriate; no automatic wormhole assumption. |
| Neutron stars and pulsars | Compact-star profiles, radiation and rotating beams using shared stellar renderer/hazards. |
| Nebulae | Bounded large-scale gas/dust visuals and environmental regions; share rendering utilities, not planetary weather. |
| Rogue planets | Reuse planet generator outside stellar orbits; alternate illumination/thermal rules. |
| Deep-space leviathans | Rare fictional vacuum species in loaded shared regions; custom 3D movement and capped spawns. |

**Dependency and acceptance:** Require stable interstellar travel and shared space ownership first. Galaxy catalogue/map, compact-object pilot (Sagittarius A* reference location), nebula/rogue environments, deep-space life. Distinguish game gravity/lensing approximations from literal relativity.

## 0.9 — Beyond the Milky Way (2 selected features)

| Feature | Implementation direction |
| --- | --- |
| Intergalactic travel | Extend hierarchical navigation/routing to galaxies with safe endpoints, abort and recovery. |
| Rare intergalactic creatures | Reuse deep-space species system in suitable void regions, rare encounters rather than constant jump ambushes. |

**Dependency and acceptance:** Verify return to Milky Way, stable addresses, discoveries and physical edits across restart, bounded active regions and shared multiplayer travel.

## 1.0 — Integrated universe

No new mandatory feature scope. Integrate and balance all selected systems, science/discovery progression, art/audio, accessibility, performance, save migration, recovery and compatibility. Confirm the complete Earth-to-galaxy exploration loop with multiplayer. Effectively inexhaustible generation means lazy deterministic exploration, not infinite storage.

## Shared systems: avoid duplication

| Shared foundation | Features using it | Design rule |
| --- | --- | --- |
| Planet profile and regional climate | Biomes, strata, polar caps, atmosphere, hazards, scanners, life | One source of truth for named and generated planets. |
| Geological generation | Rocks, strata, ores, fissures, caves, lava tubes, crystals | Common seeded placement and existing native-style cave engine; fluid ocean layer is distinct. |
| Local vent lifecycle | Volcanoes, cryovolcanoes, geysers, hydrothermal vents | Reuse dormant/active/cooldown scheduling and effect budgets; different fluids/materials and habitat rules. Keep local vents distinct from global weather. |
| Celestial illumination | Sunlight, shadows, eclipses, orbit models, binary stars | One orbit and light calculation. |
| Atmospheric and space effects | Clouds, auroras, nebulae, existing weather | Share rendering primitives and performance budgets, not identical simulation. |
| Environmental hazard/protection | Radiation, temperature, pressure, breathing | One server-owned exposure framework and existing Disc; no duplicate life support. Sun remains direct fly-through. |
| Science and discovery | Both scanners, journal, research, species records | Common scan protocol, persistent stable discovery IDs and deduplication; one progression system. |
| Hierarchical generation and routing | Planets, systems, galaxies, binary/rogue/compact objects, interstellar and intergalactic travel | One versioned seed/address catalogue and navigation framework, physical edits persist. |
| Species and habitat | Plants, ecosystems, passive/hostile/cave/aquatic creatures, companions, leviathans, void creatures | Shared definitions, habitat predicates, capped spawning; specialised ground, swimming and 3D space locomotion. |
| Movement | Magnetic boots and existing gravity/flight | Contact adhesion supplements flight, not a second gravity engine. |

## Immediate next work

Verify alpha.4 CI and client behaviour (disc layer, native caves and textures). Then start 0.5A with remaining material variation, regional terrain/strata foundation and scattered rocks in a small Moon/Mars slice, followed by shared illumination. Do not attempt all 43 in one build. Follow existing release gates and provide focused test checklists.

## Owner-requested travel refinement (0.5.0-alpha.5)
Automatic nearby-body orbital frame assist extends existing guided parking to manual/local flight. Capture/release hysteresis and stable relative position should make approach and landing easier. This is a corrective foundation for the selected roadmap, not a new feature category or a literal gravity solver. Actual gravitational fields, orbit trajectories and shared free-flight frames remain separate future engineering work. Verify before continuing 0.5A.

## 0.5 alpha.6 manual travel refinement
Owner requests easier manual flight before testing orbit assist. Adaptive six-direction cruise, sprint boost, automatic braking and optional selected-target aim assistance replace manual gears. Guided travel remains available; no additional controls. Verify flight before continuing 0.5A, and reuse this policy in later system travel. No claim of full interstellar or shared-space transport.

## Lanterns Space reference (2026-12-26)
See [technical reference review](lanterns-space-reference.md). Owner requests planets/space only. Prioritize shared celestial catalogue, projected-pixel cube detail, sunlight/eclipses, regional terrain profiles, prefetch and persistent surface storage prototype. These refine existing approved features and prerequisites, not new scope. No imported Lantern content, copied assets/code, fixed miniature worlds or changes to named worlds without migration design.

## Gameplay footage validation of reference direction
[Lanterns Space video review](lanterns-video-reference.md) adds timestamped visual evidence and concrete renderer, geology and approach targets. Continue 0.5A with a focused cube-renderer/light/sky slice, then regional geology and tested terrain prefetch. No new feature scope or version change. Alpha.9 passed CI; client testing remains.

## 0.5A implementation — Celestial Foundations (alpha.10)
Start visual sequence with shared cube projection, screen-space LOD, material sampling, consistent celestial illumination and original galactic sky. Preserve existing bodies, rings, flight and saves. Verify client appearance and FPS before alpha.11 stellar glow, atmospheres and eclipses; then alpha.12 regional terrain/strata/rocks and alpha.13 terrain prefetch/transition prototype. These are planned release slices, not promises of exact feature completion in one alpha. No new scope or external assets.

## Transport and communications refinement (2026-12-27)
Owner requires all ship/module geometry sized around the player. Alpha.13 tests hollow cockpit, adjustable speeds, banking and one-pilot launch/arrival. Future long-distance communications planned in [communications.md](communications.md), after shared transport/address foundations; not a replacement for normal chat or an immediate implementation. Original planetary roadmap remains active.
