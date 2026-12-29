"""Verify the approved Blockline export and the full animation envelopes."""
import json, pathlib, math
root=pathlib.Path(__file__).resolve().parents[1]
src=json.loads((root/"art/models/ships/Swift_Blockline.bbmodel").read_text())
mesh=json.loads((root/"src/main/resources/assets/spacesoul/ships/swift_blockline.json").read_text())
parts={e["uuid"]:e for e in src["elements"]}
assert src["model_identifier"]=="swift_blockline"
assert len(parts)==167 and len(mesh)==len(src["outliner"])==13
assert [g["kind"] for g in mesh].count(1)==4 and [g["kind"] for g in mesh].count(2)==3 and [g["kind"] for g in mesh].count(3)==1 and [g["kind"] for g in mesh].count(4)==1
palette=[0xd4d5d5,0xa4a9ad,0x414851,0x232b35,0x597b91,0xf18b29,0x9ddbeb,0xffcf75,0x333b45,0x0d2935,0x56606a,0x24272e,0x63747f,0xeeeef0,0xff9d38,0x72d3b0]
def norm(v):return math.sqrt(sum(x*x for x in v))
def fake_readout(name):return any(name.startswith(label+" "+part) for label in ("COMMS","NAV","FLIGHT") for part in ("heading","readout"))
def points(g):return [v for f in g["faces"] for v in f[4]]
def rot(v,p,a):
    c,s=math.cos(math.radians(a)),math.sin(math.radians(a))
    return [v[0],p[1]+(v[1]-p[1])*c-(v[2]-p[2])*s,p[2]+(v[1]-p[1])*s+(v[2]-p[2])*c]
allpoints=[]
for g,m in zip(src["outliner"],mesh):
    assert g["name"]==m["name"] and g["origin"]==m["pivot"]
    expected=[]
    for i in g["children"]:
        e=parts[i]
        if fake_readout(e["name"]):continue
        for f in e["faces"].values():
            uv=next(iter(f["uv"].values()))
            index=int(uv[0]//8)+8*int(uv[1]//8)
            expected.append((palette[index],index==4,[e["vertices"][v] for v in f["vertices"]]))
    assert len(expected)==len(m["faces"])
    for (c0,g0,p0),(color,glass,light,n,verts) in zip(expected,m["faces"]):
        assert color==c0 and glass==g0 and abs(norm(n)-1)<1e-6
        assert len(verts)==3 and len(p0)==3
        # Exact source geometry, rounded only to five model-unit decimals.
        assert all(abs(a-b)<.000011 for v,w in zip(verts,p0) for a,b in zip(v,w))
        assert all(math.isfinite(c) for v in verts for c in v)
        assert all(abs(sum(n[i]*(v[i]-verts[0][i]) for i in range(3)))<1e-4 for v in verts)
    v=points(m);allpoints+=v
    if m["kind"]==1:
        # All vectoring nozzles remain below the lowest wing skin, throughout
        # the actual +/-60 degree flight range (intentional mount contact excepted).
        swept=[rot(q,m["pivot"],a) for a in range(-60,61) for q in v]
        assert max(q[1] for q in swept)<.8*16
        assert min(q[1] for q in swept)>0
    if m["kind"]==2:
        retracted=[m["pivot"][1]+(q[1]-m["pivot"][1])*.14 for q in v]
        assert min(retracted)> .55*16 and max(retracted)<.65*16
        assert abs(min(q[1] for q in v))<1e-6
    if m["kind"]==3:
        swept=[rot(q,m["pivot"],a) for a in range(71) for q in v]
        assert max(q[1] for q in swept)<4.62*16
        opened=[rot(q,m["pivot"],70) for q in v]
        assert min(q[2] for q in opened)>-.50*16,"canopy clears pilot seat front"
        assert max(abs(q[0]) for q in swept)<.88*16
assert sum(len(g["faces"]) for g in mesh)==3954
assert all(not f[1] for g in mesh if g["kind"]!=3 for f in g["faces"])
assert any(f[1] for g in mesh if g["kind"]==3 for f in g["faces"])
for axis,size in enumerate((5.88,2.88,8.5)):
    assert abs((max(v[axis] for v in allpoints)-min(v[axis] for v in allpoints))/16-size)<.001
print("Blockline: 167 source elements, 3954 runtime triangles, exact pivots and dimensions, canopy/gear/jet sweep checks passed.")
