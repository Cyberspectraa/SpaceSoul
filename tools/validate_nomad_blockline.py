"""Check approved preview geometry vs editable export and active cached runtime mesh."""
import json, pathlib, math, re
root=pathlib.Path(__file__).resolve().parents[1]
src=json.loads((root/"art/models/ships/Nomad_Blockline_R2_geometry.json").read_text())
bb=json.loads((root/"art/models/ships/Nomad_Blockline_R2.bbmodel").read_text())
runtime=json.loads((root/"src/main/resources/assets/spacesoul/ships/nomad_blockline.json").read_text())
assert src["id"]=="Nomad_Blockline_R2" and len(src["parts"])==len(bb["elements"])==309
assert len(runtime)==len(src["groups"])==len(bb["outliner"])==18
parts=src["parts"]
ramp_source=(root/"src/main/java/com/cyberspectraa/spacesoul/ship/NomadRamp.java").read_text()
def ramp_constant(name):
    return float(re.search(r"\b"+name+r"\s*=\s*([0-9.]+)",ramp_source).group(1))
ramp_angle=ramp_constant("ANGLE")
ramp_end=ramp_constant("END")
ramp_sweep_end=ramp_constant("SWEEP_END")
assert sum("windscreen shoulder closure" in p["name"] for p in parts)==2
def sub(a,b):return [x-y for x,y in zip(a,b)]
def cross(a,b):return [a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
def length(v):return math.sqrt(sum(x*x for x in v))
def triangles(part):
    for face in part["faces"]:
        for j in range(1,len(face)-1):
            tri=[part["vertices"][i] for i in (face[0],face[j],face[j+1])]
            n=cross(sub(tri[1],tri[0]),sub(tri[2],tri[0]))
            if length(n)>=1e-8:yield tri,n
def rot(v,p,a):
    c,s=math.cos(math.radians(a)),math.sin(math.radians(a))
    return [v[0],p[1]+(v[1]-p[1])*c-(v[2]-p[2])*s,p[2]+(v[1]-p[1])*s+(v[2]-p[2])*c]
for part,element in zip(parts,bb["elements"]):
    assert part["name"]==element["name"]
    assert list(element["vertices"].values())==part["vertices"]
    expected=[tri for tri,_ in triangles(part)]
    assert [[element["vertices"][v] for v in f["vertices"]] for f in element["faces"].values()]==expected
for g,r,editable in zip(src["groups"],runtime,bb["outliner"]):
    assert g["name"]==r["name"]==editable["name"] and g["pivot"]==r["pivot"]==editable["origin"]
    group=[p for p in parts if p["group"]==g["name"]]
    expected=[(p,t,n) for p in group if not p["name"].startswith(("COMMS readout","NAVIGATION readout","FLIGHT readout")) for t,n in triangles(p)]
    assert len(expected)==len(r["faces"])
    for (p,tri,n),(color,glass,emissive,normal,vertices) in zip(expected,r["faces"]):
        assert vertices==tri and color==int(src["colors"][p["mat"]][1:],16)
        assert glass==(p["mat"]=="glass") and abs(length(normal)-1)<1e-6
    points=[v for p in group for v in p["vertices"]]
    pivot=g["pivot"]
    if g["kind"]=="engine":
        sweep=[rot(v,pivot,a) for v in points for a in range(-60,61)]
        assert min(v[1] for v in sweep)>0
        assert max(v[1] for v in sweep)<1.35*16
    if g["kind"]=="gear":
        assert abs(min(v[1] for v in points))<1e-6
        assert max(pivot[1]+(v[1]-pivot[1])*.14 for v in points)<=.72*16+1e-6
    if g["kind"]=="ramp":
        sweep=[rot(v,pivot,a) for v in points for a in [*(i/4 for i in range(int(ramp_angle*4)+1)),ramp_angle]]
        assert min(v[1] for v in sweep)>=0,"ramp penetrates floor"
        # Check the continuous arc, not just the fully open endpoint.
        radial_bound=max(pivot[2]+math.hypot(v[1]-pivot[1],v[2]-pivot[2]) for v in points)
        assert radial_bound<=ramp_sweep_end,"ramp exceeds continuous motion envelope"
        assert max(v[2] for v in sweep)<=ramp_sweep_end
        assert abs(max(rot(v,pivot,ramp_angle)[2] for v in points)-ramp_end)<.02,"deployed tread end differs from visible tip"
        assert 0<=ramp_sweep_end-radial_bound<.05,"sweep bound unnecessarily large"
assert sum(len(r["faces"]) for r in runtime)==9384
assert [g["kind"] for g in runtime].count(1)==4 and [g["kind"] for g in runtime].count(2)==4
assert [g["kind"] for g in runtime].count(3)==1 and [g["kind"] for g in runtime].count(4)==1
points=[v for p in parts for v in p["vertices"]]
for i,size in enumerate((5.82,4.13,11.75)):
    assert abs((max(v[i] for v in points)-min(v[i] for v in points))/16-size)<.001
assert (root/"art/models/ships/Nomad_Blockline_palette.png").read_bytes().startswith(b"\x89PNG")
print("Nomad Blockline R2: 309 exact source parts, 9384 runtime triangles, two roof closures, 18 pivots, dimensions and bounded ramp/gear/lift sweeps verified.")
