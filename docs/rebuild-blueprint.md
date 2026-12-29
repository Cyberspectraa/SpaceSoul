# SpaceSoul rebuild — draft project blueprint
Date: 2026-12-29. Status: PROPOSAL FOR OWNER REVIEW. The owner proposed a specification-first remake. No rewrite, branch migration, version bump, asset replacement or save conversion is authorized by this draft. "SpaceSoul 2.0" is a working title, not an agreed release number. Preserve current alpha.32 and its history as a reference prototype.

## 1. Vision
A Minecraft-native space exploration mod with physically approachable cubic worlds, practical reusable spacecraft, meaningful exploration and a universe that can be explored with friends. Minecraft's building and survival conventions should remain recognizable. Scientific inspiration and logical relationships matter more than engineering complexity or grind. Each visual detail has a real function, clear purpose or credible structural role.

## 2. Carry-forward decisions already made by the owner
- Minecraft Java 1.20.1 Forge, Java 17, until the owner explicitly changes platform. One block edge = one metre, cube-shaped planets, Solar System first. Realistic body scale; travel distances/periods/compression require a coherent approved policy, not silent changes.
- Physical approach, natural-feeling departure/arrival, explorable terrain. No scripted travel cutscenes or claim that chunk/dimension loading disappears.
- Reusable spacecraft, not compulsory conventional rockets. Nomad cargo/utility, Swift fast scout; different roles, not linear upgrade ladder. Modular seats/storage/layout/paint, functional VTOL, useful flight-readiness feedback; exact solver and numbers not yet locked.
- Walk inside Nomad during guided travel, access actual cargo, physical boarding and correctly seated avatars. Real ship bed respawn requested; not yet implemented. Storage accessible landed as well as aboard in flight. Maintain personal flight and Atmosphere Disc; no oxygen-canister refills. Exact personal flight versus ship progression remains open.
- Ship communication, optional Simple Voice Chat integration, radio-like audio and low-rate player portrait. Long-term NPC pilots/traders, crew/fleets and large space-only carriers for intergalactic deployment. Existing approved 43-feature roadmap remains scope, not all first-release content. No revived asteroid/comet destinations or automatic encounter teleports without approval.
- Minecraft-native deliberately authored textures, native font, restrained UI, editable Blockbench models; use Blockbench/Blender for custom non-cube models and disclose if unavailable. No generated final art/audio, borrowed game assets without permission or claims of unperformed tool usage. Prior visual approvals do not prevent the owner requesting revisions.
- Most recent visual feedback: simplify terminal colours (retro monochrome direction), rethink hull colours using actual game references, repair overlapping texture faces. Existing design-system v1 remains reference until a revised palette/terminal style is approved. User feedback supersedes the affected aesthetic default; do not declare previous palette permanently locked.
- Easy installation: downloadable versioned JARs; preserve prior releases and backups; no required local build by the owner.

## 3. Proposed constitution / change control
These mechanisms are proposed for the remake, to be approved before coding.
1. **Single authoritative spec:** maintain a requirements register with stable IDs, owner-confirmed wording, status (approved/proposed/deferred/rejected), rationale, and acceptance tests. Distinguish feature intent from implementation choice. Resolve conflicts with the owner; newest explicit owner decision wins only for its actual scope.
2. **No silent scope change:** work from approved IDs only. A feature, major visual departure, gameplay balance change, dependency, progression change or save-format break outside those IDs requires approval. Explain tradeoffs and propose alternatives instead of automatically implementing every idea. Never infer approval from silence.
3. **Shared systems first:** one celestial/address/coordinate model; one travel and transition service; one ship/module/crew framework; one inventory and respawn persistence policy; one UI and material library. Reuse before adding parallel implementations. No new hull-specific hacks for common behavior.
4. **Physical and functional consistency:** visible objects and hitboxes agree; interaction requires actual access and permissions; no boarding through glass, inaccessible landed cargo, fake functional displays, floating seats/controls or mismatched engine pivots. Bed, lockers, controls and life support have coherent gameplay rules.
5. **Multiplayer and saves by design:** server authority, stable identifiers, explicit membership not proximity, transactional transfers and recovery on failure; versioned saves, bounded chunk tickets, test disconnect/rejoin, death, simultaneous departures and lost ships.
6. **Performance:** budget geometry, texture memory, particles, audio, packets and chunk loading; use deterministic seeds/caching; no full-world loading or uncontrolled per-tick scans. Establish repeatable low-end client and dedicated server test scenes before setting numerical targets.
7. **Review gates:** spec/acceptance review -> implementation + tests -> asset preview/owner approval where required -> compile/resources/server tests -> gameplay and multiplayer acceptance -> published version. CI passing is not proof of visual/gameplay quality. A test release can be distributed for gameplay acceptance, explicitly marked experimental; do not call it accepted until the checks pass. Do not remove tests just to pass a build.
8. **No destructive reset:** keep current main/release history; proposed separate rebuild branch, preserve registry identity where practical; use new test worlds until explicit migration is specified and validated. Do not merge over current work or promise existing saves load unchanged.

## 4. Proposed architecture (not final)
- Celestial catalogue and versioned procedural addresses: deterministic positions, local gravity, frame/orbit membership, terrain/seed/face mapping; one source for atlas, flight, light and rendering. Evaluate numerical precision and orbit handoffs.
- Ship-owned navigation and state: durable vessel ID, position, orientation, route, module manifest, inventory, crew permissions and protection state independent of any seated player. Define disconnect/offline policy explicitly. Shared frame ownership and occupant-local transforms; no accidental movement of nearby players. Model-driven seat, cockpit camera, doors, storage, bed and effect anchors. Use real in-world accessible cabin, not an unapproved hidden dimension shortcut.
- Ship bed: bind per-player to authorized stable vessel+bed ID, not temporary vanilla XYZ. Resolve ship current world/frame at death, load with bounded readiness, check intact bed and safe cabin point, local collision and life support, permission, transfer state. Fall back to ordinary safe respawn if unavailable; report reason. Never duplicate ship/items, overwrite unrelated vanilla spawn silently or loop on unsafe spawn. Define whether actual sleep skips time separately; use of bed must establish spawn rather than only healing.
- Shared environment: distinguish gravity, oxygen/field protection, temperature/radiation and actual event hazards; sealed ship protection rules consistent on planet and in space. Use one policy for players, items, arrows and throwables where meaningful. Exact resource costs and danger thresholds require approval.
- One renderer/material system with cube LOD and consistent terrain transitions; model sources and validated runtime exports; common terminal and cockpit UI; all real readouts, no duplicate HUDs.
- Exploration content built from shared world profiles, geological distributions, discoveries, research and life/ecosystem rules, not separate hardcoded subsystems per planet.

## 5. Dependency order (proposed, no release dates)
| Gate | Scope | Acceptance before expansion |
|---|---|---|
| 0 — Design lock | Core rules, feature registry, reference board from actual games, material/terminal samples, control/progression decisions, save/test contract | Owner reviews spec and approves open choices |
| 1 — Universe kernel | Dimensions, addresses, frames/orbits, gravity, server authority, safe transitions, save IDs | Two players can travel/rejoin independently; gravity and coordinates deterministic; no duplication |
| 2 — One complete vertical slice | Earth, Moon, space, one Nomad; approach, launch, landing, cockpit, storage, life support, bed, cabin | Full end-to-end survival and multiplayer test including death, cargo, relog, simultaneous departures |
| 3 — Shared vehicles | Swift and modular hardware, ship balance, crew/permissions, communications, NPC foundations | Second hull reuses systems, distinct role, matched style, no new transfer path |
| 4 — Solar System | Remaining approved bodies and planetary visual/geological exploration, scanners, research | Consistent terrain, sky, approach, materials and discoveries |
| 5 — Wider universe | Procedural star systems, interstellar travel, alien ecosystems; later galaxies, exotic objects, fleets and intergalactic carriers | Deterministic generation, bounded loading, distinct life/regions, carrier deployment and multiplayer |
Use existing approved feature roadmap for detailed 43-feature list and fleet extension; the dependency order here does not delete or invent scope.

## 6. Owner review topics (not silently locked)
- Survival loop: how player obtains first ship; role of Soul Core; crafting and progression; whether optional resources, repairs, energy or fuel exist; avoid tedious grind.
- Simulation: real size versus compressed distance, day/orbit time, acceleration, orbit following, six-face traversal, arrival/landing conditions, gravity effects, risk and safe recovery.
- Controls: keyboard/mouse, throttle, flight modes, autopilot arrival; crew/passenger movement during all motion, docking, offline ship behavior and permissions.
- Design language: research actual game examples rather than generated reference sheets; choose muted hull material swatches and one monochrome retro terminal treatment, native Minecraft font and pixel spacing; approve in-game-sized samples before texture overhaul. No new palette set here.
- Death and persistence: ship bed binding, destroyed/unloaded ships, safe fallback, survival penalties, migration from current alpha, versioning.
- Exact content priorities and first playable scope, before deciding which code to reuse versus replace.

## 7. Required acceptance examples
| Requirement | Minimum test |
|---|---|
| Landed cargo | Enter by ramp, open each locker, move stacks, close, leave and return, save/reload; same inventory on Moon and Earth. |
| Seat fit | Vanilla-sized player seated correctly from front/side/back, feet and torso aligned, camera below roof and above console, free-look doesn't twist body, no boarding through hull. |
| Mobile respawn | Bind authorized bed, travel, die on surface and in space, respawn safely at current vessel; relog and server restart; missing/destroyed/blocked bed fallback; distinct players and no duplicated cargo. |
| Walkable guided flight | Leave seat, walk, use cargo while guide proceeds, return to controls; frame handoff preserves local offset, arrival safe. |
| Multiplayer transfer | Two pilots depart simultaneously, independently arrive with their own vessels/cargo, nearby non-members unaffected, disconnect during transition recovers. |
| Art quality | Compare same-size approved model/terminal against actual game/vanilla reference; texture depth and UV review, no coplanar flicker, clipping or gaps; menu scales, dark/light scenes; owner visual acceptance. |
| Release | Versioned JAR, resource/compile and dedicated server tests, logged gameplay results and known limitations, no overwrite. |

## 8. Feature spec template
ID and owner-approved requirement; player goal; scope/non-goals; reference and visuals; inputs and exact interactions; state machine and transitions; dependency/shared component; persistence and permissions; failure/recovery; balance and performance; test cases; approval/review status. Changes that contradict a locked requirement must be raised for owner approval before implementation.

Next proposed action: approve the constitution and baseline choices, then create individual feature specifications and an architecture/reuse audit. Do not start the rebuild merely because this draft exists.
