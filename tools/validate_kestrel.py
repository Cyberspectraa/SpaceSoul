"""Check every runtime cuboid and engine pivot against the editable source."""
import json
import pathlib
import re
root=pathlib.Path(__file__).resolve().parents[1]
model=json.loads((root/"art/models/ships/Kestrel_Slimline.bbmodel").read_text())
source=(root/"src/main/java/com/cyberspectraa/spacesoul/client/KestrelGeometry.java").read_text()
elements={e["uuid"]:e for e in model["elements"]}
assert len(elements)==56 and len(model["outliner"])==13
groups=re.findall(r"new Group\((true|false),([^,]+),([^,]+),([^,]+),new Cube\[\]\{(.*?)\}\)",source,re.S)
assert len(groups)==13
seen=set()
for group,(tilting,x,y,z,body) in zip(model["outliner"],groups):
    assert (tilting=="true")==group["name"].startswith("06 ")
    assert [float(v.rstrip("f")) for v in (x,y,z)]==group["origin"]
    cubes=re.findall(r"new Cube\(([^)]+)\)",body)
    assert len(cubes)==len(group["children"])
    for uuid,cube in zip(group["children"],cubes):
        assert uuid not in seen
        seen.add(uuid)
        e=elements[uuid]
        values=[float(v.rstrip("f")) for v in cube.split(",")[:-1]]
        assert values==e["from"]+e["to"]+e["origin"]+e["rotation"],e["name"]
        assert all(a<b for a,b in zip(e["from"],e["to"]))
assert seen==set(elements)
assert sum(g["name"].startswith("06 ") for g in model["outliner"])==4
print("Kestrel editable source and all runtime cuboids/pivots match.")
