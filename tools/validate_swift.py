"""Ensure the exported approved Swift R2 geometry is complete and pivots survive."""
import json, pathlib, math
root=pathlib.Path(__file__).resolve().parents[1]
src=json.loads((root/"art/models/ships/Swift_S2_R2.bbmodel").read_text())
mesh=json.loads((root/"src/main/resources/assets/spacesoul/ships/swift_r2.json").read_text())
parts={e["uuid"]:e for e in src["elements"]}
assert len(parts)==74 and len(mesh)==len(src["outliner"])==10
assert [g["kind"] for g in mesh].count(1)==2 and [g["kind"] for g in mesh].count(2)==3 and [g["kind"] for g in mesh].count(3)==1
def norm(v):return math.sqrt(sum(x*x for x in v))
for g,m in zip(src["outliner"],mesh):
    assert g["name"]==m["name"] and g["origin"]==m["pivot"]
    assert len(m["faces"])==sum(len(parts[i]["faces"]) for i in g["children"])
    for color,glass,light,n,verts in m["faces"]:
        assert 0<=color<=0xffffff and abs(norm(n)-1)<1e-6
        assert len(verts)>=3 and all(math.isfinite(c) for v in verts for c in v)
        assert all(abs(sum(n[i]*(v[i]-verts[0][i]) for i in range(3)))<1e-4 for v in verts), "nonplanar polygon"
assert sum(len(g["faces"]) for g in mesh)==444
assert all(not f[1] for g in mesh if g["kind"]!=3 for f in g["faces"])
assert any(f[1] for g in mesh if g["kind"]==3 for f in g["faces"])
# Prove swept VTOL pods stay outside wings in Z even at full forward/reverse tilt.
for g in mesh:
    if g["kind"]!=1:continue
    px,py,pz=g["pivot"]
    for a in range(-60,61):
        c,s=math.cos(math.radians(a)),math.sin(math.radians(a))
        assert min(pz+(v[1]-py)*s+(v[2]-pz)*c for f in g["faces"] for v in f[4])>17
print("Swift R2: 74 source elements, 444 exported faces, original pivots and VTOL clearance verified.")
