"""Bundle the west district as a complete template and structure-block sized tiles."""
from collections import defaultdict
from copy import deepcopy
from pathlib import Path
import hashlib
import json
import math
from zipfile import ZipFile, ZIP_DEFLATED

import nbtlib
from nbtlib import Double, Int, List
from generate import structure_file, verify_structure
from pingan_west_terrain import build_terrain, ORIGINS

ROOT = Path(__file__).parent
OUT = ROOT / "dist-west"
BASE = (128, -63, 0)


def export():
    blocks = build_terrain()
    terrain = blocks.copy()
    tags, entities, sources = {}, [], {}
    for name, offset in ORIGINS.items():
        path = ROOT / "accepted" / (name + ".nbt")
        manifest = json.loads(path.with_suffix(".json").read_text(encoding="utf-8-sig"))
        digest = hashlib.sha256(path.read_bytes()).hexdigest()
        assert digest.lower() == manifest["sha256"].lower()
        sources[name] = {"origin": offset, "sha256": digest}
        root = nbtlib.load(path)
        for row in root["blocks"]:
            p = tuple(int(v) + d for v, d in zip(row["pos"], offset))
            state = root["palette"][row["state"]]
            spec = str(state["Name"])
            if spec == "minecraft:air":
                continue
            assert p not in blocks or blocks[p]=="minecraft:air", (name,p,blocks.get(p))
            if "Properties" in state:
                spec += "[" + ",".join(f"{k}={v}" for k,v in state["Properties"].items()) + "]"
            blocks[p] = spec
            if "nbt" in row:
                tags[p] = row["nbt"]
        for e in root["entities"]:
            entities.append(shift(e, offset))
    OUT.mkdir(exist_ok=True)
    size = tuple(max(values)+1 for values in zip(*blocks))
    full = structure_file(blocks,size,entities,tags)
    verify_structure(full,blocks,size,entities,tags)
    (OUT/"pingan_west.nbt").write_bytes(full)
    tiles = defaultdict(dict)
    for (x,y,z),state in terrain.items():
        tiles[x//32,z//32][x%32,y,z%32] = state
    commands = []
    with ZipFile(OUT/"pingan_west.zip","w",ZIP_DEFLATED) as pack:
        pack.writestr("pack.mcmeta",json.dumps({"pack":{"pack_format":48,"description":"Ping'an West / map 1003"}}))
        for (i,j),tile in sorted(tiles.items()):
            dx,dz=i*32,j*32
            dims=tuple(max(vals)+1 for vals in zip(*tile))
            data=structure_file(tile,dims)
            verify_structure(data,tile,dims)
            key=f"west/tile_{i}_{j}"
            pack.writestr(f"data/jianghu_builds/structure/{key}.nbt",data)
            commands.append(f"place template jianghu_builds:{key} {BASE[0]+dx} {BASE[1]} {BASE[2]+dz}")
        for name, offset in ORIGINS.items():
            pack.writestr(f"data/jianghu_builds/structure/west/{name}.nbt",(ROOT/"accepted"/(name+".nbt")).read_bytes())
            coords=" ".join(str(a+b) for a,b in zip(BASE,offset))
            commands.append(f"place template jianghu_builds:west/{name} {coords}")
        pack.writestr("data/jianghu_builds/function/place_pingan_west.mcfunction","\n".join(commands)+"\n")
    (OUT/"manifest.json").write_text(json.dumps(dict(size=size,origin=BASE,tiles=len(tiles),entities=len(entities),sources=sources),indent=2))


def shift(entity, delta):
    e=deepcopy(entity)
    pos=[float(v)+d for v,d in zip(e["pos"],delta)]
    bp=[int(v)+d for v,d in zip(e["blockPos"],delta)]
    e["pos"]=List[Double](pos)
    e["blockPos"]=List[Int](bp)
    e["nbt"]["Pos"]=List[Double](pos)
    for k,v in zip(("TileX","TileY","TileZ"),bp):
        if k in e["nbt"]:
            e["nbt"][k]=Int(v)
    return e


if __name__=="__main__":
    export()

