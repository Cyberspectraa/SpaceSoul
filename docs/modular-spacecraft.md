# Modular spacecraft — design proposal
2026-12-27: the owner has chosen modular reusable ships, not conventional rockets, as the new space transport direction, with expandable passenger seating, storage and other upgrades. This supersedes the earlier blanket deferral of spacecraft. The detailed mechanics below are proposals for owner review, not implemented or approved specifications.

## Recommended design
One server-authoritative vehicle framework with a small starter cockpit, hull and thrusters. Snap physical modules to known hardpoints; visible exterior geometry and actual functions correspond to installed modules. Scout, Pathfinder, Freighter and Expedition are suggested configurations rather than separate vehicle implementations. Larger hulls may offer more hardpoints, but fixed sizes, recipes and capacities are not yet decided. A ship assembly/refit bench previews compatible attachments. Preserve original vanilla-style assets, and require Blockbench/Blender authoring plus editable .bbmodel sources for all non-cube ship and module models (retain .blend if used).

| Module | Proposed function |
| --- | --- |
| Passenger cabin | Actual additional player seats, not merely a capacity number. |
| Cargo pod | Persistent inventory; more cargo capacity with more mass. |
| Thruster | Acceleration and manoeuvring improvements. |
| Cruise drive | System-scale adaptive flight. |
| Interstellar drive | Longer travel scale when procedural systems are ready. |
| Galactic drive | Later intergalactic routes, sharing the same navigation infrastructure. |
| Environmental field | Protect seated crew against hostile air, heat and pressure within specified limits. |
| Radiation shield | Reduce stellar radiation exposure; shared hazard model with personal equipment. |
| Survey scanner | Environmental/geological observations and existing discovery journal integration. |
| Research bay | Later analyse discoveries/samples using the approved research system. |
| Landing gear | Safe ground clearance and stable landing on suitable terrain. |
| Power module | Optional shared capacity/budget for active systems; avoid fuel/refill chores by default. Exact energy design undecided. |

## Gameplay and controls
Proposed: craft and assemble a starter ship, board the pilot seat, fly naturally from the surface, switch to system cruise using existing V and B atlas, follow orbit assist, choose landings and disembark. Retain adaptive flight, braking, orbital movement, guided travel and solar hazards as shared systems, not a second competing navigation implementation. Refit and swap modules only while parked and unoccupied as appropriate. Cargo and cabin count changes cannot silently delete contents or eject occupants. Keep ship ownership/access and passenger invitations simple. Recommend retaining Soul Core for local personal movement/exploration and emergency recovery, with ship as primary long-distance transport; the final split is for owner approval. Do not remove existing personal travel in the first prototype.

## Implementation order
1. Confirm model authoring applications are available before creating custom models. Prototype one small reusable ship with one pilot seat, normal surface movement, collision, safe boarding/dismount and persistent UUID.
2. Connect existing server-authoritative astronomical flight, orbit assist and safe dimension transfers. Move passengers and cargo together; verify cross-dimension tracking, restart, reconnect, death, failed transfer and recovery with no duplication. Shared coordinate ownership must be solved for groups, not just independent player offsets.
3. Add hardpoint validation, module inventories, one passenger module and cargo pod. Test removal, persistence, access and passenger transfer with two players.
4. Add propulsion, environmental/radiation protection and survey modules using the existing approved hazard/science systems. Extend to interstellar/intergalactic drives only when their address, storage and routing foundations are working.
5. Consider walkable interiors and larger configurations after basic vehicle reliability. Do not begin with arbitrary moving block-built ships, complex physics, combat, mandatory rockets or thousands of module combinations.

This proposal does not approve additional stations, habitat systems or unrelated deferred features. Existing celestial visual/geology work continues; exact ship implementation milestone and detailed balance require owner review. No gameplay, source models or release changes are included in this design update.

## Owner refinement — rotating thrusters, layout, paint and performance (2026-12-27)
Required: reusable ships have rotating thrusters capable of vertical lift, player-customizable colours and module layouts, and meaningful performance statistics/score that indicate actual usability in space. Detailed implementation below is recommended design, not a finished model or gameplay implementation.

### VTOL and flight control
Use animated thrust-vectoring nacelles with pivots and calibrated attachment transforms authored in Blockbench/Blender. Rotate from downward exhaust (vertical lift/hover) toward rearward exhaust (forward propulsion); transition continuously, use permitted vectoring or dedicated reverse/attitude jets to brake, strafe and turn. Flight computer allocates available thrust against local gravity and desired acceleration, compensates for imbalance within actual authority, and exposes limitations rather than inventing unlimited stabilizing force. Keep normal Minecraft movement and existing adaptive cruise/orbit assist. No need for individual engine controls. In space, there is no aerodynamic wing lift or weight requirement; inertia and controllability still matter. Preserve existing safety boundaries and solar heat. Do not assume a ship capable of flying in vacuum can launch from every planet.

### Ship designer
Use a bounded compatible hardpoint layout with modular hull extensions rather than unconstrained moving block structures. Players can reposition, rotate and mirror modules where supported; validate occupied volume, connections to hull, clearance for the entire nacelle rotation sweep and exhaust, cabin access, landing footprint, and seat/cargo integrity. Asymmetry is legal if controllable. Preview the same final geometry and thrust pivots as runtime. Paint primary hull, secondary panels, trim and engine glow where supported; optional per-module overrides and dye-based colour palette are proposals. Colours are purely cosmetic, persistent per ship, synchronized to clients, not a gameplay score bonus. Do not generate a new texture per colour combination; use tintable material regions. Keep all module meshes and animated thruster pivots in genuine editable .bbmodel sources under art/models/ships and retain .blend if used. Model authoring availability is still an unresolved implementation blocker.

### Flight readiness and statistics
Separate hard validation from performance scoring. Invalid connections, missing pilot/control/propulsion, obstructed thruster motion, inadequate attitude authority or insufficient essential power (if power is implemented) must not be hidden by a high average score. Prevent only the unsafe/unsupported operation; allow parked refit and recovery. For takeoff calculate vertical force available after control reserve, loaded mass (including passengers and a bounded cargo weight scheme), and local gravity. Lift margin = available vertical thrust / (mass * local gravitational acceleration), with a separate zero-g case. Hover needs margin >= 1; recommend a launch safety reserve (initial proposal 1.2, subject to testing). At zero g evaluate translation and rotation instead, not infinite lift score. Calculate net torque about centre of mass using thrust directions and lever arms; check authority across flight axes including braking and nacelle sweep. Prefer a bounded simplified allocation solver and test asymmetric layouts; not a full rigid-body simulation promise. Cap physics complexity. Cargo mass is abstract/balanced, not real-world tonnes inferred from blocks.

Display live dry/loaded/worst-case mass, upward thrust, lift margin for chosen world, forward acceleration, braking, manoeuvrability, cruise drive capability, power headroom if used, environmental/thermal/radiation protection, actual seat count and cargo slots. Distinguish actual versus hypothetical fully loaded stats. Recompute on inventory/module/crew/world changes, validate on server immediately before departure. Do not strand players by deleting equipment or cargo; restrict refits that would remove occupied seats or filled containers.

Recommended UI: a context-specific Space Performance score 0–100 with component scores for acceleration, braking/control, cruise capability and protection; optional separate mission ratings (cargo/exploration/passenger) so freight designs are not automatically bad ships. Fixed weights and thresholds are not approved yet. If a hard prerequisite fails, show NOT READY and explicit reasons independently of score; a vacuum-ready vessel may be unable to lift on Earth/Jupiter, and a surface-ready ship may lack a required interstellar drive. Show exact correction suggestions (add lift thrust, redistribute cargo, unblock engine, increase protection). Colour and decorative features do not influence score. No artificial universal pass score. Readiness is environment and route specific; validation must use the same calculations as actual flight, not a cosmetic GUI rating.

### Verification
Prototype tilt animation, thrust orientation, hover and landing first. Test loaded/unloaded Earth, Moon, Mars and zero-g; insufficient lift, asymmetric layout, blocked exhaust/rotation, full cargo and passenger changes, safe braking, refit persistence, paint synchronization, two-player transfer and reconnect. Only expand modules and travel scales when the base vehicle and shared region ownership are reliable. No ship runtime code or assets in this documentation change.
