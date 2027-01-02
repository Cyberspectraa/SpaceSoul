"""Structural resource checks; runtime worldgen codecs still need a Forge launch."""
import json
import pathlib
import re
import struct
import zlib

ROOT = pathlib.Path(__file__).resolve().parents[1]
RES = ROOT / "src/main/resources"
DATA = RES / "data/spacesoul"
ASSETS = RES / "assets/spacesoul"
def read(p):
    assert p.is_file(), f"Missing {p}"
    return json.loads(p.read_text(encoding="utf-8"))
def png(p, expected=(16,16)):
    raw = p.read_bytes()
    assert raw[:8] == b"\x89PNG\r\n\x1a\n", p
    offset = 8
    while offset < len(raw):
        size = struct.unpack(">I",raw[offset:offset+4])[0]
        name = raw[offset+4:offset+8]
        payload = raw[offset+8:offset+8+size]
        crc = struct.unpack(">I",raw[offset+8+size:offset+12+size])[0]
        assert zlib.crc32(name+payload)&0xffffffff == crc, p
        if name == b"IHDR":
            assert struct.unpack(">II",payload[:8]) == expected, p
        offset += size+12
        if name == b"IEND":
            assert offset == len(raw), p
            return
    raise AssertionError(f"Missing IEND: {p}")
for p in RES.rglob("*.json"):
    read(p)
sprites = read(ROOT/"tools/item-sprites.json")
for sprite in sprites:
    assert len(sprite["rows"]) == 16
    assert all(len(row) == 16 for row in sprite["rows"])
    assert all(c == "." or c in sprite["pal"] for row in sprite["rows"] for c in row)
    png(ASSETS/"textures/item"/(sprite["id"]+".png"))
weather = ASSETS/"textures/effect/weather.png"
png(weather,(128,32))
read(ASSETS/"textures/effect/weather.png.mcmeta")
# Validate original alpha atlas: each tile has transparent borders and real soft coverage.
raw=weather.read_bytes()
offset=8
compressed=bytearray()
while offset<len(raw):
    size=struct.unpack(">I",raw[offset:offset+4])[0]
    if raw[offset+4:offset+8]==b"IDAT":
        compressed.extend(raw[offset+8:offset+8+size])
    offset+=size+12
pixels=zlib.decompress(compressed)
assert len(pixels)==32*(1+128*4)
for tile in range(4):
    alpha=[]
    for y in range(32):
        assert pixels[y*(1+128*4)]==0
        for x in range(32):
            a=pixels[y*(1+128*4)+1+(tile*32+x)*4+3]
            if x in (0,31) or y in (0,31):
                assert a==0, "Weather tile border must be transparent"
            alpha.append(a)
    assert max(alpha)>128 and len(set(alpha))>20, "Weather mask lacks soft alpha detail"
print("Validated four original weather alpha masks.")
png(ASSETS/"textures/entity/atmosphere_field.png",(64,64))
for entry in read(ROOT/"tools/planet-surface-art.json"):
    assert len(entry["rows"])==16 and all(len(row)==16 and set(row)<=set("01234") for row in entry["rows"])
    png(ASSETS/"textures/block"/(entry["id"]+".png"))
carver_tag=read(DATA/"tags/blocks/planet_carver_replaceable.json")
assert "minecraft:bedrock" not in carver_tag["values"]
for kind in ("rocky","icy","volcanic"):
    carver=read(DATA/"worldgen/configured_carver"/(kind+"_cave.json"))
    assert carver["type"]=="minecraft:cave" and carver["config"]["replaceable"]=="#spacesoul:planet_carver_replaceable"
ore_specs = {s["id"]:s for s in read(ROOT/"tools/ore-textures.json")}
assert len(ore_specs)==4
raw_drops={"mercurian_gold_ore":"minecraft:raw_gold","venusian_copper_ore":"minecraft:raw_copper","martian_iron_ore":"minecraft:raw_iron","lunar_ilmenite_ore":"spacesoul:raw_ilmenite"}
for ore,raw in raw_drops.items():
    entry=read(DATA/"loot_tables/blocks"/(ore+".json"))["pools"][0]["entries"][0]
    assert entry["type"]=="minecraft:alternatives"
    silk,normal=entry["children"]
    assert silk["name"]=="spacesoul:"+ore
    assert silk["conditions"][0]["predicate"]["enchantments"][0]["enchantment"]=="minecraft:silk_touch"
    assert normal["name"]==raw
    assert any(x.get("enchantment")=="minecraft:fortune" and x.get("formula")=="minecraft:ore_drops" for x in normal["functions"])
    assert any(x["function"]=="minecraft:explosion_decay" for x in normal["functions"])
    mineral=ore.split("_")[1]
    for kind in ("blocks","items"):
        assert "spacesoul:"+ore in read(RES/"data/forge/tags"/kind/"ores"/(mineral+".json"))["values"]
iron_tier=read(RES/"data/minecraft/tags/blocks/needs_iron_tool.json")["values"]
stone_tier=read(RES/"data/minecraft/tags/blocks/needs_stone_tool.json")["values"]
assert set(iron_tier)=={"spacesoul:mercurian_gold_ore","spacesoul:lunar_ilmenite_ore"}
assert set(stone_tier)=={"spacesoul:venusian_copper_ore","spacesoul:martian_iron_ore"}
for kind in ("smelting","blasting"):
    recipe=read(DATA/"recipes"/("raw_ilmenite_"+kind+".json"))
    assert recipe["ingredient"]["item"]=="spacesoul:raw_ilmenite" and recipe["result"]=="spacesoul:titanium_ingot"
read(ASSETS/"models/item/raw_ilmenite.json")
assert not (ASSETS/"textures/item/raw_ilmenite.png").exists(), "Raw ilmenite sprite is generated at build time"
palette = read(ROOT/"tools/planet-textures.json")
lang = read(ASSETS/"lang/en_us.json")
for tab in ("planetary_blocks","construction","equipment"):
    assert "tab.spacesoul."+tab in lang
source=ROOT/"src/main/java/com/cyberspectraa/spacesoul"
blocks=re.findall(r'=block\("([^"]+)"', (source/"block/LunarBlocks.java").read_text())
construction={i for i in blocks if i.startswith(("polished_","habitat_")) or i in ("lunar_bricks","titanium_block")}
ores={i for i in blocks if i.endswith("_ore")}
natural=set(blocks)-construction-ores
assert len(blocks)==len(natural)+len(construction)+len(ores)
assert ores==set(ore_specs)
tabs=(source/"item/SoulTabs.java").read_text()
assert "OXYGEN_CANISTER" not in tabs and tabs.count("TABS.register(")==3
print(f"Creative categories: {len(natural)} natural blocks, {len(construction)} construction blocks, {len(ores)} ores.")
for entry in palette:
    id=entry["id"]
    item=entry.get("item",False)
    kind="item" if item else "block"
    if id in ore_specs:
        png(ASSETS/"textures/block"/(ore_specs[id]["host"]+".png"))
        assert not (ASSETS/"textures/block"/(id+".png")).exists(), "Generated ore must not shadow its build output"
        feature=read(DATA/"worldgen/configured_feature"/(id+".json"))
        assert feature["config"]["targets"][0]["target"]["block"]=="spacesoul:"+ore_specs[id]["host"]
    else:
        png(ASSETS/"textures"/kind/(id+".png"))
    assert f"{kind}.spacesoul.{id}" in lang
    read(ASSETS/"models/item"/(id+".json"))
    if not item:
        read(ASSETS/"models/block"/(id+".json"))
        read(ASSETS/"blockstates"/(id+".json"))
        read(DATA/"loot_tables/blocks"/(id+".json"))
for id in ("moon","mercury","venus","mars","phobos","deimos","io","europa","ganymede","callisto","titan","enceladus","triton","pluto"):
    dim=read(DATA/"dimension"/(id+".json"))
    assert dim["type"]=="spacesoul:"+id
    dtype=read(DATA/"dimension_type"/(id+".json"))
    assert dtype["effects"]=="spacesoul:"+id
    settings=read(DATA/"worldgen/noise_settings"/(id+".json"))
    assert settings["noise"]["height"]==dtype["height"]
    assert settings["noise"]["min_y"]==dtype["min_y"]
    router=settings["noise_router"]
    terrain=router["initial_density_without_jaggedness"]
    assert terrain["type"]=="minecraft:add" and terrain["argument1"]["type"]=="minecraft:y_clamped_gradient", id
    assert abs((terrain["argument1"]["from_value"]-terrain["argument1"]["to_value"])/(terrain["argument1"]["to_y"]-terrain["argument1"]["from_y"])-.025)<1e-8, id
    caves=json.dumps(router["final_density"])
    assert "minecraft:overworld/caves/entrances" in caves and "minecraft:overworld/caves/noodle" in caves and "minecraft:cave_cheese" in caves, id
    if id=="moon":
        assert "spacesoul:impact" in json.dumps(terrain)
    source=dim["generator"]["biome_source"]
    biomes=[source["biome"]] if source["type"]=="minecraft:fixed" else [b["biome"] for b in source["biomes"]]
    for biome in biomes:
        definition=read(DATA/"worldgen/biome"/(biome.split(":")[1]+".json"))
        assert definition["carvers"]["air"] and all(c.startswith("spacesoul:") for c in definition["carvers"]["air"]), biome
        features=definition["features"]
        for step in features:
            for feature in step:
                if feature.startswith("spacesoul:"):
                    place=read(DATA/"worldgen/placed_feature"/(feature.split(":")[1]+".json"))
                    read(DATA/"worldgen/configured_feature"/(place["feature"].split(":")[1]+".json"))
    read(DATA/"advancements"/("visit_"+id+".json"))
for id in ("jupiter","saturn","uranus","neptune","sun"):
    dim=read(DATA/"dimension"/(id+".json"))
    assert dim["type"]=="spacesoul:"+id
    assert dim["generator"]["type"]=="minecraft:flat"
    assert all(layer["block"]=="minecraft:air" for layer in dim["generator"]["settings"]["layers"])
    assert read(DATA/"dimension_type"/(id+".json"))["effects"]=="spacesoul:"+id
    read(DATA/"advancements"/("visit_"+id+".json"))
png(ASSETS/"textures/item/oxygen_canister.png")
read(ASSETS/"models/item/oxygen_canister.json")
assert not (DATA/"recipes/oxygen_canister.json").exists()
png(ASSETS/"textures/item/atmosphere_disc.png")
read(ASSETS/"models/item/atmosphere_disc.json")
read(DATA/"recipes/atmosphere_disc.json")
assert "item.spacesoul.atmosphere_disc" in lang
mixins=read(RES/"spacesoul.mixins.json")
expected_mixins={"ItemEntityGravity","ArrowGravity","ThrowableGravity","PotionGravity","ExperienceBottleGravity","NomadCollision"}
assert mixins["required"] and mixins["injectors"]["defaultRequire"]==1
assert len(mixins["mixins"])==len(expected_mixins) and set(mixins["mixins"])==expected_mixins, "Required gravity and Nomad collision mixins must all be registered"
for name in expected_mixins:
    assert (ROOT/"src/main/java/com/cyberspectraa/spacesoul/mixin"/(name+".java")).is_file(), name
assert "output.accept(SoulItems.NOMAD.get())" in tabs
assert "output.accept(SoulItems.SWIFT.get())" in tabs
assert "item.spacesoul.swift" in lang
read(ASSETS/"models/item/swift.json")
assert "output.accept(SoulItems.KESTREL.get())" not in tabs and "output.accept(SoulItems.WAYFARER.get())" not in tabs, "Retired ship prototypes must stay hidden"
assert "item.spacesoul.oxygen_canister" in lang
# Retired destinations must stay absent from both atlas and server catalogue.
for file in ("client/DestinationAtlas.java","flight/AstroFlight.java"):
    source=(ROOT/"src/main/java/com/cyberspectraa/spacesoul"/file).read_text()
    catalogue=source.split("List.of(",1)[1].split(");",1)[0]
    assert "minor_" not in catalogue, file
read(DATA/"recipes/rock.json")
read(ASSETS/"models/item/rock.json")
read(DATA/"recipes/soul_core.json")
sounds=read(ASSETS/"sounds.json")
for event in sounds.values():
    for sound in event["sounds"]:
        if sound["name"].startswith("spacesoul:"):
            assert (ASSETS/"sounds"/(sound["name"].split(":")[1]+".ogg")).read_bytes().startswith(b"OggS")
# Every shortcut has exactly one constructor and one registration owner.
client=ROOT/"src/main/java/com/cyberspectraa/spacesoul/client"
key_source=(client/"SpaceKeys.java").read_text()
key_bindings={"cosmic":"TOGGLE","comms":"COMMS","mouse_helm":"MOUSE","atmosphere":"ATMOSPHERE"}
for key, field in key_bindings.items():
    assert key_source.count('"key.spacesoul.'+key+'"')==1 and "key.spacesoul."+key in lang, key
    assert re.search(r'\b'+field+r'\s*=\s*new KeyMapping\("key\.spacesoul\.'+key+r'"',key_source), key
assert key_source.count("new KeyMapping(")==len(key_bindings)
assert sorted(re.findall(r'\be\.register\((\w+)\)',key_source))==sorted(key_bindings.values()), "Key mapping registered twice or missing"
for name in ("AstroControls.java","KestrelControls.java","NomadCommsScreen.java","AtmosphereClient.java"):
    source=(client/name).read_text()
    assert "new KeyMapping(" not in source and "RegisterKeyMappingsEvent" not in source, name
flight=(ROOT/"src/main/java/com/cyberspectraa/spacesoul/flight/AstroFlight.java").read_text()
assert "getChunkAt(" not in flight and "SpaceFrameStore.adopt(p,fresh)" in flight
print(f"Validated fourteen solid surface and five atmospheric/plasma dimension definitions, {len(palette)} new textures and JSON assets.")

# New flares must not reuse old ship or generic firework icons.
for hull in ("swift","nomad"):
    model=read(ASSETS/"models/item"/(hull+".json"))
    assert model["textures"]["layer0"]=="spacesoul:item/"+hull+"_landing_flare"
    png(ASSETS/"textures/item"/(hull+"_landing_flare.png"))

# Owner-approved flare art direction: short red stick, same silhouette for both roles.
flare_specs=[s for s in sprites if s["id"] in ("swift_landing_flare","nomad_landing_flare")]
assert len(flare_specs)==2 and flare_specs[0]["rows"]==flare_specs[1]["rows"]
for sprite in flare_specs:
    pixels=[(x,y) for y,row in enumerate(sprite["rows"]) for x,c in enumerate(row) if c!="."]
    assert pixels and max(x for x,y in pixels)-min(x for x,y in pixels)<=10
    assert max(y for x,y in pixels)-min(y for x,y in pixels)<=10
    assert all(r>g and r>b and alpha==255 for r,g,b,alpha in sprite["pal"].values())
assert (ASSETS/"textures/item/swift_landing_flare.png").read_bytes()==(ASSETS/"textures/item/nomad_landing_flare.png").read_bytes()


# Surface-stone palette and worldgen references, including optional imported model rotations.
for pal in read(ROOT/"tools/surface-stone-palettes.json"):
    id=pal["id"];prefix="" if id=="earth" else id+"_"
    items=["rock" if id=="earth" else prefix+"skipping_stone",prefix+"pebble",prefix+"surface_rock"]
    for item in items:
        model=read(ASSETS/"models/item"/(item+".json"))
        assert model["parent"].startswith("spacesoul:block/stone_shapes/")
        assert "item.spacesoul."+item in lang
        texture=model["textures"]["stone"]
        if texture.startswith("spacesoul:block/surface_stones/"):
            p=ASSETS/"textures"/(texture.split(":")[1]+".png")
            assert p.is_file()
    for name in (id+"_loose_pebbles",id+"_loose_rock"):
        state=read(ASSETS/"blockstates"/(name+".json"))
        assert len(state["variants"][""])==12
        for variant in state["variants"][""]:
            model=read(ASSETS/"models"/(variant["model"].split(":")[1]+".json"))
            read(ASSETS/"models"/(model["parent"].split(":")[1]+".json"))
        loot=read(DATA/"loot_tables/blocks"/(name+".json"))
        assert all(p["entries"][0]["name"].split(":")[1] in items for p in loot["pools"])
    feature=id+"_surface_stones"
    modifier=read(DATA/"forge/biome_modifier"/(feature+".json"))
    assert modifier["features"]=="spacesoul:"+feature and modifier["biomes"]==pal["biomes"]
    read(DATA/"worldgen/placed_feature"/(feature+".json"))
    read(DATA/"worldgen/configured_feature"/(feature+".json"))
for path in (ASSETS/"models/block/stone_shapes").glob("*.json"):
    for element in read(path)["elements"]:
        if "rotation" in element:assert element["rotation"]["angle"] in (-45,-22.5,0,22.5,45)
        assert all(face["texture"]=="#stone" for face in element["faces"].values())
print("Validated seven surface stone sets, shared geometry and generation references.")

# Owner-supplied 64x64 RGBA slim suit, lossless conversion from uploaded WebP.
import hashlib
suit=(ASSETS/"textures/entity/human/space_outfit.png").read_bytes()
assert suit[:8]==b"\x89PNG\r\n\x1a\n" and suit[16:24]==b"\x00\x00\x00\x40\x00\x00\x00\x40"
assert hashlib.sha256(suit).hexdigest()=="3c59d52234adaebeafd43883c6edaa9d39e5bfaf29c110bd85c842f07fdf5ef7", "Supplied suit PNG changed; verify source and update provenance intentionally"
print("Validated original human suit asset.")

# Experimental Sol is additive; no changes to legacy space or surface dimensions.
sol=read(DATA/"dimension"/"sol_test.json");st=read(DATA/"dimension_type"/"sol_test.json")
assert sol["type"]=="spacesoul:sol_test" and sol["generator"]["settings"]["layers"]==[{"height":1,"block":"minecraft:air"}]
assert st["min_y"]==-512 and st["height"]==1536 and st["logical_height"]==1536 and st["effects"]=="spacesoul:sol_test"
print("Validated additive shared Sol prototype dimension.")

deep=read(DATA/"dimension"/"deep_space.json");dt=read(DATA/"dimension_type"/"deep_space.json")
assert deep["type"]=="spacesoul:deep_space" and deep["generator"]["settings"]["layers"]==[{"height":1,"block":"minecraft:air"}]
assert dt["min_y"]==-512 and dt["height"]==1536 and dt["effects"]=="spacesoul:deep_space"
print("Validated additive shared Deep Space dimension.")

# Module artwork matches the original authored pixel motif, and the retired
# chest-disc/full-body projection renderer must not return.
assert lang["item.spacesoul.atmosphere_disc"]=="Atmosphere Module"
assert not (ROOT/"src/main/java/com/cyberspectraa/spacesoul/client/AtmosphereFieldRenderer.java").exists()
spec=read(ROOT/"tools/atmosphere-disc-sprite.json")
raw=(ASSETS/"textures/item/atmosphere_disc.png").read_bytes()
offset=8
module_data=bytearray()
while offset<len(raw):
    size=struct.unpack(">I",raw[offset:offset+4])[0]
    if raw[offset+4:offset+8]==b"IDAT":
        module_data.extend(raw[offset+8:offset+8+size])
    offset+=size+12
expected=bytearray()
for row in spec["motif"]:
    assert len(row)==16
    expected.append(0)
    for c in row:
        expected.extend(spec["palette"][c])
assert len(spec["motif"])==16 and zlib.decompress(module_data)==expected
print("Validated original Atmosphere Module sprite and single suit renderer.")

# Owner explicitly removed Earth rescue teleportation: only a range-checked
# normal Earth landing may invoke the Earth transfer helper.
travel=(ROOT/"src/main/java/com/cyberspectraa/spacesoul/space/SpaceTravel.java").read_text()
assert 'Commands.literal("return")' not in travel and "returnToSurface(" not in travel
assert travel.count("landEarth(")==2 and 'if(body.equals("earth"))return landEarth(' in travel
assert "protectFromVoid(" not in travel
for java in (ROOT/"src/main/java/com/cyberspectraa/spacesoul").rglob("*.java"):
    assert "SpaceTravel.leave(" not in java.read_text(encoding="utf-8"), str(java)
print("Validated deliberate Earth landing only; no emergency return hook.")

# Cockpit navigation is server-issued, not a standalone keybound screen.
assert "key.spacesoul.atlas" not in lang and "SpaceKeys.ATLAS" not in (client/"AstroControls.java").read_text()
atlas=(client/"DestinationAtlas.java").read_text()
assert "AbstractContainerScreen<NavigationMenu>" in atlas and "new DestinationAtlas()" not in (client/"NomadCockpit.java").read_text()
assert "AstroNetwork.openNavigation()" in (client/"NomadCockpit.java").read_text()
nav=(ROOT/"src/main/java/com/cyberspectraa/spacesoul/ship/NavigationMenu.java").read_text()
assert "RebuildPanels.hit(" in nav and "p.containerMenu!=this" in nav and "NavPolicy.allowed(" in nav
assert "VERSION=\"39\"" in (ROOT/"src/main/java/com/cyberspectraa/spacesoul/flight/AstroNetwork.java").read_text()
print("Validated four retained shortcuts and server-owned CRT navigation.")

import runpy
runpy.run_path(str(ROOT/"tools/validate_ship_paint.py"),run_name="__main__")
