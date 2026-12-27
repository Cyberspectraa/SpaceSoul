# Editable SpaceSoul model sources

Owner requirement (2026-12-27): every new or substantially revised custom non-cube 3D model must be made in Blockbench or Blender and supplied as a real, editable .bbmodel project. A multi-part cuboid model counts as a non-cube model. Use Blockbench as the default for Minecraft assets and Blender for geometry or animation where appropriate; retain .blend originals when Blender is used.

## Folder convention

Use `art/models/<category>/<asset_id>.bbmodel`, e.g. `art/models/creatures/<asset_id>.bbmodel`, `art/models/equipment/<asset_id>.bbmodel`, or `art/models/blocks/<asset_id>.bbmodel`. Keep any associated source textures and animation data with the model or use valid relative/embedded references. Record the authoring tool/version, export path in the Forge mod, texture dependencies and any conversion steps in a nearby asset note. Keep source assets outside src/main/resources; only required runtime exports belong in the JAR.

## Acceptance before handoff

1. Author the geometry in Blockbench or Blender (scripts run in the authoring application are acceptable). For Blender models, retain both .blend and editable Blockbench representation; verify the conversion is usable.
2. Open the .bbmodel in Blockbench to inspect the actual geometry, pivots, textures/UVs and animations as relevant. No placeholder files or hand-written project files in lieu of using the requested authoring tool.
3. Export or integrate the same model into the Forge runtime; verify that textures and animations match and that the model works in Minecraft.
4. Commit the editable project and required dependencies; provide the owner a link to the .bbmodel and related source files. If a necessary application is unavailable, identify the blocker rather than claim authoring or review happened.

Ordinary single cubes need no separate source model. Mathematical sky/orbital geometry, shaders and generated terrain are runtime systems, not hand-authored model assets. Custom non-cube meshes used by effects still require editable projects. This is a forward-looking rule, not a claim that legacy assets already have projects. No new models are included in this documentation-only commit.
