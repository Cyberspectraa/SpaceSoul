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
- CI build and JAR packaging passed ([run 51394106242](https://github.com/Cyberspectraa/SpaceSoul/actions/runs/51394106242)); [v0.1.0-alpha.1](https://github.com/Cyberspectraa/SpaceSoul/releases/tag/v0.1.0-alpha.1) published.
- Owner reported all initial in-game checks working, including teleportation, flight, void protection, safe return and removal of temporary flight on return.
- First owner-tested baseline established. Dedicated server, relogging, mod compatibility and further edge cases remain unverified.
