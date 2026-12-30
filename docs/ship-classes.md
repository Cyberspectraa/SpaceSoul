# Ship classes — rebuild
Owner decision, 2026-12-30. Swift is a small fast ship; Nomad is a medium slow ship. These are distinct roles, not a linear upgrade ladder.

| Hull | Size | Speed class | Intended role |
|---|---|---|---|
| Swift S-2 | Small | Fast | Solo scouting, rapid exploration, light cargo |
| Nomad N-01 | Medium | Slow | Utility transport, extended expeditions, cargo and walkable cabin |

Size describes usable hull volume, layout and intended occupants, not length alone. Speed describes relative handling and travel performance; exact maximum speed, acceleration, turn rate, braking, mass and capacities are open balance decisions. Proposed design: Swift trades interior/storage volume for quick acceleration and maneuverability; Nomad trades speed for cargo, cabin, bunk and life support. Both must remain practical for interplanetary trips; slow must not mean tedious. No arbitrary new fuel, progression, combat or upgrade rules. Existing 9/54 slots are compatibility baselines, not final balance. Future large ships and carriers are established long-term direction but no additional active size or speed classes are locked here.

## Approved Swift baseline
Owner approves Hull Revision 2 / Swift Volume Study (9.49 x 5.90 x 3.28 m), with CRT cockpit R3, continuous tapered nose, deeper fuselage, integrated wing roots, covered lift-pod mounts, small external cargo compartment and twin rear main drives. Rejected earlier 8.07m hull remains historical. Archive of approved self-contained HTML preview with embedded geometry and atlas: [Swift volume study](../art/rebuild/Swift_Volume_Study/Swift_volume_study.html). The previously delivered editable pack is Swift_Volume_Study_model_pack.zip; original editable source Swift_CRT_scout.bbmodel. Preview includes illustrative reserved equipment volumes, not new machinery. Approved shape and proportions should not be silently changed during texturing. Scripted geometry prototype, not native Blockbench/Blender authored or validated. Preserve editable source and meet authoring requirement before final runtime integration.

## Nomad baseline
Medium slow utility hull, approved CRT cockpit R2 as visual direction, walkable cabin with functioning cargo, bunk/ship respawn and life support. Exterior redesign around that cockpit remains to be approved; no final new dimensions. Do not shrink cabin to meet an arbitrary length or make Swift and Nomad use identical handling.

## Shared implementation
Use one hull/role definition system and shared cockpit, propulsion, seating, cargo and transition logic. Keep class labels readable and distinct from numerical attributes; no new gameplay stat score without explicit balance review. Test the Swift is meaningfully faster and Nomad meaningfully more useful for cargo/living on board without either becoming obsolete. Validate actual Minecraft fit, full animation envelopes and multiplayer travel before acceptance. No runtime changes in this decision.
