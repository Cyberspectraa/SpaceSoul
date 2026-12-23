# SpaceSoul

A Minecraft Java Edition 1.20.1 Forge mod focused on immersive space exploration and eventually seamless-feeling travel between space and planets.

The long-term vision includes procedurally generated, physically approachable cube-shaped planets with individual explorable surfaces and believable planetary sizing. Exact scale and technical implementation are still being designed.

## Current status

Current test version: 0.1.0-alpha.2 (build and gameplay verification pending). The previous alpha.1 passed the owner's initial gameplay checklist and remains the tested baseline; see [Actions](https://github.com/Cyberspectraa/SpaceSoul/actions) for build status and [Releases](https://github.com/Cyberspectraa/SpaceSoul/releases) for successfully published JARs. Rockets are deferred.

## Testing the mod (once builds are available)

1. Use Minecraft 1.20.1 with Forge 47.4.10 (or compatible newer 47.x) and Java 17.
2. Open [Releases](https://github.com/Cyberspectraa/SpaceSoul/releases) for a downloadable mod JAR, once publishing is configured. If a test build is only available through [Actions](https://github.com/Cyberspectraa/SpaceSoul/actions), open the successful run and extract its artifact ZIP to obtain the mod JAR.
3. Open your Minecraft instance's `mods` folder and remove any older SpaceSoul JAR. Put the new mod JAR there.
4. Launch Minecraft using Forge. Use a separate test world and follow the test instructions for that build.
5. If something breaks, share the SpaceSoul build version, what you did, and any crash report or latest.log (remove sensitive information before sharing publicly).

You should not need to compile the mod yourself.

## Alpha.2 test
1. Use a separate test world with cheats enabled. Stand on safe solid ground.
2. Enter `/spacesoul space`. You should face a blue-green cubic Earth.
3. Hold W for a few seconds, then release it. You should keep drifting. Turn the camera and verify you keep your old direction until thrust changes it.
4. Press X to brake; hold Ctrl while thrusting to boost. W/S follow the camera pitch, A/D strafe, Space/Shift change altitude. The brake key is configurable in Controls > SpaceSoul.
5. Approach Earth to land automatically in the Overworld, at your previous safe Overworld location or a safe spawn fallback.
6. Re-enter space and test `/spacesoul return`. Check that temporary Survival flight is removed and ordinary walking works.
7. If possible, relog while in space and verify that momentum resets and normal space controls still work.

Known limitations: temporary Earth test scale and visual mesh, no geographic landing mapping, vanilla night sky, void-height rescue, no other planets or rockets. Inertial movement uses existing vanilla flight packets; dedicated server and flight-mod compatibility remain unverified.

## Development notes

- [Project context and development rules](AGENTS.md)
- [Changelog](CHANGELOG.md)

The initial milestone is a space dimension and teleportation for testing. The exact flight behavior and other future features will be refined with the project owner.
