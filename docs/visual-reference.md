# Cosmic Horizons visual reference

Owner supplied archive: CosmicHorizons-0.1.0.4.zip. Owner states they have the necessary permissions to use the reference mod to help SpaceSoul. Archive inspected in the development chat, not committed to this repository. Reattach the original archive if its contents are unavailable in a future session.

## Provenance
- Cosmic Horizons, mod ID cosmos, credited to GHO__ST in META-INF/mods.toml.
- Archive filename 0.1.0.4; embedded mods.toml declares 0.1.0.3, Minecraft 1.20.1, JavaFML loader 47+, CC-BY-NC-SA 4.0.
- Compiled Java classes and resource files, not a complete Java source project. Contains bundled SoulShade-Forge-1.0.0.jar; its separate permissions and compatibility must not be presumed.
- Owner permission statement recorded; scope and terms of any separate permission have not been independently verified. Use as inspiration by default. Before redistributing actual assets or adapted code, document the applicable permission, attribution, license and provenance (including third-party dependencies). Do not commit the supplied archive or import a dependency wholesale.

## Inspected resources and useful directions
Paths relative to the archive's top-level CosmicHorizons-0.1.0.4 directory:
- data/cosmos/universe/solar_system/planet/earth.json: cube shape in default cosmos model, Overworld dimension association, scale, rotation, albedo/night/specular/normal maps, atmosphere, clouds, sky and orbital bodies. Useful architectural reference for separating planet data from rendering. Do not assume its scale is appropriate for SpaceSoul.
- assets/cosmos/soul/shaders/include/math/cube_atlas.glsl: six-face direction/atlas mapping. Useful to investigate consistent texture orientation across faces.
- assets/cosmos/soul/shaders/include/math/rounded_cube.glsl: rounded cube intersection/distance helpers. Potential inspiration for atmosphere shells while preserving cubic surface geometry.
- assets/cosmos/soul/shaders/core/universe/planet/surface/ and surface/lod/: separate surface and distant rendering shaders.
- assets/cosmos/soul/shaders/core/universe/planet/atmosphere/ and cloud/: separate atmosphere and cloud shader layers.
- assets/cosmos/soul/shaders/include/sky/skybox/ and shaders/program/sky/skybox/: procedural stars and skybox effects.
- assets/cosmos/soul/shaders/program/sky/: atmosphere, fog and compatibility-related effects.

## Recommended implementation order (not yet implemented)
1. Validate alpha.2 movement and Earth landing before changing rendering.
2. Original custom starfield and black background, scoped to SpaceSoul dimension.
3. Improve cubic Earth with face-consistent textures, directional sunlight and optional cloud/atmosphere layers.
4. Introduce reusable planet rendering and data definitions; use deterministic generation, caching and LOD as needed.
5. Keep shader effects optional and test performance, shader-pack compatibility and dedicated server isolation.

SpaceSoul remains independent, with cubic procedural explorable planets and its own scale and travel architecture. No Cosmic Horizons code, textures, binaries or dependencies were incorporated in this documentation update.

## Alpha.3 implementation
Applied the reference's separation of sky, planet surface, atmosphere and cloud layers as inspiration. SpaceSoul uses original directional noise fields and colored meshes, not Cosmic Horizons shader code or assets. Sky geometry is cached on GPU; planet surface colors and cloud fields are cached, with distance-dependent sampling. No SoulShade dependency. Full atmospheric scattering, actual Overworld terrain imagery and shader pack integration are not implemented.

## Alpha.4
Extended the shared celestial-model approach to Earth sky and space. Original cube meshes and procedural materials only; no Cosmic Horizons assets or shader code reused. The reference's Earth sky body/orbit configuration inspired sharing bodies across views; SpaceSoul uses its own physical ratio data and simplified orbital frame.
