# SpaceSoul

A Minecraft Java Edition 1.20.1 Forge mod focused on immersive space exploration and eventually seamless-feeling travel between space and planets.

The long-term vision includes procedurally generated, physically approachable cube-shaped planets with individual explorable surfaces and believable planetary sizing. Exact scale and technical implementation are still being designed.

## Current status

First test version: 0.1.0-alpha.1. Build passed and the owner confirmed the initial gameplay test checklist works. This is the first tested baseline; see [Actions](https://github.com/Cyberspectraa/SpaceSoul/actions) for build status and [Releases](https://github.com/Cyberspectraa/SpaceSoul/releases) for successfully published JARs. Rockets are deferred.

## Testing the mod (once builds are available)

1. Use Minecraft 1.20.1 with Forge 47.4.10 (or compatible newer 47.x) and Java 17.
2. Open [Releases](https://github.com/Cyberspectraa/SpaceSoul/releases) for a downloadable mod JAR, once publishing is configured. If a test build is only available through [Actions](https://github.com/Cyberspectraa/SpaceSoul/actions), open the successful run and extract its artifact ZIP to obtain the mod JAR.
3. Open your Minecraft instance's `mods` folder and remove any older SpaceSoul JAR. Put the new mod JAR there.
4. Launch Minecraft using Forge. Use a separate test world and follow the test instructions for that build.
5. If something breaks, share the SpaceSoul build version, what you did, and any crash report or latest.log (remove sensitive information before sharing publicly).

You should not need to compile the mod yourself.

## First-version test
1. Create a new test world with cheats enabled. Stand on solid ground.
2. Enter `/spacesoul space` in chat. You should arrive in an empty night-sky dimension with temporary flight.
3. Use W/A/S/D to move, Space to rise, Shift to descend. This is placeholder vanilla flight, not the final inertia system.
4. Enter `/spacesoul return` to go back to your departure point (or a safe Overworld spawn fallback).
5. Confirm Survival flight is no longer granted if it was not available before entering. Test re-entry and relogging in space if possible.

Known limitations: vanilla sky, no planets, no custom zero-gravity, no rockets. Flight-mod compatibility and multiplayer behavior are not yet verified. This is an alpha test build.

## Development notes

- [Project context and development rules](AGENTS.md)
- [Changelog](CHANGELOG.md)

The initial milestone is a space dimension and teleportation for testing. The exact flight behavior and other future features will be refined with the project owner.
