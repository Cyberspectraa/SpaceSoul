"""Disposable dedicated-server launch; exercises registry decoding and representative chunks."""
import pathlib
import queue
import re
import subprocess
import threading
import time
import os
import signal

root = pathlib.Path(__file__).resolve().parents[1]
run = root / "run"
run.mkdir(exist_ok=True)
(run / "eula.txt").write_text("eula=true\n")
(run / "server.properties").write_text(
    "level-name=spacesoul-ci-test\nview-distance=3\nsimulation-distance=3\n"
    "server-port=25566\nmax-tick-time=120000\nspawn-protection=0\n"
)
process = subprocess.Popen(["gradle", "--no-daemon", "runServer"], cwd=root,
    stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
    text=True, bufsize=1, start_new_session=True)
lines = queue.Queue()
def read_output():
    for line in process.stdout:
        print(line.rstrip(), flush=True)
        lines.put(line)
threading.Thread(target=read_output, daemon=True).start()
def send(command):
    process.stdin.write(command + "\n")
    process.stdin.flush()
def wait_for(predicate, timeout):
    end=time.monotonic()+timeout
    while time.monotonic()<end:
        if process.poll() is not None:
            raise RuntimeError("Dedicated server exited before expected checkpoint")
        try:
            line=lines.get(timeout=1)
        except queue.Empty:
            continue
        if predicate(line):
            return
    raise TimeoutError("Dedicated server did not reach checkpoint")
try:
    wait_for(lambda line: "Done (" in line and "For help" in line, 720)
    for body in ("moon", "mars", "europa", "venus", "titan", "io", "jupiter", "sun"):
        send(f"execute in spacesoul:{body} run forceload add 0 0")
        marker=f"SPACESOUL_{body.upper()}_READY"
        end=time.monotonic()+90
        while True:
            send(f"execute in spacesoul:{body} if loaded 0 100 0 run say {marker}")
            try:
                wait_for(lambda line: marker in line and "[Server]" in line, 5)
                break
            except TimeoutError:
                if time.monotonic()>end:
                    raise
        print("Representative dimension chunk ready:", body, flush=True)
    # Exercise actual server block generation, then ensure preparing again does not replenish mining.
    send("execute in spacesoul:space run forceload add -65536 -65536")
    send("spacesoul prepare_asteroid minor_carbon")
    wait_for(lambda line: "Asteroid site ready: minor_carbon" in line, 180)
    send("execute in spacesoul:space unless block -65536 128 -65536 minecraft:air run say SPACESOUL_ASTEROID_BLOCK_READY")
    wait_for(lambda line: "SPACESOUL_ASTEROID_BLOCK_READY" in line and "[Server]" in line, 20)
    send("execute in spacesoul:space run setblock -65536 128 -65536 minecraft:air")
    send("spacesoul prepare_asteroid minor_carbon")
    wait_for(lambda line: "Asteroid site ready: minor_carbon" in line, 30)
    send("execute in spacesoul:space if block -65536 128 -65536 minecraft:air run say SPACESOUL_ASTEROID_MINING_PERSISTED")
    wait_for(lambda line: "SPACESOUL_ASTEROID_MINING_PERSISTED" in line and "[Server]" in line, 20)
    send("execute in spacesoul:space run forceload add -327658 -65536")
    send("spacesoul prepare_asteroid minor_belt")
    wait_for(lambda line: "Asteroid site ready: minor_belt" in line, 180)
    send("execute in spacesoul:space unless block -327658 128 -65536 minecraft:air run say SPACESOUL_BELT_ROCK_READY")
    wait_for(lambda line: "SPACESOUL_BELT_ROCK_READY" in line and "[Server]" in line, 20)
    send("execute in spacesoul:space run setblock -327658 128 -65536 minecraft:air")
    send("spacesoul prepare_asteroid minor_belt")
    wait_for(lambda line: "Asteroid site ready: minor_belt" in line, 30)
    send("execute in spacesoul:space if block -327658 128 -65536 minecraft:air run say SPACESOUL_BELT_MINING_PERSISTED")
    wait_for(lambda line: "SPACESOUL_BELT_MINING_PERSISTED" in line and "[Server]" in line, 20)
    # Generate a second annular region, separate from the original saved field.
    send("execute in spacesoul:space run forceload add -393194 -131072")
    send("spacesoul prepare_belt 0")
    wait_for(lambda line: "Belt cell ready: 0" in line, 180)
    send("execute in spacesoul:space unless block -393194 128 -131072 minecraft:air run say SPACESOUL_SECOND_FIELD_READY")
    wait_for(lambda line: "SPACESOUL_SECOND_FIELD_READY" in line and "[Server]" in line, 20)
    send("execute in spacesoul:space if block -327658 128 -65536 minecraft:air run say SPACESOUL_FIELDS_INDEPENDENT")
    wait_for(lambda line: "SPACESOUL_FIELDS_INDEPENDENT" in line and "[Server]" in line, 20)
    send("stop")
    if process.wait(timeout=120)!=0:
        raise RuntimeError("Dedicated server stopped with a nonzero exit")
    print("Dedicated Forge startup and representative chunk smoke test passed.",flush=True)
finally:
    if process.poll() is None:
        os.killpg(process.pid,signal.SIGTERM)
        try:
            process.wait(timeout=15)
        except subprocess.TimeoutExpired:
            os.killpg(process.pid,signal.SIGKILL)
