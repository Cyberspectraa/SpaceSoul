# Changelog

All meaningful SpaceSoul changes are recorded here. Unreleased changes are not proof of a successful build or gameplay test. Each published test version should have its own entry and build/test status.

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
- Source implementation prepared; CI and in-game behavior not yet verified at time of commit.
- The prerelease workflow publishes only after the build and JAR checks pass; in-game testing is still required.
