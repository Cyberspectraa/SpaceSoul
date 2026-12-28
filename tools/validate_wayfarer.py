"""Validate the approved S2 source, runtime cuboids and animation group mapping."""
import json
import pathlib
import re
root=pathlib.Path(__file__).resolve().parents[1]
model=json.loads((root/"art/models/ships/Wayfarer_S2.bbmodel").read_text())
source=(root/"src/main/java/com/cyberspectraa/spacesoul/client/WayfarerGeometry.java").read_text()
elements={e["uuid"]:e for e in model["elements"]}
assert len(elements)==102 and len(model["outliner"])==14
groups=re.findall(r"new Group\((\d+),([^,]+),([^,]+),([^,]+),new KestrelGeometry\.Cube\[\]\{(.*?)\}\)",source,re.S)
assert len(groups)==14
seen=set()
canonical=""
kinds=[]
for group,(kind,x,y,z,body) in zip(model["outliner"],groups):
    kinds.append(int(kind))
    prefix=group["name"][:2]
    expected=1 if prefix=="08" else 4 if prefix=="03" else 2 if prefix=="09" and "Nose" in group["name"] else 3 if prefix=="09" else 0
    assert int(kind)==expected
    assert [float(v.rstrip("f")) for v in (x,y,z)]==group["origin"]
    canonical+=group["name"]+"|"+",".join(f"{float(v)+0:.6f}" for v in group["origin"])+"\n"
    cubes=re.findall(r"new KestrelGeometry\.Cube\(([^)]+)\)",body)
    assert len(cubes)==len(group["children"])
    for uuid,cube in zip(group["children"],cubes):
        assert uuid not in seen
        seen.add(uuid)
        e=elements[uuid]
        target=e["from"]+e["to"]+e["origin"]+e["rotation"]
        canonical+=e["name"]+"|"+",".join(f"{float(v)+0:.6f}" for v in target)+"\n"
        values=[float(v.rstrip("f")) for v in cube.split(",")[:-1]]
        assert len(values)==12 and all(abs(a-b)<1e-6 for a,b in zip(values,target)),e["name"]
        assert all(a<b for a,b in zip(e["from"],e["to"]))
assert seen==set(elements)
assert kinds.count(1)==2 and kinds.count(2)==1 and kinds.count(3)==2 and kinds.count(4)==1
h=2166136261
for c in canonical:
    h=((h^ord(c))*16777619)&0xffffffff
assert h==0x506fdbe3,"Approved model geometry changed"
assert model["textures"][0]["source"].startswith("data:image/png;base64,")
assert (root/"art/models/ships/Wayfarer_palette.png").read_bytes().startswith(b"\x89PNG")
by_name={e["name"]:e for e in elements.values()}
assert by_name["Seat cushion"]["to"][1]==22 and by_name["Roof panel"]["from"][1]==47
assert by_name["Screen face"]["rotation"]==[-15,0,0]
print("Wayfarer 102 cuboids, two nacelles, three gear groups and approved source fingerprint verified.")
