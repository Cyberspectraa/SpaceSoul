# Changelog

All meaningful SpaceSoul changes are recorded here. Unreleased changes are not proof of a successful build or gameplay test. Each published test version should have its own entry and build/test status.

## [0.5.0-rebuild.2.20] — 2027-01-02 — Living Solar System

- Integrate natural surface NPC departures with persistent shared Sol routes. Four initial survey identities, independent solid-world destinations and continuous unobserved route/layover progress without chunk tickets.
- Materialize normal hull/pilot pair in nearby entity-ticking chunks, preserve identity/cargo/livery and safe swept movement. Save progress and advance epoch when leaving loaded space, reject stale entities, retain existing safe atmospheric arrival/shore leave, retire pilot death or ship removal.
- Extend traffic diagnostic with current route position, mode, target and approximate cruise time. Existing cap64, legacy journeys, protocol39 and player systems retained.
- Exact Java17 route policy tests passed 6720 routes, 12350 segments, 24700 steps. Local/CI checks added; full Forge compilation and live entity transfer/reload/duplicate verification pending. No new NPC models, oxygen field changes, portals or Deep Space traffic.

## Unreleased — paint acceptance (documentation only)

- Owner confirms all four .2.19.1 visual cleanup checks, completing 12/12 combined paint checks in single-client gameplay. No further paint work required.
- Next focused slice .2.20: existing natural NPC journeys integrated with shared physical Sol; preserve identity, livery, safety and bounded offscreen travel. No runtime change.

## [0.5.0-rebuild.2.19.1] — 2027-01-02 — Paint coverage cleanup

- Record all eight owner-confirmed .2.19 gameplay tests; correct missing exterior panels on both hulls.
- Expand primary mask to 12 Swift and 15 Nomad source parts, including external engine covers, Swift side skins and Nomad cockpit pressure panels. Preserve secondary mask and original mechanical, glass, furniture and plate materials.
- R2 UV manifest and validator cover 784 additional paintable triangles; all 5758 repaired triangles checked with zero conflicting neutral texels. Original R1 preview retained as historical.
- Existing saved schemes, palette, UI and protocol39 unchanged; full Forge build and visual retest pending.

## [0.5.0-rebuild.2.19] — 2027-01-02 — Ship personalisation

- Add owner-only parked/HOLD vessel paint through existing COMMS registry. Eight primary and eight accent choices including factory, saved and synced on ship, preserved through dimension transfer and ambient journey NBT. Existing player hulls keep factory; NPCs receive stable identity-derived colours.
- Explicit source-part UV masks on both existing hulls, mirrored Swift panels and existing Nomad stripes, no model changes or tint on windows, mechanics, fixtures or plates. Shared neutral texture per hull, no per-vessel texture allocation.
- Keep creative flare new-vessel semantics. Legacy projections carry paint, protocol39; new local/CI checks. Exact Java17 policy tests and 5758 repaired triangle/texel checks passed; full Forge and client gameplay pending.
- No new NPC travel, oxygen field, Deep Space or creature systems. Owner requested direct implementation from R1; final in-game visual acceptance pending.

## Unreleased — ship paint R1 visual checkpoint (art review only)

- Create standalone actual-mesh Swift/Nomad paint workshop with embedded existing runtime texture and repaired geometry, explicit source-part UV masks, factory reset, paired accents and sample NPC liveries. All runtime faces matched to source UVs without ambiguity. No runtime/version change; visual approval pending.

## Unreleased — owner acceptance and deferred requirements (documentation only, 2027-01-02)

- Six of eight .2.18.4 checks accepted: both physical NAV screens, CRT readability, chart selection/rotation, guide/cancel and ordinary bed respawn. No-Core planetary round trip and Earth Nomad respawn remain unverified.
- Queue automatic blue oxygen field visibility for player/NPC life support, and future portal-based spacecraft hyperjumps to shared Deep Space. Keep paint as next design slice. No runtime/version change.

## [0.5.0-rebuild.2.18.4] — 2027-01-01 — Cockpit CRT navigation

- Owner-approved R1 interface implemented as server-issued NAV menu on existing Swift/Nomad cockpit displays. Flat monochrome top-down chart, 20 destinations, SOL/local views, discrete rotation, selected target, surface gap, gravity, environment, confirmed guide/land and cancellation.
- Remove B keybind; retain V flight cancellation, C/R/H and physical screens. Server checks NAV ray, ownership, current menu/seat and HOLD/range; ordinary mounted look/land use console, personal range-checked and operator commands remain.
- Guide stops at approach; landing is separate confirmation or existing natural forward entry. Existing models, travel geometry, death rules, cargo and NPC systems unchanged.
- Java17-target isolated NavPolicy test passed 4,176 command permission combinations, 60 codes and rotation. Local/CI gates and key validator updated, protocol38. Full Forge and live GUI/route testing pending. Prior no-Core and bed checks remain open; Deep Space deferred, paint queued.

## Unreleased — cockpit NAV R1 review (documentation and external HTML concept only)

- Create functional CRT navigation preview using current 20-body Sol coordinates, top-down symbols, separate local moon views, discrete rotation and simulated target/guide/landing actions. Chromium checks passed; owner review and actual implementation pending. Existing physical NAV hit tests retained. No runtime change.

## Unreleased — focused Sol roadmap (documentation only)

- Owner rejects current atlas visuals, approves cockpit CRT navigation without atlas keybind, requests persistent player/NPC ship paint and scope control.
- Record three confirmed .2.18.3 death/respawn checks, remaining unverified items and explicit Deep Space deferral. Define sequential completion gates in docs/active-roadmap.md. No runtime or version change.

## [0.5.0-rebuild.2.18.3] — 2027-01-01 — Respawn without rescue and atlas clarity

- Owner confirms 11/12 .2.18.2 tests; Deep Space unchecked. Reports death returning ship to Earth and preventing departure; atlas visuals unclear.
- Remove automatic Earth rescue on loss of Core, /spacesoul return, sneak-use return and missing-seat/giant atmosphere Earth escapes. Normal deliberate Earth entry remains, pressure/void hazards and death use ordinary rules.
- Owned seated modern ship can fly and travel without personal Soul Core. Clear stale flight/seat/cabin state on death respawn. Allow safe bound bunk after equipment loss; wait bounded time for hull to settle, retain normal fallback only for unsafe/unavailable hull. Preserve intentional Deep Space return record across clone.
- Shared Sol atlas schematic spacing, readable fixed icon angle, brighter materials, selected label on top and compact dot for crowded tiny bodies. No world coordinate change.
- Java17-target isolated travel-access/atlas math tests passed; new local/CI and source gates. Full Forge/client, death round trip and Deep Space tests pending; protocol37 unchanged.

## [0.5.0-rebuild.2.18.2] — 2027-01-01 — Equipment lifecycle and build gate fix

- Owner's .2.18.1 build passed standalone policy checks but validator still expected four key mappings. Validate all five by exact ID and registration ownership; do not disable the check.
- Owner's .2.18 server crash report confirms Missing atmosphere equipment in player tick after Sol transfer. Forge removes/revives the same player and its capability dispatcher; the old attached provider kept a permanently invalidated LazyOptional. Recreate the handle on demand around the original Slot, invalidate the current handle on each removal. Retain slot data, colour NBT, existing registry ID and protocol37.
- No flight, model or balance changes. Full Forge build and live transfer/death/reload verification pending.

## [0.5.0-rebuild.2.18.1] — 2027-01-01 — Atmosphere Module stability hotfix

- Record four owner-confirmed .2.18 tests, inventory overlap, visible disc complaint and space-entry crash. No current exception available.
- Remove obsolete duplicate AtmosphereFieldRenderer and physical disc overlay; retain one supplied suit render layer, improve transparent head field visibility and bound texture cache by the finite palette combinations.
- Rename display item Atmosphere Module, original rectangular regulator sprite. Preserve registry ID, recipe and equipment data. Inventory A button outside vanilla/creative panel with narrow-screen hide, H shortcut and sneak-use menu.
- Defer equipment sync after dimension changes, guard transient missing capability in tick/drop and menu access, separate client menu inventory. Move bunk location bookkeeping outside ship-transfer commit and add transition log markers. Suspected crash regression mitigation; exact cause not reproduced.
- Add resource/sprite and stale-renderer JAR checks. Exact unchanged Java17 layout/bunk tests rerun: 640 arrivals, 12,160 routes, 64 deep lanes passed. Full Forge/gameplay pending, protocol37 unchanged. R10 accepted direction, unchanged pending minor polish.

## [0.5.0-rebuild.2.18] — 2027-01-01 — Atmosphere equipment, mobile bunk and Deep Space staging

- Existing Atmosphere Disc now has a separate persistent equipment slot and native inventory-accessible menu, two 8-colour channels, hand equip, old chest-slot migration, authoritative protection and tracking sync. Reuse supplied NPC suit texture, wide/slim model pose and translucent head field with staged visual deployment. No new fuel or armour requirement.
- Nomad bunk binds owner to vessel UUID and resolves actual stationary safe hull at respawn, bounded chunk lookup and normal spawn fallback. Clear with /spacesoul clearshipspawn. No time skip or moving-cabin support.
- Add shared void spacesoul:deep_space, native physical flight, vacuum/zero gravity and starfield without Sol planets. Operator /spacesoul deepspace and /spacesoul solreturn use saved origin and existing ship transfer. No actual new solar systems or full crew transfers yet.
- R10 blunt cuboid Rift Serpent HTML study only; no runtime creature. Protocol37, new resource, policy and dedicated dimension smoke checks. Exact isolated Java layout/bunk/transit tests passed; full Forge compile, actual death/respawn, rendering and transfer gameplay pending.
- Five .2.17 checks accepted; natural planetary entry and normal Earth fall damage remain unchecked. Retain shared Sol default and legacy recovery.

## Unreleased — Rebuild 2.18 specification (documentation only)

- Record five owner-confirmed .2.17 checks, two unchecked.
- Specify dedicated Atmosphere Disc equipment, player suit and field, mobile Nomad bunk respawn, additive deep-space dimension, and R10 serpent refinement. Existing shared Sol default and prior compatibility maintained. Proposed implementation details not yet runtime features; no build/version bump.

## [0.5.0-rebuild.2.17] — 2027-01-01 — Shared Sol default and closer planetary transitions

- Owner approves physical shared Sol as default; seven of nine .2.16 checklist items confirmed. Natural entry reported working with excessive clearance but unchecked; stationary cabin retest unchecked.
- Default surface departures and personal launches use existing spacesoul:sol_test dimension. Keep legacy dimension and saves intact; explicit operator legacyspace override retained, soltest opts back in. No forced relocation or save migration.
- Reduce face safety clearance 32→16m, guide approach 60→24m, entry distance 112→42m and departure face clearance 120→48m. Existing entry intent and collision checks retained.
- Cancel living-entity fall damage in zero/near-zero gravity (<=.001g) and scale fall distance in other low gravity; exempt walking player cabin, preserve normal/higher-gravity fall behavior.
- Exact Java 17 layout regression passes 640 arrivals and 12,160 routes (5,544 detours). Full Forge, in-game gravity, close approach camera/hull clearance and multiplayer pending. Protocol 36 unchanged. Natural NPC traffic and asteroid sites not migrated yet.

## [0.5.0-rebuild.2.16] — 2027-01-01 — Shared Sol handling and approaches

- Record ten of eleven owner-confirmed .2.15 checks, including planet visibility and stable HOLD cabin; planetary entry/altitude departure still unverified.
- Correct reversed lateral thrust in both local and cruise flight. Preserve forward/back/vertical handling, spacecraft speeds and native coordinates.
- Non-blocking bounded next-step/forward chunk preparation using existing launch ticket budget; guides hold and resume while chunks load, cancel on 240 ticks of continuous loading or genuine obstruction. Distinct action-bar diagnostics.
- Retain 32m planetary safety shell, add deliberate aligned forward-only entry after 12 consecutive blocked ticks at a solid planet; B Land and automatic guide arrival still work through existing transfer path. Guard unsupported atmospheres, rate-limit retry, natural launch faces away from planet.
- Exact isolated Java 17-target layout tests passed all 640 arrivals/12,160 routes (4,977 detours), 49 headings, per-body approach intent and bounded lookahead. Existing local/CI test gates unchanged. Protocol 36 unchanged; full Forge, entry round-trip, actual chunk stalls and multiplayer pending. No NPC/creature/system expansion.

## [0.5.0-rebuild.2.15] — 2027-01-01 — Opt-in compressed shared Sol prototype

- Add isolated physical Sol dimension with 20 fixed game-scale cube bodies and actual shared Minecraft entity positions. No routine private offsets or movement teleport in test dimension. Preserve legacy dimension and save layout.
- Reuse ship controls, native tracking, bounded local/cruise movement, swept collision and guide corridors. Direct camera-relative celestial render, compressed B atlas and coordinate HUD. Static planets, legacy surface skies, no real orbits yet.
- Operator /spacesoul soltest opt-in and existing transactional ship transfer; subsequent natural launches use test mode, /spacesoul legacyspace opt-out on surface. Existing safe landing and return paths. Stationary cabin policy retained.
- Natural NPC migration deferred; test NPC command usable. No new deep-space/galaxy/creature runtime. Protocol 36; exact isolated Java layout tests passed 640 launch positions and 12,160 swept routes, dedicated server smoke gate extended. Forge compilation, runtime/client and multiplayer unverified.

## Unreleased — compressed shared solar-system dimensions (documentation only)

- Record gameplay-first compressed shared physical space direction, future per-system dimensions, and proposed crew/convoy shared deep-space routes. Prototype layout and physics before changing runtime; exact scale, orbit behavior and migration unresolved.

## Unreleased — owner feedback, stable shared coordinates proposal and R9 study (documentation only)

- Record eight successful .2.14 gameplay checks and four unverified checks. Report disappearing nearby planets during local flight; investigate render-frame consistency and culling.
- Propose stable shared canonical astronomical coordinates and simulation clock, vessel-owned motion, and common local frames; no frozen planets, runtime architecture change or migration yet.
- R9 Minecraft-style cuboid Rift Serpent HTML study, flat texture-card details and articulated block body; no runtime creature or final art approval.

## [0.5.0-rebuild.2.14] — 2027-01-01 — Atmospheric NPC journeys and stationary cabin access

- Record six owner-confirmed .2.13 checks; five remain unchecked.
- Atmospheric ingress at build height +24, distant safe landing sites and less clustered initial traffic. After exploration and boarding, NPCs depart vertically and begin a durable offscreen journey to another solid planet. Restore same pilot and hull UUID/cargo/registration at a suitable loaded arrival; no forced chunks or extra vessels. Generation and dimension guards reject stale copies; read-only /nomadcomms traffic diagnostic. Offscreen simulation, not physical shared cosmic flight; full persistence and crash recovery unverified.
- Ambient collision check separates actual block obstacles and independent entities. Improve shore activity with water-site search and visible held stone/windup before actual safe projectile.
- Nomad dismount requires fully settled shared HOLD for 12 ticks; new guided dismounts blocked per owner. Camera unchanged.
- R6 block-built Rift Serpent HTML head study only. No creature runtime changes.
- Protocol 35 unchanged. Isolated route and stationary cabin tests passed, full Forge/gameplay pending.

## [0.5.0-rebuild.2.13] — 2026-12-31 — NPC shore leave, ship camera and cabin HOLD correction

- Record ten owner-confirmed .2.12 checks; cosmic cruise/cancellation remains unchecked.
- Persistent pilot shore leave, open canopy/ramp, safe exterior dismount, vanilla pathfinding, same-vessel return and launch interlock, optional actual Earth stone skip. Longer local surface routes and independent shared-region waypoint roaming. Interplanetary/offscreen travel not implemented.
- Stop residual cabin local movement, suspend shared handoff while walking, finish client deck correction instead of sliding. Guided cabin behavior retained. F5 automatically extends third-person camera boom for Swift/Nomad with vanilla block clipping.
- R4 Rift Serpent head-only HTML study on original R2 body, revised connected jaw, teeth, eyes; other two unchanged. No runtime creatures.
- Protocol 35 unchanged. Isolated camera policy test passed, HTML browser checks passed; full Forge build, Mixin and actual gameplay pending.

## [0.5.0-rebuild.2.12] — 2026-12-31 — Human spacesuits and creature anatomy study

- Use owner-supplied 64×64 spacesuit with preserved dark hardware, transparent head, three cloth/accent palette pairs, and slim/wide arm UV conversion. Existing CyberNpc faces retained; no helmet.
- Retain .2.11.1 persistent natural traffic, safe local planetary survey/landing/takeoff and shared-space patrol, repaired-mesh interaction picking. Do not introduce competing fleet or picking systems.
- R3 interactive HTML anatomy refinement for all three leviathan concepts, not runtime creatures or final model approval.
- Protocol 35 unchanged from .2.11.1. Standalone Java suit test passed and source asset hash verified. Forge/gameplay verification pending.

## [0.5.0-rebuild.2.11.1] — 2026-12-31 — Natural local traffic and precise hull picking

- Natural persistent human/Swift or Nomad pairs on loaded solid surfaces and stopped shared-space regions. Durable reciprocal UUIDs and registrations; bounded roster, safe local landing, waiting, takeoff and exploration. No walking or autonomous planet-to-planet transitions yet.
- R2 repaired model geometry and moving group transforms now used for selection; preserve broad collision/tracking bounds. Client pick hook and server reach/obstruction validation. Standalone hull-ray tests passed; actual Forge compilation and gameplay pending.
- Preserve seven confirmed .2.11 checks; local flight and cruise remain unchecked. Shared high-speed physical flight remains outstanding. Protocol 35.

## Unreleased — .2.11 feedback and leviathan design acceptance (documentation only)

- Owner confirms seven .2.11 gameplay checks; local flight and cruise/cancellation unchecked. Record natural persistent NPC ship ownership, exploration, landing/departure and precise interaction picking requirements.
- Owner accepts all three distinct leviathan directions within the global three-individual limit; meshes require major refinement, animated HTML review only. No runtime changes or version bump.

## [0.5.0-rebuild.2.11] — 2026-12-31 — Cosmic traffic first slice and human pilot foundation

- Add server-owned astronomical traffic index and bounded cross-frame visual ship contacts during cruise/local flight; avoid duplicate same-frame meshes, expire stale samples. Prefer nearby occupied shared region at handoff when guard permits. Existing high-speed transit remains physically private; no claim of shared cruise collision/boarding, seamless transitions, NPC routes or party formation.
- Replace temporary villager test pilot with player-shaped human NPC; CyberNpc-compatible deterministic layered faces, slim/wide geometry, three original subdued flight uniforms, seated pose and matching COMMS portrait. Local-only pinned appearance import with original fallback, no required CyberNpc dependency or public third-party asset redistribution.
- Add isolated traffic/index and 10,000 appearance-ID tests (756 combinations), preserve all previous gates, update dedicated server test-pilot rider expectation. Protocol 34. Full Forge build/gameplay pending.
- Parallel leviathan visual concept prepared for owner review; exactly three durable immortal creatures, escape and portals remain future runtime work. No creature or galaxy implementation yet.

## Unreleased — shared-space owner acceptance (documentation only)

- Owner reports all ten .2.10 single-player gameplay checks passed. Real multiplayer encounters and rendezvous remain untested. Preserve shared local space, NPC visibility, cruise/guide, altitude entry and persistence. No runtime changes.

## [0.5.0-rebuild.2.10] — 2026-12-31 — Shared local space foundation

- Persist shared astronomical region keys and unique chunk slots, common region offsets independent of parties. Translate with orbit body without spin. Guarded admission/handoff and safe separation, reload recovery, operator rendezvous.
- Local Swift/Nomad manoeuvring with cruise off, bounded speed/acceleration, swept collision and loaded chunk checks. Cruise/guide first leave shared space for existing private transit; return on stopping. High-speed formation and seamless region boundaries not implemented. No new NPC simulation or crew system.
- Protocol 33, isolated 10,000 region index and 20,000 coordinate checks passed, local/CI gate added. Forge/dedicated server and multiplayer gameplay pending. Preserve prior assets, identity, atmospheric flight and worldgen.

## Unreleased — ship identity owner acceptance (documentation only)

- Owner confirms eight single-player identity checks. Multiplayer rename permissions remain untested; owner currently cannot test multiplayer. Preserve approved plates and identity. No runtime changes.

## [0.5.0-rebuild.2.9] — 2026-12-31 — Persistent ship registration and names

- Add per-save durable UUID registration ledger, unique sequential SS numbers; save custom name and owner label, preserve identity through existing transactional ship transfer. Owner-only pilot rename, exact UUID validation and bounded name.
- Physical native-font registration/name at owner-selected Swift grey nose rectangle and Nomad rear-right lower cap, no hull redesign or floating tag. Existing COMMS Ship identity screen and directory identity labels; active call behavior preserved.
- Protocol 32. Standalone Java test passed 10,001 unique registrations, reconstruction, validation and permissions; local/CI test gate. Full Forge and in-game visibility/persistence/transfer tests pending. No changes to flight, party or crew systems.

## Unreleased — shared-space parties, registration plates and future leviathans (design only)

- Record owner qualitative multiplayer report and requirements for real shared encounters, independent party ships, safe rendezvous and explicit crew/separation (NET-02/03). No claim of full multiplayer testing.
- Record SHIP-07 physical identification plates and proposed persistent unique registration, editable ship names and COMMS identity.
- Record LIFE-01 exactly three persistent immortal swimming leviathans, rapid or intergalactic portal escape; future shared-space and galaxy dependencies. No runtime/version changes.

## Unreleased — rebuild.2.8 owner acceptance (documentation only)

- All eight rock and altitude departure gameplay checks confirmed by owner. Preserve baseline; resume spacecraft flight overhaul. No runtime changes or multiplayer acceptance claimed.

## [0.5.0-rebuild.2.8] — 2026-12-31 — Collectible surface stones and altitude entry

- Owner approves .2.7 sound and flare polish. Seven rock palettes with naturally generated pebble/rock clusters, empty-hand collection and normal mining, skipping stone/pebble/heavy rock roles, same gravity, correct palette on recovered throws.
- Local optional import of supplied six Blockbench shapes and recoloured texture atlases (42 files), compatible rotation conversion; public fallback original geometry and native terrain textures. No third-party pack redistribution. ZIP checksum pinned, temporary files restored.
- Enter space automatically at build height +24 without ascent key, including personal Creative flight without Core and existing eligible Survival flight. Preserve seat/sector safeguards and exact threshold. Protocol 31.
- Isolated Java threshold and rock checks and 42 PNG recolour tests passed; full Forge compilation, worldgen and gameplay pending. No changes to approved ship handling or audio.

## [0.5.0-rebuild.2.7] — 2026-12-30 — Louder engines and simple red flares

- Owner confirms all ten .2.6 checks, requests substantially louder ship audio and short red stick flare artwork. Use one original four-shade red silhouette in both existing texture paths, retaining item names and throwable behavior.
- Increase exterior engine target gain from .65 to 2.20 times power, cabin .25 to 1.05 and startup .55 to 1.35. Minecraft caps actual playback gain, so these are requested multipliers, not measured loudness. Imported engine attenuation 64m, startup 48m; scan radius 144m, six-ship cap and 48m dust range unchanged. Increase imported source gains, all three owner files converted and decoded without clipping. No new recordings or public redistribution. Gameplay mix and Forge build pending; protocol unchanged.
- No deployment, handling, cargo or model changes. Existing safety tests retained, flare art structure check added.

## [0.5.0-rebuild.2.6] — 2026-12-30 — Flare fly-in arrival

- Owner confirms all six .2.5 deployment checks. Replace legacy inventory and thrown flare art with two original 16x16 pixel sprites.
- Search safe horizontal approach corridors, accelerate/brake with distinct Swift/Nomad profiles, extend gear and align in hover, then use existing landing sequence. Preserve pad checks, obstruction hold/abort and vertical fallback. Marker stays on landing target, save pending phase and coordinates. No manual flight/audio or cargo system change.
- Extended deployment policy and resource tests; numerical inbound simulation passed. Protocol 30, full Forge and gameplay retest pending.

## [0.5.0-rebuild.2.5] — 2026-12-30 — Flare-guided creative ship deployment

- Replace direct creative ship placement with throwable non-damaging flares. Validate solid gear support, sky clearance, loaded chunks, world border and occupants. New empty owned hull descends under VTOL with visible signal, slowed touchdown, blocked-path hold/abort, saved pending target and no boarding until landed. No existing-ship recall or survival access. Keep existing ship item icons, vanilla firework projectile, normal exhaust/audio.
- Add descent-policy tests to local and CI gates. Protocol 29. Forge build/gameplay pending. Previous four unchecked tests remain unconfirmed, no handling changes.

## Unreleased — directional flight gameplay feedback (documentation only)

- Owner confirms six of ten rebuild.2.4 checks. Four unchecked items remain unresolved; no assumption of failure or acceptance. Preserve confirmed flight and audio behavior.

## [0.5.0-rebuild.2.4] — 2026-12-30 — Directional assisted flight and local ship audio

- Preserve owner-approved take-off. Look-directed climb/dive on forward input clear of terrain, role-specific pitch/roll, explicit vertical override and levelling, conservative rotated flight envelope and gravity-aware pod deflection. Full space rotation/momentum unchanged. Standalone math harness passed 2856 thrust combinations; local/CI regression gates added. Full Forge and gameplay retest pending.
- Local optional three owner-supplied MP3s, checksum-pinned FFmpeg loop and startup preparation, actual ship-specific sound events and spool/cabin mix; no public raw or edited third-party assets. Fallback retained. Conversion tested on source uploads, source provenance/in-game audio pending.

## [0.5.0-rebuild.2.3] — 2026-12-30 — First propulsion and handling slice

- Server-owned cold/warm spool and interlocks, gradual exhaust feedback, differentiated Swift/Nomad horizontal/vertical acceleration, braking and yaw/tilt rates, near-ground climb/descent caps. CRT propulsion status; no cosmic navigation or hull changes. Removed fireworks/extinguish startup/shutdown sounds and softened existing placeholder Elytra loop; recorded engines still pending. Protocol 28. Launch lifecycle test added to local/CI. Actual Forge/gameplay verification pending.

## Unreleased — flight feel review (design only)

- Owner requests engine buildup before lift-off and natural flight at any angle. Record FLIGHT-01/02, proposed cold/warm launch lifecycle, gravity-aware VTOL, full space attitude, smooth momentum and synchronized real recorded audio. Preserve safety and control/camera separation; stage local launch handling before full attitude integration. No runtime change.

- Owner checked all six visual fixes in .2.2 and reports flight and audio still unsatisfactory. Audit current velocity controller, abrupt cosmic braking/heading and Elytra/firework placeholders; document proposed shared handling profiles, safe assisted flight and recorded audio sourcing. No runtime change.

## [0.5.0-rebuild.2.2] — 2026-12-30 — Native ship furniture, exhaust and pilot bank
- Owner reports successful local build and visual defects. Target duplicate roof faces and coplanar overlapping panels without redesign: 12 duplicate Swift triangles removed, 9/74 Swift/Nomad same-facing pairs separated by small render relief. Preserve base mesh and validate repair map against source.
- Apply shared hull pitch/roll to seated player render pose and position; camera remains independent. Restore animated vanilla fire on both ships.
- Render actual vanilla chest and bed models/textures in existing Nomad locations; same two 27-slot inventories, lid state, furniture interactions and dimensions. No redistributed art.
- Owner can install FFmpeg for existing scientific audio conversion; no new recordings. Full grip animation and mobile respawn pending. Local compile and client retest of this version pending, main untouched.

## Unreleased — local build helper (tooling only)

- Direct Java launcher still failed with `ClassNotFoundException: org.gradle.launcher.GradleMain` on the owner's PC. Replace custom Python distribution extraction/Java launcher with the Windows PowerShell download, official checksum verification, Expand-Archive and native Gradle batch invocation pattern used by CyberLife modules. Use separate shared CyberMods Gradle cache, retain Gradle 8.10, preflight before audio and preserve Python resource/JAR checks and stable spacesoul.jar. No game/CI changes; Windows retest required.

- Local launcher found the correct Java 17 JDK but the Gradle instrumentation agent failed to initialize. Omit explicit `-javaagent` and disable Gradle's optional instrumentation agent for the local client and daemon; retain version probe and report the exact isolated cache path if startup still fails. No game/CI change. Windows retest pending.

- Owner reported Windows `gradle.bat` exits with path-not-found after successful resource/model checks. Resolve the actual Java 17 JDK location, bypass Gradle's batch launcher using the installed distribution Java entrypoint, verify Gradle startup before audio downloads and show startup diagnostics on failure. Windows retest pending; no game code change.

- Use a stable local output filename `dist-local/spacesoul.jar`, overwritten only after a successful verified build. No local checksum sidecar. Official release filenames and internal mod versions remain unchanged.

- Add Windows build-local.bat and Python helper for Git checkout-based builds, pinned Gradle 8.10, Java 17 checks, recorded audio preparation/restoration, resource/ship export validation, reobfuscated JAR and checksum in dist-local. Local build is not full server CI; no runtime or version change. Windows execution not yet verified.

## [0.5.0-rebuild.2.1] — 2026-12-30 — Server regression checkpoint correction

- Rebuild.2 compilation, asset tests and ten dimension smoke checks passed. Cabin deck checkpoint retained obsolete .96m expected height; real stand landed at .90m as designed. Update narrow expected height and both long-ship ramp probes to R2 geometry. Preserve all server gates and check cargo slots across both new chest banks. No runtime changes; CI pending.

## [0.5.0-rebuild.2] — 2026-12-30 — First R2 spacecraft integration (experimental)
 
- Import exact owner-approved R2 meshes and pixel atlases, shared renderer, editable reconstructed sources and active source/export tests. Swift raised 1.11m to align deployed gear with entity origin; Nomad original local metres. Exclude preview avatars.
- Refit seat/eye, collision envelopes and parked collision, boarding, ramp/canopy, gear/jet and exhaust origins. Approximate collision, client testing required. Physical green COMMS/FLIGHT/NAV panels and service readout; live data; existing call portrait.
- Native-size Nomad bed/chest visuals and two 27-slot inventories retaining flat 54 saved slots, lid animation, Swift exterior cargo hatch. Preserve limited existing bunk rest; true ship respawn still pending.
- Preliminary moving controls from existing ship state (no actual hand IK yet), stepped custom plume, existing ground-material particles and speed lines, command-based cosmic exhaust. Existing vanilla/recorded fallback sounds only; new recordings unavailable.
- Matching protocol v27, fresh test worlds; main unchanged. Existing build/server gates retained, new active asset and ray tests. Native app validation and actual gameplay not yet verified. Experimental prerelease only on successful CI.

## Unreleased — flight effects study (design prototype only)

- Owner approved pilot motion prototype. Deliver both approved hulls in HTML with nozzle-aligned thrust, surface-dependent dust, vacuum exhaust, coasting streaks, independent demo controls and capped particles. Both browser state tests passed. Recorded audio source pages reviewed; binary downloads blocked, opt-in online/local audition controls only, no packaged or verified audio. No runtime changes.

## Unreleased — shared pilot motion study (design prototype only)

- Interactive HTML prototypes for Swift and Nomad, shared model-anchored hand/arm motion, throttle and stick controls, independent head rotation, manual/demo/HOLD and cockpit inspection. Sampled reach and grip tests (250 poses per hull) and Chromium controls passed. Native Minecraft animation and collision verification pending. No runtime changes.

## Unreleased — HTML-only previews and Swift neutral finish (design only)

- Owner requires real interactive HTML model previews, no generated concept pictures. Remove uneven Swift decorative stripes from actual UV atlas; keep approved geometry and animation anchors. Browser controls tested. No runtime change.

## Unreleased — approved Nomad hull and shared material proposal (design only)

- Owner approved repaired Nomad R2 hull; archive exact approved HTML. Both hull geometries retained in delivered shared material study 01 with original UV pixel-art textures and preserved CRT samples, editor sources and tested browser previews. Palette awaiting owner review; no runtime change or JAR.

## Unreleased — full-size furnishings and Nomad volume study (design only)

- Owner requires native Minecraft bed/chest/furniture dimensions. Record ART-09. Proposed Nomad hull blockout retains CRT R2 and gives full-size furniture, walkable aisle and expansion space. HTML/mesh study provided for owner review. No runtime change; storage migration and final model approval pending.

## Unreleased — animation, custom particles and recorded sound (documentation only)

- Owner requires pilot hands following physical controls, extensive meaningful animation, original custom particle effects and immersive real-recorded sounds. Record ART-06–08 and shared state-driven presentation, pose/clearance, performance, source licensing and vacuum/cabin rules. Prioritize first ship slice; no runtime, audio or model assets added.

## Unreleased — approved ship classes and Swift hull (documentation and design archive only)

- Owner approved Swift Volume Study Hull Revision 2 as small fast scout, Nomad as medium slow utility ship. Archive approved HTML geometry preview; record class roles, approved dimensions and visual baselines. Final textures, actual model authoring/import, runtime integration and numerical balance pending. No new JAR.

## Unreleased — spacecraft reference library (documentation only)

- Research game ship plans, developer concept models and NASA cutaways; document reference links and proposed orthographic/volume-first workflow. Record owner-approved CRT cockpit prototypes and outstanding Swift hull feedback. No model or runtime changes.

## Unreleased — cockpit sightline proposal (documentation only)

- Record ART-04 and a cockpit plan prioritizing actual seated eye, outside visibility, low physical CRT console, proposed screen order, model fit and measurable FOV/landing acceptance. Dimensions and new arrangement are proposed, not implemented. No runtime changes.

## Unreleased — CRT display direction (documentation only)

- Owner approved CRT-style spacecraft screens. Record ART-03 and shared physical retro display requirements, restrained monochrome treatment, readability and performance rules. Exact palette and model samples remain open for review; no renderer, model or runtime changes.

## [0.5.0-rebuild.1] — 2026-12-29 — First foundation pass (rebuild branch)
 
- Owner authorized practical revamp; preserve main and previous releases. Consolidate requirements and explicitly mark open decisions. No wholesale deletion.
- Replace separate Nomad fixture click tests with one model-derived closest-target ray and common access policy; landed owner access no longer depends on cabin membership, menu range follows actual fixture bounds. Preserve inventory/flight behavior.
- Require exact private-frame anchor identity instead of rounding arbitrary coordinates. Test all 65,536 slots and invalid inputs.
- Add shared interaction and frame tests to CI; keep all existing gates; rebuild artifact only, no main release. Protocol v26. Seat pose, actual mobile bed respawn, art corrections and ship-owned persistent navigation remain pending. Real client landed access and multiplayer still unverified.
 
## Unreleased — specification-first rebuild proposal (documentation only)

- Owner proposed a remake with agreed ideas and rules. Add draft rebuild blueprint consolidating current approved direction, recent feedback, proposed change-control gates, shared architecture and dependency order, and explicit open decisions. No runtime changes, branch migration, save conversion or new release; proposal requires owner review before implementation.

## Unreleased — unified design standard (documentation only)

- Owner requires a deliberate, consistent Minecraft-native visual identity without generic AI-looking output. Add mandatory design-system.md with shared palette, typography, spacing, UI, UV textures, physical fit, effects/audio and handoff checklist; link from AGENTS.md, README and art direction. Numeric defaults are initial contributor-selected standards, based on existing approved ships/atlas, not a retrofit.
- Alpha.32 full CI passed (52522999956); actual gameplay still needs verification. No runtime changes or version bump for this rules-only change.

## [0.5.0-alpha.32] — 2026-12-29 — Textured ships and functional cabin fittings

- Import exact approved UV-mapped Nomad and Swift geometry, original pixel atlases, equivalent editable Blockbench sources; retain exterior proportions, flight and animation pivots.
- Replace chest/bed surface decals with real reinforced hollow lockers, integrated bunk and service cabinet. Independent menu-driven lids and chest sounds; retain all 54 cargo slots. Match collision, display and interaction bounds.
- Sealed Nomad space cabin supports associated owner; cabinet displays actual field status, no solar or EVA protection. Limited bunk rest interaction in HOLD/parked, clears insomnia and heals one heart at hunger cost and 30-second cooldown, no night skip/respawn/lying animation.
- New atlas/UV/dimension/lid geometry checks; existing tests retained. Protocol v25. Alpha.31 and alpha.32 full CI passed; alpha.32 gameplay verification pending.

## [0.5.0-alpha.31] — 2026-12-29 — Nomad ramp sweep hotfix

- Alpha.30 failed its new geometry gate before Forge compilation: ramp tip reaches 111.383714 model units during motion, versus 109.078477 fully deployed.
- Separate the deployed collision-tread endpoint from the continuous animation clearance bound (111.40 model units), and use the latter in the vehicle envelope. Validate the analytic continuous bound, sampled floor clearance and deployed endpoint against the Java constants. No approved model geometry, inventory, controls, ramp angle or protocol changes. All earlier gates retained.
- Build and server smoke tests pending.

## [0.5.0-alpha.30] — 2026-12-29 — Nomad Blockline R2

- Replace active Nomad with owner-approved 309-part redesign including sealed upper windscreen shoulders, integrated cockpit controls, substantial seat, cargo and bunk fittings. Preserve exact preview geometry and equivalent editable source.
- Match physical ramp, landing legs, four lift jets, fixed twin main-drive exhausts, deck, seat, cabin bounds, storage and screen rays to new geometry. Ramp deploys 111.5 degrees rather than preview 114 to avoid ground penetration.
- Retain original ship registry/UUIDs, 54-slot cargo, HOLD/guided walking and shared presentation; no Swift model or flight balance change. Update geometry and real server collision probes, retain all earlier checks. Protocol v24. Alpha.30 failed the ramp sweep geometry gate (52514556043); corrected in alpha.31.
- Alpha.29 CI passed; owner passed ten of twelve gameplay checklist items. Cross-ship screens and nearby multiplayer still pending.

## [0.5.0-alpha.29] — 2026-12-29 — Shared spacecraft presentation and experimental Nomad cabin

- Shared vanilla animated fire exhaust, speed-dependent bounded streaks, rocket-like vanilla ignition and rushing engine audio, matched scanline screens and COMMS portrait. Forward seated torso/head render limits preserve camera free-look.
- Three physical Nomad cargo lockers (54 total slots), vanilla chest texture and Minecraft-style bunk finish. Persistent inventory and transfer copy; reject packing with cargo. Bunk sleep/respawn and science rack functionality deferred.
- Experimental single-owner walkable Nomad in space HOLD/guided flight. Explicit cabin membership, gravity and stationary deck collision, route keyed to ship and fixed seat reference, preserve local cabin position through queued frame move. Re-seat before route changes/landing; arrival HOLD. No offline flight or general moving-frame passenger support.
- Add cabin policy, shared effect bounds and three-bank cargo NBT checks, retain prior gates. Alpha.28 CI passed; alpha.29 pending. Protocol v23, real client and multiplayer acceptance required.

## [0.5.0-alpha.28] — 2026-12-29 — Animated Swift Blockline

- Replace Swift R2 visuals with exact approved Blockline geometry, preserve editable source and original palette. Dynamic cockpit text replaces static preview labels.
- Animate rear canopy, four independent vectoring lift jets, three retracting landing legs and fixed twin main-drive exhausts; update effect origins and physical screen ray, seat and collision coordinates for lower cabin. Keep closed-canopy lift interlock and add overhead clearance check.
- Maintain Swift identity, cargo, scout tuning and travel system; no Nomad changes. Add source, dimensions and swept animation checks. Alpha.27 full CI passed; alpha.28 passed (52427236119). Protocol v22, client verification still required.

## [0.5.0-alpha.27] — 2026-12-29 — Swift S-2 scout

- Add the approved Swift R2 model, separate entity/item, creative deployment, open canopy side boarding and lift interlock.
- Animate original canopy, VTOL pods and gear; reuse non-depth-writing glass pass, capped effects and ship audio.
- Faster manual cruise/local response and steer rates than Nomad, compact physical panels and shared atlas/COMMS. Nine-slot stationary pilot cargo menu, saved NBT and transfer copy; block packing loaded ship.
- Keep Nomad geometry and prior safeguards, shelve Pathfinder/Courier. Protocol v21, new source/fit/cargo smoke checks, verification pending.

## Unreleased — design specification only (historical)

- Record owner-approved long-term fleets and capital carriers: galaxy-to-galaxy strategic transport, player/NPC crew, walkable mobile base and physical docked craft; no planetary landing or manual carrier flight. Define dependencies, transfer safety and performance gates in docs/fleet-carriers.md. No gameplay or version changes.

- Record owner-approved cargo-oriented Nomad role and walkable cabins while travelling; plan ship-owned route, stable crew frame, locker inventory, phased moving collision and modular refit. No gameplay changes or new JAR.
- Record alpha.26 full CI success and fuller alpha.25 incident evidence: unknown-entity passenger packets at arrival, no fatal stack trace. Real multiplayer validation remains a prerequisite.

## [0.5.0-alpha.26] — 2026-12-28 — Multiplayer stability and key mappings

- Register all four SpaceSoul key mappings from one guarded owner; retain mapping IDs and user bindings. Add registration source checks.
- Preflight space destinations using expiring chunk tickets, non-blocking readiness, staggered request/commit pacing and bounded cancellation; keep exact ship identity and previous arrival recovery. Preserve direct personal launch via the same readiness queue.
- Defer powered sector handoff, legacy detachment, relog and local rebase until destination chunks are ready. Preserve saved frame until completed move; hold progression while preparing a new sector.
- Keep previous tests and add launch pacing checks. Alpha.25 and alpha.26 CI passed (52331343332). The supplied client log ends at startup and does not identify the reported crash. Vanilla transfer and planetary landing still have synchronous work; actual Essential/two-client tests required. Protocol v20 unchanged.

## [0.5.0-alpha.25] — 2026-12-28 — Toggleable mouse helm

- Add rebindable R shortcut and flight-console toggle (default off) for mouse-driven yaw/pitch during manual space cruise, including idle rotation without thrust. W/S forward/reverse on the actual hull direction; lateral/vertical translation retained. HOLD/autopilot remain free-look; VTOL unchanged.
- Sync bounded hull pitch, eye-centred hull/glazing/instruments/exhaust rotation, conservative space bounds and inverse pitched screen ray. Legacy helm remains selectable; no new roll controls or moving-frame player animation yet.
- Fix alpha.24 compilation failure in legacy Sun evacuation by passing explicit expected ship argument. Retain multiplayer transfer protections and all test gates. Add helm/toggle/pitch ray tests. Protocol v20, alpha.25 CI passed (52325875226).

## [0.5.0-alpha.24] — 2026-12-28 — Multiplayer ship transfer safeguards

- Require exact expected ship identity through natural launch and landing, preventing a lost seat from becoming a personal launch. Reserve private destination before moving, reject destination ship overlap and keep both transfer chunks ticketed.
- Verify actual mounted state before committing; keep source vessel on immediate failure. Per-player three-second arrival window resends passenger packets and repairs only the correct nearby empty seat. If recovery fails, attempt safe surface return without duplicating ships.
- Add identity, recovery bounds and packet resend policy tests, retain all earlier CI checks. Alpha.23 passed full CI (52319552459); alpha.24 failed compilation (52323248205), fixed in alpha.25. Concurrent real-client launch bug not reproduced yet; protocol v19 unchanged.

## [0.5.0-alpha.23] — 2026-12-28 — Private space-frame separation foundation

- Fix architectural source of nearby entities appearing to follow a pilot during cosmic travel: accepted powered travel exceeding 256m triggers a bounded local contact probe and, if occupied, a fresh private sector handoff. Only the pilot and their vehicle move; preserve astronomical position and route, orbit carry does not trigger handoffs.
- Persist non-recycled local frame slots in world saved data/player NBT; separate from old local anchors and asteroid sites. Prepare mounted relocation destination and snap large client ship position corrections. Retain slot across relog in space, allocate on new planetary departure.
- Permit retiring an unloaded temporary test pilot without loading its old sector; retirement is scoped to the current server session.
- Add allocation, rebase and departure-policy tests, retain all existing gates. Alpha.22 passed full CI. Alpha.23 CI passed (52319552459); protocol v19 unchanged. This is a bounded private-frame correction, not true shared astronomical simulation. Ship identity/radar work follows.

## [0.5.0-alpha.22] — 2026-12-28 — Interactive cockpit and free-look

- Fix suspected first-person depth occlusion of other ships and pilots: defer Nomad glazing to a late depth-tested, non-depth-writing pass.
- Add actual tilted-screen ray interaction while holding or stationary on a surface. Left opens COMMS, centre opens atlas in space, right opens flight controls and speed selection. Highlight targeted panel; retain B/C/V shortcuts and cancellation.
- Guided spacecraft turn independently along their travel path, not the player's camera. Preserve pilot world position while turning the hull; idle/hold keeps heading. Manual thrust steering remains.
- Separate COMMS state from flight reset on planetary surfaces, retain all ramp/NPC/server tests, add ray and helm checks. Alpha.21 CI passed (52312625278); alpha.22 CI passed (52315996967), protocol v19 unchanged.

## [0.5.0-alpha.21] — 2026-12-28 — Server smoke test chunk lifecycle

- Alpha.20 passed compilation, deck and both ramp support probes, NPC spawn/mount/removal and all eight zero-gravity projectile probes (CI 52311355225).
- Fix test sequencing: keep lunar chunks force-loaded through the later lunar gravity probes, explicitly check readiness before summoning, and unload only after both probes pass. The previous cleanup removed their chunk too early.
- No gameplay or protocol changes; all existing tests retained. Full CI verification pending.

## [0.5.0-alpha.20] — 2026-12-28 — Long-ship collision lookup correction

- Alpha.19 compiled and passed deck support, but failed the low ramp support probe on the dedicated server (CI 52310237008; measured Y225.000).
- Expand Nomad candidate discovery to account for origin-indexed entity sections, then filter against the unchanged physical collision surfaces. Preserve both ramp probes and all previous tests. Wait for patrol spawn-area corners to load before the NPC smoke command. Protocol v19 unchanged. Verification pending.

## [0.5.0-alpha.19] — 2026-12-28 — Walkable ramp and NPC radio test

- Replace approximate thin ramp slabs with continuous collision treads derived from the deployed hinge, include upper treads in vanilla step checks; retain parked hull and deck shapes.
- Add /nomadcomms summon and remove (cheats/operator), an actual villager piloting a temporary Nomad on a bounded local patrol. Owner-only directory contact NPC-TestPilot auto answers, displays animated villager portrait at five updates/s, plays simulated vanilla chatter and meter. No voice-chat dependency for this test or real microphone recording.
- Keep player-to-player calls, add explicit NPC state and protocol v19. Add pure ramp and server support/mount/removal checks. Alpha.18 passed CI (52307192056); alpha.19 verification pending. NPC trade, dialogue and autonomous interplanetary routes deferred.

## [0.5.0-alpha.18] — 2026-12-28 — Nomad compilation correction

- Fix both Java compilation errors from alpha.17 (CI 52306515858): expose the existing yaw rotation helper within the ship package so NomadInterior can reuse it. No rotation math, feature, protocol or test changes. Resource checks passed in alpha.17; alpha.18 CI passed (52307192056).

## [0.5.0-alpha.17] — 2026-12-28 — Nomad validation correction

- Fix the resource validator's obsolete five-mixin count which stopped alpha.16 before compilation (CI 52305909345).
- Require all six named mixins and their source files, mandatory injection policy, and Nomad-only creative deployment. Keep all previous tests, including the new deck and radio tests. No gameplay changes; protocol v18 unchanged. Verification pending.

## [0.5.0-alpha.16] — 2026-12-28 — Nomad boarding and COMMS

- Retire Kestrel and Wayfarer from creative deployment while retaining save compatibility.
- Heading-aware broad collision, parked compound deck/wall/furniture/ramp shapes, seat-only boarding from inside, cockpit dismount and occupancy interlock. Cyan F3+B parked shapes distinguish real movement collision from enclosing white box.
- Add adaptive engine loop, mechanical cues, ground-contact dust/smoke and particle quality/distance budgets using existing recorded vanilla audio. Add electronic screen styling and flight status.
- Left COMMS screen, C console, opt-in same-galaxy directory and private accepted calls. Five-Hz skin portrait/head pose and real audio meter, no actual video stream. Optional Simple Voice Chat 2.6.13 API bridge routes filtered voice to the accepted peer only. Voice remains unverified in live multiplayer.
- Keep earlier geometry and flight checks, add actual parked deck collision smoke and radio filter test. Alpha.15 passed CI; alpha.16 pending, protocol v18. No walking while moving, cargo/refit or cabin pressure yet.

## [0.5.0-alpha.15] — 2026-12-28 — Nomad N-01

- Integrate approved sealed-nose Nomad revision 3 as a third independent test vehicle. Correct disconnected console and jet mounts, ramp hinge/header/threshold and add a seal lip; retain hull shape, four engine pivots and palette. 220 editable cuboids, 20 groups, source/runtime fingerprint.
- Cache visible boundary mesh to reduce internal faces and coplanar flicker; actual cockpit screens, transparent windows, gear, bank and automatic ramp with launch interlock. Model-attached exhaust with terrain clipping, sparse client particles and near-ground dust.
- Shared flight, owner persistence and same-variant transfers; conservative 15.5m square collider covering ramp sweep, fixed physics and single-pilot boarding only. No walkable interior, environmental systems, working cargo or module refit yet.
- Add mesh union, source equality, connected-joint, moving-part envelope, approximate pilot fit and server descent tests. Alpha.14 CI passed (52195061849); alpha.15 verification pending, protocol v17. Client testing remains required.

## [0.5.0-alpha.14] — 2026-12-28 — Wayfarer S2

- Add second creative test vehicle with owner-approved 102-cuboid twin-nacelle hull, original editable geometry/palette and player-scale seat. Preserve Kestrel as a distinct four-thruster variant.
- Share server flight, wheel speed, orbit assist, planetary transfer and ownership; preserve exact vehicle type during transfer. Interpolate engine rotation/bank; animated three-part gear and layered emissive exhaust vary with flight state. Cosmetic gear and exhaust, same simplified flight physics.
- Render live speed, altitude/target and gear/mode on the actual angled cockpit console, not a floating ship HUD. Keep third-person navigation and personal environment warnings.
- Add source fingerprint, variant fit/animation tests, server summon/descent checks and packaging gates. Alpha.13 CI passed (52166088599); alpha.14 verification pending. Protocol v16. No modular inventory/paint functionality, survival crafting or finished textures yet.

## [0.5.0-alpha.13] — 2026-12-27 — Player-scale cockpit & ship spaceflight

- Hollow taller Kestrel cabin sized around standard Minecraft player; seat, dashboard, transparent windows, actual first-person geometry and instrument HUD. Same 4.38 x 8.25m footprint; 67 editable cuboids, four pivots, conservative collision.
- Five persistent speed settings by mouse wheel, quicker local and vertical flight, cosmetic banking, automatic braking retained.
- Integrate single-pilot launch, existing adaptive cosmic flight, orbit assist, atlas and solid-planet arrival. Transfer preserves UUID/owner/speed, preflights destination and attempts rollback on failure; no new dimensions or multiplayer passengers. Creative/Core permission and personal environmental protection retained; gas giant entry unsupported. Avoid dismount in space.
- Add clearance, speed and bank tests. Communications concept recorded for later; no actual comms yet. Alpha.12 CI passed (52158579947); alpha.13 CI passed (52166088599), protocol v15.

## [0.5.0-alpha.12] — 2026-12-27 — Kestrel CI correction

- Restore valid build workflow after alpha.11 failed before any jobs started. Preserve all math, geometry, server and packaging gates. No gameplay changes. Protocol v14 unchanged; verification pending.

## [0.5.0-alpha.11] — 2026-12-27 — Kestrel VTOL Prototype

- Add owner-approved Slimline spacecraft geometry (56 cuboids, 13 groups) with four synchronized rotating thruster pivots, temporary flat colors and matching editable Blockbench source.
- Creative-only deployment on solid planets, single pilot, owner access, local server-controlled movement, automatic hover/brake, gravity-aware lift, controlled descent and parked removal. Large conservative collision box and altitude limit for initial testing. Existing personal cosmic flight retained.
- No actual astronomical ship travel, modular inventories, passenger cabins, paint, survival recipes or environmental protection yet. No model authoring application used, per prototype exception.
- Protocol v14; add pure VTOL tests, model/runtime geometry check, server unoccupied descent check and JAR gates. Alpha.10 CI passed; alpha.11 pending. Stellar lighting/atmosphere milestone deferred.

## Spacecraft configuration and flight readiness — 2026-12-27 (documentation only)

- Record owner-required rotating VTOL thrusters, configurable module layout and paint, and functional performance statistics. Propose context-sensitive hard flight validation, loaded-mass and thrust balance, and separate space performance ratings. No runtime or model changes; exact balancing remains to be tested.

## Modular spacecraft direction — 2026-12-27 (documentation only)

- Record owner's decision to introduce reusable modular ships with expandable seats and storage, not conventional rockets. Document proposed hardpoints, vehicle modules and staged multiplayer/persistence validation. Detailed design and milestones remain proposals. No new models, gameplay or release version.

## Model authoring policy — 2026-12-27 (documentation only)

- Record owner requirement that custom non-cube models be made in Blockbench or Blender and supplied as editable .bbmodel projects. Define source layout, Blender source retention, export/review and handoff expectations in art/models/README.md. No new assets or gameplay/release changes.

## [0.5.0-alpha.10] — 2026-12-26 — Celestial Foundations

- Unify near and distant cube rendering, including Earth surface, cloud and atmospheric layers. Screen-space mesh detail, adaptive near-face subdivisions, interpolated material colours, consistent lighting and bounded point rendering for unresolved objects.
- Higher-resolution cached celestial materials; refine Martian regions and giant band detail. Atlas uses shared material sampling and detail policy. Preserve physical body/ring dimensions and all current destinations.
- Original structured galactic sky with dust lanes, central bright band, varied stars and sparse halos, cached GPU geometry. Consistent inertial night sky orientation on Earth and other surfaces. Approximate artistic sky, not a real star catalogue.
- Add projection, detail budget, lighting and deterministic sky tests and JAR gates. Alpha.9 CI passed; alpha.10 verification pending. No flight, terrain, hazard, save or protocol changes. Actual dynamic terrain shadows, eclipses, stellar/atmospheric shader overhaul and destination prefetch remain upcoming.

## Gameplay footage reference — 2026-12-26 (documentation only)

- Review both owner-supplied Lanterns Space recordings using timestamped frame samples. Record original visual/terrain/flight targets and limits in docs/lanterns-video-reference.md. No video, code or art imported and no version change.

## Technical reference — 2026-12-26 (documentation only)

- Review owner-supplied Lanterns Space 0.1.0-beta archive for planet/space architecture, with Lantern content excluded. Record independent implementation recommendations, scale and licensing constraints. No source/assets imported, no release version change.

## [0.5.0-alpha.9] — 2026-12-26 — Ore mining & ring geometry

- Correct planetary ore loot: raw gold/copper/iron and new raw ilmenite; Silk Touch returns block, Fortune increases output, explosion decay and vanilla-like pickaxe tiers. Raw ilmenite smelts/blasts to titanium; old ore smelting retained. Add Forge ore tags and new item to equipment tab.
- Remove neutral vanilla stone outline pixels from generated mineral masks, using exact host texture for non-mineral pixels. Recolor vanilla raw iron for raw ilmenite at build time.
- Constrain square ring corner extents to original physical radial limits, preserving parent clearance and nearby moon separation. Fainter Jupiter rings, edge-on attenuation, observer-relative projection and denser ring segments. Square style retained; atlas uses same geometry.
- Alpha.8 CI passed (51961019042). Add runtime raw/Silk Touch loot checks and ring geometry tests. Alpha.9 CI passed (51970134731); client visual verification pending; protocol v13 unchanged.

## [0.5.0-alpha.8] — 2026-12-26 — Ore generator build correction

- Correct Groovy decimal literal syntax in the ilmenite tint calculation. Alpha.7 passed resource and math tests but failed Gradle script parsing before Java compilation (51960681022).
- Preserve all four ore composites, three creative tabs, flight and server test gates. Protocol v13 unchanged. Alpha.8 CI passed (51961019042); owner found issues during testing.

## [0.5.0-alpha.7] — 2026-12-26 — Ore art & creative inventory

- Reuse vanilla mineral patterns on matching planetary host-rock textures: gold on Mercury, copper on Venus, iron on Mars. Lunar ilmenite uses blue-gray recoloured iron mineral pixels. Generate derived sprites at build time from official Minecraft assets; no original vanilla PNGs committed. Ore mechanics and IDs unchanged.
- Three dedicated creative tabs: Planetary Blocks, Construction, Equipment & Resources. Remove duplicate insertion into vanilla tabs; retired canister remains hidden.
- Alpha.6 CI passed (51958876806). Alpha.7 Gradle script parsing failed (51960681022); see alpha.8. No flight changes; protocol v13 retained.

## [0.5.0-alpha.6] — 2026-12-26 — Adaptive Manual Flight

- Replace user-facing speed gears with adaptive cruise, progressive acceleration, automatic near-body braking and sprint boost. Six-direction movement using existing keys; stop cosmic movement on input release or heartbeat expiry.
- Atlas Aim at target points the camera once without commencing travel. Optional gentle forward-only aim/course assistance follows selected moving body in a narrow cone, with bounded prediction. Updated HUD target indicator and control hints. Guided flight remains available.
- Preserve orbit assist, landing boundaries, solar heating and existing local flight. No new keybinds or dimensions. Protocol v13; matching versions required.
- Add adaptive cruise math and nominal straight-line duration tests. Client motion, moving-body approach and multiplayer remain unverified; alpha.6 CI passed (51958876806).

## [0.5.0-alpha.5] — 2026-12-26 — Automatic orbit assist

- Extend body-relative orbital parking to nearby manual/local flight. Follow the body's translation and rotation without changing player input; leave the influence zone automatically using separate capture/release distances.
- Persist frame identity and time for reconnect, display active frame in flight HUD, retain guided safety and Sun fly-through. No simulated Newtonian attraction, mandatory orbit or shared free-flight implementation.
- Protocol v12. Alpha.4 CI passed (51875366379); alpha.5 CI and in-game verification pending. Add capture/release boundary tests.

## Roadmap — 2026-12-26 (documentation only)

- Record the owner's 43 selected features and dependency-ordered milestones in docs/feature-roadmap.md. Consolidate overlapping systems and preserve existing scope decisions.
- Next implementation target: validate alpha.4, then a focused 0.5 planetary visual/geology slice. No gameplay, release version or binary changes.

## [0.5.0-alpha.4] — 2026-12-26 — Character field & Minecraft-like caves

- Attach Atmosphere Disc to actual animated torso in a native player render layer; default and slim models supported. Faint rear projection keeps device visible from behind without a world-depth bypass. Replace floating bubble with translucent expanded humanoid overlay following model animations. Field mechanics unchanged.
- Replace uniform planetary tunnel carving with native vanilla entrance/noodle densities, planet-specific cheese chambers and protected floor/roof, plus rocky/icy/volcanic cave carvers in all 28 surface biomes. Retain surface relief/craters and dry cave environment; existing chunks untouched.
- Repaint sixteen frequently visible lunar, Martian, icy and volcanic natural textures using original 16x16 clustered patterns with subdued shading. Existing block IDs, inventory and builds preserved. Other textures and distant models unchanged.
- Alpha.3 CI passed (51873510909). Alpha.4 resource/compile/server/client verification pending. Protocol v11 unchanged. Extend smoke to Mercury and Enceladus, verify cave configs and field texture.

## [0.5.0-alpha.3] — 2026-12-26 — Gravity runtime correction

- Narrow arrow gravity injection to double-precision acceleration constants only. Alpha.2 matched two injection sites and crashed during server startup, despite successful compilation and math/resource tests.
- Pin previously resolved MixinGradle version, verify packaged reference map before server launch, extend gravity smoke to tridents and nonzero lunar gravity. Keep all release gates.
- No intended changes to terrain, Atmosphere Disc, close-body renderer or solar heating. Protocol v11 unchanged. Alpha.3 CI passed (51873510909); client verification remains.

## [0.5.0-alpha.2] — 2026-12-26 — Terrain, Gravity & Atmosphere Disc

- Rebuild all fourteen solid planetary terrain height profiles with substantially reduced relief, distinctive shallow cratered lunar plains and preserved underground cave fields. Existing chunks/builds untouched; new world recommended for comparison.
- Replace angular cell close-body renderer with adaptive exact cube-face angular projection, interpolated cached materials and Earth close projection. Reduce blocky approach pixels without changing planet shapes or scale; not continuous block-level terrain.
- Apply local gravity to vanilla dropped items, arrows/tridents, ThrowableProjectile family, potions and experience bottles using narrow Forge Mixin hooks; keep skipping-rock override and vanilla collision/drag. Runtime smoke exercises seven vanilla entities at zero gravity. Other modded projectile overrides and propelled projectiles not guaranteed.
- Replace oxygen reserve/canister gameplay with original wearable Atmosphere Disc, chest slot, indefinite breathing and thermal shield, simple HUD, subtle third-person energy envelope. Core flight independent. Old canisters remain inert for saves; recipe retired. Unprotected grace/damage; no full pressure simulation or combat shield.
- Extend solar heat to a 6 million km gap in compressed astronomical coordinates, inverse-square-inspired rise, guided arrival outside hazard, manual approach speed cap; extreme heat still damages shielded players. Sun remains traversable.
- Protocol v11. Alpha.1 CI passed (51869944938); compilation passed, dedicated server startup failed (51873003051). See alpha.3. Added field/heat tests, terrain structural checks, gravity smoke and mixin refmap gate.

## [0.5.0-alpha.1] — 2026-12-26 — Planet Identity & Atlas Refresh

- Retire Carbon/Metal/Ice asteroids, Comet Ember and Asteroid Belt from atlas, server travel catalogue, sky rendering and automatic encounters. Keep old chunks and admin diagnostic commands; migrate existing site visitors out without deleting builds.
- Redesign atlas as dark beveled navigation console: risk-accented native buttons, responsive layout, live orbital map with depth, rotating perspective cube preview using shared cached celestial materials and square rings, destination profiles and existing zoom/size settings.
- Add reference atmosphere, temperature, pressure and geological identity for all 20 destinations. Refine daylight-dependent haze, clear atmospheric fog and Venus storm glow. Retain original weather and cave systems; additional terrain relief on Titan, Europa, Io and Venus in newly generated chunks only.
- Add server-owned finite oxygen reserve, refillable canister, HUD, basic unprotected thermal/pressure exposure, creative exemptions. Core extends endurance; solar heat remains. Vanilla underwater air stays separate. Extend gravity to living entities and zero gravity in space.
- Protocol v10, matching client/server required. Alpha.3 CI passed (51867623497); new build verification pending. New profile/oxygen tests, catalogue checks and expanded dimension smoke. No full habitat/pressure simulation, new generated stars or client verification yet.

## [0.4.0-alpha.3] — 2026-12-25 — Annular Belt & Travel Foundation

- Replace moving belt rendezvous with a stable Sun-centered annulus, 2.1–3.3 scaled AU, 72 lazily generated shared mining fields. Ten rocks per field. Swept manual entry from any direction inside slab, nearest-region atlas guide, V exit with persisted reentry suppression.
- Preserve old belt chunks as cell 38; astronomical location remapped to stationary cell center. New fields use separate persistent chunk anchors. Region entry snaps to representative center rather than seamless exact position.
- Typed destination requests and server validation replace numeric action ranges; protocol v9. Persist initial hierarchical region identities for Sol. Actual interstellar routing remains future work.
- Automatic manual cruise approach braking, maximum speed setting, existing B/V keys and guided safety retained. No new dimension or cutscene.
- Add travel/region math tests and second-field server smoke. Alpha.2 CI passed (51866350055); alpha.3 verification pending. Owner approves all roadmap milestones through 1.0, staged in dependency order.

## [0.4.0-alpha.2] — 2026-12-25 — Asteroid Belt & Universe Foundations

- New shared mineable asteroid belt field, ten separate rock bodies with carbon/metal/ice resources, stable orbit, real blocks and persistent mining. Guided arrival or manual cosmic flight close to the named field enters local shared space; V leaves. Existing isolated asteroid sites remain compatible. This is one physical field, not the entire belt.
- Solar heat warning and increasing fire damage near the Sun, reduced but not eliminated by Soul Core. Guided arrival remains safe; Sun remains a direct fly-through object.
- Add nominal real-world galactic reference anchor for Sol in the Orion Spur of the Milky Way, approximately 26,000 light-years from centre; atlas region label. No procedural galaxy generation or galaxy travel yet.
- Document owner's long-term universe, survival, exploration, multiplayer, travel and life direction in docs/universe-roadmap.md. No new keybinds or cutscenes.
- Protocol v8; matching versions required. Alpha.1 CI passed (51864008817); alpha.2 CI pending with solar heat math and belt preparation/non-refill smoke checks. Client tests, shared flight and restart persistence remain outstanding.

## [0.4.0-alpha.1] — 2026-12-25 — Small Bodies & Underground Discoveries

- Add three shared physical asteroid destinations: Carbon, Metal and Ice. Guided arrival joins a stable shared chunk frame with actual mineable blocks. Orbital offset follows the moving body; ordinary chunk saves preserve mining and building. V detaches to free flight, and relog restores the site. Existing resources reused.
- Add fictional Comet Ember with eccentric inclined orbit, anti-solar tail, atlas position and guided flyby. No mineable comet yet.
- Add distinct 3-D tunnel density carving on Moon, Mercury, Mars, Io, Titan, Europa, Enceladus and Ganymede. Fresh chunks only; no guaranteed natural entrances or exact terrain mapping.
- Expand atlas to 24 destinations, network protocol v7; matching client/server required. Keep two keys, no scripted cutscene, Sun remains direct fly-through.
- Dedicated server smoke now checks Europa and prepares carbon asteroid, removes its center block and verifies preparation does not refill it. Operator-only preparation command for diagnostics.
- Limitations: three small shared asteroid sites only; other belt rocks decorative, guided arrival required, no free-space shared flight/manual asteroid collision. Comet tail is visual only. Client and two-player/restart tests pending. Alpha.13 CI passed (51863341890).

## [0.3.0-alpha.13] — 2026-12-25 — Direct solar flight and atlas clarity

- Sun is traversable within the space dimension: no solar landing or automatic dimension entry, no solar swept-collision barrier. Interior plasma uses astronomical position and depth. Old solar dimension is retained only for save compatibility and existing visitors are evacuated.
- Remove scripted player cutscene and client input lock, shorten natural transition prelude, restore ordinary Minecraft loading for real dimension changes. No new cinematic until approved.
- Atlas uses live shared simulation time, near-top-down default view, revised radial spacing and adaptive model sizing around neighbouring centers. Positions remain accurate to simulation; no orbit time acceleration or artificial relocation. Ring-aware size cap and zoom preservation.
- Add atlas projection math tests. Alpha.12 CI passed (51855507074). Alpha.13 compile/server/client verification pending.

## [0.3.0-alpha.12] — 2026-12-25 — Close celestial visibility

- Fix padded exterior culling that hid the Sun well before the guided approach point. Use fixed-radius angular ray projection near cube faces, avoiding scaled near-plane clipping. Original cube materials and lighting retained.
- Show atmospheric interior fallback when interpolated space observer is inside an atmospheric cube. Actual dimension entry remains server-owned; make orbit/entry labels clearer and hold near approached body if entry fails.
- Add deterministic close-body math tests covering solar arrival, safety boundary, six faces, parallel rays and corner hits. Alpha.11 CI passed (51854520249); alpha.12 compilation and client rendering verification pending.

## [0.3.0-alpha.11] — 2026-12-25 — Cinematic packet compilation fix

- Fix AstroNetwork.clearCue to use the five-field Transition record. Initial and reset state share an immutable empty cue.
- Alpha.10 CI (51854207034) passed resource validation, gravity/weather math and interior depth checks; Java compilation failed, server smoke and publication skipped.
- All alpha.9 content retained; no intended gameplay changes. Alpha.11 build and client verification pending.

## [0.3.0-alpha.10] — 2026-12-25 — Compilation fix

- Remove the extra closing brace in AstroFlight.tick after the guided auto-entry arrival branch. This caused cascading Java syntax errors in alpha.9.
- Preserve all cinematic, interior and guided arrival features; no intended gameplay changes.
- Alpha.9 CI (51853943892) passed resource validation and both math suites, but failed compilation; dedicated server smoke and publication were skipped. Alpha.10 compilation failed (51854207034) on the outdated Transition constructor; see alpha.11.

## [0.3.0-alpha.9] — 2026-12-25 — Cinematic Transit & Planet Interiors

- Enterable Sun plasma dimension, protected flight, extreme heat warning and emergency ascent, Sun-specific approach range and departure clearance. No solid solar surface.
- Dedicated layered cloud/plasma interior sky for Jupiter, Saturn, Uranus, Neptune and Sun, altitude-dependent palettes, moving directional noise fields, storm structures and subtle glow. Replaces old thin cloud sheets/self-body sky. Artistic approximation, not full physical volumetric rendering or heat distortion.
- Scripted third-person travel scene shows local player base skin in animated flight pose, a growing/receding cube body, moving stars and atmospheric layers. Rendered across natural launch/entry and vanilla receiving screen; fades to live gameplay when ready. Real loading logic retained, 60s fallback, movement input suppressed. Emergency shortcuts may bypass the scene. Does not use live camera, armor or cape rendering.
- Optional atlas arrival preference: hold in orbit (default) or automatically enter the destination after guided approach. Two custom keys preserved.
- Five new visit advancements; server smoke now includes Sun and independent depth-palette checks. Matching client/server network protocol v6 required.
- Alpha.8 CI passed (51851047897); owner reported weather improvement. Alpha.9 resource/math checks passed; compileJava failed (51853943892). See alpha.10.

## [0.3.0-alpha.8] — 2026-12-25 — Weather Rendering Polish

- Replace camera-facing ribbons with fixed world-aligned soft texture sections and continuous view-angle weights. No orientation flips from velocity projection onto camera plane.
- Original four-mask weather texture atlas with soft alpha, dedicated dust/plume/streak/crystal shapes, smaller near-field wisps, distance/fog fades and restrained glints. Keep event timing, performance caps and protection rules.
- Smooth giant-atmosphere cloud sheet densities, world-coordinate continuity, altitude fade and far-to-near ordering. No hard thresholded square cloud tiles.
- Keep existing item/block art, controls, audio, planet dimensions and server gameplay unchanged.
- Alpha.7 CI passed (51849871303); user reported camera-turn visual issue. Alpha.8 build checks include atlas dimensions, alpha variation and borders. Client rendering and shader-pack compatibility pending. Not true volumetric raymarching.

## [0.3.0-alpha.7] — 2026-12-25 — Weather and atlas polish

- Rock projectile gravity follows local planetary gravity, including zero gravity in space. Water rebound is gravity-aware and energy-losing; low-gravity rocks have longer bounded lifetimes.
- Replace vanilla weather particles with original world-space mesh effects: layered wind ribbons, plume wisps, methane streaks, frost crystals and stylized meteoroid/radiation traces. Respect particle settings and shelter.
- Smooth six-second event onset and clearing, gradual atmospheric haze/fog transitions and intensity-scaled outdoor exposure. Space event type alternates per full cycle.
- Atlas Options model-size slider (35–200%, session preference), smaller defaults based on compressed physical radius ratios, no orbital-distance changes, ring-aware selection, corner highlights and preserve zoom within system.
- Alpha.6 CI passed (51833200822), including dedicated-server startup and representative chunks. Alpha.7 adds independent math checks for gravity/rebound and event continuity, retains server smoke gate. Client visual and gameplay tests pending.
- Effects are stylized local visuals, not physically simulated weather/meteor impacts. Rock keeps vanilla projectile drag and bounded lifetime. Atlas uses schematic size, not exact real-world scale.

## [0.3.0-alpha.6] — 2026-12-25

### Fixed
- Supply the active weather event to all four vertices of the atmospheric haze quads. Three calls in SpaceDimensionEffects.java caused alpha.5 Java compilation to fail.
- No intended gameplay changes; dedicated-server startup and dimension smoke gate retained.

### Verification
- Alpha.5 resource validation passed (51832805234); compileJava failed, dedicated-server test skipped, no release published. Alpha.6 CI passed (51833200822), including dedicated-server smoke.

## [0.3.0-alpha.5] — 2026-12-25 — Atmospheric Exploration

### Added
- Full-window atlas with collapsible destination list and larger adaptive 3D models; atmospheric entry action for giants.
- Flight-only atmosphere dimensions for Jupiter, Saturn, Uranus and Neptune: layered cloud visuals, planetary haze, storms, pressure-layer warning and safe Core emergency ascent. Fly upward to depart. No invented solid surface.
- Natural approach detects the actual nearest inward-travelled-to body. Animated transition presentation replaces the rendering of vanilla's receiving-level screen while retaining loading logic, with post-load reveal.
- Craftable rock (one cobblestone yields four), native 16x16 sprite, server-owned projectile with shallow-angle water skipping, bounded bounces, splashes and existing sounds.
- Custom analytic impact crater density with bowls and raised rims on nine bodies, more distinct relief on Mars, Venus, Io, Europa, Enceladus and Titan. Existing chunks retained.
- Stronger storm particles, directional wind presentation, sky haze and reduced visibility.
- Separate local empty-space player sectors, allocated server-side at entry and rejoin, preserving astronomical coordinates; local rebases keep players within their own sectors.
- Dedicated Forge server startup and representative dimension chunk smoke test in CI.

### Limitations
- Loading is masked, not removed; animation is a transition screen, not a full camera cutscene. Gas giant cloud/pressure layers are simplified, no physical deep interior. Rock skips depend on angle/speed; no new generated audio.
- Crater placement is body-salted rather than world-seed-specific; original terrain varies with seed. Not actual mapped planetary topography. Old/new chunk seams possible.
- Space sectors prevent unrelated players sharing the same local collision space but do not enable shared-flight rendezvous, persistent stations or astronomical entity replication. Two-client tests pending. Normal surface multiplayer unchanged.

### Verification
- Alpha.4 CI passed (51824103606). Alpha.5 resource validation passed, compilation failed (51832805234); server smoke skipped. See alpha.6.

## [0.3.0-alpha.4] — 2026-12-25 — Living Solar System

### Added
- Shared square equatorial ring geometry for Jupiter, Saturn, Uranus, Neptune; parent rings rendered in surface skies via existing shared celestial renderer when visible.
- Shaded three-dimensional cube atlas models with actual simulated orientations/positions, sampled elliptical paths, square rings and schematic asteroid belt. Compact three-level expedition risk icons and hover explanations.
- Planet-specific event profiles and deterministic event windows: Mars dust storms, Venus dense cloud haze, Titan methane showers, Io volcanic plume activity, ice/nitrogen plume effects, frost, impact activity and solar radiation alerts. Bounded particles, atmospheric fog and conditional HUD warnings.
- Sparse deterministic blocky asteroid encounter visuals within scaled main belt. Existing exposure system also applies in space; active outdoor events increase unshielded damage. Core continues to protect.
- Research and implementation roadmap for future physical phenomena.

### Limitations
- Square rings and event timing are artistic adaptations, not exact physical simulations. No landable ringed giant yet. Atlas glyph sizes intentionally exaggerated for readability. Asteroids are non-collidable/non-mineable visuals, not persistent structures; no direct belt travel button. Weather and plume effects are initial local visuals, not actual precipitation fluids, craters, volcanic vents, or erupting terrain. No new controls or generated audio. Existing worlds/scales unchanged.
- Alpha.3 CI passed (51820395392). Alpha.4 CI passed (51824103606); runtime verification pending.

## [0.3.0-alpha.3] — 2026-12-25 — Expanded Exploration

### Added
- Nine new landable moons: Phobos, Deimos, Io, Europa, Ganymede, Callisto, Titan, Enceladus and Triton, plus Pluto. Approximate parent-relative orbits, cube models, illumination, gravity, surface dimensions, two regional biomes each, landing and departure, 20 dedicated materials with clustered original 16x16 textures and ten visit advancements.
- Shared celestial lookup and swept approach checks include all added bodies. Source data based on JPL satellite physical/mean orbital parameters; new satellite distances 75% actual for cube clearance; Pluto 10% solar orbit scale, synthetic phases.
- Vanilla-style inventory-like atlas panel, paged destinations, selectable orbit projection, automatic parent-system view for moons, contextual Travel/Land, Set target/Cancel and optional speed/minimap options.
- More regional biome variety and terrain relief on existing Moon, Mercury, Venus, Mars. Preserve existing chunks and IDs; new-generation boundaries may have seams.

### Changed
- Reduce custom registered keybinds from eight to two: B atlas, V manual cosmic flight/cancel. Normal Minecraft movement remains. Former shortcuts moved into atlas options/actions.
- HUD now compact, optional minimap hidden by default, no constant steering numbers or full controls panel. Surface HUD shows warning only when unprotected; launch altitude only while flying. Map preference lasts for client session.
- Existing sourced audio remains; new worlds reuse recorded Core telemetry and Titan uses atmospheric fallback. No generated audio. Protocol v5; update both client and server.

### Limitations
- First expansion milestone, not completed 0.5 roadmap: asteroid belt mining, gas/ice giant atmospheres, true impact craters, methane lakes, volcanic activity, geysers and subsurface oceans deferred. New biomes are noise regions, not physically simulated geology. Existing coordinate isolation and reference-face limitations remain.

### Verification
- Alpha.2 CI passed (51817170204), owner reports markedly improved experience. Alpha.3 CI passed (51820395392); gameplay pending.

## [0.3.0-alpha.2] — 2026-12-25

### Fixed
- Close the client logout event handler in AstroControls.java correctly. Alpha.1 failed Java parsing at line 72; recorded audio and resource validation passed.
- No intended gameplay or asset changes.

### Verification
- Alpha.1 CI failed (51816813350); alpha.2 CI passed (51817170204), owner reports improved gameplay.

## [0.3.0-alpha.1] — 2026-12-25 — Seamless exploration milestone 1

### Added
- Natural surface launch above Y344 while climbing with Core flight, departure in nearby reference orbit with transformed camera direction, server-owned transition timing and fading visual cue.
- Intentional descent by manual cosmic flight toward selected solid body, short fade and moving-body hold during entry. G parks in orbit, V+W or L lands. Existing emergency return and sneak-use shortcuts retained.
- Remember previous safe planetary departure sites; Earth airborne departure resolves to nearby safe ground. Removed forced landing on Earth flyby.
- Interactive Solar System atlas with rotating/zoomable logarithmic projection of actual 3D body positions, click/list selection, distance, landing availability and direct guided Travel button.
- Bounded one-waypoint route detour attempt and continued swept safety checks. Small local third-person vanilla energy particles.
- Soul Core and titanium ingot redrawn with explicit 16x16 pixel grids and restricted vanilla-style palettes. Art source and contributor rules documented.

### Limitations
- Actual dimension loading is not eliminated. Single reference landing region per world, no six-face geographic traversal. Detours cannot guarantee routes around moving/multiple bodies; still stop safely. New terrain generation, custom flight poses, fully isolated multiplayer coordinates and stations not included in this first milestone. No changes to existing terrain or orbital scale. Client/server must match protocol v4.

### Verification
- Foundation alpha.2 build passed (51814496461), all three recorded audio files included. Alpha.1 resource validation passed but compilation failed (51816813350) due to a missing closing brace in AstroControls.java; no release published.

## [0.2.0-alpha.2] — 2026-12-25

### Fixed
- Explicitly install FFmpeg in CI before converting sourced recordings.
- Preserve the original Cassini Ogg Vorbis file without re-encoding. Voyager and Mars wind remain format-converted recordings, not synthesized audio.
- No gameplay changes. Alpha.1 release remains intact.

### Verification
- Alpha.1 build and structural resource validation passed (51814235639); audio fetch checksums passed but conversion was unavailable, so it used vanilla fallback sounds. Alpha.2 CI passed (51814496461); all three recordings packaged, four surface definitions and 21 textures validated. Gameplay pending.

## [0.2.0-alpha.1] — 2026-12-25 — Foundation

### Added
- Mercury, Venus and Mars landing dimensions; shared surface registry, distinctive noise terrain, atmospheres, surface views and player gravity. Existing lunar dimension retained.
- 20 new blocks (five for each new planet, lunar ilmenite ore and four construction/storage/light blocks), titanium ingot, custom pixel textures, mining tags, loot, ore generation, smelting/blasting and building recipes.
- Craftable Soul Core, non-operator travel, sneak-use departure/return, environmental shield with exposure warning and damage when unprotected, emergency Earth return from any supported surface.
- B destination atlas for all celestial bodies, eight exploration/crafting advancements, surface environment HUD.
- Recorded-audio fetch and conversion with pinned checksums: NASA Voyager, Cassini and Perseverance Mars wind; provenance in docs/audio-credits.md. Crossfaded ambience and existing Minecraft travel cues. No generated audio; fallback uses existing game sounds if source unavailable.
- Structural JSON/texture/worldgen reference validation before CI build.

### Changed
- Shared landing searches nearby terrain instead of requiring one exact block; all supported surfaces depart into their own vicinity. Existing compressed orbits and smooth flight retained.
- Newly generated lunar chunks contain ilmenite; existing chunks and old block IDs preserved.
- Habitat blocks are construction materials, not pressurized rooms. Atmospheric haze and terrain lighting are simplified; gas/ice giants remain flyby only. No claim of multiplayer isolation, complete planetary simulation or seamless loading.

### Verification
- Alpha.11 compiled successfully (51424936030); performance not yet confirmed. Foundation alpha.1 CI passed (51814235639), including 21 textures and four surface definitions. Original recordings were fetched, but FFmpeg was missing; existing game sounds packaged instead. Gameplay pending.

## [0.1.0-alpha.11] — 2026-12-23

### Changed
- Orbital distances: all planet–Sun distances compressed 10x and Earth–Moon distance compressed 4x. Body sizes, metre/block rule, orbital periods, inclinations and eccentricities preserved.
- Guided flight uses smooth acceleration/deceleration with moving destination tracking and distance-based trip duration; manual cosmic movement ramps and brakes instead of abruptly changing displacement.
- Server tick sequence and celestial time travel with snapshots; client uses buffered time-based interpolation shared by sky and navigation, including parked arrival frames.
- Retuned Sun/Moon surface sky sizes and minimap scale; distances use actual in-game km or million km.
- Cached Earth cloud material and reduced per-frame geometry/noise cost to target frame-time spikes. Cloud drift is temporarily static.
- Migration: old unversioned astronomical offsets reset to the Earth observation point; no planetary terrain, items or saved return coordinates removed.

### Verification
- Alpha.10 CI passed (51422821847); owner reports slow/jittery travel. Alpha.11 build passed (51424936030); runtime performance not confirmed. Existing straight-route obstruction stop, Moon/Earth landing and local flight remain.

## [0.1.0-alpha.10] — 2026-12-23

### Fixed
- Guided arrival now holds relative to the destination's moving and rotating frame instead of leaving the player behind as the Moon/planet moves. Lunar departure also holds near the Moon until G or V resumes travel. Session hold clears on logout; astronomical position persists.
- Separate version so alpha.9 build/release is never overwritten.

### Verification
- Alpha.10 CI passed (51422821847); owner requested improved travel speed and smoothness.

## [0.1.0-alpha.9] — 2026-12-23

### Added
- Guided flight to selected celestial body (G), tracking camera, distance-dependent approach/braking, obstruction stop, manual cancel and explicit landing (L).
- Moon dimension with deterministic rocky noise terrain, dedicated lunar biome, reduced player gravity, near-side Earth/Sun sky, no natural mob spawns.
- Seven lunar blocks: regolith, dust, stone, basalt, breccia, polished stone and bricks; original pixel textures, loot, tags and building recipes.
- Space, lunar and cosmic flight ambience using existing Minecraft sounds as non-diegetic audio.

### Changed
- Removed Viltrumite Flight bundled dependency; native Core entitlement and assisted space controller. Local surface flight uses vanilla collision transport.
- Moon landing within 350 km, safe fixed landing site, /spacesoul space departs into lunar vicinity; Earth return remains available.
- Interpolated cosmic render offset, existing actual distances preserved.

### Limitations
- Moon is a single reference surface, not six mapped cube faces; terrain is noise hills/basins, not physical impact crater simulation. Fixed terrain daylight, no lunar ore or survival system yet.
- Guided travel stops if obstructed; no route around other bodies. Other planets are not landable. Multiplayer coordinate isolation remains incomplete.

### Verification
- Alpha.8 owner reports cosmic flight improved. Alpha.9 source prepared; CI and in-game startup, world generation, landing, audio and flight pending.

## [0.1.0-alpha.8] — 2026-12-23

### Added
- Soul Core cosmic flight: server-owned astronomical position, seven selectable speed gears, camera-directed thrust, input timeout, persistent offset and local coordinate rebasing.
- Swept celestial approach safety bounds, offset-aware space rendering, targeting and Earth landing.
- Solar System navigation HUD with local linear and full-system logarithmic views, position marker, selected target, 3D cube-surface distance, steering guidance, actual speed and gear.
- V toggle, W thrust, [ and ] speed, N target (Shift previous), M map cycle.

### Changed
- Retain Viltrumite Flight for local movement. No physical rescaling of planets or distances.
- Look commands now use astronomical position and select the HUD destination.

### Limitations
- Per-player offsets are an empty-space prototype; multiplayer entity/structure coordinate isolation and interpolation are not yet implemented. Celestial swept bounds approximate moving-body collision. Non-Earth landing remains deferred. FTL speeds are fictional.

### Verification
- Alpha.7 compiled (51411763672); owner confirmed movement. Alpha.8 owner reports cosmic flight improved.

## [0.1.0-alpha.7] — 2026-12-23

### Added
- Soul Core, an original epic cosmic crystal item with a pixel-art icon; carry in inventory to unlock Survival flight. Creative tools tab and /give @s spacesoul:soul_core.
- Viltrumite Flight 1.7.0 Forge, bundled intact via Jar-in-Jar with owner-stated reuse permission. Uses the library's hover, cruise, sonic flight, animations and controls.
- Provisional local speed caps 9 (surface) and 18 (space) for core carriers; server-owned inventory entitlement and ability cleanup.
- CI verifies the nested flight JAR and item assets; old input controller removed.

### Changed
- Space entry auto-starts hover for eligible players, requires Soul Core in Survival; creative/spectator testing still supported. Safe return attempted if core lost in space.
- Takeoff terrain damage disabled in memory while server runs.
- No Viltrumite Core combat content, no extra crafting/progression, no new celestial changes or astronomical travel system.

### Verification
- Alpha.6 CI passed (51408867764). Alpha.7 CI passed (51411763672); owner confirmed movement in space, but visual progress was too slow.

## [0.1.0-alpha.6] — 2026-12-23

### Added
- All eight major planets in shared astronomical catalogue: Mercury, Venus, Earth, Mars, Jupiter, Saturn, Uranus and Neptune.
- NASA/JPL approximate orbital elements and secular rates (J2000 reference); mean radii, sidereal rotation periods, approximate axis tilts and original procedural materials. Saturn ring mesh for resolved views.
- Distance-sorted planetary rendering with unresolved light-point representation. Mercury, Venus, Mars, Jupiter and Saturn are eligible to appear from Earth around twilight/night, without giant artificial disks.
- Extended /spacesoul look to Sun, Moon and all planets; surface altitude and lunar illumination reporting.

### Fixed
- Adjusted initial lunar orbital phase so day-zero midnight provides a useful visible Moon test. Moon is still not always above the horizon at midnight.
- Surface Moon uses phase-based opacity with bright lunar radiance, addressing a possible dark crescent/streak reported in alpha.5. Visual confirmation pending.

### Limitations
- Approximate planetary ephemeris, synthetic lunar epoch, flat reference observer, existing 8x Sun/Moon sky-only magnification. Not a live astronomical ephemeris.
- New planets are rendered and simulated, not yet reachable or landable; no other moons or dwarf planets, no physical ring simulation or full eclipse calculation. Flight unchanged.

### Verification
- Alpha.5 replacement CI passed (51403634824); owner reported midnight Moon and daytime streak issues. Alpha.6 build passed (51408867764); gameplay pending.

## [0.1.0-alpha.5] — 2026-12-23

### Added
- Metre-based astronomical coordinates (one block edge = one metre), Earth 12,742,000 m wide, Moon 3,474,800 m, Sun 1,391,400,000 m.
- Elliptical heliocentric Earth orbit (365.25636 days), Earth rotation (23.9345 hours sidereal), 23.44-degree tilt, elliptical lunar orbit (27.321661 days) with 5.145-degree inclination, tidally facing lunar mesh.
- Rotating Earth surface, cloud shell and landing bounds; dynamic sunlight and lunar phases from shared orbital model.
- Surface-only 8x visual Sun/Moon magnification and brighter lit faces; both may appear during daytime where geometry permits. Operator /spacesoul look earth, moon, sun for testing.

### Changed
- Earth-following local coordinate frame avoids moving Minecraft chunks across heliocentric distances; distant bodies use camera-relative rendering. Earth entry remains at local origin, outside the maximum rotating cube extent.
- Space-only void damage protection removes old low-altitude teleport; extreme height guard remains.
- Flight, Overworld lighting mechanics and return behavior otherwise retained.
- No actual deep-space rebase, Moon landing, exact ephemeris, seasonal gameplay lighting or geographic landing mapping. Surface magnification is deliberately non-physical.

### Fixed
- Resolved a duplicate local variable name in EarthRenderer that prevented alpha.5 compilation.

### Verification
- Initial alpha.5 CI failed (run 51403026151) on the duplicate variable; replacement CI passed (51403634824); owner reported Moon visibility and daytime artifact issues. Alpha.4 CI passed and owner screenshots showed tiny Sun/Moon and Earth visuals.

## [0.1.0-alpha.4] — 2026-12-23

### Added
- Shared Sun and Moon model with real relative diameters and mean distances converted using the existing Earth test scale.
- Cubic glowing Sun, cratered cubic Moon, circular inclined lunar orbit and sunlight-based lunar phases.
- New Overworld sky rendering with the same 3D Sun and Moon, day/night atmospheric gradient and stars at night. Normal cloud, weather, terrain fog and lightmap behavior retained.

### Changed
- Earth lighting points toward the shared Sun; space bodies rendered back-to-front.
- Owner reports alpha.3 visuals look good and flying works but feels awkward. Flight unchanged in this release.
- Sun and Moon are rendered models, not yet landable worlds. No exact ephemeris, eclipses or final astronomical scale; cubical viewing angles differ from real spherical bodies.

### Verification
- CI passed ([run 51400301298](https://github.com/Cyberspectraa/SpaceSoul/actions/runs/51400301298)); owner screenshots confirm rendering but bodies appear too small. Other compatibility unverified.

## [0.1.0-alpha.3] — 2026-12-23

### Added
- Dedicated space dimension effects and original 360-degree galaxy skybox with dark background, blue/violet dust band, thousands of varied stable stars and GPU-cached geometry.
- Higher-detail cubic Earth with continuous 3D surface fields, coastal water, varying land colors, polar ice, directional day/night shading, subtle night lights, blue atmosphere shells, separate moving pixel cloud layer and distance-dependent surface detail.
- Space-only fog and weather overrides; suppress vanilla sun, moon, clouds, horizon and precipitation.

### Changed
- Visual architecture inspired by owner-supplied Cosmic Horizons, without importing its code, textures, shaders or dependencies.
- Flight, commands, landing threshold and temporary Earth scale remain unchanged.

### Verification
- CI succeeded ([run 51398749826](https://github.com/Cyberspectraa/SpaceSoul/actions/runs/51398749826)). Owner reports visuals look good and flight works but is awkward; full regression checklist not recorded.

## [Unreleased] — documentation

- Recorded owner-supplied Cosmic Horizons visual reference, inspected resources, license metadata and recommended rendering approach. No gameplay code or external assets changed.

## [0.1.0-alpha.2] — 2026-12-23

### Added
- Space-only inertial movement: W/A/S/D thrust, forward/back along look direction, Space/Shift vertical thrust, Ctrl boost, configurable X brake. Momentum persists when input is released.
- First cubic home planet, Earth, visible at a fixed position in space with original pixel-style ocean, land and polar colors.
- Server-side proximity landing: flying into Earth's approach zone returns the player to the existing Overworld, using the safe saved Overworld departure point or safe spawn fallback.

### Changed
- Space entry faces Earth; the previous return command remains available.
- Earth geometry and landing bounds are shared, with client-only rendering and input code.
- The Earth cube is a temporary 128-block testing model, not a permanent size or an approved scale ratio. Visual terrain is stylized, not a map of Overworld chunks.
- Existing vanilla sky, flight transport and vertical void guard are retained. Dedicated custom network authority, actual face-coordinate landing, custom sky and procedural planets are deferred.

### Verification
- CI succeeded ([run 51396601612](https://github.com/Cyberspectraa/SpaceSoul/actions/runs/51396601612)); full owner gameplay checklist not recorded.

## [0.1.0-alpha.1] — 2026-12-23

### Added
- Persistent project context and contributor rules in AGENTS.md.
- Initial README with the project vision and intended beginner-friendly testing workflow.

### Changed
- Recorded the owner's long-term requirement for procedurally generated, physically approachable planets with individual explorable surfaces and accurate sizing. Planet scale and implementation remain undecided.

- Confirmed cube-shaped planets as a design requirement, replacing the spherical rendering proposal. Six-face exploration and local gravity are recommendations, not implemented features.

### Initial implementation
- Forge 47.4.10, Java 17, Gradle 8.10 build based on the owner's Season2-Core setup.
- Empty `spacesoul:space` dimension with placeholder fixed-night vanilla sky.
- Operator-only `/spacesoul space` and `/spacesoul return` commands.
- Temporary vanilla-style flight in space, prior flight ability restoration, and a void-height rescue guard.
- Automated JAR packaging, checksums, Actions artifacts and versioned GitHub prereleases.

### Deferred
- Custom zero-gravity/inertia, space rendering, cubic planets, surface generation and seamless transitions.
- Rockets and survival space systems.

### Verification
- CI build and JAR packaging passed ([run 51394106242](https://github.com/Cyberspectraa/SpaceSoul/actions/runs/51394106242)); [v0.1.0-alpha.1](https://github.com/Cyberspectraa/SpaceSoul/releases/tag/v0.1.0-alpha.1) published.
- Owner reported all initial in-game checks working, including teleportation, flight, void protection, safe return and removal of temporary flight on return.
- First owner-tested baseline established. Dedicated server, relogging, mod compatibility and further edge cases remain unverified.
