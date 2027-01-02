# SpaceSoul

A Minecraft Java Edition 1.20.1 Forge mod focused on immersive space exploration and eventually seamless-feeling travel between space and planets.

The long-term vision includes procedurally generated, physically approachable cube-shaped planets with individual explorable surfaces and believable planetary sizing. Exact scale and technical implementation are still being designed.

## Rebuild branch — experimental
This branch starts the specification-first revamp. Read [requirements](docs/rebuild-requirements.md) and [blueprint](docs/rebuild-blueprint.md). First pass (0.5.0-rebuild.1) retains the reference mod and refactors cabin interactions/landed access and strict frame identity. Use fresh test worlds, matching client/server JARs. Existing alpha.32 remains on main; no save migration or release acceptance yet. Rebuild.1 CI uploads a test artifact only; rebuild.2-series publishes experimental prereleases after all checks.
 
## Rebuild.2 — first ship integration
Experimental [test plan](docs/rebuild-integration.md): approved Swift/Nomad R2 geometry, CRTs, refit cabin and boarding, two 27-slot Nomad chests, custom propulsion feedback. Use fresh worlds, matching protocol v27. Actual hand IK, ship bed respawn and new recorded sounds pending. Rebuild.2 compiled and passed dimension checks but failed an obsolete deck-height checkpoint; rebuild.2.1 corrects the server test coordinates. Full CI pending. Versioned experimental prerelease after passing build/server gates, main unaffected.

## Windows local development build

Use the same rebuild branch as CI; no duplicate development branch is required. Install a Java 17 **JDK** and Python 3.9+, with Git already available. FFmpeg is recommended for scientific recording conversion; the existing vanilla fallbacks remain if conversion or downloads fail. Gradle 8.10 is downloaded from the official distribution and checked against the official SHA-256, using the same Windows PowerShell download, extraction and launcher pattern as CyberLife. It uses the shared `%LOCALAPPDATA%\CyberMods\Gradle` cache and preflights `gradle --version` before audio preparation. The earlier failed SpaceSoul-only Gradle cache is not reused. No custom Java classpath or instrumentation changes; release CI is unchanged. First build requires internet for dependencies and recordings.

```powershell
cd "$HOME\CyberMods"
git clone --branch rebuild https://github.com/Cyberspectraa/SpaceSoul.git
cd SpaceSoul
.\build-local.bat
```

Subsequent builds:

```powershell
cd "$HOME\CyberMods\SpaceSoul"
git switch rebuild
git pull --ff-only origin rebuild
.\build-local.bat
```

The finished local JAR is always `dist-local\spacesoul.jar`. Each successful build replaces this file; official releases remain versioned. Add `--clean` if a full clean Gradle rebuild is needed. The helper restores the original audio source files after the build, does resource and active ship mesh checks, compiles/reobfuscates and verifies the packaged mixin map and assets. Do not run multiple local builds in the same checkout. It does not start a dedicated server or run every CI math gate; use fresh worlds, matching builds, and treat it as a local test only. Official release remains gated by full CI. Never copy multiple SpaceSoul JARs into a mods folder. Remove older version-named local JARs from your mods folder before using spacesoul.jar.

## Rebuild.2.2 — visual corrections
Owner confirmed the Windows local build works. This version targets overlapping hull faces, banked pilot pose, vanilla animated fire exhaust and real vanilla chest/bed rendering. Use the usual local build and fresh test world; new code needs gameplay verification. No new engine recordings or bed respawn yet. Install optional FFmpeg with `winget install --id Gyan.FFmpeg -e` and reopen PowerShell to enable conversion of existing scientific recordings.

## Rebuild.2.3 — propulsion and surface handling
Cold-start Swift 1.5s / Nomad 3s after boarding seals, hold Space; release to abort, warm relift, distinct handling and CRT feedback. Matching protocol 28. Local build runs the new launch policy test before compilation. Actual flight and multiplayer verification pending. No new engine recording or full 3D orientation yet.

## Rebuild.2.4 — directional surface flight and optional ship audio
Hold W and aim above/below the horizon well clear of terrain; Swift pitches up to 32°, Nomad 22°, automatically levels near terrain and on release. Space and sprint retain vertical control. Take-off unchanged. Full 3D space attitude remains pending.
For the three owner-supplied Pixabay MP3s, keep original filenames in Downloads or in `local-audio\` inside the checkout (ignored by Git). Install FFmpeg if needed (`winget install --id Gyan.FFmpeg -e`, reopen PowerShell). Normal build-local.bat imports and verifies the files automatically, prints Local ship audio packaged for each, restores source resources and outputs dist-local/spacesoul.jar. Missing files retain fallback. Public CI does not distribute these samples. See audio credits. Protocol 28, use matching JARs, test in fresh world.

## Rebuild.2.5 — landing flares
Use Swift S-2 Landing Flare or Nomad N-01 Landing Flare in Creative, right-click towards open level ground and stand well clear. New empty spacecraft descends from above when landing area is safe; blocks/players can interrupt arrival. Not existing-ship recall. [Deployment notes](docs/ship-deployment.md). Use matching protocol 29 JARs and fresh test world. Local/CI descent math test; Forge and gameplay retest pending.

## Rebuild.2.6 — fly-in dispatch
New Swift/Nomad flare icons, visible horizontal approach from a safe loaded corridor, hover alignment, gear extension and controlled landing. Vertical fallback if no horizontal approach is safe. Use usual build-local.bat and dist-local/spacesoul.jar, matching protocol 30; new gameplay retest pending. [Deployment notes](docs/ship-deployment.md).

## Rebuild.2.7 — louder engines and red flares
Short red stick-style flare icons for both ships and substantially louder engine/spool mix with extended imported sound range. Owner confirmed previous fly-in tests; arrival logic unchanged. Usual local build imports original audio files automatically, output dist-local/spacesoul.jar. Protocol 30 unchanged, volume and sprite retest pending.

## Rebuild.2.8 — collectible stones and natural altitude departure
Earth, Moon, Mercury, Mars, Europa, Titan and Io generate loose collectible rocks and pebbles in new chunks. Right-click with empty hand in Survival or break them, throw flat skipping stones low over water. For the exact supplied models, keep `hpc_rocksandpebbles.zip` in Downloads or `local-assets/` inside the checkout. The normal local build imports/recolours it automatically; missing pack uses original fallback geometry. Automatic space entry at Y344 on Earth (build ceiling +24), no extra key, Survival still needs a Soul Core. Fresh world, matching protocol 31. [Details and test scope](docs/surface-stones.md).

## Upcoming shared space and vessel identity
[Multiplayer design](docs/multiplayer.md): shared astronomical encounters, independent party ships, explicit crew and safe separation, physical vessel registration and names. Future [space leviathans](docs/space-leviathans.md): three unique immortal creatures roaming and escaping between galaxies. Requirements only; current runtime unchanged.

## Rebuild.2.9 — ship identity
Every Swift/Nomad gets a persistent per-save SS registration. Sit in your ship, press C, select Ship identity, enter up to 20 characters and Save name (blank restores class name). Owner-only. Swift nose plate and Nomad lower rear-right plate show registration/name, COMMS lists visible available vessels by identity. Matching protocol 32 JARs required. Local build as usual; actual visual and persistence testing pending. [Multiplayer notes](docs/multiplayer.md).

## Rebuild.2.10 — shared local space
When stopped in space, eligible pilots/astronauts join actual shared astronomical regions. Cruise off: use ordinary ship movement keys to manoeuvre locally. V still toggles long-distance cruise (private transit for now). Nearby same-region ships do not require party membership. Operator test command /spacesoul rendezvous <pilot> joins a stopped peer's region safely, retry when loaded. Existing /nomadcomms summon creates a temporary test patrol nearby. No seamless high-speed formation, cross-region visibility guarantee or new NPC routes yet. Matching protocol 33 JARs and fresh test world recommended; full Forge and multiplayer tests pending. [Details](docs/multiplayer.md).

## Rebuild.2.11 — cosmic traffic and human pilots
Cross-frame ship contacts use actual astronomical coordinates (up to 256m), with approved hull meshes and nearby occupied-region preference on stopping. This is a visual first slice: high-speed physical travel remains private. /nomadcomms summon now creates a human test pilot instead of a villager; C COMMS retains matching portrait. The local builder imports the pinned CyberNpc appearance archive automatically when available, otherwise original varied skins; no required extra mod. Protocol 34, fresh test world and matching JARs. [Multiplayer limitations](docs/multiplayer.md) and [human NPC details](docs/human-npcs.md). Leviathan concept only, no runtime creature yet.

## Rebuild.2.12 — human spacesuits and natural traffic
Owner-supplied spacesuit on human pilots, three subdued recolours, matching wide/slim UVs. Inherits .2.11.1 natural persistent Swift/Nomad traffic, local survey landings/departures, and more precise hull selection. Look in open loaded terrain or shared local space with mob spawning enabled; existing /nomadcomms summon remains useful for suit testing. No interplanetary NPC transit or physical shared high-speed cruise yet. Protocol 35, fresh test world recommended. Full compile and gameplay pending. [NPC details](docs/human-npcs.md).

## Rebuild.2.13 — independent pilots and ship camera
Natural pilots may leave their landed ship for 20–60s, explore nearby, occasionally skip a stone on Earth and return to the same vessel before takeoff. Local waypoint routes extend exploration; no interplanetary/offscreen simulation yet. F5 uses a longer collision-aware ship camera (Swift 14m, Nomad 22m) while seated; normal first person/walking unchanged. Nomad shared HOLD cabin dismount clears residual thrust and prevents region handoff during walking. Full Forge and gameplay verification pending; matching protocol 35.

## Rebuild.2.14 — atmospheric NPC journeys
Natural surface NPCs enter from high altitude, land away from players, explore and leave the planet for a saved offscreen journey to another supported solid surface. Operator /nomadcomms traffic shows pending destinations; arrivals require suitable loaded chunks. NPCs can seek Earth shore sites and visibly hold a stone before a safe throw. Nomad walking now requires settled shared HOLD for 12 ticks, not active guided travel. This is experimental; use a fresh test world or backup. Actual cross-dimension persistence and physical cosmic flight are not verified; matching protocol 35. [Details](docs/human-npcs.md).

## Rebuild.2.15 — test shared Sol
New opt-in spacesoul:sol_test dimension, real shared XYZ positions, static compressed 20-body layout. Back up worlds, preferably create a fresh Creative test save. Sit in a Swift/Nomad, run /spacesoul soltest as operator (repeat if chunks preparing). Existing B atlas, V cruise, movement controls and speed wheel. Guide/approach and land, subsequent altitude launches use same test dimension. /spacesoul return for Earth; /spacesoul legacyspace on surface restores old launch mode. /nomadcomms summon can spawn a real test ship nearby. Natural NPC traffic, orbits, surface-sky alignment and full multiplayer verification pending. Matching protocol 36. [Architecture and limitations](docs/shared-universe-coordinates.md).

## Rebuild.2.16 — shared Sol corrections
Owner confirmed ten of eleven initial shared Sol checks. A/D corrected, moving ships request a bounded chunk neighbourhood ahead, and guides wait for missing chunks rather than discard their route immediately. At a solid planet's 32m safety boundary, face it and keep holding forward for 0.6s to request entry; B > Land remains available within range. Natural departure faces outward. Gas-giant/Sun restrictions unchanged. Use a fresh or backed-up test world, matching protocol36. Actual round-trip and chunk performance need testing. [Details](docs/shared-universe-coordinates.md).

## Rebuild.2.17 — shared Sol is the default
Fly above the atmosphere as normal; new departures use the existing shared Sol dimension without a test command. Internal dimension ID remains spacesoul:sol_test to preserve saves. On a surface, operator /spacesoul legacyspace selects old space for future departures; /spacesoul soltest explicitly enters and restores shared Sol. Existing legacy-space entities are not relocated. Planet approach and departure are closer; low-gravity fall damage is reduced or eliminated near zero gravity. Natural NPC traffic and asteroid sites still need migration. Keep backups and matching protocol36 client/server JARs. Full gameplay and Forge verification pending.

## Planned Rebuild.2.18
[Atmosphere, Ship Living & Deep Space specification](docs/rebuild-2.18-spec.md): dedicated Atmosphere Disc equipment, supplied suit overlay and field animation, safe mobile Nomad bed binding, shared deep-space scaffold, and R10 Rift Serpent art study. Planning only; .2.17 remains the runtime version.

## Rebuild.2.18 — Atmosphere, Nomad bunk and Deep Space
Right-click an Atmosphere Disc to equip it, or use Atmosphere above the inventory (also Creative) to insert/remove it and choose primary/accent colours. Existing chest Discs migrate if the dedicated slot is empty. Nomad bunk binds your owned stationary ship; /spacesoul clearshipspawn clears it. Normal Minecraft spawn is fallback if unavailable. Operator /spacesoul deepspace from a stationary seated ship in Sol, retry if chunks preparing, then /spacesoul solreturn to its saved origin. Shared Sol remains default, no extra systems yet. Use fresh test world or backup; matching protocol37 client/server. Full Forge and gameplay verification pending. R10 model review is separate from gameplay.

## Rebuild.2.18.1 — Atmosphere Module hotfix
The existing Disc is now named Atmosphere Module with a rectangular regulator icon and no chest/back disc overlay. Use the compact A button beside inventory/creative inventory, H (rebindable), or sneak-use a held module to open equipment. The button hides when the screen is too narrow. Space transition lifecycle hardened and diagnostic log markers added; actual crash cause not confirmed without current logs. Back up and retest entering shared Sol first. Protocol37 unchanged; full Forge/gameplay pending.

## Rebuild.2.18.2 — build and equipment correction
Correct the keybinding validator for five controls, including H; renew the Atmosphere capability handle after Forge revives a player during dimension transfer without recreating its saved equipment. This addresses the supplied .2.18 crash and .2.18.1 validation failure. Rebuild normally; protocol37 unchanged. Retest repeated Sol departures/returns, module persistence and death before proceeding.

## Rebuild.2.18.3 — normal death and respawn
No emergency Earth return: dying uses your last valid vanilla spawn or bound Nomad bunk. Missing or unsafe bunk falls back to vanilla spawn; the ship itself never teleports because of death or missing equipment. Owned piloted Swift/Nomad can travel without a Soul Core, which remains personal flight equipment. Land on Earth by approaching it normally. The old /spacesoul return and sneak-use return instructions in historical test sections below are obsolete. Deep Space solreturn remains an intentional transit command, not a rescue. Atlas overview uses clearer schematic spacing and icons. Full Forge/gameplay verification pending; use backups.

## Active development queue
[Focused Sol roadmap and acceptance gates](docs/active-roadmap.md). Next: cockpit CRT navigation and remaining flight/respawn checks, then ship paint and persistent NPC liveries. Deep Space usability deferred. Planning only; .2.18.3 runtime unchanged.

## Rebuild.2.18.4 — cockpit CRT navigation
In first person while seated in your own Swift/Nomad in space, right-click the existing NAV display. B atlas removed; V still brakes/cancels. CRT SOL/local charts, 90-degree rotation, select target, press GUIDE or LAND twice to confirm. New commands require HOLD; cancel available during travel. Land only within range at a solid body. Protocol38 requires matching client/server builds. Deep Space remains deferred. No-Core travel and normal/ship bed spawn checks still pending. [Active roadmap](docs/active-roadmap.md).

## Acceptance update — 2027-01-02
CRT navigation accepted in both ships; six of eight .2.18.4 checks confirmed, no-Core planetary round trip and Earth Nomad bunk still unverified. Next design slice: ship paint and persistent NPC liveries. Automatic oxygen head-field visibility and portal-based Deep Space hyperjumps queued in [active roadmap](docs/active-roadmap.md). Documentation only.

## Rebuild.2.19 — ship personalisation
While seated in your own parked Swift/Nomad or in HOLD, open COMMS > Ship identity > Ship paint. Choose hull and accent colours, then Apply paint. Factory restores original textures. Paint is stored with the vessel; NPC ships receive stable colour schemes. Existing creative deployment flares create new empty hulls, not a recall. Matching protocol39 client/server, local spacesoul.jar. Full Forge and live verification pending; test backed-up world. [Active roadmap](docs/active-roadmap.md).

## Rebuild.2.19.1 — paint coverage
Both ships' missed exterior panels, lift-pod covers and Swift nacelle casings now use the primary hull colour. Existing saved colours automatically cover the expanded masks; no need to repaint. All eight .2.19 functional checks confirmed by owner, visual cleanup pending. Protocol39 unchanged.

## Rebuild.2.20 — natural shared Sol traffic
NPC ships now have persistent physical routes through shared Sol with real nearby hull/pilot entities, bounded offscreen progress, safe loaded surface arrivals and preserved identity/paint. Natural encounters are not guaranteed at any particular player location. The existing operator traffic diagnostic reports destinations, Sol coordinates and loaded/offscreen state. No permanent chunk forcing or Deep Space traffic. Protocol39 unchanged, test backed-up world. Full Forge and live transfer/reload testing pending.

## Current status

Current test version: 0.5.0-alpha.32 textured ships and cabin fittings (full CI passed, gameplay verification pending).

[Unified SpaceSoul design standard](docs/design-system.md) — mandatory shared visual language, palette, native Minecraft typography, spacing, pixel textures, physical models, animation, audio and review checklist for future work.

## Development roadmap

[Fleets and capital carriers](docs/fleet-carriers.md) — long-term intergalactic mobile bases, NPC/player crews, hangar docking and deployment; no planetary landing or normal manual carrier flight. Planned, not implemented.

[Ship roles and walkable interiors](docs/ship-interiors.md) — owner direction: cargo-focused Nomad, ship-owned flight and persistent cargo, walkable cabin during guided travel, distinct hull roles and modular refit. Planned, not implemented.

[Owner-approved feature roadmap](docs/feature-roadmap.md) — 43 planned features across planetary visuals, geology, science, procedural worlds and extraterrestrial life. See [universe architecture](docs/universe-roadmap.md) for technical background. Planned features are not claims of implemented gameplay.

Technical inspiration: [Lanterns Space reference review](docs/lanterns-space-reference.md) and [gameplay footage review](docs/lanterns-video-reference.md) (space and planetary systems only; no external code/assets imported).

[Modular spacecraft design proposal](docs/modular-spacecraft.md) — newly approved transport direction; detailed design is under review.

## Editable model sources

New custom non-cube 3D models are authored in Blockbench or Blender and supplied as editable Blockbench projects under [art/models](art/models/README.md). Blender source is retained when used. Model handoffs include links to the source and required textures.

## Alpha.32 — textured workshop test

Use matching client/server protocol v25. Both hulls now use the exact approved pixel UV atlases, original dimensions and flight behaviour. Inspect panels and screens from inside and outside, all three Nomad 18-slot lockers and independent opening lids, and test cargo across travel. Right-click the bunk in parked/HOLD to rest (clears insomnia, heals one heart, hunger cost, 30s cooldown; no actual sleep or spawn setting yet). Right-click life-support cabinet for status; only the owner seated or explicitly associated and inside sealed space cabin is protected, still carry an Atmosphere Disc outside and avoid solar heat. No oxygen consumable added. Check animations and collision, relog, nearby multiplayer, client FPS. Alpha.31 passed all automated tests; alpha.32 pending.

## Alpha.30 — Nomad Blockline R2 test

Back up the world and use matching client/server JARs (protocol v24). Park old Nomads in a clear area before updating; the same entity and inventory now use the 11.75 x 5.82 x 4.13m approved model. Check roof shoulders, mounted controls, seat and all three live cockpit screens. Check the 111.5-degree rear ramp and four gear/lift animations, fixed rear exhaust, first/third-person fit. Walk the new deck in HOLD and guided flight, open all three 18-slot lockers, re-seat, save/rejoin, land and confirm cargo. Repeat on a saved Nomad and with another player nearby. No new ship or sleep/equipment behaviour. Alpha.29's cross-ship screen and nearby multiplayer checks remain outstanding.

## Alpha.29 — shared effects and Nomad cabin test

Back up the world and use matching client/server JARs (protocol v23). On both ships test ignition, fire exhaust, speed streak fade, dashboard scanlines/COMMS and F5 forward seated body while looking freely. Speed streaks begin above 24m/s on surfaces or 1Mm/s in space; particle settings limit density.

On the Nomad, enter via rear ramp and right-click each of three port lockers (18 slots each, owner only). Store different items, verify separate inventory, save/rejoin and land with cargo. In space wait for arrival sync, engage HOLD or start a guide, then sneak once with the hull level. Walk in the actual cabin, open lockers and return to the pilot seat (right-click). Guide continues using the ship's seat reference, not walking movement; V cancels guide, arrival remains HOLD when unseated. Do not expect full pitch/roll or passengers walking during manual flight, automatic landing unseated, or offline guide progression; rejoin returns to HOLD. Bunk visual only, atmosphere disc still required. Test with another nearby ship and frame handoff, monitor for rubber-banding and report full host/client logs. This is an experimental single-owner slice, not completed multiplayer moving-frame navigation.

## Alpha.28 — Swift Blockline test

Same Swift S-2 item/entity and cargo; the approved 8.50 x 5.88 x 2.88m Blockline geometry replaces R2. Back up worlds and use matching client/server protocol v22. Deploy on flat ground with clear space above the canopy. Wait for the 70-degree opening, jump onto the side foothold and click the seat. Verify canopy closes before lift, four lift jets turn without clipping, three legs retract and extend, twin rear drives emit forward-thrust plumes, and the lower cockpit camera and three clickable screens fit. Verify cargo and existing saved ships, manual/HOLD/guide and planet transfers. Nomad unchanged. No new recipe or moving cabin. Source and animation math checked by CI; actual player fit and multiplayer need gameplay tests.

## Alpha.27 — Swift S-2 scout test

Creative equipment tab: place Swift S-2 on a clear flat area (7 x 10 blocks plus clearance). Wait for its rear-hinged canopy to open, climb/jump onto a side foothold, look at the pilot seat and right-click. The canopy closes before lift. Use the same Space lift, sprint descend, scroll speed, B atlas, V cruise, R optional mouse helm, C communications. Right-click the small cockpit panels while stationary; right screen opens flight control and 9-slot cargo menu. Empty cargo before packing the ship. Swift is single-seat, faster manual flight than Nomad; guide durations still shared. Test cargo save/reload and planetary transfer, actual boarding clearance and thruster animation. Both clients/server need protocol v21. No new Nomad interior or survival recipe yet.

## Alpha.26 — multiplayer stability test

Back up the world. Install the same JAR on both clients and the host/server. Check Controls: exactly one each of Atlas (B), Cosmic flight (V), Ship communications (C), Mouse steering (R); key IDs preserved. Test one launch from Earth, then simultaneous separate Nomad launches. A brief "Preparing space sector..." message while the destination loads is expected; the pilot stays in the original dimension until ready and launch can cancel. Test cosmic departure from a nearby NPC, re-log in space, return to a planet, and COMMS. A new sector may pause travel while loading. No new protocol. If freezing/crashing continues, save the affected run's complete logs/latest.log before relaunching, plus any crash-reports file and host log; startup-only logs cannot identify the failure. Test lower render distance and compare a dedicated-server session without Essential if practical. Actual two-client/Essential testing pending.

## Alpha.25 — mouse helm test

In space, use V to enable manual cruise. Press R (rebindable) to toggle mouse steering, or right-click the right flight screen in HOLD and change Mouse steering before enabling cruise. Default is OFF; preference lasts for the client session. With ON, moving the mouse rotates the Nomad's yaw and pitch without thrust; W/S move along the hull direction, A/D strafe, jump/sprint translate vertically, wheel selects speed. Aim assist is disabled in mouse mode. V cancels cruise; HOLD and guided travel retain free-look, pitch levels, planetary VTOL remains unchanged. Test steep pitch in first and third person, panel clicks after HOLD, exhaust alignment, toggle OFF, autopilot and simultaneous launches. Third-person pilot pose is still upright; this is not a full six-axis attitude system. Matching client/server protocol v20 required. Alpha.24 compiler error corrected in this build; no actual client tests yet.

## Alpha.24 — simultaneous launch test

Back up the world. Install matching JARs on the server and both clients. Two players board separate Nomads on the same planet, ascend past the launch boundary as close together as possible, and verify each arrives aboard the original ship. Repeat from Earth and the Moon, vary who crosses first, then test return/entry. Check both first-person cockpit controls and F5, verify no swapped or duplicated ships, and confirm the original ship remains on the planet if launch is rejected. A short three-second seat synchronization window may block new travel commands; it does not require another key. Report whether the missing ship is visible in third person, whether C/flight controls work, and server logs if failure recurs. Pure transfer policy and existing server smoke tests are automated; no real two-client test has been performed.

## Alpha.23 — space separation test

Back up the world and use matching client/server JARs. In space in HOLD, summon a test pilot using `/nomadcomms summon` (cheats/operator). Confirm both ships are visible. Begin manual or guided cosmic travel; after at least 256m of accepted powered displacement, nearby independent entities should be left in their old private sector. Check that the Nomad remains boarded, the destination/distance are correct, other ship disappears and no large camera swing occurs. Cancel and re-enter HOLD; save/relog in space, verify position. The temporary NPC call can disconnect when the old area unloads; `/nomadcomms remove` retires it during the current server session even if unloaded. New local sectors are finite and not recycled. Players still cannot naturally rendezvous across private astronomical sectors; shared identity/contact index and radar are future work. Client and two-player tests pending.

## Nomad N-01 — alpha.22 cockpit controls

In first person while in HOLD (or stationary on a surface), aim at a physical dashboard screen; the top edge highlights. Right-click the left screen to open COMMS, the middle screen for the existing atlas in space, or the right screen for speed selection and enabling manual cruise. The atlas still requires being in space. B/C/V and scroll wheel remain shortcuts; V cancels guided travel. While the ship automatically flies, freely look around the cockpit; the hull follows its own route. HOLD no longer turns the ship with your head. Check another ship and its passenger through the canopy, compare F5, and confirm the COMMS screen stays connected on planetary surfaces. Late glass pass and ray/steering math have automated checks only for the math; actual client rendering and piloted travel require gameplay verification.

## Nomad N-01 — alpha.19 ramp and solo COMMS test

With cheats enabled/operator permission, use `/nomadcomms summon` in an open loaded area. A real villager in a second Nomad will hover/patrol nearby. Board your own Nomad via the revised rear ramp, right-click the pilot seat, press C, enable availability and select **NPC-TestPilot**. It automatically accepts, then close the menu to see the physical left display. The portrait uses real villager head pose and vanilla chatter with simulated speaking activity; no microphone/voice chat mod required for the NPC demo. `/nomadcomms end` ends the link and `/nomadcomms remove` removes the test ship and villager. One temporary craft per command owner; stay nearby so its chunk remains loaded. No trading or autonomous planetary NPC travel yet. Walk up and down without jumping on flat ground; report any step or threshold where movement catches. Match client/server alpha.19 protocol v19.

## Nomad N-01 — alpha.16 test

Use a backup world and matching client/server JARs. Nomad is the only newly deployable ship. Place above a flat clear area (7 x 15 blocks plus clearance; placement snaps to cardinal headings). Wait for the rear ramp to open, walk up, walk to the cockpit and right-click the seat. Sneak to dismount after landing; walk out. Exterior clicks cannot board. F3+B shows the enclosing white broad box and cyan approximate parked collision shapes. Test at diagonal headings too. Interior walking while moving is not supported.

**C** opens communications while seated. Enable availability, select another seated Nomad pilot, and accept on the receiving console. Both must be on the same server/current galaxy; no range limit within current Solar System. Calls use a skin-based low-rate avatar and, if installed, Simple Voice Chat Forge 1.20.1 2.6.13 or compatible newer API, on both clients and the server. Configure the voice server UDP port (normally 24454); use its existing push-to-talk/mute controls. Normal proximity chat works outside calls, accepted radio replaces proximity transmission for active participants. No real webcam, audio recording or full video packets. If voice is unavailable, avatar-only link shows VOICE OFF. Calls end on dismount/logout or timeout. Old ship IDs retained for existing saves, not new deployment. Client and two-player voice testing pending.

## Nomad N-01 — alpha.15 test (historical)

Back up the world; install matching client/server builds. In creative, find **Nomad N-01 (Test Vehicle)** in SpaceSoul: Equipment & Resources. Fly above a flat clear area at least 16 x 16 blocks and deploy with right-click on the ground. Right-click a parked ship to board. Ramp opens when parked and empty, closes before lift. Space ascend, WASD move, mouse steer, sprint descend, wheel speed, F5 perspective. Inspect all three dashboard panels, windows, seat/armour, ramp seam, gear folding, engine pivots, exhaust/ground dust and braking. Hold Space past launch altitude, V cosmic cruise, B atlas; test entry to Moon and Earth return with same variant. Land before leaving; don't dismount in vacuum or teleport mounted. Kestrel and Wayfarer remain. Nomad uses a conservative square collider, fixed simplified flight, no walkable/collidable cabin or working cargo, no pressure/shield systems (bring Core/Disc in survival). [Editable Nomad source](art/models/ships/Nomad_N01.bbmodel). Mathematical tests are not visual/client or actual piloted transfer verification.

## Wayfarer S2 — alpha.14 test

Back up the world and install matching client/server versions. In creative, find **Wayfarer S2 (Test Vehicle)** in SpaceSoul: Equipment & Resources (temporary minecart icon), deploy from above on a clear flat 10 x 10 area, right-click to board. Existing Kestrel remains available. Test first-person seat and sloped canopy; look down toward the physical dashboard and check live readings, look away to confirm it is part of the ship. F5 shows rotating engines, variable-length exhaust, bank and automatic folding landing gear. Space lift, WASD, mouse steering, sprint descend, wheel speed; V cosmic cruise, B atlas. Check launch from Earth, Moon entry and return with the correct variant, and save/reload. Do not dismount in vacuum. Both vehicles share experimental single-pilot transfer and collision limitations; keep Core/Disc for survival. Cargo pods decorative, no paint/refit UI or crew yet. [Editable Wayfarer model](art/models/ships/Wayfarer_S2.bbmodel). CI does not test actual first-person clipping or piloted flight.

## Kestrel alpha.13 — cockpit and spaceflight test

Use a backup world and creative mode initially. Existing deployed ships use the new model. Board and check first-person windows, dash, pilot head/legs in F5, and all movement at speed 1 first. Scroll wheel changes speed 1–5 while piloting; Space ascends, sprint descends, mouse steers, WASD translates. Check sideways bank and return to level. Hold Space to launch at Y max build height +24 (normally 344); in space use V to enable cruise, B atlas to select/guide, W/S/A/D and Space/sprint for motion. Wheel adjusts cruise cap; release controls to stop. Approach Moon with guided travel or manual cruise, choose entry and descend from high altitude. Test Earth return, relog and ownership. Do not dismount in vacuum or teleport while mounted. Ship remains a single-pilot creative-deployment prototype; no gas-giant entry, environmental shield, functional cargo or full multiplayer region ownership. Carry Soul Core and Atmosphere Disc if testing survival. CI tests math and source geometry, not piloted transfers or client clipping. [Editable revised model](art/models/ships/Kestrel_Slimline.bbmodel). [Future communications](docs/communications.md).

## Kestrel prototype — first flight test (historical alpha.12)

Use creative mode and matching client/server versions. Find **Kestrel Slimline (Test Vehicle)** in SpaceSoul: Equipment & Resources (temporary minecart icon). Fly above a flat clear area at least 10 x 10 blocks and right-click the ground with the item. Right-click ship to board; F5 for third person. Space lifts, mouse turns, WASD moves, sprint (default Ctrl) descends, releasing input holds/steadies the ship. Land before sneaking to exit. Crouch-right-click an empty parked ship to remove it. The ship automatically descends when unoccupied. Check the lift margin, size, camera, pivots, turns, collision, landing, save/reload and a low-gravity surface. In first person the ship is hidden as a temporary clear-view fallback. No cargo, extra seats, paint, space transfer or protection yet; keep personal flight for space, and wear the Disc on hostile worlds. Do not teleport while mounted. Conservative square collision footprint is larger than the visual hull. Model source: [Kestrel Slimline](art/models/ships/Kestrel_Slimline.bbmodel). CI exercises math, geometry consistency and unoccupied server motion, not an actual piloted client.

## Testing the mod (once builds are available)

1. Use Minecraft 1.20.1 with Forge 47.4.10 (or compatible newer 47.x) and Java 17.
2. Open [Releases](https://github.com/Cyberspectraa/SpaceSoul/releases) for a downloadable mod JAR, once publishing is configured. If a test build is only available through [Actions](https://github.com/Cyberspectraa/SpaceSoul/actions), open the successful run and extract its artifact ZIP to obtain the mod JAR.
3. Open your Minecraft instance's `mods` folder and remove any older SpaceSoul JAR. Put the new mod JAR there.
4. Launch Minecraft using Forge. Use a separate test world and follow the test instructions for that build.
5. If something breaks, share the SpaceSoul build version, what you did, and any crash report or latest.log (remove sensitive information before sharing publicly).

You should not need to compile the mod yourself.

## 0.5.0-alpha.10 celestial visual test
1. Back up the world; install matching client/server JAR after CI. Use existing terrain (no reset needed). Inspect sky from Earth at night, Moon, Mars and open space. Galactic band should retain orientation relative to bodies and sky, not rotate with player camera.
2. From space, compare Earth, Moon, Mars and Jupiter at far, medium and near distances; turn around corners and edges. Check stable shapes, visible day/night faces, cloud/atmosphere layers on Earth and no abrupt close geometry switch. Check Sun exterior and fly-through interior.
3. Inspect Saturn rings from Enceladus and Jupiter from Io, atlas preview/map, and landing/takeoff. Existing ring geometry and travel systems unchanged. Check FPS at 70/90+ FOV and different window sizes; send screenshots or a short clip with version and settings.
4. Automated checks cover mathematical projection, bounded mesh detail, sky determinism and server smoke. They do not prove visual quality, graphics compatibility or measured FPS. Real terrain from orbit, eclipses, terrain shadowing and prefetch are later work.

## 0.5.0-alpha.9 ore and ring test
1. In survival, place and mine Mercury gold, Venus copper, Mars iron and lunar ilmenite with appropriate pickaxes. Gold/ilmenite require iron or better; copper/iron require stone or better. Check raw items, Fortune and Silk Touch. Smelt or blast raw ilmenite into titanium. Existing ore blocks and old furnace recipes still work.
2. Place ores alongside their host rock in good light, compare the background pixels. Look for remaining gray halos, missing mineral pixels or tiling issues. Check Raw Ilmenite in Equipment & Resources.
3. Visit Io and Europa; inspect Jupiter's faint rings from surface and orbit. Visit Enceladus and Titan for Saturn rings, Triton for Neptune. Check ring shape, near/far occlusion, horizon, atlas previews and approaches. Rings should remain separated from moons, with apparent angular size changing naturally. No new terrain required.
4. CI checks loot tables, representative server loot commands and ring geometry, not actual client appearance or tool swing behaviour. Back up existing worlds.

## 0.5.0-alpha.8 ore and inventory test
1. Open creative inventory; check SpaceSoul: Planetary Blocks, Construction and Equipment & Resources. Verify the Core, Disc, rock, titanium ingot and four ores are in equipment/resources, all natural blocks in planetary and polished/constructed blocks in construction. Creative search should still find them.
2. Place Mercury gold ore next to Mercury stone, Venus copper ore next to Venus basalt, Mars iron ore next to Mars sandstone and lunar ilmenite next to lunar stone. Check exact host-rock continuity and recognizable mineral deposits. No generation or loot changes.
3. Check existing saves and recipes; old blocks should use the refreshed textures without regenerating terrain. Continue alpha.6 flight test below; flight remains unchanged.

## 0.5.0-alpha.6 manual flight test
1. Back up the world; install matching client/server after CI. Carry Soul Core and wear Atmosphere Disc. Launch normally, B atlas, select Moon, Aim at target (does not travel), V cruise, hold W. Release W to stop, turn with mouse; sprint key boosts long trips. A/D strafe, S reverse, jump/sneak up/down.
2. Approach Moon and Mars, check automatic braking and orbit assist, stop outside landing range and inspect stable distance, fly around and depart influence. Hold W toward surface to trigger normal landing boundary. Try guided Travel separately and V cancel.
3. Test small direction corrections, sharp turns, reverse, all six directions, releasing controls, opening menus mid-flight, toggling aim assist in Options and steering away to override it. Aim assist is optional, only forward within a narrow cone. No manual gear cycling.
4. Test Earth–Moon and Earth–Mars journeys, then a distant giant. Report time/feel, FPS, missed targets, unexpected drift, and reconnect near body. Sun remains traversable and hazardous. Normal planetary local flight unchanged.
5. Automated tests use idealized straight-line distances, not real moving-body journey times. CI does not establish client visual/flight quality or shared multiplayer space.

## 0.5.0-alpha.5 orbit regression test
1. Back up the world, install matching client/server after CI. Fly manually toward Moon/Mars and stop just outside landing range; check HUD displays body frame and distance remains stable as planet moves. Rotate camera and move locally.
2. Enable V cruise while following a body, steer away until HUD returns to independent cruise. Re-enter range and check it recaptures. Guide to a different body and cancel.
3. Reconnect near a moving body; verify relative position stays stable. Test ordinary takeoff/landing and giant atmospheres. The Sun should remain directly traversable; only guided solar hold follows it until manual cruise.
4. Check for sudden jumps, unwanted rotation or landing boundary issues. This is rotating frame assist, not simulated attraction or physical elliptical orbits. Previous shield/cave tests remain relevant.

## 0.5.0-alpha.4 focused test checklist
1. Back up your world and install matching client/server JAR after CI. Equip Atmosphere Disc; inspect both F5 views, crouch, swim, fly, turn, swing and check whether the disc stays fixed to chest. Rear projection should remain readable, not appear through walls. Test default and slim skins, multiplayer visibility and unequip.
2. On the Moon or in space, confirm the translucent overlay follows head, torso, arms and legs, with your skin visible. Check that the old bubble is gone and the field does not obscure the screen. Protection and solar heat remain unchanged.
3. Create fresh world or explore new chunks of Moon/Mars/Europa. Find caves underground: branching winding passages, chambers, varied heights, occasional natural entrances. Check craters and flat plains still exist. Caves dry; natural openings not guaranteed. Existing chunks not rewritten.
4. Compare new regolith, rock and ice textures, especially Lunar and Martian surfaces, Venus, Io, Europa and Titan. Look for repetition, unnatural colours or seams; send screenshots of surface and caves. Other worlds' art and orbital models unchanged.
5. Regression: no asteroid encounters, atlas, travel and zero-gravity items/arrows remain intact. Check FPS and shader/mod compatibility. CI does not verify client animation or art.

## 0.5.0-alpha.3 focused regression checklist
1. Back up your world, install matching client/server JAR after CI. Create a fresh test world (old generated terrain is not replaced). Fly above the Moon: mostly low rolling plains, crater bowls/rims, not enormous cliff mazes. Dig below surface to inspect caves; compare Mercury, Mars and Europa.
2. Approach Earth, Moon, Mars and a giant planet using atlas travel; inspect close rendering at several distances and turning. No giant angular squares, disappearance or visible seams expected; still a schematic distant surface and normal dimension transition.
3. Craft Atmosphere Disc: 3 iron ingots (top middle, middle left/right), glass block (middle centre), amethyst shard (bottom middle). Right-click to equip in empty chest slot. Check third person chest device and shield in hostile world, no oxygen meter, breathable/regulated HUD, no suffocation with disc. Soul Core still needed for flight; remove disc briefly in survival to check warning then re-equip. Old canisters inert.
4. Compare dropped cobblestone, bow arrow, snowball, egg, ender pearl, trident and potion arcs on Earth, Moon, Mars and space. In space horizontal shots should not drop, but vanilla drag still applies. Creative for safe tests; exact compatibility with other gravity mods not guaranteed.
5. Guide to Sun: safe arrival at distance, manual flight produces distant heating warning, increasing heat and damage closer in, Disc mitigates without making invulnerable. Exit solar plasma normally. Do not intentionally enter in survival without a backup.
6. Regression: atlas GUI scales, planet profiles and slider, normal launch/land, no asteroid encounters, Mars weather, Venus/Titan atmospheres and Jupiter/Saturn interiors, FPS and multiplayer shield visibility. Send screenshots and version/log if issues.
7. CI verifies resource structures, math and dedicated server entity gravity checkpoints, not actual client rendering. Existing builds unchanged; pressure simulation and real continuous terrain remain future work.

## 0.5.0-alpha.1 historical test checklist (oxygen system superseded)
1. Back up your world and install matching client/server JAR after CI. Open atlas (B in space). Check 20 destinations, no asteroids/belt/comet, dark console, rotating cube preview and ring shape, selected highlight, text readability, drag, zoom, model size and Options. Test GUI scale and both small/wide screens.
2. Select Jupiter, Saturn and a moon; confirm preview and information update, moon focus map and back to parent, live orbit positions. Travel to Moon/Mars and cancel a guide with V; verify auto-entry and manual approach braking still work. No scripted cutscene.
3. In survival with Soul Core, travel to Moon or Mars. Check oxygen starts near full and drains (~20 min full reserve). Craft an Oxygen Canister from four iron ingots surrounding a glass bottle, right-click in Earth air to fill, then right-click outside Earth with depleted oxygen to refill up to 25%; empty canister reusable. Earth air refills reserve over ~10 sec. Remove Core only in safe test conditions to verify faster drain and eventual damage; creative exempt. Test relog.
4. Check gravity and jumping on Moon, Mars and Earth; throw a rock. Observe mob gravity if spawning test mobs, and zero-gravity space flight.
5. Visit Venus, Titan and Mars, check clear/storm fog and day/night haze; compare Jupiter/Saturn cloud interiors. Weather still uses original custom world-oriented rendering. Sun direct flight and heat unchanged.
6. Generate NEW chunks of Titan/Europa/Io/Venus to inspect relief changes. Existing terrain unchanged; caves from prior updates retained, no new full volcano/ocean system.
7. Fly through former asteroid belt; no automatic field entry or decorative rocks. Legacy field blocks remain saved and prior visitors are moved out on relog.
8. Send screenshots of atlas on your GUI scale and any unexpected visuals, movement, oxygen or terrain issues. CI verifies compilation, math, resources and dedicated server, not actual client UI.

## 0.4.0-alpha.3 historical travel and belt test (superseded)
1. Back up world; install matching client/server JAR after CI. Atlas > Asteroid Belt > Visit field. Check ring stays between Mars and Jupiter; fly manually across the annulus from different directions. Above/below the ring must not auto-enter. 
2. Mine rocks, V to exit, fly outside the ring and re-enter, or select Visit field again. Different regions should contain different rocks; return to same region to verify mining persists. Existing alpha.2 field remains cell 38 at its original chunks. Physical entry is a representative region snap, not exact spatial continuity.
3. Check B/V controls, maximum cruise speed, approach a rocky world at high gear and confirm speed decreases; cancel a guide and land. Check Sun fly-through and heat are unchanged.
4. Two players enter same region, verify shared blocks and relog. Full shared flight and procedural systems not yet implemented. CI verifies math and server generation, client flight remains unverified.

## 0.4.0-alpha.2 exploration regression test
1. Back up the world; install matching client/server after CI. B atlas > Asteroid Belt > Visit field. Explore ten separate physical rocks, mine and return; V leaves. Two players should meet in the same field. Test close manual cosmic approach to its atlas marker. The rest of the belt is still decorative.
2. Guide to the Sun; approach manually to trigger heat warning and damage in survival. Core mitigates but does not eliminate damage; creative is exempt. Guided arrival should be safe. No Sun dimension entry.
3. Check atlas Orion Spur region label; no galaxy travel yet. See [universe roadmap](docs/universe-roadmap.md) for the owner-approved long-term direction.
4. CI tests asteroid non-refill and heat math, not actual client flight. Report visual, multiplayer and restart problems.

## 0.4.0-alpha.1 exploration regression test
1. Back up world; install matching client/server after successful CI. B atlas, select Carbon asteroid, Metal asteroid or Ice asteroid from the destination list, Travel. Guided arrival places you by real mineable blocks in space; mine some and leave with V, return and check they remain mined. Do not rely on ordinary fly-through to dock.
2. Two players guide to the same asteroid, check mutual visibility and shared mining; reconnect and confirm position. This is not shared free-space flight.
3. Select Comet Ember and Travel for a flyby. Observe moving orbit and tail; no mining.
4. Generate new Moon, Mercury, Mars, Io, Titan, Europa, Enceladus and Ganymede chunks; dig underground to find tunnels. Existing chunks retained and natural entrances are not guaranteed.
5. Check Sun direct fly-through, atlas size, ordinary transitions. No new keys or audio.
6. CI checks representative chunks and first asteroid generation/non-refill; actual client and restart tests still needed.

## 0.3.0-alpha.13 regression test
1. Install matching client/server JAR after CI. Back up world.
2. Open atlas and verify nearly overhead default, live orbit positions, model size slider and automatic shrinking at crowded positions. Drag to rotate; select planets and moons. Planets move at actual model rates, not accelerated preview rates.
3. Guide to Sun, then V and W to fly into and through it. No Enter Sun option, no dimension transition. F3 stays spacesoul:space; HUD says Inside Sun and plasma should surround player. Fly out and confirm exterior returns.
4. If saved in old sun dimension, log in and confirm evacuation. Old registry retained for compatibility.
5. Launch from Earth and land on Moon or enter Jupiter. No scripted player cutscene or input lock; vanilla dimension loading remains. 
6. CI validates projection math and server startup, not actual client visuals.

## 0.3.0-alpha.12 historical solar approach test (superseded)
1. Install matching JAR after CI. In space use B atlas, select Sun, Travel. The Sun must remain visible at guided arrival, including when looking away and back.
2. Open B again and select Enter Sun (or set Options > On arrival: Enter destination before travel). Confirm cinematic completes and HUD says Inside Sun, not just Solar entry available. Check plasma visuals when turning and descending. F3 dimension should be spacesoul:sun.
3. Test manual cosmic approach, Jupiter and Saturn close views and atmosphere entry. Report whether the Sun disappears before or after the transition, and screenshots/graphics settings if still broken.
4. No orbital scale or existing world changes. Close angular projection is schematic at its pixel boundaries; CI tests math and server, not client rendering.

## 0.3.0-alpha.11 interior and cinematic regression test
1. Back up world; install matching client/server JAR after CI. Use no shaders first.
2. Launch naturally above Y344. Watch player-skin flight scene during departure and receiving-level loading; ensure movement and camera control return afterward. Repeat landing on Moon and Mars, then relog.
3. Travel to Jupiter, enter atmosphere from atlas, descend through cloud layers. Check visible moving cloud fields and colour/depth differences. Repeat Saturn, Uranus and Neptune.
4. Select Sun, guide to it and Enter Sun. Check plasma visuals; descend below Y150 for warning and Y85 for emergency ascent; fly above Y344 to depart. No solid ground.
5. B > Options > On arrival: Enter destination, then Travel. Check auto-entry after guided approach, orbit hold when disabled, V cancel, safe landings and five visit advancements.
6. Compare custom player skin and the cinematic on slow loading and dedicated server; record any flicker, incorrect pose or control issues. Emergency commands/sneak-use remain direct fallback. Actual loading is not removed; shader packs and client visuals unverified.

## 0.3.0-alpha.8 weather visual regression test
1. Install matching alpha.8 client/server JAR after CI; use no shader packs for the initial comparison.
2. Observe Mars dust storm while standing still and slowly turning 360 degrees, then rapidly look up/down and fly through it. Dust shapes should retain their world orientation, fade close to the camera and blend into fog.
3. Compare Titan rain, Io plumes, lunar meteoroids and Pluto frost. Check first/third-person views, particle quality, shelter, event onset/clearing and graphics modes.
4. Enter Jupiter/Saturn and fly across cloud layers, including negative X/Z, to check smooth cloud edges and altitude fading. Report any strange camera movement with screenshot/video and shader settings.
5. Existing worlds, controls, rock physics and flight unchanged. No full volumetric simulation, and client visual testing is still required.

## 0.3.0-alpha.7 polish regression test
1. Back up the world; install matching client/server JAR after CI. Compare equal-angle rock throws on Earth, Moon, Mars and Jupiter; in space they should not drop due to gravity. Test shallow-angle water skips. Lifetime and drag remain bounded.
2. Open B atlas, Options, adjust Planet model size from 35% to 200%. It changes only cube/ring size, not orbital positions or travel distance. Check selection markers, labels, zoom and click targets.
3. Observe Mars storms, Titan showers and Io plumes through onset and clearing. Check low particle settings, shelter and performance. Effects are custom meshes and haze, not precipitation fluids or collisions.
4. Report visual problems with screenshots and GUI/graphics settings. Dedicated server smoke and mathematical checks are not client render tests.

## 0.3.0-alpha.6 Atmospheric Exploration regression test
1. Back up your world, replace the JAR after CI passes; matching client/server versions. B atlas and V cosmic flight remain the only new keys.
2. Open atlas at your usual GUI scale; hide/show destination list, rotate, zoom and select a body. The screen now uses nearly the whole window.
3. Guide to Saturn or Jupiter and choose Enter atmosphere or fly inward with manual cosmic flight. Fly through cloud layers, descend below Y85 to see pressure warning, then below Y8 to test emergency ascent. Fly up above Y344 to depart. No solid ground. Repeat for Uranus and Neptune.
4. Test natural Earth/Moon/giant launch and entry. A cinematic star/horizon animation replaces the standard receiving-level drawing while chunks load; long loads can fall back to vanilla. No claim of instant loading.
5. Craft four Rocks from one cobblestone. Right-click toward water at a shallow downward angle from the shore; steep throws sink, shallow fast throws can bounce up to eight times. Check splash sounds and multiplayer visibility.
6. Generate fresh Moon/Mercury/Callisto/Mars chunks or use a new test world to inspect crater bowls/rims and relief. Old terrain is not regenerated. Watch a Martian storm and giant storm; check particle settings.
7. On a dedicated server with two players, launch to separate planets, confirm no false player collisions/co-location, reconnect and confirm astronomical positions remain correct. Meet on Moon/Mars to verify ordinary surface multiplayer. Joint space flight and structures are not supported yet.
8. CI now tests dedicated startup plus representative Moon, Mars, Jupiter chunks; this does not replace two-client or visual testing.

## 0.3.0-alpha.4 Living Solar System regression test
1. Back up world, install alpha.4 after CI passes. B atlas and V cosmic toggle/cancel remain the only custom keys.
2. Open atlas, rotate/zoom, select a moon. Check live shaded cube models, moving positions, ring geometry, orbital path alignment, danger icons and hover explanations. Glyph sizes are schematic.
3. Travel near Saturn, Jupiter, Uranus and Neptune; check square bands, tilt, front/back drawing. Visit Titan/Enceladus and Galilean moons for parent ring sky views where geometry permits.
4. Visit Mars, Venus, Titan, Io, Enceladus, Triton and other worlds. Events recur on game-time windows (~5–7.5 min cycles at normal tick rate, duration varies); watch conditional HUD, particles and atmospheric fog. Existing Core shield protects. Do not drop Core in Survival unless testing emergency return.
5. Fly manually through the main belt between Mars and Jupiter, near ecliptic, slow below 20,000 km/s; sparse blocky asteroid visuals appear in encounter cells. They are not collidable or mineable yet.
6. Existing worlds and audio retained. Report GUI scale problems, rendering/fog bugs, particle performance and logs. No actual physical eruptions or fluid rain yet.

## 0.3.0-alpha.3 Expanded Exploration regression test
1. Back up your world; install the new JAR with matching client/server versions. Try a fresh test world for new dimension/biome registration. Carry the Soul Core.
2. Fly upwards above Y344 to launch naturally. B opens the atlas; V toggles manual cosmic flight or cancels guided travel. Normal Minecraft movement keys are unchanged.
3. Select a destination from the paged list or map. Drag to rotate, scroll to zoom, choose Travel; near the target the button becomes Land. Options contains speed selection and optional minimap. Set target is for manual travel; Cancel flight stops active guidance.
4. Visit Phobos, Europa, Titan, and Pluto first to test different sizes, gravity, materials, skies and orbit distances. Then visit the remaining six new bodies. Fly upward to depart; remembered landing sites should work. Existing commands remain available.
5. Test Moon/Mercury/Venus/Mars new regional terrain in newly generated chunks or a new world. Existing chunks are not regenerated; seams may occur. Gas giants are still flybys, not landable.
6. Check 20 new blocks in Creative, mining/drops and 10 new visit advancements. Ambience reuses recorded audio; no generated sounds. Report crashes/logs and UI layout issues including GUI scale.

## 0.3.0-alpha.2 natural exploration regression test
1. Back up your test world; install the new JAR with matching version on server/client. Use no shaders first. Carry a Soul Core.
2. Double-tap Space to fly. Hold Space and climb above Y344; after the short departure cue, you should appear near Earth, looking in the equivalent direction. Existing /spacesoul space and sneak-use remain shortcuts.
3. Press B in space. Drag the map to rotate, scroll to zoom, select Moon via marker or list. Travel starts guided flight directly; Set target only changes selection. Try G to cancel, V for manual, M for minimap.
4. On guided arrival, remain in orbit. Aim at the selected body (/spacesoul look moon), press V and hold W until the natural descent cue appears. L remains an instant landing fallback. No forced landing from a flyby.
5. Explore Moon, Mercury, Venus or Mars, build a marker, fly up above Y344 and depart. Return to the same body and check that its last safe departure site is used if available.
6. Try a route that crosses a planet: the planner attempts a single waypoint, with a safe stop if no path or moving obstruction. Check third-person energy particles and recorded ambience. Test the new Soul Core and titanium item textures.
7. Check Earth return, losing the Core, canceling launch by descending, relog and any blocked landing sites. Do not treat astronomical offsets as multiplayer structure support. Report crashes/logs; actual dimension loading and reference-face terrain remain.

## 0.2.0-alpha.2 Foundation regression test
1. Back up your world and replace the old JAR. Use Forge 47.4.10, Minecraft 1.20.1, Java 17 and no shader pack for first testing.
2. Craft the Soul Core: amethyst/gold/amethyst; diamond/ender pearl/diamond; amethyst/gold/amethyst. Or use the existing Creative item.
3. Hold Core and sneak-right-click on Earth to depart, or /spacesoul space. No operator permission needed with a Core.
4. B opens the destination atlas; select Moon, Mercury, Venus or Mars, then G for guided flight. L lands when within 350 km. N cycles targets; V toggles manual travel; M changes map. Guided flight may stop at an obstruction.
5. Explore each planet: different terrain, sky, gravity, ore and block palette. Mine ore with an iron pickaxe or better. Smelt lunar ilmenite into titanium and craft habitat panels, floor, light and storage blocks. Other planets supply gold, copper and iron.
6. Check the environment HUD; dropping the Core in Survival starts exposure warnings and damage after ten seconds. Recover Core or use /spacesoul return for rescue. Sneak-use Core to depart; in space sneak-use returns to Earth. Test death and relog separately in a backup world.
7. Listen to quiet ambience, travel cues and Mars wind; Ambient/Environment controls volume. The build attempts to include actual recordings; see [audio credits](docs/audio-credits.md) and packaged audio-manifest.json for fallback status.
8. Check advancements, mining drops, building recipes, and save/reload. The four surfaces use single reference faces; habitat blocks do not pressurize rooms. Other planets are flyby only. Report startup/worldgen problems with latest.log.

## Alpha.11 flight and scale regression test
1. Back up your world, replace the old SpaceSoul JAR with alpha.11 when published. If updating while already in space, old astronomical offsets reset to the Earth observation point. Surface worlds and saved return point are unchanged.
2. Carry a Soul Core, enter /spacesoul space, select Moon with /spacesoul look moon, press G. Check smooth start, cruise, braking and stationary relative hold. L lands on the Moon.
3. Depart with /spacesoul space, select Mars or Neptune and press G. Typical unobstructed trips are designed to take about 4–20 seconds at 20 TPS, potentially longer for the farthest route. Routes stop when obstructed; manually steer around a body and restart G.
4. Press V for manual cosmic travel, hold and release W, change gears using [ and ]. Check smooth acceleration/braking. M changes map; distance uses compressed-world kilometres. Try time changes and arrival hold.
5. Earth/Moon sizes are unchanged; planet distances are 10x shorter and the lunar orbit 4x shorter. The visual Sun/Moon scale on Earth is retuned. Check frame rate and report if jitter remains, specifying local/manual/guided mode.
6. Test Earth return, Moon landing, saved worlds and ambience with shaders disabled first.

## Alpha.10 guided travel and Moon regression test
1. Back up the world; replace SpaceSoul with alpha.10 when published. Do not install Viltrumite Flight for this test. Carry a Soul Core.
2. Double-tap jump to toggle ordinary flight. Enter /spacesoul space. WASD, Space and Shift maneuver in local space; Ctrl boosts. Release input for assisted braking.
3. /spacesoul look moon selects the Moon; press G to start guided flight. Watch the Moon grow and HUD distance change. G cancels. If an obstruction stops the route, manually steer around it.
4. On guided arrival, the Core holds your position relative to the moving Moon. Once near the Moon (within 350 km), press L or /spacesoul land moon. Explore, mine and build with lunar blocks. Try jumping without flight, inspect the sky and listen for ambience.
5. /spacesoul space leaves the Moon and places you nearby. Select Earth and guide back; L lands within range. /spacesoul return remains the emergency return command from space.
6. V still toggles manual cosmic flight, [ and ] gears, N selects target, M map. Test other planet flybys; no other landing worlds yet.
7. Ambience volume uses Minecraft Ambient/Environment. Test clean startup, re-entry and save/reload; report logs if the new dimension fails to load.

## Alpha.8 cosmic flight and navigation regression test
1. Replace old JAR, use backed-up test world, carry Soul Core (`/give @s spacesoul:soul_core`).
2. Enter `/spacesoul space`. Top-right navigation HUD should show Earth, distance, speed and gear. Press M to cycle local map, full system map and hidden.
3. Press N to cycle targets, or use `/spacesoul look moon` to aim at and select the Moon.
4. Press V to enable cosmic flight; hold W to travel toward your view. Release W to stop cosmic thrust (local flight may still drift). Press ] or [ to change speed. Begin at default 1,000 km/s; use lower gears near a body.
5. Watch the remaining surface distance decrease. Approach bounds should stop cosmic travel before penetrating a planet. Other planets are not yet landable.
6. Test `/spacesoul look earth`, `/spacesoul return`, and re-entry. Relog in space and verify astronomical position persists, cosmic mode is off. Do not use this prototype for space structures or multiplayer encounters; per-player coordinate isolation is not implemented.

## Alpha.7 Soul Core local flight test
1. Back up your test world, remove the old SpaceSoul JAR and install the alpha.7 release once published. Viltrumite Flight is intended to be bundled; do not add a second copy or the separate Viltrumite Core mod for this test.
2. Give yourself the Soul Core with `/give @s spacesoul:soul_core`, or find it in Creative Tools & Utilities. Keep it anywhere in the main inventory or offhand. Switch to Survival on safe ground.
3. Double-tap Space (jump) to enter hover. Use WASD, jump and sneak to maneuver; hold sprint to accelerate into fast flight and steer with the mouse. Sneak locks/unlocks speed in fast flight. Double-tap jump to stop flight. Try third-person view (F5) for the animations.
4. Run `/spacesoul space` while carrying the Core. Test hover and fast flight; `/spacesoul return` returns to your previous safe location.
5. On the ground, drop the Core and verify Survival flight is no longer enabled. Recover it and verify flight returns. Test relogging and switching modes if possible.
6. Check that takeoff does not break blocks. Report any startup or movement issues with latest.log. Existing planetary navigation commands remain available.

This is local superhero-style flight, not astronomical travel. Interplanetary coordinate rebasing and high-speed warp still need development. Third-party flight integration is pinned to 1.7.0 and runtime compatibility remains unverified. Attribution: [Viltrumite Flight](https://www.curseforge.com/minecraft/mc-mods/viltrumite-flight/files/10242691).

## Alpha.6 Solar System regression test
1. Back up your test world and replace the previous JAR once alpha.6 is published. Test without shaders first.
2. Run `/time set 18000` (day-zero midnight), then `/spacesoul look moon`. The command should report altitude and illumination and aim the camera when the Moon is above the horizon. Check that the visible Moon has no dark rendering streak.
3. Run `/time set noon`, then `/spacesoul look sun` and `/spacesoul look moon`. The Moon can legitimately be below the horizon. Advance a few days with `/time add 24000` and compare its phase.
4. Enter `/spacesoul space`. Use `/spacesoul look mercury`, `venus`, `earth`, `mars`, `jupiter`, `saturn`, `uranus`, or `neptune` (full command for each). The very distant planets appear as small points, not giant disks. These commands aim only; they do not teleport across astronomical distances.
5. Return to Earth and check ordinary clouds, weather and movement. At twilight/night, the five classical naked-eye planets can be visible depending on orbital position. Report screenshots of any remaining streaks or missing above-horizon Moon.

## Alpha.5 orbit and scale regression test
1. Back up the world and replace the old mod with alpha.5 once published. Use cheats and no shaders for the first test.
2. Run `/time set noon`, then look up for the larger Sun. At a suitable lunar phase the Moon should also be visible during the day; use `/time add 24000` to advance days if needed.
3. Enter `/spacesoul space` and view the much larger rotating Earth. Use `/spacesoul look moon` and `/spacesoul look sun` to aim at distant bodies; `/spacesoul look earth` to face Earth again. These commands do not teleport you across space.
4. Use `/time add 6000` to check Earth rotation and `/time add 240000` to compare lunar positions. Use `/time add 2191536` for roughly a quarter-year orbital shift. These are model time, not real calendar dates.
5. Fly down below the old void height and check flight, braking and no void damage. Return using `/spacesoul return`; confirm normal movement and surface sky.
6. Note that accurate distances are vast. Moon and Sun are rendered beyond the Minecraft world border; physical journeys to them need a future sector/rebase system. Earth landing proximity is not practical from the initial observation point with current flight speeds.

## Alpha.4 celestial regression test
1. Replace the old JAR with alpha.4 once published. Use a backed-up or new world.
2. In the Overworld, run `/time set noon` and look up for the new 3D glowing Sun. Run `/time set midnight` and look for stars and the Moon (it may be below the horizon depending on phase).
3. Use `/time add 96000` and compare lunar position and illumination at the same time of day. Moon visibility depends on phase and time.
4. Enter `/spacesoul space` and look around for Earth, Sun and Moon. The Sun and Moon look small from Earth because relative sizes and distances are preserved. Use the look command to inspect the distant Moon; deep-space travel and lunar landing are not implemented.
5. Return to the Overworld; test normal daylight, clouds, rain and terrain rendering. Test with shaders disabled first.

## Alpha.3 visual regression test
1. Replace the old JAR with alpha.3 when the release is published. Start with a new test world (keep your old world backed up).
2. Enter `/spacesoul space` and look in every direction. Expect dark space, fixed distant stars and a diffuse galaxy band, not the vanilla moon, horizon or cloud plane.
3. Fly sideways around Earth; it should stay cubic and appear larger as you approach. Look for blue atmosphere, pixel continents, cloud layer and lighting.
4. Fly far away and test at low and normal render distances; stars should not move with translation, and Earth should remain visible at appropriate angular size.
5. Land or run `/spacesoul return`. The Overworld's atmospheric sky, new Sun/Moon and normal terrain fog should be restored.
6. Repeat the flight controls below. Test with shader packs disabled first; then report any compatibility issues separately.

## Alpha.2 flight regression test
1. Use a separate test world with cheats enabled. Stand on safe solid ground.
2. Enter `/spacesoul space`. You should face a blue-green cubic Earth.
3. Hold W for a few seconds, then release it. You should keep drifting. Turn the camera and verify you keep your old direction until thrust changes it.
4. Alpha.2 historical controls only; alpha.7 replaces these with Viltrumite Flight controls (see above).
5. Approach Earth to land automatically in the Overworld, at your previous safe Overworld location or a safe spawn fallback.
6. Re-enter space and test `/spacesoul return`. Check that temporary Survival flight is removed and ordinary walking works.
7. If possible, relog while in space and verify that momentum resets and normal space controls still work.

Known limitations: metre-scale Earth with stylized visual mesh, no geographic landing mapping, new custom sky (shader compatibility unverified), extreme-height guard, no landable Moon, other planets or rockets. Inertial movement uses existing vanilla flight packets; dedicated server and flight-mod compatibility remain unverified.

## Development notes

- [Project context and development rules](AGENTS.md)
- [Changelog](CHANGELOG.md)

The initial milestone is a space dimension and teleportation for testing. The exact flight behavior and other future features will be refined with the project owner.

## Rebuild.2.11.1 — natural local traffic and ship picking
Natural NPC pairs may appear with mob spawning enabled in safe loaded surface cells or stopped shared-space regions. Same pilot and vessel persist; surface ships land, wait and take off to other local pads. Interplanetary NPC transfers and ground walking are not yet implemented. Selection uses actual hull geometry; F3+B still shows conservative collision bounds. Protocol 35, matching JARs, fresh test world recommended. Full gameplay pending.
