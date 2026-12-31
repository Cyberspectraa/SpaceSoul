"""Local-only import of the owner's supplied Blockbench rock pack (no redistribution)."""
import copy
import hashlib
import json
from pathlib import Path
import struct
import zipfile
import zlib
from contextlib import contextmanager

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/spacesoul"
PACK = "hpc_rocksandpebbles.zip"
SHA256 = "2f8a9aaf1f9a3ebbff96192ca395927c2d1a4bfcfeeb9a9e6169f5969fd9a57b"
NAMES = [f"{kind}_{i}" for kind in ("pebbles","rock") for i in range(1,4)]
ITEMS = {"item_skipping":("pebbles_2",0), "item_pebble":("pebbles_1",0), "item_heavy":("rock_3",None)}

def decode_png(data):
    if data[:8] != b"\x89PNG\r\n\x1a\n": raise ValueError("Not PNG")
    w,h,depth,color,_,_,interlace = struct.unpack(">IIBBBBB",data[16:29])
    if (w,h) not in ((16,16),(32,32)) or (depth,color,interlace)!=(8,6,0):
        raise ValueError("Expected non-interlaced RGBA rock texture")
    offset=8; chunks=[]
    while offset<len(data):
        n=struct.unpack(">I",data[offset:offset+4])[0]
        kind=data[offset+4:offset+8]
        if kind==b"IDAT": chunks.append(data[offset+8:offset+8+n])
        offset+=n+12
    raw=zlib.decompress(b"".join(chunks))
    stride=w*4; previous=[0]*stride; pixels=[]
    for y in range(h):
        mode=raw[y*(stride+1)]
        line=list(raw[y*(stride+1)+1:(y+1)*(stride+1)])
        for i in range(stride):
            a=line[i-4] if i>=4 else 0
            b=previous[i]; c=previous[i-4] if i>=4 else 0
            p=a+b-c
            pa,pb,pc=abs(p-a),abs(p-b),abs(p-c)
            paeth=a if pa<=pb and pa<=pc else b if pb<=pc else c
            line[i]=(line[i]+(0,a,b,(a+b)//2,paeth)[mode])&255
        previous=line; pixels.extend(tuple(line[i:i+4]) for i in range(0,stride,4))
    return w,h,pixels

def recolor(data,rgb):
    w,h,pixels=decode_png(data)
    def luminance(p):return .2126*p[0]+.7152*p[1]+.0722*p[2]
    values=sorted(luminance(p) for p in pixels if p[3]>0)
    center=max(1,values[len(values)//2])
    out=bytearray()
    for y in range(h):
        out.append(0)
        for p in pixels[y*w:(y+1)*w]:
            ratio=max(.40,min(1.55,luminance(p)/center))
            out.extend([max(0,min(255,round(channel*ratio))) for channel in rgb]+[p[3]])
    def chunk(kind,value):
        return struct.pack(">I",len(value))+kind+value+struct.pack(">I",zlib.crc32(kind+value)&0xffffffff)
    return b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">IIBBBBB",w,h,8,6,0,0,0))+chunk(b"IDAT",zlib.compress(out))+chunk(b"IEND",b"")

def convert_model(source, single=None):
    elements=copy.deepcopy(source["elements"] if single is None else [source["elements"][single]])
    if single is not None:
        e=elements[0]
        delta=[8-(e["from"][0]+e["to"][0])/2,-e["from"][1],8-(e["from"][2]+e["to"][2])/2]
        for key in ("from","to"):e[key]=[x+d for x,d in zip(e[key],delta)]
        if "rotation" in e:e["rotation"]["origin"]=[x+d for x,d in zip(e["rotation"]["origin"],delta)]
    for e in elements:
        if "rotation" in e:
            rotation=e["rotation"]
            rotation["angle"]=max(-45,min(45,round(rotation["angle"]/22.5)*22.5))
            if rotation["angle"]==0:del e["rotation"]
        for face in e["faces"].values():face["texture"]="#stone"
    return elements

def build_overrides(archive,assets=ASSETS,palettes=None):
    if hashlib.sha256(archive.read_bytes()).hexdigest()!=SHA256:
        raise ValueError("Rock ZIP checksum differs from the supplied pack")
    palettes=palettes or json.loads((ROOT/"tools/surface-stone-palettes.json").read_text())
    outputs={}
    def model(path,data):outputs[path]=json.dumps(data,indent=2).encode("utf-8")+b"\n"
    with zipfile.ZipFile(archive) as z:
        models={n:json.loads(z.read("hpc_rocksandpebbles/hpc_"+n+".json")) for n in NAMES}
        textures={n:z.read("hpc_rocksandpebbles/hpc_"+n+".png") for n in NAMES}
        for n in NAMES:
            model(assets/"models/block/stone_shapes"/(n+".json"),{"ambientocclusion":False,"elements":convert_model(models[n])})
        for shape,(n,single) in ITEMS.items():
            path=assets/"models/block/stone_shapes"/(shape+".json")
            data=json.loads(path.read_text());data["elements"]=convert_model(models[n],single)
            model(path,data)
        for pal in palettes:
            id=pal["id"]
            for n in NAMES:
                key=id+"_"+n
                outputs[assets/"textures/block/surface_stones"/(key+".png")]=recolor(textures[n],pal["rgb"])
                path=assets/"models/block/surface_stones"/(key+".json")
                data=json.loads(path.read_text());tex="spacesoul:block/surface_stones/"+key
                data["textures"]={"stone":tex,"particle":tex};model(path,data)
            for i,(shape,(n,single)) in enumerate(ITEMS.items()):
                item=("rock" if id=="earth" and i==0 else ("" if id=="earth" else id+"_")+["skipping_stone","pebble","surface_rock"][i])
                path=assets/"models/item"/(item+".json")
                data=json.loads(path.read_text());tex="spacesoul:block/surface_stones/"+id+"_"+n
                data["textures"]={"stone":tex,"particle":tex};model(path,data)
    return outputs

@contextmanager
def temporary_stones():
    folders=[ROOT/"local-assets",Path.home()/"Downloads"]
    archive=next((d/PACK for d in folders if (d/PACK).is_file()),None)
    if archive is None:
        print("Optional rock model pack not found; using original SpaceSoul fallback shapes.",flush=True)
        yield
        return
    outputs=build_overrides(archive)
    previous={p:p.read_bytes() if p.is_file() else None for p in outputs}
    try:
        for path,data in outputs.items():
            path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        print("Local rock models imported: 6 shapes, 7 planet palettes.",flush=True)
        yield
    finally:
        for path,data in previous.items():
            if data is None:path.unlink(missing_ok=True)
            else:path.write_bytes(data)
