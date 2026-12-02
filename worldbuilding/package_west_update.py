"""Package incremental edits for the existing west district in PCL test/map."""
import json
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

import west_bridge
import west_nature
import west_stream

ROOT = Path(__file__).parent


def build():
    out = ROOT / "dist-west-update"
    out.mkdir(exist_ok=True)
    functions = {name: module.commands() for name, module in
                 (("stream", west_stream), ("bridge", west_bridge), ("nature", west_nature))}
    assert all(lines and all(isinstance(line,str) and "\n" not in line for line in lines)
               for lines in functions.values())
    calls = ["function jianghu_builds:west_update/" + name for name in functions]
    calls.append("data modify storage jianghu_builds:west_update done set value 1b")
    functions["apply"] = calls
    functions["start"] = [
        "execute unless dimension minecraft:overworld run tellraw @s {\"text\":\"请在 map 主世界运行。\"}",
        "execute if data storage jianghu_builds:west_update done run tellraw @s {\"text\":\"平安镇西增量已执行。\"}",
        "execute if dimension minecraft:overworld if loaded 128 -60 0 if loaded 238 -60 111 unless data storage jianghu_builds:west_update done run function jianghu_builds:west_update/apply",
        "execute unless loaded 128 -60 0 run tellraw @s {\"text\":\"请先传送到平安镇西中心，等待区块加载。\"}",
        "execute unless loaded 238 -60 111 run tellraw @s {\"text\":\"请先传送到平安镇西中心，等待区块加载。\"}",
    ]
    path=out/"pingan_west_update.zip"
    with ZipFile(path,"w",ZIP_DEFLATED) as pack:
        pack.writestr("pack.mcmeta",json.dumps({"pack":{"pack_format":48,"description":"Ping'an West incremental landscape update"}}))
        pack.write(ROOT/"furniture/pingan_west_well.nbt","data/jianghu_builds/structure/furniture/pingan_west_well.nbt")
        for name, lines in functions.items():
            pack.writestr(f"data/jianghu_builds/function/west_update/{name}.mcfunction","\n".join(lines)+"\n")
    with ZipFile(path) as pack:
        assert pack.testzip() is None
    print({k:len(v) for k,v in functions.items()})


if __name__=="__main__":
    build()

