# Changelog

All meaningful SpaceSoul changes are recorded here. Unreleased changes are not proof of a successful build or gameplay test. Each published test version should have its own entry and build/test status.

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
- Source prepared; CI and gameplay pending. Overworld sky mod and shader compatibility unverified.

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
