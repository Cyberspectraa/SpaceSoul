"""Fetch public-domain scientific recordings for release packaging. Never synthesize audio."""
import hashlib
import json
import pathlib
import subprocess
import tempfile
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/spacesoul"
RECORDINGS = [
    ("voyager", "https://upload.wikimedia.org/wikipedia/commons/3/3c/Voyager_Captures_Sounds_of_Interstellar_Space.webm",
     "27d87c45a45e12b5edc797bf9a035576edb71511", ["space_ambience", "moon_ambience", "mercury_ambience"]),
    ("cassini", "https://upload.wikimedia.org/wikipedia/commons/9/93/Cassini_RPWS_Jupiter_010104.ogg",
     "bff4640f18596e743e4088012cb07e9d59502fe5", ["cosmic_ambience"]),
    ("mars_wind", "https://upload.wikimedia.org/wikipedia/commons/e/eb/NASA%27s_Perseverance_Rover_Microphone_Captures_Sounds_from_Mars_without_rover_noise.ogg",
     "29387e3f35e07ca98f212d16933c08b1e4cb5283", ["mars_ambience"]),
]
def main():
    sounds = json.loads((ASSETS / "sounds.json").read_text())
    folder = ASSETS / "sounds"
    folder.mkdir(exist_ok=True)
    report = {}
    with tempfile.TemporaryDirectory() as tmp:
        for id, url, sha, events in RECORDINGS:
            dest = folder / (id + ".ogg")
            try:
                req = urllib.request.Request(url, headers={"User-Agent": "SpaceSoul-build/1.0 (https://github.com/Cyberspectraa/SpaceSoul)"})
                with urllib.request.urlopen(req, timeout=30) as response:
                    data = response.read(8_000_001)
                if len(data)>8_000_000 or hashlib.sha1(data).hexdigest()!=sha:
                    raise ValueError("Original recording checksum mismatch")
                source = pathlib.Path(tmp) / (id + ".media")
                source.write_bytes(data)
                if id == "cassini":
                    # The pinned original is already Ogg Vorbis; keep its bytes unchanged.
                    dest.write_bytes(data)
                else:
                    subprocess.run(["ffmpeg","-v","error","-y","-i",str(source),"-map","0:a:0","-vn","-ac","1","-ar","44100",
                                    "-af","highpass=f=30,lowpass=f=6500,afade=t=in:st=0:d=0.35",
                                    "-c:a","libvorbis","-q:a","4",str(dest)],check=True,timeout=60)
                if dest.stat().st_size<512:
                    raise ValueError("Empty audio output")
                for event in events:
                    sounds[event]={"sounds":[{"name":"spacesoul:"+id,"stream":True}]}
                report[id]={"included":True,"source_sha1":sha}
                print("Recorded audio packaged:",id,flush=True)
            except Exception as e:
                dest.unlink(missing_ok=True)
                report[id]={"included":False,"reason":str(e)}
                print("::warning::Recording unavailable; using existing Minecraft audio for "+id+": "+str(e),flush=True)
    (ASSETS/"sounds.json").write_text(json.dumps(sounds,indent=2)+"\n")
    (ASSETS/"audio-manifest.json").write_text(json.dumps(report,indent=2)+"\n")
if __name__=="__main__":
    main()
