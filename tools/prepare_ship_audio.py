"""Convert owner's own licensed downloads for local gameplay only; never fetch or publish raw assets."""
import argparse
import hashlib
import json
import pathlib
import shutil
import subprocess

ROOT = pathlib.Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/spacesoul"
SOURCES = {
    "swift_engine": ("audley_fergine-airplane-turbine-engine-loop-326808.mp3",
        "b0c618aacfe35b2b118a3c22351a7f590248b1b8e246996374b455396e52bcb6", 0.0, 2.8, .16, 1.35),
    "nomad_engine": ("freesound_community-large-rocket-engine-86240.mp3",
        "5b4529f42329da43770dcae3603e6d4a73ded1e78fdbe625130e27d96180c3fd", 1.0, 5.5, .35, .52),
    "engine_startup": ("freesound_community-jet-engine-startup-14537.mp3",
        "cbaeb81e3a09230596f59569c900fda11f8f20091647b11b9947cb4bda856667", 16.4, 3.0, 0, .52),
}
def convert(src, dest, start, duration, fade, gain):
    common = f"atrim=duration={duration},asetpts=PTS-STARTPTS,aformat=sample_rates=44100:channel_layouts=mono,highpass=f=35,lowpass=f=8000,volume={gain}"
    cmd = ["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-ss", str(start), "-i", str(src)]
    if fade:
        # Rotate the cut to the end of the head/tail crossfade; no fade-to-silence
        # pulse at the repeated boundary.
        graph = (f"[0:a]{common},asplit=3[a][b][c];"
                 f"[a]atrim=start={fade}:end={duration-fade},asetpts=PTS-STARTPTS[body];"
                 f"[b]atrim=start={duration-fade},asetpts=PTS-STARTPTS[tail];"
                 f"[c]atrim=end={fade},asetpts=PTS-STARTPTS[head];"
                 f"[tail][head]acrossfade=d={fade}:c1=tri:c2=tri[seam];"
                 "[body][seam]concat=n=2:v=0:a=1[out]")
        cmd += ["-filter_complex", graph, "-map", "[out]"]
    else:
        cmd += ["-af", common + ",afade=t=in:st=0:d=0.08,afade=t=out:st=2.75:d=0.25"]
    subprocess.run(cmd + ["-c:a", "libvorbis", "-q:a", "5", str(dest)], check=True, timeout=60)
    if dest.stat().st_size < 512 or not dest.read_bytes().startswith(b"OggS"):
        raise ValueError("Invalid Ogg output")
def prepare(assets, folders):
    sounds_path = assets / "sounds.json"
    sounds = json.loads(sounds_path.read_text())
    folder = assets / "sounds"
    folder.mkdir(parents=True, exist_ok=True)
    report = {}
    for event, (filename, digest, start, duration, fade, gain) in SOURCES.items():
        dest = folder / (event + ".ogg")
        src = next((d / filename for d in folders if (d / filename).is_file()), None)
        try:
            if src is None:
                raise FileNotFoundError(filename)
            if hashlib.sha256(src.read_bytes()).hexdigest() != digest:
                raise ValueError("Source SHA256 differs from reviewed upload")
            if not shutil.which("ffmpeg"):
                raise RuntimeError("FFmpeg missing")
            convert(src, dest, start, duration, fade, gain)
            sounds[event] = {"sounds": [{"name": "spacesoul:" + event, "attenuation_distance": 48 if event == "engine_startup" else 64}]}
            report[event] = {"included": True, "source_sha256": digest, "output_sha256": hashlib.sha256(dest.read_bytes()).hexdigest()}
            print("Local ship audio packaged:", event, flush=True)
        except Exception as exc:
            dest.unlink(missing_ok=True)
            report[event] = {"included": False, "reason": str(exc)}
            # Engine events retain their committed vanilla fallback; startup stays silent.
            print("Optional ship audio unavailable:", event, str(exc), flush=True)
    sounds_path.write_text(json.dumps(sounds, indent=2) + "\n")
    (assets / "ship-audio-manifest.json").write_text(json.dumps(report, indent=2) + "\n")
    return report
if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--assets", type=pathlib.Path, default=ASSETS)
    parser.add_argument("--source", type=pathlib.Path, action="append")
    args = parser.parse_args()
    prepare(args.assets, args.source or [ROOT / "local-audio", pathlib.Path.home() / "Downloads"])
