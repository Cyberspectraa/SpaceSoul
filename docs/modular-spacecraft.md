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
