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
    home = os.environ.get("JAVA_HOME", "").strip().strip('"')
    candidate = Path(home) / "bin/java.exe" if home else shutil.which("java")
    if not candidate:
        raise RuntimeError("Install a Java 17 JDK and set JAVA_HOME to its folder.")
    result = run([candidate, "-XshowSettings:properties", "-version"], capture_output=True, text=True)
    output = result.stdout + result.stderr
    match = re.search(r"(?m)^\s*java\.home\s*=\s*(.+)$", output)
    if not match or not re.search(r'\bversion\s+"17(?:[."+-]|$)', output):
        raise RuntimeError("SpaceSoul requires a Java 17 JDK. Set JAVA_HOME to it.\n" + output)
    home = Path(match.group(1).strip())
    java, javac = home / "bin/java.exe", home / "bin/javac.exe"
    if not java.is_file() or not javac.is_file():
        raise RuntimeError("Java is installed but the full JDK is required: " + str(home))
    result = run([javac, "-version"], capture_output=True, text=True)
    if not re.search(r'\bjavac\s+17(?:[.\s+-]|$)', result.stdout + result.stderr):
        raise RuntimeError("Expected Java 17 javac.")
    os.environ["JAVA_HOME"] = str(home)
    os.environ["PATH"] = str(home / "bin") + os.pathsep + os.environ.get("PATH", "")
    print("Java 17 JDK: " + str(home), flush=True)
    return java

def direct_launcher(java, home):
    """Invoke the distribution's Java entrypoint, not cmd.exe/gradle.bat.
    This avoids cmd AutoRun and batch path/quoting problems on Windows."""
    lib = home / "lib"
    # Gradle's own optional instrumentation agent failed to load on the owner's PC.
    # Disable it for this local invocation (including its single-use daemon).
    # Do not change Java security settings, the game, or the release CI configuration.
    base = [java, "-Xmx64m", "-Xms64m", "-Dorg.gradle.appname=gradle",
            "-Dorg.gradle.internal.instrumentation.agent=false"]
    for name in ("gradle-gradle-cli-main-", "gradle-launcher-"):
        launcher = lib / (name + GRADLE + ".jar")
        if not launcher.is_file():
            continue
        with zipfile.ZipFile(launcher) as z:
            names = z.namelist()
            if "org/gradle/launcher/GradleMain.class" in names:
                return base + ["-classpath", launcher, "org.gradle.launcher.GradleMain", "-Dorg.gradle.internal.instrumentation.agent=false"]
            if "META-INF/MANIFEST.MF" in names:
                manifest = z.read("META-INF/MANIFEST.MF").decode("utf-8", "replace")
                if re.search(r"(?m)^Main-Class:\s*\S+", manifest):
                    return base + ["-jar", launcher, "-Dorg.gradle.internal.instrumentation.agent=false"]
    raise RuntimeError("Gradle 8.10 Java launcher missing in " + str(home))

def probe_gradle(java, home):
    command = direct_launcher(java, home)
    result = run(command + ["--version"], capture_output=True, text=True)
    if not re.search(r"(?m)^Gradle 8\.10\s*$", result.stdout):
        raise RuntimeError("Unexpected Gradle version:\n" + result.stdout + result.stderr)
    print("Gradle 8.10 ready (local instrumentation agent disabled): " + str(home), flush=True)
    return command

def gradle_command(java):
    installed = shutil.which("gradle.bat")
    if installed:
        try:
            return probe_gradle(java, Path(installed).resolve().parent.parent)
        except (OSError, RuntimeError, zipfile.BadZipFile, subprocess.CalledProcessError):
            pass
    cache = Path(os.environ.get("LOCALAPPDATA", str(Path.home()))) / "SpaceSoul" / "build-tools"
    destination = cache / ("gradle-" + GRADLE)
    if not destination.exists():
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
            shutil.move(str(Path(tmp) / "unpacked" / ("gradle-" + GRADLE)), str(destination))
    try:
        return probe_gradle(java, destination)
    except subprocess.CalledProcessError as exc:
        raise RuntimeError("Gradle Java launcher could not start:\n" + (exc.stdout or "") + (exc.stderr or "") + "\nIf the distribution is damaged, remove only this cached Gradle installation and retry: " + str(destination)) from exc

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
    java = check_java()
    gradle = gradle_command(java)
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
            run(gradle + ["clean", "--console=plain"])
        print("Building Forge JAR locally...", flush=True)
        run(gradle + ["build", "--console=plain"])
        verify_jar(raw)
    out = ROOT / "dist-local"
    out.mkdir(exist_ok=True)
    jar = out / "spacesoul.jar"
    tmp = jar.with_suffix(".jar.tmp")
    shutil.copyfile(raw, tmp)
    tmp.replace(jar)
    # Only the stable local JAR is produced; official releases retain their checksums.
    print("\nLOCAL BUILD SUCCESSFUL\n" + str(jar), flush=True)
    print("Local gameplay test only: full dedicated-server CI has not been run by this script.")

if __name__ == "__main__":
    try:
        main()
    except (Exception, KeyboardInterrupt) as exc:
        print("\nLOCAL BUILD FAILED: " + str(exc), file=sys.stderr)
        sys.exit(1)
