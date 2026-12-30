"""Windows local development build; not a substitute for release CI."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.request
import zipfile
from contextlib import contextmanager

ROOT = Path(__file__).resolve().parents[1]
GRADLE = "8.10"
GRADLE_SHA256 = "5b9c5eb3f9fc2c94abaea57d90bd78747ca117ddbbf96c859d3741181a12bf2a"
ASSETS = ROOT / "src/main/resources/assets/spacesoul"

def run(args, **kw):
    return subprocess.run([str(a) for a in args], cwd=ROOT, check=True, **kw)

def digest(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            h.update(block)
    return h.hexdigest()

def check_java():
    home = os.environ.get("JAVA_HOME")
    java = Path(home) / "bin/java.exe" if home else shutil.which("java")
    javac = Path(home) / "bin/javac.exe" if home else shutil.which("javac")
    if not java or not javac:
        raise RuntimeError("Install a Java 17 JDK and set JAVA_HOME to its folder.")
    for executable in (java, javac):
        result = run([executable, "-version"], capture_output=True, text=True)
        output = result.stdout + result.stderr
        if not re.search(r'\b(?:version\s+"|javac\s+)17(?:[.\s"+-]|$)', output):
            raise RuntimeError("SpaceSoul requires Java 17 for this build. Set JAVA_HOME and PATH to a Java 17 JDK.\n" + output)

def gradle_command():
    installed = shutil.which("gradle.bat") or shutil.which("gradle")
    if installed:
        try:
            result = run([installed, "--version"], capture_output=True, text=True)
            if re.search(r"(?m)^Gradle 8\.10\s*$", result.stdout):
                print("Using installed Gradle 8.10.", flush=True)
                return Path(installed)
        except subprocess.CalledProcessError:
            pass
    cache = Path(os.environ.get("LOCALAPPDATA", str(Path.home()))) / "SpaceSoul" / "build-tools"
    exe = cache / ("gradle-" + GRADLE) / "bin/gradle.bat"
    if exe.is_file():
        return exe
    cache.mkdir(parents=True, exist_ok=True)
    print("Downloading official Gradle 8.10 (first build only)...", flush=True)
    with tempfile.TemporaryDirectory(dir=cache) as tmp:
        archive = Path(tmp) / "gradle.zip"
        url = "https://services.gradle.org/distributions/gradle-8.10-bin.zip"
        with urllib.request.urlopen(url, timeout=120) as source, archive.open("wb") as target:
            shutil.copyfileobj(source, target, 1024 * 1024)
        if digest(archive) != GRADLE_SHA256:
            raise RuntimeError("Gradle distribution SHA-256 mismatch. Refusing to execute it.")
        with zipfile.ZipFile(archive) as z:
            z.extractall(Path(tmp) / "unpacked")
        destination = exe.parent.parent
        if destination.exists():
            raise RuntimeError("Incomplete Gradle cache at " + str(destination) + ". Remove that folder and retry.")
        shutil.move(str(Path(tmp) / "unpacked" / ("gradle-" + GRADLE)), str(destination))
    return exe

@contextmanager
def temporary_audio():
    # The existing release audio preparation writes into resources. Restore exactly
    # the original bytes, including absent files, even when a build command fails.
    paths = [ASSETS / "sounds.json", ASSETS / "audio-manifest.json"]
    paths += [ASSETS / "sounds" / (name + ".ogg") for name in ("voyager", "cassini", "mars_wind")]
    previous = {path: path.read_bytes() if path.is_file() else None for path in paths}
    try:
        if shutil.which("ffmpeg") is None:
            print("FFmpeg not on PATH: recordings requiring conversion may use the existing vanilla fallback.", flush=True)
        run([sys.executable, "tools/fetch_recorded_audio.py"])
        yield
    finally:
        for path, data in previous.items():
            if data is None:
                path.unlink(missing_ok=True)
            else:
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_bytes(data)

def verify_jar(path):
    expected = {
        "META-INF/mods.toml", "spacesoul.mixins.json", "spacesoul.refmap.json",
        "data/spacesoul/dimension/space.json",
        "com/cyberspectraa/spacesoul/client/RebuildShipRenderer.class",
        "assets/spacesoul/ships/swift_rebuild.json",
        "assets/spacesoul/ships/nomad_rebuild.json",
        "assets/spacesoul/textures/entity/swift_rebuild.png",
        "assets/spacesoul/textures/entity/nomad_rebuild.png",
    }
    with zipfile.ZipFile(path) as z:
        missing = expected.difference(z.namelist())
        if missing:
            raise RuntimeError("Missing JAR entries: " + ", ".join(sorted(missing)))
        if not json.loads(z.read("spacesoul.refmap.json")).get("mappings"):
            raise RuntimeError("Missing generated mixin mappings.")
        if z.testzip() is not None:
            raise RuntimeError("Corrupt JAR archive.")

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--clean", action="store_true", help="Discard Gradle build outputs before rebuilding.")
    args = parser.parse_args()
    if os.name != "nt":
        raise RuntimeError("This local helper targets Windows.")
    if sys.version_info < (3, 9):
        raise RuntimeError("Python 3.9 or newer is required.")
    check_java()
    gradle = gradle_command()
    props = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))
    version, mc = props["mod_version"], props["minecraft_version"]
    if not re.fullmatch(r"[\w.-]+", version) or not re.fullmatch(r"[\w.-]+", mc):
        raise RuntimeError("Invalid version in gradle.properties.")
    raw = ROOT / "build/libs" / ("SpaceSoul-" + version + ".jar")
    # Do not remove previous successful distribution files on a failed build.
    with temporary_audio():
        run([sys.executable, "tools/validate_resources.py"])
        run([sys.executable, "tools/validate_rebuild_ships.py"])
        if args.clean:
            run([gradle, "clean"])
        print("Building Forge JAR locally...", flush=True)
        run([gradle, "build", "--console=plain"])
        verify_jar(raw)
    out = ROOT / "dist-local"
    out.mkdir(exist_ok=True)
    jar = out / ("SpaceSoul-" + version + "-forge-" + mc + ".jar")
    tmp = jar.with_suffix(".jar.tmp")
    shutil.copyfile(raw, tmp)
    tmp.replace(jar)
    jar.with_suffix(".jar.sha256").write_text(digest(jar) + "  " + jar.name + "\n", encoding="ascii")
    print("\nLOCAL BUILD SUCCESSFUL\n" + str(jar), flush=True)
    print("Local gameplay test only: full dedicated-server CI has not been run by this script.")

if __name__ == "__main__":
    try:
        main()
    except (Exception, KeyboardInterrupt) as exc:
        print("\nLOCAL BUILD FAILED: " + str(exc), file=sys.stderr)
        sys.exit(1)
