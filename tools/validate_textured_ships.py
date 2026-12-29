"""Check approved textured source, active mesh UVs, dimensions and moving locker clearance."""
import json, pathlib, math, struct, base64
root=pathlib.Path(__file__).resolve().parents[1]
for ship,name,parts,ng,ntri,size,dimensions in [
    ("nomad","Nomad_Textured",395,26,9600,(1024,512),(5.82,4.13,11.75)),
    ("swift","Swift_Textured",167,13,3954,(1024,256),(5.88,2.88,8.5)),
]:
    source=json.loads((root/f"art/models/ships/{name}.bbmodel").read_text())
    mesh=json.loads((root/f"src/main/resources/assets/spacesoul/ships/{ship}_textured.json").read_text())
    png=(root/f"src/main/resources/assets/spacesoul/textures/entity/{ship}_textured.png").read_bytes()
    assert png[:8]==b"\x89PNG\r\n\x1a\n" and struct.unpack(">II",png[16:24])==size
    assert png==base64.b64decode(source["textures"][0]["source"].split(",")[1])
    assert png==(root/f"art/models/ships/{name}_textures.png").read_bytes()
    elements={p["uuid"]:p for p in source["elements"]}
    assert len(elements)==parts and len(mesh)==len(source["outliner"])==ng
    assert sum(len(g["faces"]) for g in mesh)==ntri
    allpoints=[v for p in elements.values() for v in p["vertices"].values()]
    for i,d in enumerate(dimensions):assert abs((max(v[i] for v in allpoints)-min(v[i] for v in allpoints))/16-d)<.001
    for group,r in zip(source["outliner"],mesh):
        assert group["name"]==r["name"] and group["origin"]==r["pivot"]
        expected=[]
        for key in group["children"]:
            p=elements[key]
            if p["name"].startswith(tuple(k+" "+s for k in ("COMMS","NAVIGATION","NAV","FLIGHT") for s in ("heading","readout"))):continue
            for face in p["faces"].values():
                expected.append(([p["vertices"][v] for v in face["vertices"]], [face["uv"][v] for v in face["vertices"]]))
        assert len(expected)==len(r["faces"])
        for (points,uv),(color,glass,light,n,v,t) in zip(expected,r["faces"]):
            assert points==v and len(v)==len(t)==3
            assert abs(math.sqrt(sum(x*x for x in n))-1)<1e-6
            assert all(math.isfinite(x) and 0<=x<=1 for q in t for x in q)
            assert all(abs(q[i]/size[i]-a[i])<1e-8 for q,a in zip(uv,t) for i in range(2))
        if r["kind"]==5:
            px,py,pz=r["pivot"]
            assert r["index"] in (0,1,2)
            for a in range(66):
                c,s=math.cos(math.radians(a)),math.sin(math.radians(a))
                for face in r["faces"]:
                    for x,y,z in face[4]:
                        X=px+(x-px)*c-(y-py)*s
                        Y=py+(x-px)*s+(y-py)*c
                        assert X<=-10.4 and Y<42.72 and Y>15.36
    if ship=="nomad":assert sorted(g["index"] for g in mesh if g["kind"]==5)==[0,1,2]
    print(f"{ship}: {parts} elements, {ntri} textured triangles, UVs, dimensions and moving fixture checks passed")
