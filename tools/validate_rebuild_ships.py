"""Validate active R2 runtime exports against approved preview geometry and atlas."""
import pathlib, json, math, base64, struct
root=pathlib.Path(__file__).resolve().parents[1]
def sub(a,b):return [x-y for x,y in zip(a,b)]
def cross(a,b):return [a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
def near(a,b):return len(a)==len(b) and all(abs(x-y)<1e-7 for x,y in zip(a,b))
def group(p):
    if p["name"]=="Throttle grip" or p["name"]=="Control shaft" and p["vertices"][0][0]<0:return "throttle"
    if p["name"]=="Flight stick grip" or p["name"]=="Control shaft" and p["vertices"][0][0]>0:return "stick"
    return p["group"]
for ship,name,dy,count,ntri,dims in [("swift","Swift",1.11,240,2802,(5.9,3.278,9.492)),("nomad","Nomad",0,308,3220,(6.26,3.57,13.372))]:
    source=json.loads((root/f"art/rebuild/{name}_Rebuild_R2.json").read_text())
    bb=json.loads((root/f"art/rebuild/{name}_Rebuild_R2.bbmodel").read_text())
    runtime=json.loads((root/f"src/main/resources/assets/spacesoul/ships/{ship}_rebuild.json").read_text())
    png=(root/f"src/main/resources/assets/spacesoul/textures/entity/{ship}_rebuild.png").read_bytes()
    W,H=source["atlasSize"]
    assert png==base64.b64decode(source["atlas"].split(",")[1])==base64.b64decode(bb["textures"][0]["source"].split(",")[1])
    assert struct.unpack(">II",png[16:24])==(W,H)
    parts=[p for p in source["parts"] if p["group"] not in ("pilot","cabin_player")]
    assert len(parts)==len(bb["elements"])==count
    assert sum(len(g["faces"]) for g in runtime)==ntri
    def unit(v):return [v[0]*16,(v[1]+dy)*16,v[2]*16]
    verts=[v for p in parts for v in p["vertices"]]
    assert near([max(v[i] for v in verts)-min(v[i] for v in verts) for i in range(3)],dims)
    for p,e in zip(parts,bb["elements"]):
        assert p["name"]==e["name"] and all(near(unit(a),b) for a,b in zip(p["vertices"],e["vertices"].values()))
    for g in runtime:
        expected=[]
        for p in parts:
            if group(p)!=g["name"]:continue
            for k,f in enumerate(p["faces"]):
                for j in range(1,len(f)-1):
                    ids=[0,j,j+1];v=[unit(p["vertices"][f[i]]) for i in ids];uv=[p["uv"][k][i] for i in ids];n=cross(sub(v[1],v[0]),sub(v[2],v[0]));length=math.sqrt(sum(x*x for x in n))
                    if length<1e-8:continue
                    expected.append((v,uv,p["mat"]=="glass"))
        assert len(expected)==len(g["faces"])
        for (v,uv,glass),face in zip(expected,g["faces"]):
            assert face[1]==glass and all(near(a,b) for a,b in zip(v,face[4]))
            assert all(near([u[0]/W,u[1]/H],t) for u,t in zip(uv,face[5]))
            assert all(0<=x<=1 for q in face[5] for x in q)
        if g["name"] in source["pivots"]:assert near(g["pivot"],unit(source["pivots"][g["name"]]))
    assert sum(g["kind"]==1 for g in runtime)==4 and sum(g["kind"]==3 for g in runtime)==1
    assert sum(g["kind"]==6 for g in runtime)==1 and sum(g["kind"]==7 for g in runtime)==1
    assert sum(g["kind"]==5 for g in runtime)==(2 if ship=="nomad" else 0)
    if ship=="nomad":
        ramp=next(g for g in runtime if g["name"]=="ramp");py,pz=ramp["pivot"][1:]
        for angle in [x/4 for x in range(443)]:
            c,s=math.cos(math.radians(angle)),math.sin(math.radians(angle))
            for face in ramp["faces"]:
                for x,y,z in face[4]:
                    assert py+(y-py)*c-(z-pz)*s>=-.001
                    assert pz+(y-py)*s+(z-pz)*c<=128.40
    print(f"{name}: {count} original parts, {ntri} runtime triangles, UVs, atlas, pivots, and dimensions verified")


# The archived approved geometry remains exact; the runtime repair overlay is
# audited separately so future exports cannot silently apply stale face IDs.
def dot(a,b):return sum(x*y for x,y in zip(a,b))
def area(q):
    return sum(a[0]*q[(i+1)%len(q)][1]-a[1]*q[(i+1)%len(q)][0] for i,a in enumerate(q))/2
def overlap(a,b):
    q=list(a)
    if area(b)<0:b=b[::-1]
    for i,v in enumerate(b):
        w=b[(i+1)%len(b)]
        def side(x):return (w[0]-v[0])*(x[1]-v[1])-(w[1]-v[1])*(x[0]-v[0])
        out=[]
        for j,x in enumerate(q):
            y=q[(j+1)%len(q)];sx,sy=side(x),side(y)
            if sx>=-1e-9:out.append(x)
            if (sx>=0)!=(sy>=0):
                t=sx/(sx-sy)
                out.append([a+t*(b-a) for a,b in zip(x,y)])
        q=out
        if not q:return 0
    return abs(area(q))

import re
for ship,name in (("swift","Swift"),("nomad","Nomad")):
    source=json.loads((root/f"art/rebuild/{name}_Rebuild_R2.json").read_text())
    runtime=json.loads((root/f"src/main/resources/assets/spacesoul/ships/{ship}_rebuild.json").read_text())
    repair=json.loads((root/f"src/main/resources/assets/spacesoul/ships/{ship}_surface_repairs.json").read_text())
    assert repair["schema"]==1 and repair["sourceParts"]==len(source["parts"])
    assert repair["groups"]=={g["name"]:len(g["faces"]) for g in runtime}
    patch={}
    for g,entries in repair["patches"].items():
        assert g in repair["groups"]
        for i,d in entries:
            assert isinstance(i,int) and 0<=i<repair["groups"][g] and (g,i) not in patch
            assert math.isfinite(d) and 0<=d<=.192001
            patch[g,i]=d
    counts={};faces=[];native=duplicates=0
    for pi,p in enumerate(source["parts"]):
        if p["group"] in ("pilot","cabin_player"):continue
        g=group(p);sets={}
        furniture=ship=="nomad" and re.match(r"^(Chest [12] |Bed foot$|Bed frame|Red mattress$|White pillow$)",p["name"])
        for fi,poly in enumerate(p["faces"]):
            v=[p["vertices"][k] for k in poly]
            offsets=[];indices=[]
            for j in range(1,len(v)-1):
                normal=cross(sub(v[j],v[0]),sub(v[j+1],v[0]))
                if math.sqrt(dot(normal,normal))*256<1e-8:continue
                i=counts.get(g,0);counts[g]=i+1
                offsets.append(patch.get((g,i)));indices.append(i)
            if not offsets:continue
            assert all(d==offsets[0] for d in offsets),"partial polygon patch"
            d=offsets[0]
            if furniture:
                assert d==0,"custom furniture still visible"
                native+=len(indices)
                continue
            key=tuple(sorted(poly));sets.setdefault(key,[]).append((d,len(indices)))
            if d==0:continue
            if p["mat"]=="glass":continue
            normal=cross(sub(v[1],v[0]),sub(v[2],v[0]));length=math.sqrt(dot(normal,normal))
            if length<1e-9:continue
            n=[x/length for x in normal];k=max(range(3),key=lambda j:abs(n[j]))
            faces.append((pi,n,dot(n,v[0]),k,[[x for j,x in enumerate(w) if j!=k] for w in v],(d or 0)/16))
        for key,items in sets.items():
            assert sum(d!=0 for d,_ in items)==1,"duplicate face or missing hull surface"
            duplicates+=sum(c for d,c in items if d==0)
    assert counts==repair["groups"]
    assert (duplicates,native)==((12,0) if ship=="swift" else (0,252))
    pairs=0
    for i,(pi,n,d,k,a,offset) in enumerate(faces):
        for pj,m,e,l,b,other in faces[i+1:]:
            if pi==pj or k!=l or dot(n,m)<.999999 or abs(d-e)>.0001:continue
            if overlap(a,b)>.0001:
                assert abs((d+offset)-(e+other))>=.00389,"coplanar exterior pair still fights"
                pairs+=1
    assert pairs>0
    print(f"{name}: {duplicates} duplicate triangles removed, {native} native furniture replacements, {pairs} overlapping face pairs separated.")
