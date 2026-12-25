# Celestial scale (alpha.5)
Owner confirmed: one Minecraft block is one cubic metre, i.e. a one-metre edge. The cubic model edge represents the mean spherical diameter (not equal volume).

| Body | Mean diameter / edge (metres or blocks) | Orbital semimajor axis (metres) |
|---|---:|---:|
| Earth | 12,742,000 | 149,597,870,700 around Sun |
| Moon | 3,474,800 | 384,400,000 around Earth |
| Sun | 1,391,400,000 | — |

One Minecraft solar day = one simulated Earth day. Earth uses a 365.25636-day sidereal year, eccentricity 0.0167, 23.9345-hour sidereal rotation, 23.44-degree obliquity. Moon uses 27.321661-day sidereal orbit, eccentricity 0.0549, inclination 5.145 degrees, with a tidal-facing frame. Elliptical Kepler model, arbitrary starting epoch, no perturbations or actual date ephemeris. The orbital geometry is heliocentric; rendering translates to an Earth-centred inertial local frame rather than moving Minecraft chunks around the Sun. Earth centre is (0,128,12000000); entry remains (0.5,128,0.5), safely outside its rotating diagonal. Mesh and proximity use the same rotation; landing margin is 100 km.

The Sun/Moon look tiny at true angular size (~0.5 degrees for spheres). The owner requested larger sky bodies, so Overworld sky meshes have an explicit 8x apparent-radius multiplier; physical sizes and space distances are unchanged. This is an aesthetic approximation, not a physically exact angular size. Moon and Sun can share the sky when phase/time/horizon allow, not every day or every hour. Flat Overworld uses a single reference equatorial meridian, not actual observer geography, and retains vanilla lightmap and weather. No precise eclipses, seasonal gameplay, full geographic mapping or Moon landing.

Limitations: real distances exceed vanilla world border. Current renderer can draw distant bodies with camera-relative double math but the player cannot physically travel all the way to Moon/Sun until deep-space coordinate rebasing and travel systems exist. Current flight speed is impractical over planetary distances. Do not confuse astronomical model coordinates with generated Minecraft terrain or claim deep-space traversal is implemented.

References: https://nssdc.gsfc.nasa.gov/planetary/factsheet/earthfact.html ; https://nssdc.gsfc.nasa.gov/planetary/factsheet/moonfact.html ; https://science.nasa.gov/sun/facts/ ; https://science.nasa.gov/moon/by-the-numbers/

## Alpha.6 full planetary catalogue
All eight planets use NASA/JPL Table 1 approximate Keplerian elements and rates, with J2000 at model day zero. Elements frozen at validity boundary outside 1800–2050 while longitude continues (not a high-accuracy extrapolation). The Earth-Moon barycentre is treated as Earth for simplicity. Moon remains its own simplified inclined elliptical orbit with a deliberately chosen initial phase; Earth spin is recalibrated to day-zero noon. Other planet spin axes use approximate tilts and signed sidereal periods, not complete pole orientation data. Original cubic models and unresolved point-of-light rendering preserve physical diameters; only Sun/Moon retain existing 8x surface magnification. Planet point brightness is illustrative rather than photometric. Saturn ring radii are approximate, with far/near occlusion simplified. Other moons, dwarf planets, small bodies and travel rebasing remain deferred.

Sources: https://ssd.jpl.nasa.gov/planets/approx_pos.html ; https://ssd.jpl.nasa.gov/planets/phys_par.html ; https://nssdc.gsfc.nasa.gov/planetary/factsheet/

## Alpha.11 gameplay orbital compression
Owner requested shorter travel and smoother movement. Heliocentric positions use 0.1 times physical orbital distances; the lunar semimajor axis is 0.25 times the physical distance. Mean Earth–Sun orbital distance becomes about 14,959,787 km, lunar mean distance about 96,100 km, Neptune–Sun about 450 million km. Physical body widths and one block = one metre remain intact; orbital periods, phases, eccentricities and inclinations are unchanged, so the system is no longer physically self-consistent with real gravitational dynamics. Surface-sky magnification is 1.0 for the Sun and 1.8 for the Moon. Navigation reports actual compressed-world distances, not real-world ephemeris distances. Prior unversioned player offsets are incompatible and reset safely to the Earth observation point; generated worlds and stored surface return location are unaffected.

## 0.2 foundation surfaces
Moon, Mercury, Venus and Mars have a shared surface registry and one reference face each, using existing astronomical sizes and compressed orbital positions. Landing within 350 km maps to a nearby safe site around the local dimension origin; no geographical coordinate mapping or six-face traversal. Surface gravity is approximate, fixed terrain daylight and simplified haze. Gas and ice giants remain flyby only. No scale migration in this release.

## Expanded bodies (alpha.3)
Nine satellite radii and approximate orbital parameters referenced from NASA/JPL: https://ssd.jpl.nasa.gov/sats/phys_par/ and https://ssd.jpl.nasa.gov/sats/elem/sep.html . Pluto uses an approximate 1188.3 km radius, 39.48 AU mean semimajor axis, 248-year period and eccentricity .249. New moons orbit their parent with simplified tilted ellipses, synthetic phases and approximate tidal lock; Triton is retrograde. Satellite distances use 0.75 times actual to clear cube-shaped parent corners, while existing Earth Moon compression remains unchanged. Pluto follows 0.1 solar-distance scale. Physical body widths remain 1 m/block. Not a live ephemeris or self-consistent gravity simulation. New dimension IDs and original IDs preserved; one reference face, no geographic mapping. Very small bodies have a deliberately generous landing approach shell.

## Alpha.4 rings and atlas
Square bands are artistic equatorial square annuli with axes in the planet frame, approximated real ring radii adapted for cube clearance. Saturn brighter, Jupiter diffuse, Uranus narrow/tilted and Neptune faint. Same shared geometry in space/surface/atlas when resolved; no conventional surface on giant planets. Atlas centers/orientations follow the shared simulation; orbit paths sample predicted model positions relative to parent or Sun, not live ephemeris. Glyph sizes are enlarged, system overview logarithmic and moon focus linear. Main asteroid belt 2.1–3.3 AU times 0.1 gameplay scale; sparse deterministic nearby visuals only, not physical orbital bodies or collidable chunks.

## Alpha.9 star exploration
Sun now has a flight-only plasma zone, no solid ground; physical cube size/orbit unchanged. Its approach shell is 6000 km Euclidean range to clear the existing 1,000 km expanded collision cube and guided 3,000 km approach margin. Departure at 3,000 km above reference face. Solar/giant interiors are local artistic depth bands, not physical interior mapping. All five have distinct palettes and emergency boundaries.
