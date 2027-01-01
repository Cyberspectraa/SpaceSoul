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
    for body in ("moon", "mars", "europa", "venus", "titan", "io", "mercury", "enceladus", "jupiter", "sun", "sol_test", "deep_space"):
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
    # Additive shared Sol dimension: two separate unoccupied real hulls
    # retain ordinary positions without a private offset or frame allocation.
    send("execute in spacesoul:sol_test run forceload add -16 -16 47 31")
    end=time.monotonic()+90
    while True:
        send("execute in spacesoul:sol_test if loaded 24 800 0 run say SPACESOUL_SOL_HULL_CHUNKS")
        try:
            wait_for(lambda line: "SPACESOUL_SOL_HULL_CHUNKS" in line and "[Server]" in line,5)
            break
        except TimeoutError:
            if time.monotonic()>end: raise
    send('execute in spacesoul:sol_test run summon spacesoul:swift 0.5 800 0.5 {Tags:["sssolswift"]}')
    send('execute in spacesoul:sol_test run summon spacesoul:nomad 24.5 800 0.5 {Tags:["sssolnomad"]}')
    time.sleep(3)
    send("execute in spacesoul:sol_test positioned 0.5 800 0.5 if entity @e[type=spacesoul:swift,tag=sssolswift,distance=..1] positioned 24.5 800 0.5 if entity @e[type=spacesoul:nomad,tag=sssolnomad,distance=..1] run say SPACESOUL_SOL_INDEPENDENT_HULLS")
    wait_for(lambda line: "SPACESOUL_SOL_INDEPENDENT_HULLS" in line and "[Server]" in line,20)
    send("execute in spacesoul:sol_test run kill @e[tag=sssolswift]")
    send("execute in spacesoul:sol_test run kill @e[tag=sssolnomad]")
    send("execute in spacesoul:sol_test run forceload remove -16 -16 47 31")
    # Spawn the real vehicle on a loaded lunar chunk and confirm unoccupied descent.
    send('execute in spacesoul:moon run summon spacesoul:kestrel 0.5 225 0.5 {Tags:["sskestrel"]}')
    time.sleep(3)
    send("execute in spacesoul:moon if entity @e[type=spacesoul:kestrel,tag=sskestrel,x=0,y=190,z=0,dx=1,dy=34,dz=1] run say SPACESOUL_KESTREL_DESCENT")
    wait_for(lambda line: "SPACESOUL_KESTREL_DESCENT" in line and "[Server]" in line,20)
    send("execute in spacesoul:moon run kill @e[type=spacesoul:kestrel,tag=sskestrel]")
    send('execute in spacesoul:moon run summon spacesoul:wayfarer 0.5 225 0.5 {Tags:["sswayfarer"]}')
    time.sleep(3)
    send("execute in spacesoul:moon if entity @e[type=spacesoul:wayfarer,tag=sswayfarer,x=0,y=190,z=0,dx=1,dy=34,dz=1] run say SPACESOUL_WAYFARER_DESCENT")
    wait_for(lambda line: "SPACESOUL_WAYFARER_DESCENT" in line and "[Server]" in line,20)
    send("execute in spacesoul:moon run kill @e[type=spacesoul:wayfarer,tag=sswayfarer]")
    send('execute in spacesoul:moon run summon spacesoul:nomad 0.5 225 0.5 {Tags:["ssnomad"]}')
    time.sleep(3)
    send("execute in spacesoul:moon if entity @e[type=spacesoul:nomad,tag=ssnomad,x=0,y=190,z=0,dx=1,dy=34,dz=1] run say SPACESOUL_NOMAD_DESCENT")
    wait_for(lambda line: "SPACESOUL_NOMAD_DESCENT" in line and "[Server]" in line,20)
    send("execute in spacesoul:moon run kill @e[type=spacesoul:nomad,tag=ssnomad]")
    # Real stationary compound collision: a freely falling stand must stop on the
    # R2 entity deck at local Y=.90, not the stone pad at local Y=0.
    send("execute in spacesoul:moon run forceload add -8 -8 8 8")
    send("execute in spacesoul:moon run fill -8 224 -8 8 224 8 minecraft:stone")
    send('execute in spacesoul:moon run summon spacesoul:nomad 0.5 225.01 0.5 {Tags:["ssdeck"],NomadCargo:{Items:[{Slot:0b,id:"minecraft:iron_ingot",Count:7b},{Slot:18b,id:"minecraft:gold_ingot",Count:4b},{Slot:26b,id:"minecraft:coal",Count:3b},{Slot:27b,id:"minecraft:lapis_lazuli",Count:5b},{Slot:53b,id:"minecraft:diamond",Count:2b}]}}')
    time.sleep(3)
    send('execute in spacesoul:moon run summon minecraft:armor_stand 0.5 226.35 0.5 {Tags:["ssdeckstand"]}')
    time.sleep(3)
    send("scoreboard objectives add ssdeck dummy")
    send("execute in spacesoul:moon store result score ssdeckheight ssdeck run data get entity @e[tag=ssdeckstand,limit=1] Pos[1] 1000")
    send("execute if score ssdeckheight ssdeck matches 225890..225920 run say SPACESOUL_NOMAD_DECK_COLLISION")
    wait_for(lambda line: "SPACESOUL_NOMAD_DECK_COLLISION" in line and "[Server]" in line,20)
    send("execute in spacesoul:moon run kill @e[tag=ssdeckstand]")
    # Both treads are across a chunk-section boundary from the ship origin.
    # Do not move these probes nearer to the origin: this catches missed long-ship candidates.
    # R2 ramp extends from local Z=5.62 to 7.925. At yaw zero and origin Z=.5,
    # probe tread centres 7 and 2 across the chunk boundary. A 0.5m-wide stand
    # can overlap the previous (higher) tread; allow that extra 0.096m of height.
    # Expected Y=225.286..225.382 and 225.765..225.860, respectively.
    send('execute in spacesoul:moon run summon minecraft:armor_stand 0.5 226.8 -7.040833 {Tags:["ssramp_low"]}')
    send('execute in spacesoul:moon run summon minecraft:armor_stand 0.5 227 -5.760278 {Tags:["ssramp_high"]}')
    time.sleep(3)
    for tag,range_ in (("ssramp_low","225275..225400"),("ssramp_high","225750..225880")):
        send(f"execute in spacesoul:moon store result score {tag} ssdeck run data get entity @e[tag={tag},limit=1] Pos[1] 1000")
        marker="SPACESOUL_RAMP_"+tag.upper()
        send(f"execute if score {tag} ssdeck matches {range_} run say {marker}")
        wait_for(lambda line: marker in line and "[Server]" in line,20)
        send(f"execute in spacesoul:moon run kill @e[tag={tag}]")
    # Old flat inventory slots and the new two-chest boundary must survive NBT.
    send('execute in spacesoul:moon if entity @e[type=spacesoul:nomad,tag=ssdeck,nbt={NomadCargo:{Items:[{Slot:0b,id:"minecraft:iron_ingot",Count:7b},{Slot:18b,id:"minecraft:gold_ingot",Count:4b},{Slot:26b,id:"minecraft:coal",Count:3b},{Slot:27b,id:"minecraft:lapis_lazuli",Count:5b},{Slot:53b,id:"minecraft:diamond",Count:2b}]}}] run say SPACESOUL_NOMAD_CARGO')
    wait_for(lambda line: "SPACESOUL_NOMAD_CARGO" in line and "[Server]" in line,20)
    send("execute in spacesoul:moon run kill @e[tag=ssdeck]")
    # The new scout must instantiate, descend and preserve its server-side cargo NBT.
    send('execute in spacesoul:moon run summon spacesoul:swift 0.5 230 0.5 {Tags:["ssswift"],SwiftCargo:{Items:[{Slot:0b,id:"minecraft:iron_ingot",Count:7b}]}}')
    time.sleep(3)
    send('execute in spacesoul:moon if entity @e[type=spacesoul:swift,tag=ssswift,nbt={SwiftCargo:{Items:[{Slot:0b,id:"minecraft:iron_ingot",Count:7b}]}}] run say SPACESOUL_SWIFT_CARGO')
    wait_for(lambda line: "SPACESOUL_SWIFT_CARGO" in line and "[Server]" in line,20)
    send('execute in spacesoul:moon if entity @e[type=spacesoul:swift,tag=ssswift,x=0,y=224,z=0,dx=1,dy=5,dz=1] run say SPACESOUL_SWIFT_DESCENT')
    wait_for(lambda line: "SPACESOUL_SWIFT_DESCENT" in line and "[Server]" in line,20)
    send("execute in spacesoul:moon run kill @e[type=spacesoul:swift,tag=ssswift]")
    # Use the actual summon command from a positioned server source, no fake player.
    send("execute in spacesoul:moon run forceload add -32 -32 32 32")
    end=time.monotonic()+90
    while True:
        send("execute in spacesoul:moon if loaded 18 225 0 if loaded 30 225 0 if loaded 0 225 -16 run say SPACESOUL_PILOT_AREA_READY")
        try:
            wait_for(lambda line: "SPACESOUL_PILOT_AREA_READY" in line and "[Server]" in line,5)
            break
        except TimeoutError:
            if time.monotonic()>end:raise
    # Wait for all corners of the first patrol's inflated collision envelope.
    end=time.monotonic()+90
    while True:
        send("execute in spacesoul:moon if loaded 10 225 -12 if loaded 10 225 12 if loaded 26 225 -12 if loaded 26 225 12 run say SPACESOUL_PILOT_CORNERS_READY")
        try:
            wait_for(lambda line: "SPACESOUL_PILOT_CORNERS_READY" in line and "[Server]" in line,5)
            break
        except TimeoutError:
            if time.monotonic()>end:raise
    send("execute in spacesoul:moon positioned 0.5 225 0.5 run nomadcomms summon")
    time.sleep(3)
    send('execute in spacesoul:moon if entity @e[type=spacesoul:nomad,tag=ss_test_ship,nbt={Passengers:[{id:"spacesoul:human_pilot"}]}] run say SPACESOUL_TEST_PILOT_MOUNTED')
    wait_for(lambda line: "SPACESOUL_TEST_PILOT_MOUNTED" in line and "[Server]" in line,20)
    send("execute in spacesoul:moon run nomadcomms remove")
    time.sleep(1)
    send("execute in spacesoul:moon unless entity @e[tag=ss_test_ship] unless entity @e[tag=ss_test_pilot] run say SPACESOUL_TEST_PILOT_REMOVED")
    wait_for(lambda line: "SPACESOUL_TEST_PILOT_REMOVED" in line and "[Server]" in line,20)
    # Keep lunar chunks loaded until the later lunar gravity probes have finished.
    # Force actual vanilla item/projectile classes to transform, then verify zero-g motion.
    send("execute in spacesoul:space run forceload add 0 0")
    end=time.monotonic()+90
    while True:
        send("execute in spacesoul:space if loaded 0 150 0 run say SPACESOUL_GRAVITY_CHUNK_READY")
        try:
            wait_for(lambda line: "SPACESOUL_GRAVITY_CHUNK_READY" in line and "[Server]" in line, 5)
            break
        except TimeoutError:
            if time.monotonic()>end: raise
    send("scoreboard objectives add ssgrav dummy")
    for i,entity in enumerate(("item","arrow","snowball","egg","ender_pearl","potion","experience_bottle","trident")):
        tag="ssgrav_"+str(i)
        extra=',Item:{id:"minecraft:stone",Count:1b}' if entity=="item" else ',Item:{id:"minecraft:splash_potion",Count:1b}' if entity=="potion" else ''
        send(f'execute in spacesoul:space run summon minecraft:{entity} {i+0.5} 150 0.5 {{Tags:["{tag}"],NoGravity:0b,Motion:[0.0d,0.0d,0.0d]{extra}}}')
    time.sleep(3)
    for i in range(8):
        tag="ssgrav_"+str(i)
        send(f"execute in spacesoul:space store result score {tag} ssgrav run data get entity @e[tag={tag},limit=1] Pos[1] 1000")
        marker="SPACESOUL_ZERO_G_"+str(i)
        send(f"execute if score {tag} ssgrav matches 150000 run say {marker}")
        wait_for(lambda line: marker in line and "[Server]" in line, 20)
        send(f"execute in spacesoul:space run kill @e[tag={tag}]")
    # Also require nonzero lunar gravity, so a no-op or unconditional zero-g hook cannot pass.
    # Explicit readiness checkpoint, independent of earlier spacecraft tests.
    send("execute in spacesoul:moon run forceload add 0 0")
    end=time.monotonic()+90
    while True:
        send("execute in spacesoul:moon if loaded 0 200 0 if loaded 3 200 0 run say SPACESOUL_LUNAR_GRAVITY_READY")
        try:
            wait_for(lambda line: "SPACESOUL_LUNAR_GRAVITY_READY" in line and "[Server]" in line,5)
            break
        except TimeoutError:
            if time.monotonic()>end:raise
    send('execute in spacesoul:moon run summon minecraft:arrow 0.5 200 0.5 {Tags:["ssmoonarrow"],NoGravity:0b,Motion:[0.0d,0.0d,0.0d]}')
    send('execute in spacesoul:moon run summon minecraft:item 3.5 200 0.5 {Tags:["ssmoonitem"],NoGravity:0b,Motion:[0.0d,0.0d,0.0d],Item:{id:"minecraft:stone",Count:1b}}')
    time.sleep(2)
    for tag in ("ssmoonarrow","ssmoonitem"):
        send(f"execute in spacesoul:moon store result score {tag} ssgrav run data get entity @e[tag={tag},limit=1] Pos[1] 1000")
        marker="SPACESOUL_LUNAR_"+tag
        send(f"execute if score {tag} ssgrav matches 150000..199999 run say {marker}")
        wait_for(lambda line: marker in line and "[Server]" in line, 20)
        send(f"execute in spacesoul:moon run kill @e[tag={tag}]")
    send("execute in spacesoul:moon run forceload remove -32 -32 32 32")
    # Evaluate the actual loot tables with ordinary and Silk Touch pickaxes.
    # The loot command does not break the block, so this checks drops, not mining speed/tool gating.
    ores=(("mercurian_gold_ore","minecraft:raw_gold"),("venusian_copper_ore","minecraft:raw_copper"),
          ("martian_iron_ore","minecraft:raw_iron"),("lunar_ilmenite_ore","spacesoul:raw_ilmenite"))
    for ore,raw in ores:
        send(f"execute in spacesoul:space run setblock 1 160 1 spacesoul:{ore}")
        for mode,tool,expected in (("RAW","minecraft:iron_pickaxe",raw),
             ("SILK",'minecraft:iron_pickaxe{Enchantments:[{id:"minecraft:silk_touch",lvl:1s}]}',"spacesoul:"+ore)):
            send("execute in spacesoul:space run kill @e[type=minecraft:item,x=0,y=160,z=0,distance=..8]")
            send(f"execute in spacesoul:space run loot spawn 0.5 160 0.5 mine 1 160 1 {tool}")
            marker=f"SPACESOUL_ORE_{ore.upper()}_{mode}"
            send(f'execute in spacesoul:space if entity @e[type=minecraft:item,x=0,y=160,z=0,distance=..8,nbt={{Item:{{id:"{expected}"}}}}] run say {marker}')
            wait_for(lambda line: marker in line and "[Server]" in line,20)
    send("execute in spacesoul:space run setblock 1 160 1 minecraft:air")
    send("execute in spacesoul:space run kill @e[type=minecraft:item,x=0,y=160,z=0,distance=..8]")
    # Retired asteroid storage compatibility checks remain active for old saves.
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
