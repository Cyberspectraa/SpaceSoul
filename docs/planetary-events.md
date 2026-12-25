# Living Solar System research and roadmap

User requested square rings matching cube bodies, visible surface skies, realistic-inspired weather/events, space asteroids, live 3D atlas and simple green/orange/red risk icons. Preserve two custom controls and existing recorded audio. Do not introduce ordinary weather to airless worlds.

## Sources and design
- NASA Cassini rings FAQ: https://science.nasa.gov/mission/cassini/faq/ — all four giant planets have rings. https://science.nasa.gov/mission/cassini/science/rings/ — Saturn's structure and Enceladus E-ring connection. https://science.nasa.gov/uranus/facts/ — narrow/faint rings and tilted axis. Square ring geometry and approximate band radii are SpaceSoul artistic adaptations.
- Mars https://science.nasa.gov/mars/facts/ — dust storms, seasonal effects, polar ice; implement dust fog and particles first.
- Venus https://science.nasa.gov/venus/venus-facts/ — hot dense atmosphere, sulfuric acid clouds. Dense cloud haze, not acid rain at ground. Future altitude-dependent clouds/pressure and lightning-like effects only if evidence or labeled fiction.
- Titan https://science.nasa.gov/saturn/moons/titan/facts/ — methane/ethane weather and surface liquids. Initial visual showers; future methane fluids/lakes.
- Mercury https://science.nasa.gov/mercury/facts/ — impacts and temperature extremes; vacuum/no ordinary rain. Moon and small moons similarly use meteoroid activity, not atmospheric storms.
- Io https://science.nasa.gov/jupiter/jupiter-moons/io/facts/ — volcanism and radiation; initial plume visuals. Enceladus https://science.nasa.gov/mission/cassini/science/enceladus/ — icy jets. Triton https://science.nasa.gov/neptune/moons/triton/ — nitrogen frost and geysers. Europa plume evidence remains uncertain; present plume effects as inspired/gameplay adaptation, not confirmed frequent events.
- Solar storms https://science.nasa.gov/sun/solar-storms-and-flares/ — radiation events and solar activity. Use Core warnings, not audible vacuum thunder.
- Asteroids https://science.nasa.gov/solar-system/asteroids/facts/ and https://science.nasa.gov/solar-system/10-things-whats-that-space-rock/ — sparse main belt, comets and other small bodies. Initial cosmetic local encounter cells in belt; not dense movie-style obstacle course.

## Implemented in alpha.4 source
Square rings for four giants shared with atlas and celestial sky. Shaded cube atlas models with same simulated body centers, rotations, sampled orbital paths, relative risk I/II/III (green/orange/red) with hazard reason. Green Earth, orange hazardous expeditions and red extreme conditions; not a guarantee of safe landing or full simulation. Scheduled deterministic game-time events with local particles, fog, contextual HUD, increased unshielded outdoor exposure. Core protects. Asteroid encounter visual cells only. No new generated audio or keys.

## Next physical systems
1. Verify all rendering, map layout and event timings on client/server, add configurable event frequency/accessibility and a data-driven registry.
2. Real local vent blocks, geyser columns and non-destructive meteor encounter sites, new crater terrain, region-specific storms and lunar ice. Avoid random destruction of bases.
3. Persistent asteroid clusters, mining/resources and stable coordinate sectors. Add belt travel waypoint through atlas once typed actions replace numeric target slots. Comets, Kuiper belt, Ceres/Charon and more moons afterwards.
4. Atmospheric exploration of giant planets: clouds, wind, lightning, pressure layers and escape boundaries; no fake solid ground. Ring debris as a physical region only with coordinate isolation.
5. Solar storms, radiation belts, auroras, eclipses and Core shield upgrade balance; use existing recordings or clearly licensed sourced effects only. No continuous forced damage to protected explorers or additional clutter.

## Alpha.7 visual transitions
WorldHazards.sample returns smooth event strength based on deterministic game time (120-tick ramps or one third duration if shorter). Sky, fog, custom local effect opacity/density and unshielded event damage share the envelope. Custom meshes replace generic particle calls; visuals remain illustrative, no actual meteor impacts, eruptions, fluids or terrain destruction. Effect caps 192/96/36 by particle quality; shelter and high-cosmic-speed guards. No generated audio. Client tests needed.

## Alpha.8 rendering revision
Owner reported strange visuals when turning camera in alpha.7. Replace camera-derived billboard orientation with velocity/world axes and continuous view-angle opacity. Four original alpha masks for dust/plumes/streaks/crystals, gentle near/distance/fog fading and smooth giant cloud sheets. Keep synchronized six-second event ramps and hazard rules. This is a low-cost textured volume approximation, not raymarched volumetric clouds. Actual client render tests remain necessary.
