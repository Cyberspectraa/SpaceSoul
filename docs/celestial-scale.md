# Celestial scale (alpha.4 prototype)
The owner requested accurate relative dimensions. Retain the existing temporary 128-block Earth edge and apply one conversion (128/12742 blocks per km) to diameters and mean distances. This is a test-scale conversion, not a final scale commitment. A cube's edge represents the astronomical diameter; apparent angular width varies with orientation and is not identical to a sphere.

| Body | Diameter km | Edge blocks (approx) | Mean distance from Earth km | Distance blocks (approx) |
|---|---:|---:|---:|---:|
| Earth | 12742 | 128 | — | — |
| Moon | 3474.8 | 34.91 | 384400 | 3861 |
| Sun | 1391400 | 13977 | 149597870.7 | 1502804 |

Model: fixed Sun direction in an Earth-centred reference frame, circular lunar orbit with 5.145 degree inclination and 29.53059 Minecraft-day synodic cycle. The Overworld local frame tracks the vanilla daylight angle. This is an approximation, not a real-date ephemeris or full orbital dynamics simulation. No eclipses, Moon surface dimension, heat, or sunlight-based world-lighting changes. The existing void guard, movement and Earth landing are unchanged. No automatic travel to Sun/Moon. Large-scale navigation remains a later task.

References:
- NASA Earth facts: https://science.nasa.gov/earth/facts/
- NASA Moon fact sheet: https://nssdc.gsfc.nasa.gov/planetary/factsheet/moonfact.html
- NASA Sun fact sheet: https://nssdc.gsfc.nasa.gov/planetary/factsheet/sunfact.html
- NASA Sun comparison: https://spaceplace.nasa.gov/sun-compare/en/

Owner feedback on alpha.3: visuals look good, flying works but feels awkward. Future flight refinement should preserve inertia while making braking and maneuvering easier.
