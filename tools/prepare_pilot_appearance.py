"""Local import of CyberNpc's pinned skin layer archive; fallback is original art."""
from contextlib import contextmanager
from pathlib import Path
import hashlib
import urllib.request
ROOT = Path(__file__).resolve().parents[1]
DEST = ROOT / "src/main/resources/assets/spacesoul/appearance/human_layers.b64"
BLOB = "97c6735a698a075021362629f19645e0b287e88e"
REV = "db74e64eeefa46bfa1e89ea4bf8e8aadfc2f6625"
REL = "src/main/resources/assets/cybernpc/appearance/lunarskins.b64"
def valid(data):
    return hashlib.sha1(b"blob "+str(len(data)).encode()+b"\0"+data).hexdigest()==BLOB
@contextmanager
def temporary_pilots():
    before=DEST.read_bytes() if DEST.is_file() else None
    data=None
    for path in (ROOT/"local-assets/lunarskins.b64", ROOT.parent/"CyberNpc"/REL):
        if path.is_file():
            candidate=path.read_bytes()
            if valid(candidate):
                data=candidate
                break
    if data is None:
        try:
            with urllib.request.urlopen("https://raw.githubusercontent.com/Cyberspectraa/CyberNpc/"+REV+"/"+REL,timeout=12) as response:
                candidate=response.read(100001)
            if valid(candidate):data=candidate
        except (OSError,ValueError):pass
    try:
        if data is not None:
            DEST.parent.mkdir(parents=True,exist_ok=True);DEST.write_bytes(data)
            print("Local CyberNpc human skin layers imported (pinned source).",flush=True)
        else:
            print("CyberNpc skin layers unavailable; using original varied pilot skins.",flush=True)
        yield
    finally:
        if before is None:DEST.unlink(missing_ok=True)
        else:DEST.write_bytes(before)
