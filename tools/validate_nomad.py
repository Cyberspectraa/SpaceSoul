"""Check editable source vs runtime export, and the real model's connected joints and motion envelopes."""
import json, pathlib, re, math
root=pathlib.Path(__file__).resolve().parents[1]
model=json.loads((root/"art/models/ships/Nomad_N01.bbmodel").read_text())
source=(root/"src/main/java/com/cyberspectraa/spacesoul/client/NomadGeometry.java").read_text()
elements={e["uuid"]:e for e in model["elements"]}
assert len(elements)==220 and len(model["outliner"])==20
groups=re.findall(r"new Group\((\d+),([^,]+),([^,]+),([^,]+),new Part\[\]\{(.*?)\}\)",source,re.S)
assert len(groups)==20
seen=set()
canonical=""
kinds=[]
for g,(kind,x,y,z,body) in zip(model["outliner"],groups):
    kinds.append(int(kind))
    expected=1 if g["name"].startswith("10 ") else (2 if g["origin"][2]<0 else 3) if g["name"].startswith("11 ") else 5 if g["name"].startswith("08 ") else 0
    assert int(kind)==expected
    assert [float(v.rstrip("f")) for v in (x,y,z)]==g["origin"]
    canonical+=g["name"]+"|"+",".join(f"{float(v)+0:.6f}" for v in g["origin"])+"\n"
    cubes=re.findall(r"new Part\(new KestrelGeometry\.Cube\(([^)]+)\),(true|false),(true|false)\)",body)
    assert len(cubes)==len(g["children"])
    for uid,(cube,glass,emissive) in zip(g["children"],cubes):
        assert uid not in seen
        seen.add(uid)
        e=elements[uid]
        target=e["from"]+e["to"]+e["origin"]+e["rotation"]
        canonical+=e["name"]+"|"+",".join(f"{float(v)+0:.6f}" for v in target)+"\n"
        values=[float(v.rstrip("f")) for v in cube.split(",")[:-1]]
        assert len(values)==12 and all(abs(a-b)<1e-6 for a,b in zip(values,target)),e["name"]
        assert all(a<b for a,b in zip(e["from"],e["to"]))
        u,v,*_=e["faces"]["north"]["uv"]
        assert (glass=="true")== (u==33 and v==1)
assert seen==set(elements)
assert kinds.count(1)==4 and kinds.count(2)==1 and kinds.count(3)==2 and kinds.count(5)==1
h=2166136261
for c in canonical:
    h=((h^ord(c))*16777619)&0xffffffff
assert h==0xf6046fe4,"Model/export fingerprint changed"
assert (root/"art/models/ships/Nomad_palette.png").read_bytes().startswith(b"\x89PNG")
def add(a,b):return tuple(x+y for x,y in zip(a,b))
def sub(a,b):return tuple(x-y for x,y in zip(a,b))
def scale(a,s):return tuple(x*s for x in a)
def dot(a,b):return sum(x*y for x,y in zip(a,b))
def cross(a,b):return (a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0])
def rotate(v,angles):
    x,y,z=map(math.radians,angles)
    c,s=math.cos(x),math.sin(x)
    a,b,d=v;v=(a,b*c-d*s,b*s+d*c)
    c,s=math.cos(y),math.sin(y)
    a,b,d=v;v=(a*c+d*s,b,-a*s+d*c)
    c,s=math.cos(z),math.sin(z)
    a,b,d=v;return (a*c-b*s,a*s+b*c,d)
def obb(e,g,angle=0):
    pivot=e["origin"];gp=g["origin"]
    center=scale(add(e["from"],e["to"]),.5)
    center=add(rotate(sub(center,pivot),e["rotation"]),pivot)
    center=add(rotate(sub(center,gp),(angle,0,0)),gp)
    axes=[rotate(rotate(a,e["rotation"]),(angle,0,0)) for a in ((1,0,0),(0,1,0),(0,0,1))]
    half=scale(sub(e["to"],e["from"]),.5)
    rad=tuple(sum(abs(a[i])*w for a,w in zip(axes,half)) for i in range(3))
    return center,axes,half,sub(center,rad),add(center,rad)
def intersects(a,b,tolerance):
    # Positive tolerance allows joint contact; negative requires actual penetration.
    c,R,h,lo,hi=a;d,S,k,Lo,Hi=b
    if any(min(v,V)-max(u,U)<-tolerance for u,v,U,V in zip(lo,hi,Lo,Hi)):return False
    delta=sub(d,c)
    for n in R+S+[cross(x,y) for x in R for y in S]:
        length=math.sqrt(dot(n,n))
        if length<1e-9:continue
        n=scale(n,1/length)
        radius=sum(abs(dot(n,x))*w for x,w in zip(R,h))+sum(abs(dot(n,x))*w for x,w in zip(S,k))
        if abs(dot(n,delta))>radius+tolerance:return False
    return True
park=[(g,elements[u],obb(elements[u],g)) for g in model["outliner"] for u in g["children"]]
parent=list(range(len(park)))
def find(i):
    while parent[i]!=i:i=parent[i]
    return i
for i,(_,_,a) in enumerate(park):
    for j,(_,_,b) in enumerate(park[:i]):
        if intersects(a,b,.15):parent[find(i)]=find(j)
assert len({find(i) for i in range(len(park))})==1,"Detached visual component"
fixed=[(g,e,a) for g,e,a in park if not g["name"].startswith(("08 ","10 ","11 "))]
for g in model["outliner"]:
    name=g["name"]
    if name.startswith("08 "):angles=list(range(0,123,4))+[122]
    elif name.startswith("10 "):angles=range(-60,61,5)
    elif name.startswith("11 "):angles=range(0,-89,-4) if g["origin"][2]<0 else range(0,89,4)
    else:continue
    for angle in angles:
        for u in g["children"]:
            e=elements[u];a=obb(e,g,angle)
            if name.startswith("08 "):assert a[3][1]>=-.02,"Ramp through ground"
            if name.startswith("11 "):assert a[4][1]<19,"Gear into cabin"
            assert math.hypot(max(abs(a[3][0]),abs(a[4][0])),max(abs(a[3][2]),abs(a[4][2])))<124,"Motion outside collision envelope"
            for q,other,b in fixed:
                # Intended bearing/underfloor mounting contact, not exposed body collisions.
                if name.startswith("10 ") and q["name"].startswith("09 "):continue
                if name.startswith("11 ") and q["name"].startswith("01 "):continue
                assert not intersects(a,b,-.02),(name,angle,e["name"],other["name"])
# Head and torso volumes measured around the rider seat; the cushion supports legs.
for name,lo,hi in (("head",(-4.2,36,-40.7),(4.2,45,-32.3)),("torso",(-6,28,-40.5),(6,39,-32.5))):
    envelope=obb({"from":lo,"to":hi,"origin":(0,0,0),"rotation":(0,0,0)},{"origin":(0,0,0)})
    for _,e,a in park:assert not intersects(envelope,a,-.02),(name,e["name"])
print("Nomad source/runtime equality, 220 connected parts, sampled ramp/engine/gear sweeps and pilot envelope passed.")
