# SpaceSoul foundation and extension plan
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
