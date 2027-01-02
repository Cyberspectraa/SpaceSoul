"""Prove source-part UV selection, runtime mask indices, and neutral atlas bounds."""
import itertools
import json
import math
import struct
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/"src/main/resources/assets/spacesoul"
def read(path):
    return json.loads(path.read_text(encoding="utf-8"))
spec=read(ROOT/"art/rebuild/ship_paint_masks_R2.json")
for title in ("Swift","Nomad"):
    ship=title.lower()
    art=read(ROOT/f"art/rebuild/{title}_Rebuild_R2.json")
    runtime=read(ASSETS/f"ships/{ship}_rebuild.json")
    mask=read(ASSETS/f"ships/{ship}_paint.json")
    repairs=read(ASSETS/f"ships/{ship}_surface_repairs.json")
    w,h=art["atlasSize"]
    assert mask["schema"]==1 and mask["atlasSize"]==[w,h]
    png=(ASSETS/f"textures/entity/{ship}_rebuild.png").read_bytes()
    assert struct.unpack(">II",png[16:24])==(w,h)
    selected=spec["masks"][title]
    assert not set(selected["primary"]) & set(selected["accent"])
    assert set(spec["addedPrimaryParts"][title]) <= set(selected["primary"])
    # The old R1 preview remains historical; R2 must retain all prior paintable parts.
    original=read(ROOT/"art/rebuild/ship_paint_masks_R1.json")["masks"][title]
    assert set(original["primary"]) <= set(selected["primary"])
    assert original["accent"]==selected["accent"]
    lookup={}
    for i,part in enumerate(art["parts"]):
        channel=1 if i in selected["primary"] else 2 if i in selected["accent"] else 0
        for polygon in part.get("uv",[]):
            vertices=[(round(u*2),round(v*2)) for u,v in polygon]
            for tri in itertools.combinations(vertices,3):
                key=tuple(sorted(tri))
                assert key not in lookup or lookup[key]==channel,(title,"ambiguous UV",key)
                lookup[key]=channel
    assert set(mask["groups"])=={g["name"] for g in runtime}
    counts=[0,0,0]
    occupied={}
    for group in runtime:
        name=group["name"]
        channels=mask["groups"][name]
        assert len(channels)==len(group["faces"])==repairs["groups"][name]
        skipped={i for i,offset in repairs["patches"].get(name,[]) if offset==0}
        for i,face in enumerate(group["faces"]):
            uv=face[5]
            key=tuple(sorted((round(u*w*2),round(v*h*2)) for u,v in uv))
            channel=lookup[key]
            assert channels[i]==str(channel),(title,name,i)
            if channel:
                assert not face[1] and not face[2],"Glass or emissive painted"
            if i in skipped:
                continue
            counts[channel]+=1
            if channel:
                xs=[math.floor(u*w) for u,v in uv]
                ys=[math.floor(v*h) for u,v in uv]
                assert 0<=min(xs)<=max(xs)<w and 0<=min(ys)<=max(ys)<h
                for y in range(min(ys),max(ys)+1):
                    for x in range(min(xs),max(xs)+1):
                        key=y*w+x
                        assert occupied.get(key,face[0])==face[0],"Conflicting neutral paint texel"
                        occupied[key]=face[0]
    report=spec["report"][title]
    assert len(occupied)==report["paintTexels"]
    assert counts[1]==report["paint"] and counts[2]==report["accent"] and sum(counts)==report["triangles"]
    print(f"{title} paint: {counts[1]} primary, {counts[2]} accent, {counts[0]} protected triangles; no UV conflicts.")
