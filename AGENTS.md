# SpaceSoul — source context and development rules

This file is the persistent project brief for contributors and AI development sessions. Read it, CHANGELOG.md, README.md and relevant source files before changing the project. GitHub is the source of truth; do not rely on chat memory alone.

## Confirmed project direction
- Project owner: Cyberspectraa. Repository: https://github.com/Cyberspectraa/SpaceSoul
- Minecraft Java Edition 1.20.1, Forge 47.x, Java 17. Use ForgeGradle; do not change Minecraft version or loader without owner approval.
- Vision: immersive space exploration, free flight in space and eventually natural-feeling transitions between planets and space.
- Long-term requirement: real procedurally generated planets in the space dimension, each with its own explorable surface and accurate/believable planetary sizing. Players should be able to approach planets physically rather than selecting fixed teleport destinations. All planets must be cube-shaped, not spherical, to preserve Minecraft's visual identity. Exact physical scale and units are not yet agreed.
- First milestone: a dedicated space dimension and a command to teleport into it for testing. Rockets are explicitly deferred.
- Make installation, updating, and testing easy for a non-technical owner. GitHub should provide compiled JARs; do not require local Java/Gradle/Git commands for ordinary testing.
- Interpret informal owner requests into precise requirements. Challenge poor designs constructively; clarify only consequential ambiguity. Distinguish confirmed requirements from recommendations.

## Proposed, not yet implemented or finalized
- Mod ID and space dimension: `spacesoul` and `spacesoul:space`.
- Operator-only `/spacesoul space` and `/spacesoul return` (return to the previous location safely).
- Empty space with a custom starfield and no ordinary terrain, weather or mobs; free flight with zero-gravity and possibly inertia.
- One central space dimension linking future planetary worlds. Hide dimension transitions as far as feasible; never promise loading-free transitions.
- Planet architecture recommendation (not approved or implemented): deterministic generation from the world seed with stable planet identities, positions, cube edge lengths and terrain seeds; persistent surface changes; efficient distant cube/LOD rendering and on-demand surface chunks rather than generating entire planets as blocks. Keep planet data independent of rendering and surface storage. Plan for coordinate precision, scale mapping, multiplayer consistency and transitions from the outset. Do not silently substitute decorative planets for explorable ones, or choose a scale compression ratio without owner agreement.
- Cube planet design recommendation (not yet approved): six explorable faces with local gravity and consistent terrain across edges; investigate face transitions, corners, coordinate mapping and surface orientation before implementing. Exact gravity and face traversal behavior remain undecided.
- Phase 1 excludes rockets, oxygen/suffocation, planets/moons, stations, fuel, crafting/progression and planetary gravity unless the owner changes scope.

## Visual reference
- Owner supplied Cosmic Horizons as a permitted visual/technical inspiration reference. Read [docs/visual-reference.md](docs/visual-reference.md) for inspected resources, provenance and reuse constraints. Prefer original modular implementations; do not assume permission for bundled third-party code or copy the reference's scale, architecture or assets indiscriminately.

## Development rules
1. Inspect the current repository and changelog before coding. Preserve existing work and avoid unrequested changes.
2. Prefer simple, maintainable, performant designs. Consider dedicated servers, multiplayer authority, client/server separation, mod compatibility, persistence, edge cases and safe return/respawn behavior.
3. Keep code modular; avoid unnecessary dependencies and systems. Never expose secrets or credentials in this public repository.
4. Use Git version control and meaningful commits. Keep changes focused and reversible. Review changed files before committing.
5. Update CHANGELOG.md whenever a meaningful change is made. Update this file when the owner approves a new project-wide rule, scope decision, or architectural direction; keep proposals clearly marked. Update README.md when user-facing instructions change.
6. Configure GitHub Actions for reproducible Java 17 builds on main. Prefer directly downloadable versioned JARs via GitHub Releases if release publishing is supported; Actions artifact ZIPs are a fallback. Do not label a failed or unverified build as playable.
7. Check build results when accessible; report actual status, known issues, and what remains untested. Compilation success is not in-game verification. Ask the owner to test gameplay with specific, simple steps.
8. Every testing handoff should provide an exact version/build identifier, direct download or repository link, what changed, and concise install/test instructions. Explain failures in plain language. Never invent a JAR link or build result.
9. Do not add large gameplay systems before the foundation is working. Keep owner approval for major design changes.
10. Start each new session by reading these files and the current repo state; end each development iteration by recording changes and outstanding issues.

## Current status
0.1.0-alpha.5: owner confirmed 1 block = 1 cubic metre (1 m edge), requested real body sizes, real Earth spin and Earth/Sun/Moon orbits and larger apparent surface Sun/Moon. Physical model uses one metre per space block, actual mean diameters, elliptical Keplerian Earth and Moon orbits, sidereal spin and axial tilt, tidally facing Moon, sunlight shared across surface/space. Earth-centred translating frame keeps local entry near origin; Earth centre 12 million metres ahead and rotating landing bounds match mesh. Distant celestial coordinates use doubles, not Minecraft chunks. Overworld sky-only magnification 8x is a deliberate visual compromise; visible simultaneously only when phase and horizon allow. One Minecraft day equals one model solar day, synthetic epoch, not live ephemeris. Flat Overworld represents one reference equatorial meridian; normal vanilla terrain lighting retained. Moon/Sun outside vanilla world-border travel until rebasing/long-distance navigation; not landable. Space-only void damage prevention replaces old low-altitude rescue; extreme vertical coordinates reset. Added operator /spacesoul look earth|moon|sun to aim for testing. Flight unchanged. User screenshots show alpha.4 ran, but bodies tiny; build passed (run 51400301298). CI and gameplay alpha.5 pending.

## Alpha.4 baseline
0.1.0-alpha.4: owner requested Sun and Moon, accurate relative sizes and 3D bodies visible from Earth/Overworld. Shared SolarSystem model uses a single temporary scale based on the existing 128-block Earth; actual reference diameters and mean distances are recorded in docs/celestial-scale.md. Circular inclined lunar orbit using the 29.53-day synodic cycle in an Earth-centred fixed-Sun reference frame. Original cubic cratered Moon and glowing cubic Sun, shared illumination direction with Earth, distance-sorted rendering, custom Overworld sky using same bodies and normal daylight cycle. Vanilla world lighting, clouds and weather retained; sky override may conflict with other sky mods. No lunar landing, eclipse simulation, actual astronomical ephemeris or final scale decision. Owner reports alpha.3 visuals look good, flying works but feels awkward; retain flight for this update and prioritize controls refinement later. CI passed; owner screenshots confirm rendering, with Sun/Moon too small and planet scale/orbits needing improvement.

## Alpha.3 baseline
0.1.0-alpha.3: owner requested comprehensive space visuals and an improved skybox inspired by Cosmic Horizons. Dedicated Forge dimension effects now replace vanilla sky/cloud/weather rendering, set black fog and extend fog distances in space only. Original GPU-cached directional galaxy dome and varied fixed star layers; original higher-detail cube Earth with continuous directional surface fields, day/night lighting, atmospheric shells, slow moving clouds and distance-dependent surface detail. No external assets or code imported. Flight, landing, Earth scale, dimension height and safety logic unchanged. Shader packs, low render distance, upgrades of existing worlds and in-game visuals not yet verified. CI passed (run 51398749826); owner reports visuals look good and flight works but feels awkward.

## Alpha.2 baseline
0.1.0-alpha.2: owner requested zero-gravity inertia and Earth as the home planet. New source adds camera-directed thrust, momentum retained without input, configurable X brake and Ctrl boost; vanilla flight remains the underlying collision/network transport, and server void guard remains. Earth is a fixed-position cubic prototype with stylized continents, shared client/server geometry and proximity-triggered return to the Overworld. It uses a temporary 128-block test cube at (0,128,192), NOT an agreed permanent astronomical scale. Earth landing uses the safe saved Overworld departure point or safe spawn fallback, not mapped geographical coordinates. Other planets, six-face traversal, custom sky, true seamless transition and authoritative custom flight networking remain future work. Build succeeded (run 51396601612); owner gameplay verification not fully recorded.

## Previous tested baseline
0.1.0-alpha.1 source implementation: Forge 47.4.10 / Gradle 8.10 / Java 17 setup adapted from Season2-Core (build configuration only), empty dimension, operator travel commands, temporary vanilla ability-based flight, void safety guard, and CI with prerelease publishing. Vanilla fixed-night sky is a placeholder. Custom flight, custom rendering, procedural planets and seamless transitions remain pending. Build succeeded ([CI run](https://github.com/Cyberspectraa/SpaceSoul/actions/runs/51394106242)); v0.1.0-alpha.1 was published and the owner confirmed the initial in-game checklist passes (entry and return commands, Survival flight, void protection and removal of temporary flight on return). This is the first owner-tested baseline. Dedicated server, relogging, other mod interactions and edge cases are not yet verified.
- Use a fresh version in gradle.properties for every changed test release; never overwrite a published version.
- Initial return restores the saved location if safe, otherwise uses the Overworld spawn area when safe. Flight is temporary and uses the player's saved ability state; external flight mods and mode changes need testing.

