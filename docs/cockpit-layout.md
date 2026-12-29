# Cockpit layout and sightline proposal — revision 1
2026-12-29. Owner requested planning cockpit visibility and CRT placement. This is a design proposal, not an approved replacement mesh or an implementation. ART-03 remains the approved CRT direction. The dimensions below are starting targets selected by the contributor for review.

## Priorities
- Design the seated player, actual first-person eye anchor and visible horizon first. Instruments must never require looking through an opaque hull or hovering camera outside the seat.
- Large front windscreen, narrow structural supports away from central sightline, side/quarter windows extending down toward landing visibility. Do not promise direct downward visibility through a nose/floor. Test actual approach and terrain sightlines.
- Low physical wraparound dashboard. Three coherent CRT units, recessed glass, substantial bezels, physically mounted buttons. No floating pieces or extra always-on HUD duplicating instruments.
- Proposed arrangement: left COMMS, larger central FLIGHT, right NAV. This reverses the existing NAV and FLIGHT positions, so it requires owner approval and matching physical hit targets. COMMS retains low-rate monochrome portrait; flight speed, altitude where meaningful, heading, mode, critical warnings and compact waypoint indication; NAV selected destination, distance, route, autopilot. Extra detail via existing native interface, not additional permanent displays.
- Muted green monochrome proposal, exact shades pending review. Do not add a permanent camera monitor for visibility unless actual sightline tests prove the need; cameras would add render cost.
 
## Nominal geometry (metres; coordinates relative to seated eye)
Use 16 model units per metre. Actual eye and seated pelvis must be measured from vanilla renderer and test player, not assumed standing eye. Do not reuse old seat offset as proof of fit.
- Nominal centre CRT face horizontal distance 1.00 m forward; uppermost opaque dashboard edge at least 0.30 m below eye at that distance (depression 16.7 degrees). Target display centre 0.46 m below eye (24.7 degrees), lower edge 0.60 m below eye (31.0 degrees). Side units placed at similar range, angled inward roughly 10–15 degrees; actual eye-to-edge angles checked individually.
- Centre visible screen approx 0.42 x 0.28 m; side visible screens approx 0.34 x 0.24 m. Allow bezel and mounts. Overall console span starting target 1.35–1.50 m. No oversized monitor stacks or pillars blocking forward centre.
- At 70-degree vertical FOV in a simplified straight-ahead view, console top at -16.7 degrees is about 71% down the viewport; approximately 70% of viewport height above console at the centre. Lower screen edge at -31 degrees about 93% down. This is projection geometry, not an in-game screenshot or guaranteed unobstructed view: windscreen frame, hull, seat, dynamic FOV, aspect ratio and angled displays affect result. At 60-degree vertical FOV lower display may need a small downward glance.
- Keep centre horizontal sightline and forward +/-20 degrees free of solid pillars where feasible. Glass supports still need plausible load paths. Check side windows for landing sightlines and the nose silhouette from the actual eye anchor. No change to cubic planets or camera FOV settings.
- Place seat rails/pedestal to align pelvis to cushion, back to backrest and feet to footwell. Use common seat/eye/control anchors and model-derived physical screen bounds. Check first-person and third-person with armour; independent head look and autopilot look-around retained. Fit footwell and armrest movement before closing exterior geometry.
 
## Shared modules versus hull fit
Nomad gets broader console and clear cabin access behind seat; Swift gets compact version of the same CRT/bezel/control modules with adjusted physical dimensions and canopy clearance. Do not simply shrink entire cockpit or move camera to fit exterior. All instruments use one shared renderer, text layout and interaction policy. No change to approved hull geometry without review. If existing hull cannot fit a practical cockpit, show alternatives rather than clipping through it.
 
## Acceptance before integration
1. Rotatable HTML/Blockbench model and actual pilot-eye preview at standard Minecraft FOV; test 60, 70, 90 degrees and 4:3/16:9 aspect. No forced FOV or fake eye relocation. Native font readable, important screens reachable by glance.
2. Side-section and plan sightlines plus normal first-person views over ground during takeoff, descent, manual flight and autopilot; evaluate windscreen pillars, nose, edge of dash, side windows. No claim of universal direct ground visibility.
3. Seat/body fit, armrests, feet, roof and canopy/ramp entry checked in actual game; player free-look does not twist torso. No clipping or unreachable controls.
4. All three screens use live data, consistent CRT style and physical focus/hit targets; no fake telemetry, no duplicate controls or inaccessible menu.
5. Confirm layout and palette with owner before asset changes; check performance with no expensive additional camera render passes. Models authored with required Blockbench/Blender workflow; disclose unavailable tools.
