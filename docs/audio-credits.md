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

## Rebuild.2.4 local ship recordings (owner supplied, 2026-12-30)
Owner supplied three original MP3s downloaded from Pixabay. Source pages and Pixabay Content License reviewed; no raw or edited Pixabay audio is committed or included in public CI releases. Original recording provenance not independently established; treat as user-supplied audio, not verified real spacecraft recordings. Local build searches ignored local-audio/ and ~/Downloads, checks exact supplied SHA-256, converts with FFmpeg and restores temporary resources. Preserve source downloads and licence information. No credentials required.
- Swift: [Airplane Turbine Engine Loop](https://pixabay.com/sound-effects/film-special-effects-airplane-turbine-engine-loop-326808/), Audley_Fergine. SHA256 b0c618aacfe35b2b118a3c22351a7f590248b1b8e246996374b455396e52bcb6. 0–2.8s source, .16s crossfade, mono 44.1kHz OGG.
- Nomad: [Large Rocket Engine](https://pixabay.com/sound-effects/film-special-effects-large-rocket-engine-86240/), freesound_community (Zovex credited on listing). SHA256 5b4529f42329da43770dcae3603e6d4a73ded1e78fdbe625130e27d96180c3fd. 1–6.5s source, .35s crossfade.
- Startup: [Jet engine startup](https://pixabay.com/sound-effects/city-jet-engine-startup-14537/), freesound_community. SHA256 cbaeb81e3a09230596f59569c900fda11f8f20091647b11b9947cb4bda856667. 16.4–19.4s rising section, fade edges; Swift higher pitch to align cold-spool duration, Nomad normal pitch.
All three FFmpeg conversion pipelines exercised on supplied files: valid decodable OGG, measured peaks .460/.803/.785 respectively, not clipped. No claim of in-game listening or definitive source-recording provenance. Local ship startup cue follows spool phase and fades on abort; distinct engine loops follow exhaust and lower cabin gain, vacuum audio only for own ship occupants. Vanilla mechanisms remain temporary. Missing audio uses committed Elytra fallback and silent startup. Public release licensing/provenance review still required for distributing the actual assets; [Pixabay licence](https://pixabay.com/service/license-summary/).

## Rebuild.2.7 louder ship mix
Owner reports .2.6 engine sounds too quiet. Requested engine gain exterior 2.20×power (previous .65), cabin 1.05×power (previous .25), startup 1.35 (previous .55); actual OpenAL/Minecraft gain is clamped and distance-dependent. Imported sample attenuation distance 64m for both loops and 48m startup, search range 144m with original six-ship cap and dust range 48m. Source edit gains Swift 1.35, Nomad .52, startup .52. Tested exact updated FFmpeg pipelines against uploaded original MP3s: decoded peaks .7626/.8591/.8567, zero clipped samples. In-game multi-source mix, distance audibility and user volume preference unverified. Original sources and local-only import preserved; no new assets redistributed. Missing-source vanilla fallback has vanilla event attenuation.
