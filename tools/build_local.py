"""Windows local development build; not a substitute for release CI."""
import argparse
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from contextlib import contextmanager
from prepare_surface_stones import temporary_stones
from prepare_pilot_appearance import temporary_pilots

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/spacesoul"

def run(args, **kw):
    return subprocess.run([str(a) for a in args], cwd=ROOT, check=True, **kw)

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

def gradle_command():
    # Match the PowerShell-based launcher used by the owner's working CyberLife
    # builds. Keep Python for resources and packaging, not Gradle extraction.
    command = ["powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass",
               "-File", ROOT / "tools/gradle-local.ps1"]
    run(command + ["-Action", "Version"])
    return command

@contextmanager
def temporary_audio():
    # The existing release audio preparation writes into resources. Restore exactly
    # the original bytes, including absent files, even when a build command fails.
    paths = [ASSETS / "sounds.json", ASSETS / "audio-manifest.json", ASSETS / "ship-audio-manifest.json"]
    paths += [ASSETS / "sounds" / (name + ".ogg") for name in ("voyager", "cassini", "mars_wind", "swift_engine", "nomad_engine", "engine_startup")]
    previous = {path: path.read_bytes() if path.is_file() else None for path in paths}
    try:
        if shutil.which("ffmpeg") is None:
            print("FFmpeg not on PATH: recordings requiring conversion may use the existing vanilla fallback.", flush=True)
        run([sys.executable, "tools/fetch_recorded_audio.py"])
        run([sys.executable, "tools/prepare_ship_audio.py"])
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
        "com/cyberspectraa/spacesoul/ship/VesselRegistry.class",
        "com/cyberspectraa/spacesoul/ship/VesselPaint.class",
        "com/cyberspectraa/spacesoul/client/VesselPaintScreen.class",
        "assets/spacesoul/ships/swift_paint.json",
        "assets/spacesoul/ships/nomad_paint.json",
        "com/cyberspectraa/spacesoul/flight/SharedSpaceStore.class",
        "com/cyberspectraa/spacesoul/flight/CosmicTraffic.class",
        "com/cyberspectraa/spacesoul/npc/HumanPilot.class",
        "assets/spacesoul/textures/entity/human/space_outfit.png",
        "com/cyberspectraa/spacesoul/ship/ShipPicking.class",
        "com/cyberspectraa/spacesoul/ship/AmbientTraffic.class",
        "com/cyberspectraa/spacesoul/ship/AmbientJourneyPolicy.class",
        "com/cyberspectraa/spacesoul/flight/CompressedSolFlight.class",
        "data/spacesoul/dimension/sol_test.json",
        "data/spacesoul/dimension/deep_space.json",
        "com/cyberspectraa/spacesoul/item/AtmosphereEquipment.class",
        "com/cyberspectraa/spacesoul/ship/NavigationMenu.class",
        "com/cyberspectraa/spacesoul/ship/SolJourneyPolicy.class",
        "com/cyberspectraa/spacesoul/client/AtmosphereLayer.class",
        "com/cyberspectraa/spacesoul/ship/NomadBunks.class",
        "data/spacesoul/dimension_type/sol_test.json",
        "com/cyberspectraa/spacesoul/ship/PilotShoreLeave.class",
        "com/cyberspectraa/spacesoul/mixin/ShipCamera.class",
        "com/cyberspectraa/spacesoul/client/VesselPlate.class",
        "com/cyberspectraa/spacesoul/client/VesselIdentityScreen.class",
        "com/cyberspectraa/spacesoul/ship/LaunchDynamics.class",
        "com/cyberspectraa/spacesoul/ship/DirectionalFlight.class",
        "com/cyberspectraa/spacesoul/item/SurfaceStones.class",
        "data/spacesoul/forge/biome_modifier/mars_surface_stones.json",
        "assets/spacesoul/models/block/stone_shapes/pebbles_1.json",
        "com/cyberspectraa/spacesoul/item/LandingFlare.class",
        "assets/spacesoul/textures/item/swift_landing_flare.png",
        "assets/spacesoul/textures/item/nomad_landing_flare.png",
        "com/cyberspectraa/spacesoul/ship/FlareDeployment.class",
        "com/cyberspectraa/spacesoul/client/VanillaCabinFurniture.class",
        "com/cyberspectraa/spacesoul/client/ShipRenderTransform.class",
        "assets/spacesoul/ships/swift_surface_repairs.json",
        "assets/spacesoul/ships/nomad_surface_repairs.json",
        "assets/spacesoul/ships/swift_rebuild.json",
        "assets/spacesoul/ships/nomad_rebuild.json",
        "assets/spacesoul/textures/entity/swift_rebuild.png",
        "assets/spacesoul/textures/entity/nomad_rebuild.png",
    }
    with zipfile.ZipFile(path) as z:
        if any(name.startswith('com/cyberspectraa/spacesoul/client/AtmosphereFieldRenderer') for name in z.namelist()):
            raise RuntimeError('Obsolete disc renderer in JAR; run a clean build.')
        missing = expected.difference(z.namelist())
        if missing:
            raise RuntimeError("Missing JAR entries: " + ", ".join(sorted(missing)))
        if not json.loads(z.read("spacesoul.refmap.json")).get("mappings"):
            raise RuntimeError("Missing generated mixin mappings.")
        report=json.loads(z.read("assets/spacesoul/ship-audio-manifest.json"))
        events=json.loads(z.read("assets/spacesoul/sounds.json"))
        for name,record in report.items():
            if record["included"]:
                if events[name]["sounds"][0]["name"]!="spacesoul:"+name or not z.read("assets/spacesoul/sounds/"+name+".ogg").startswith(b"OggS"):
                    raise RuntimeError("Missing prepared ship audio: "+name)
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
    # Quick standalone flight checks, also required in full CI.
    with tempfile.TemporaryDirectory() as tmp:
        source = ROOT / "src/main/java/com/cyberspectraa/spacesoul/ship"
        run(["javac", "-d", tmp, source / "KestrelPhysics.java", source / "LaunchDynamics.java", source / "DirectionalFlight.java", ROOT / "tools/LaunchDynamicsTest.java", ROOT / "tools/DirectionalFlightTest.java"])
        run(["java", "-cp", tmp, "LaunchDynamicsTest"])
        run(["java", "-cp", tmp, "DirectionalFlightTest"])
        run(["javac", "-d", tmp, source / "DeploymentPolicy.java", ROOT / "tools/DeploymentPolicyTest.java"])
        run(["java", "-cp", tmp, "DeploymentPolicyTest"])
        run(["javac", "-d", tmp, source.parent / "space/AltitudeLaunchPolicy.java", ROOT / "tools/AltitudeLaunchTest.java", source.parent / "item/RockPhysics.java", source.parent / "space/WorldHazards.java", ROOT / "tools/PhysicsWeatherTest.java"])
        run(["java", "-cp", tmp, "AltitudeLaunchTest"])
        run(["javac", "-d", tmp, source / "VesselIdentity.java", ROOT / "tools/VesselIdentityTest.java"])
        run(["java", "-cp", tmp, "VesselIdentityTest"])
        run(["javac", "-d", tmp, source / "VesselPaint.java", ROOT / "tools/VesselPaintTest.java"])
        run(["java", "-cp", tmp, "VesselPaintTest"])
        run(["javac", "-d", tmp, source.parent / "flight/SpaceFramePolicy.java", source.parent / "flight/SharedSpacePolicy.java", ROOT / "tools/SharedSpacePolicyTest.java"])
        run(["java", "-cp", tmp, "SharedSpacePolicyTest"])
        run(["javac", "-d", tmp, source.parent / "flight/TrafficPolicy.java", ROOT / "tools/TrafficPolicyTest.java", source.parent / "npc/PilotAppearance.java", ROOT / "tools/PilotAppearanceTest.java"])
        run(["java", "-cp", tmp, "TrafficPolicyTest"])
        run(["java", "-cp", tmp, "PilotAppearanceTest"])
        run(["javac", "-d", tmp, source.parent / "npc/SuitPalette.java", ROOT / "tools/SuitPaletteTest.java"])
        run(["java", "-cp", tmp, "SuitPaletteTest"])
        run(["javac", "-d", tmp, source / "HullRay.java", ROOT / "tools/HullRayTest.java"])
        run(["java", "-cp", tmp, "HullRayTest"])
        run(["javac", "-d", tmp, source / "ShipCameraPolicy.java", ROOT / "tools/ShipCameraPolicyTest.java"])
        run(["java", "-cp", tmp, "ShipCameraPolicyTest"])
        run(["javac", "-d", tmp, source / "AmbientJourneyPolicy.java", ROOT / "tools/AmbientJourneyPolicyTest.java", source / "CabinPolicy.java", source / "ShipStyle.java", ROOT / "tools/CabinPolicyTest.java"])
        run(["java", "-cp", tmp, "AmbientJourneyPolicyTest"])
        run(["javac", "-d", tmp, source.parent / "space/CompressedSolLayout.java", ROOT / "tools/CompressedSolLayoutTest.java"])
        run(["java", "-cp", tmp, "CompressedSolLayoutTest"])
        run(["javac", "-cp", tmp, "-d", tmp, source / "SolJourneyPolicy.java", ROOT / "tools/SolJourneyPolicyTest.java"])
        run(["java", "-cp", tmp, "SolJourneyPolicyTest"])
        run(["javac", "-cp", tmp, "-d", tmp, source / "BunkSpawnPolicy.java", ROOT / "tools/ShipLivingPolicyTest.java"])
        run(["java", "-cp", tmp, "ShipLivingPolicyTest"])
        run(["javac", "-d", tmp, source.parent / "flight/TravelAccess.java", source.parent / "space/AtlasProjection.java", ROOT / "tools/TravelAccessTest.java"])
        run(["java", "-cp", tmp, "TravelAccessTest"])
        run(["javac", "-d", tmp, source / "NavPolicy.java", ROOT / "tools/NavPolicyTest.java"])
        run(["java", "-cp", tmp, "NavPolicyTest"])
        run(["java", "-cp", tmp, "CabinPolicyTest"])
        run(["java", "-cp", tmp, "PhysicsWeatherTest"])
    props = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))
    version, mc = props["mod_version"], props["minecraft_version"]
    if not re.fullmatch(r"[\w.-]+", version) or not re.fullmatch(r"[\w.-]+", mc):
        raise RuntimeError("Invalid version in gradle.properties.")
    raw = ROOT / "build/libs" / ("SpaceSoul-" + version + ".jar")
    # Do not remove previous successful distribution files on a failed build.
    with temporary_audio(), temporary_stones(), temporary_pilots():
        run([sys.executable, "tools/validate_resources.py"])
        run([sys.executable, "tools/validate_rebuild_ships.py"])
        if args.clean:
            run(gradle + ["-Action", "Clean"])
        print("Building Forge JAR locally...", flush=True)
        run(gradle + ["-Action", "Build"])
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
