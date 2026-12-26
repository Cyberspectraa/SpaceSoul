# Lanterns Space — gameplay footage reference
Owner supplied two recordings and two YouTube links on 2026-12-26. Space and planets only; ignore Lantern powers, outfits, combat, factions, energy and unrelated systems. Complement to [archive architecture review](lanterns-space-reference.md), not permission to import any code or media.

Supplied links:
- https://www.youtube.com/watch?v=ALu9IzBPH6Y
- https://www.youtube.com/watch?v=-Ib5PEGylyo

Reviewed local uploaded files directly by sampling frames at 30-second intervals and at 3–5 second intervals in selected space/landing sequences. Not a full real-time playback, audio transcription, performance benchmark or proof of loading-free travel. File names below identify timestamps reliably; the link-to-file mapping has not been verified. No video files, screenshots, shaders or other third-party assets added to the repository.

## Observed footage
| File | Time | Observation |
| --- | --- | --- |
| videoplayback.mp4 (27:02) | 20:45 | Galactic band, bright stellar points and distinct celestial objects. |
| videoplayback.mp4 | 22:30–22:45 | Searchable map with survey/recenter controls, selected-body preview, distance, ETA and guided-flight action. |
| videoplayback.mp4 | 22:50–23:30 | Shaded planets, multiple nearby bodies, directional flight and visible approach overlay transitioning to ice terrain. Spherical-looking bodies appear here; do not adopt that shape. |
| videoplayback1.mp4 (24:39) | 12:40–13:16 | Cube worlds, atmospheric edge lighting, glowing star; approaching Selene at 13:01–13:04, then visible terrain at 13:07–13:16. Player remains visible; camera and environment change, some terrain is still loading. |
| videoplayback1.mp4 | 14:45–15:45 | Cube planetary material patches and bright stellar corona. |
| videoplayback1.mp4 | 16:45–17:15 | Ice plains with pillars, crystals, scattered details and visible galactic sky. |
| videoplayback1.mp4 | 20:40–21:16 | Visible departure, desert-world approach around 20:52–20:55, descent at 20:58, then tinted sky and vanilla-like block clouds with contrasting terrain regions. |
| videoplayback1.mp4 | 23:15–24:15 | Close-range movement and target cues; some coarse pixels and mixed apparent body shapes. |

## SpaceSoul design targets
1. **Coherent space sky:** original starfield with a restrained galactic band, dark dust lanes and region-aware nebula colours. Keep common orientation between surface and space views. Avoid wallpaper-like repetition, overbright backgrounds and copying the supplied mod's sky textures. Real Solar System remains in Orion Spur; local nebula appearance should not be indiscriminate.
2. **Cube body renderer:** shared observer-relative projection, adaptive detail based on projected size, shaded faces, consistent scale and material colours, correct depth/ring ordering. Atmosphere is a soft illuminated envelope, not an opaque halo or spherical replacement. Airless Moon has no atmospheric glow. Reduce near-surface coarse texels while retaining intentional pixel art. Stellar cube surface, original animated corona and soft bloom approximation; preserve fly-through Sun and existing heat. Use bounded render cost and vanilla-compatible fallback. No imported shader source.
3. **Surface lighting:** same light direction across atlas, space, surface, clouds and eclipse visibility. Distinguish true dynamic shadows (future rendering feasibility) from sky/light-colour approximation. Avoid planets lit on the wrong side or unrelated surface sky orientations.
4. **Geological identity:** pilot low lunar relief and Martian regions with local block palettes, strata, small rocks and varied but sparse formations. Later icy crystal features, dunes, volcanic areas, etc. No fictional flora/creatures on real barren worlds; preserve existing saves and native-style caves.
5. **Natural approach:** maintain camera view and player agency, prefetch server terrain, wait at safe boundary if unavailable, preserve orientation and hand back appropriate local movement. Blend close cube to actual landscape through atmospheric/fog cues where appropriate; airless worlds use no fake atmosphere. Avoid full-screen scripted flight cutscenes, forced third person, or claiming actual loading has disappeared. Keep server authoritative and recover cleanly on cancellation/timeouts. Prototype on Moon and Mars, retain named dimensions until migration is explicitly designed.
6. **Navigation clarity:** useful target markers, context-sensitive approach/landing/exit hints, search and distance/ETA based on existing adaptive cruise. Keep B/V and current atlas; no extra screen or new control scheme solely to imitate reference. Add search when catalogue expands; ETA must be estimated, not guaranteed.

## Implementation sequence and acceptance
- 0.5A visual slice: shared illumination and bounded cube-detail policy; galaxy background and star/atmosphere pass; test bright/dark sides, near approaches, rings from Io/Enceladus, sky orientation and FPS. Use original art and compatible fallback.
- 0.5A terrain slice: regional profiles, strata, scattered formations, host-consistent ore materials; test fresh Moon/Mars chunks and existing builds.
- Travel foundation: destination prefetch, readiness/timeout and transition prototype. Test manual/guided landings, departure, cancellation, reconnect, low view distance and two-player transfers. Never depend on purely cosmetic fade for correctness.
- 0.6: persistent body-addressed storage and scalable catalogue before general procedural systems. Preserve one-metre blocks, cube shape and existing saves. Reference's miniature wrapped worlds, spherical presentation and finite catalogue are not our goals.
- Follow owner-approved 43-feature roadmap for future life and universe expansion. No reintroduced asteroid encounters, oxygen consumption or compulsory rockets.

No gameplay implementation or release version changes in this reference update. Footage has visible coarse close-up textures, abrupt handoffs and occasional incomplete terrain, so it is inspiration, not a quality baseline to copy without refinement.
