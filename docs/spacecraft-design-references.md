# Spacecraft design reference library
2026-12-30. Owner requested research into ship plans for future design. References are external inspiration, not assets for redistribution or instructions to copy franchise geometry. The owner visually approved Nomad CRT cockpit R2 and Swift CRT cockpit R3; neither is in-game validated or integrated. The subsequent full Swift scout (8.07 m long) is not approved: owner identified gaps, awkward snout, exposed wing/thruster connections and compressed proportions that make the cockpit look separate from the hull. Rework around approved cockpit and actual volume, rather than scaling the pilot or repeatedly patching the same nose.

## Reference sources and lessons
| Reference | Type | Lesson |
|---|---|---|
| [Elite Dangerous 3311 edition blueprints](https://elite-dangerous-blog.com/post/elite-dangerous-ship-blueprints-august-2025-editions) | Community orthographic drawings; Eagle, Viper, Diamondback, Type-6 | Compare silhouette, wing roots, landing footprint and relative cockpit placement across roles. Treat dimensions as fan reference, not verified engineering. |
| [Elite Dangerous Ship Anatomy](https://siriuscorp.cc/edsa/) | Community annotated views | Useful for location of exterior systems and multi-view planning. |
| [Origin 100 series](https://robertsspaceindustries.com/en/comm-link/transmission/17814-Origin-100-Series) | Official fictional ship overview | Continuous hull, compact solo cabin, role-specific variants. Do not adopt luxury styling or scale blindly. |
| [Aegis Sabre Raven production artwork](https://rickmoney.artstation.com/projects/Dx5aOR) | Developer portfolio | Angular skin transitions, integrated wing roots and landing hardware. No military role or weapon additions implied. |
| [Avenger Titan](https://starcitizen.tools/Aegis_titan) | Community ship reference | Separate pilot access and usable cargo volume. |
| [Xi'an Scout concept model](https://robertsspaceindustries.com/en/comm-link/transmission/13954-Xian-Scout-Available) | Official development article | Test moving assemblies, landing gear and cockpit in a concept model before final mesh. |
| [NASA X-15 cutaway](https://www.nasa.gov/image-article/x-15-cutaway-drawing/) | Real vehicle technical illustration | Continuous fuselage with distinct internal volumes and a nose housing equipment; not a VTOL analogue. |
| [NASA Space Shuttle diagrams](https://www.nasa.gov/gallery/space-shuttle-technical-diagrams/) | Real vehicle technical drawings | Crew/cargo/propulsion separation, physical access and arrangement. More useful for Nomad and carriers than small scouts. |
| [No Man's Sky Voyagers](https://www.nomanssky.com/voyagers-update/) | Official game feature overview | Modular, traversable ship interiors and group gameplay; later fleet/vehicle work. |

## Proposed planning workflow for every new hull
1. Define role, crew capacity, actual useful cargo, desired access and propulsion concept; record non-goals.
2. Draw top, side, front and underside orthographic views at a common scale; include a 0.6 x 1.8 m player, seat and eye anchors. 16 model units per metre.
3. Allocate volumes in a longitudinal cutaway: cockpit/footwell, avionics/sensors, cargo, energy/propulsion fictional subsystem envelope and structural attachments. Avoid claiming real propulsion engineering; do not add gameplay fuel or modules without approval.
4. Establish continuous fuselage cross-sections with meaningful nose shape and canopy shoulder transition. Plan load-path-like mounts and fairings around moving joints, keeping functional rotation clearance. Check landing gear footprint against estimated centre of mass for plausible static stability; no claim of physical certification.
5. Check all open/closed and swept envelopes of canopy, hatch, legs, pods; verify exhaust paths, entry access, collision and no overlapping coplanar surfaces. Model attachment is distinct from unwanted clipping. Inspect all angles, not just camera hero view.
6. Review a plain blockout before details/textures; approve proportions first. Test pilot view at normal FOV and compare all relevant reference views. Retain original editable source with model tool provenance and exact runtime export checks. Use required Blockbench/Blender workflow and disclose unavailable applications.
7. Apply SpaceSoul shared retro materials and CRTs; then owner visual approval, runtime implementation and actual client/multiplayer validation.

## Swift next design proposal
Keep approved cockpit R3 dimensions, seat, CRT angles and free-look. Do not force a fixed 8 m length. Start exploring 9–10 m length and a deeper continuous fuselage as a provisional range only; verify fit before locking dimensions. Nose should taper continuously from cockpit shoulders to a useful sensor/avionics compartment, without a separately stuck-on snout. Reserve a genuine small cargo compartment behind pilot and separate rear drive volume. Integrate front/rear lift pods with broad structural roots and shrouded fixed mounting hardware; exposed moving pivot only where necessary, full sweep free. Keep scout silhouette and one-seat purpose distinct from Nomad. Do not replace existing runtime ship until approved. No final new geometry or palette in this document.

## Owner approval — 2026-12-30
Swift Hull Revision 2 / Volume Study (9.49 x 5.90 x 3.28 m) approved for use as the small fast scout baseline. Nomad is medium slow. See [ship classes](ship-classes.md). The earlier provisional dimension range is superseded by the approved blockout; final materials, complete animation/collision tests and runtime integration remain pending. Do not restart the hull design without a specific reason and owner review.
