# Rebuild requirements register — first foundation pass
2026-12-29. Owner authorized beginning a practical revamp. Existing explicit owner decisions are requirements; proposed technical defaults are not irrevocable. Main/alpha.32 is preserved. Rebuild branch only. Use fresh test worlds, not live saves, until migration is tested.
 
| ID | Requirement | Status | Acceptance |
|---|---|---|---|
| CORE-01 | Minecraft 1.20.1 Forge/Java 17, cubic planets and metre blocks | Approved, carried forward | build on existing loader; scale consistent |
| CORE-02 | Physically approachable explorable worlds, Solar System first | Approved | Earth–Moon approach/departure; no automatic encounter teleport |
| CORE-03 | Shared systems, logical functionality, no unapproved scope or aesthetic changes | Approved direction | explicit requirements, tests and owner review |
| SHIP-01 | Swift small/fast scout, Nomad medium/slow utility/cargo; modular practical ships | Approved; [ship classes](ship-classes.md), exact balance open | shared flight and interaction; Swift meaningfully faster, Nomad useful cargo/cabin; neither obsolete |
| SHIP-02 | Storage accessible on land and in flight | Approved | all three lockers accessible landed and guided, save/transfer items |
| SHIP-03 | Correct actual seating, physical boarding, walking cabin | Approved | camera and body fit; no teleport through hull |
| SHIP-04 | Ship bed binds respawn to current ship | Approved, not implemented | death/rejoin/restart/current position/safe fallback |
| SHIP-05 | Life support and personal Atmosphere Disc, no consumable oxygen refill | Approved | sealed protection vs EVA/heat; no hidden bypass |
| NET-01 | Multiplayer reliability and persistence | Approved | independent ships; simultaneous transitions; no duplication |
| ART-01 | Native font, consistent pixel art, real source models, restrained retro terminals | Approved direction | in-game samples and owner review; no generated final art |
| ART-02 | Fix clipping/z-fighting, simplify hull colours using actual game references | Approved direction, palette open | model inspection and in-game acceptance |
| ART-03 | Physical CRT-inspired ship displays with a shared restrained retro-terminal style | Approved direction; exact palette and samples pending review | readable native text, recessed screen and bezel, subtle scanlines, no distracting flicker or glow, actual live readouts on both hulls and service terminals |
| ART-04 | Cockpit must balance forward/outside visibility and readable physical screens | Owner-requested goal; [layout proposal](cockpit-layout.md) pending approval | actual seated eye view, clear central sightline and landing tests, all three displays visible/readable at normal FOV or small glance, no forced FOV or clipping |
| ART-05 | Swift Hull Revision 2 (Volume Study, 9.49 × 5.90 × 3.28 m) is the approved blockout; CRT cockpit R3 and Nomad CRT R2 are approved visual baselines | Approved shapes, final textures and game integration pending | retain proportions and pilot fit, actual source/export, full clearance and in-game checks |
| ART-06 | Pilot visibly grips and operates physical ship controls; meaningful animations across interactive systems | Approved; [presentation standard](animation-effects-audio.md) | actual animated grip contact, correct seated pose/free-look, third/first-person and multiplayer/reset tests; moving assemblies use actual state |
| ART-07 | Original custom particles and smooth environmental/ship/equipment feedback | Approved direction; performance budgets pending | event-aligned effects, atmosphere/vacuum differences, bounded rates and distance, respect particle settings and cleanup |
| ART-08 | Immersive custom sound effects based on real recordings, no generated audio | Approved; sources pending | verified redistribution rights/checksums, actual state-driven loops, vacuum/cabin distinction, volume and multiplayer tests |
| ART-09 | Beds, chests and comparable cabin furniture retain native Minecraft dimensions; hulls fit furniture/player rather than scaling them down | Approved | 1×2 bed, native chest model sizes and block footprints; full opening/interaction clearance, actual player fit and functional storage/respawn tests |
| ART-10 | Nomad Hull Revision 2 repaired sealed volume study (13.37 × 6.26 × 3.57 m) is approved visual baseline; both hull shapes preserved through finishing | Approved shapes; shared material study 01 pending approval | source geometry unchanged except justified functional repairs, native-size furniture, original UV textures, actual pose/collision and multiplayer tests |
| SCOPE-01 | Existing exploration roadmap, NPCs, communications, fleets | Approved long-term | retain scope; stage after first playable slice |
 
## Implementation sequence and first pass
Rebuild.1 uses alpha.32 as a reference implementation, not a ground-up deletion. First replace separate seat/locker/bunk/service ray checks with one nearest-hit policy, common owner/world/landed-or-cabin access, bounds from actual approved geometry. Fix strict private-frame anchor identification, reject rounded arbitrary local positions. Tests exercise each fixture, access restrictions and every reserved frame slot. Existing features remain present until a replacement is implemented and verified; no claim of completed architecture rewrite. This pass does not fix actual seated pose, ship bed respawn, model overlap or client picking through terrain. Landed access is improved at the server policy level but must be tested in the real game. All older tests retained.
 
Next: vessel identity and durable ship-owned coordinate/route/crew state, transactional transfers, stable ship bed binding and safe spawn resolution; correct seat using model/vanilla pose tests; texture overlap and retro terminal samples using real game references. Keep cargo 54/9 slots for compatibility, not permanently fixed balance. No new recipes, fuel, mechanics or palette decisions in this pass. Exact simulation distances, flight progression, spawn fallback specifics, offline behavior, visual palette and save migration remain owner-review items. Do not revive retired asteroid/comet destinations. No new model assets authored.

## Rebuild.2 integration pass
See [integration and test plan](rebuild-integration.md). Approved visual assets imported with matching model-derived fit and initial runtime effects. Acceptance remains pending for ART-05/10, SHIP-02/03/04, ART-06–08 and NET-01. Native model import unavailable, true bed respawn/hand IK/new recorded sound remain outstanding. Test fresh worlds only.
