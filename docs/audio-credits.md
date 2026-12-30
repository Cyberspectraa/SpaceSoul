# SpaceSoul audio credits

Owner requested existing recordings rather than generated audio (2026-12-25). No synthesized or AI-generated audio is used.

The release build attempts to fetch exact, checksum-pinned originals from Wikimedia Commons. Voyager and Mars wind are converted to mono Ogg Vorbis, filtered and faded in at the beginning; the already compatible Cassini recording is preserved unchanged. The sources are marked public domain in the United States; no NASA branding or endorsement is implied.

- Space, Moon and Mercury Core telemetry: [Voyager 1 plasma-wave recording](https://commons.wikimedia.org/wiki/File:Voyager_Captures_Sounds_of_Interstellar_Space.webm), NASA/JPL-Caltech/University of Iowa, 2013. Actual measured plasma oscillations made audible; not literal sound in a vacuum.
- Cosmic travel: [Cassini RPWS Jupiter recording](https://commons.wikimedia.org/wiki/File:Cassini_RPWS_Jupiter_010104.ogg), NASA, 2001. Measured radio/plasma-wave data converted to audio.
- Mars: [Perseverance microphone recording, rover noise filtered](https://commons.wikimedia.org/wiki/File:NASA%27s_Perseverance_Rover_Microphone_Captures_Sounds_from_Mars_without_rover_noise.ogg), NASA/JPL-Caltech, 2021. Actual Martian wind.
- Venus: existing Minecraft basalt-deltas ambience, not an actual Venus recording.
- UI, block and fallback environment sounds: existing Minecraft sound events, not redistributed audio assets.

See [NASA media guidelines](https://www.nasa.gov/nasa-brand-center/images-and-media/). The build records included recordings in assets/spacesoul/audio-manifest.json; if a source is unavailable or differs from its pinned checksum, the mod retains its existing Minecraft sound event instead. No runtime downloads. No external audio generation.

Alpha.1 CI downloaded the recordings but did not have FFmpeg, so no external recordings were packaged. Alpha.2 explicitly installs the converter. Actual alpha.2 packaging and listening verification depend on CI and in-game tests. The script is deliberately optional for source-only local builds.

## Nomad alpha.16
Reuses Minecraft's existing sound events (beacon ambient/activate/deactivate, piston extend, iron door close, anvil land), not redistributed audio or synthesized files. Voice call PCM processing is live band-limiting/compression of consenting players' own speech, not asset generation or recording.

## Rebuild recorded audio direction (2026-12-30)
Owner reiterated immersive real sound effects. See [animation, effects and sound](animation-effects-audio.md) for source licensing, documented edits, state-driven loops, vacuum/cabin distinctions and test requirements. Candidate sources include real propulsion, motors, servos, latches, machinery and environmental recordings. No specific new recordings have been acquired, licensed or packaged in this documentation update. Never rip game/film audio, assume all online/NASA media is redistribution-safe, or use generated recordings. Existing audio manifest and vanilla fallback policy remain.

## Flight effects study 01 candidate recordings (not bundled)
- [Compressor motor](https://commons.wikimedia.org/wiki/File:Compressor_motor.ogg), Stephan, worldwide public-domain dedication; temporary recorded motor proxy, not rocket audio.
- [Mechanical tack](https://commons.wikimedia.org/wiki/File:Mechanical_tack.ogg), Stephan, worldwide public-domain dedication; switch sample.
- [Rusty metal door clasp 02](https://commons.wikimedia.org/wiki/File:Rusty_metal_door_clasp_02.ogg), Stephan, worldwide public-domain dedication; untrimmed latch audition.
- [AT&T copper fan small box](https://commons.wikimedia.org/wiki/File:AT%26T_copper_fan_small_box.ogg), Ranch9613, CC0 1.0; ventilation sample.
Source pages reviewed 2026-12-30, but binary retrieval failed due to network restrictions. No source bytes independently verified, no sound assets packaged and no listening tests performed. HTML preview provides explicit opt-in remote audition and local loading; no generated audio fallback. Final game assets must be acquired and checksum-pinned, edited/listened to and packaged offline before integration.
