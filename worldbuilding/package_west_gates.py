"""Build the wooden bridges and two-gate enclosure increment for test/map."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import json

import west_wood
import west_enclosure

ROOT = Path(__file__).parent
FOLDER = "data/jianghu_builds/function/west_gates/"


def build():
    checks = "if dimension minecraft:overworld if loaded 128 -60 0 if loaded 247 -60 111"
    parts = {"wood": west_wood.commands(), "enclosure": west_enclosure.commands()}
    parts["apply"] = [
        "execute unless data storage jianghu_builds:west_update done run function jianghu_builds:west_update/start",
        "execute if data storage jianghu_builds:west_update done run function jianghu_builds:west_gates/wood",
        "execute if data storage jianghu_builds:west_update done run function jianghu_builds:west_gates/enclosure",
        "execute if data storage jianghu_builds:west_update done run data modify storage jianghu_builds:west_gates done set value 1b",
    ]
    parts["start"] = [
        'execute if data storage jianghu_builds:west_gates done run tellraw @s {"text":"木桥与东西镇门已更新。"}',
        f"execute {checks} unless data storage jianghu_builds:west_gates done run function jianghu_builds:west_gates/apply",
        'execute unless loaded 247 -60 111 run tellraw @s {"text":"请先到平安镇西中心，等区块加载。"}',
    ]
    path = ROOT/"dist-west-update"/"pingan_west_gates.zip"
    with ZipFile(path,"w",ZIP_DEFLATED) as pack:
        pack.writestr("pack.mcmeta", json.dumps({"pack":{"pack_format":48,"description":"West district timber bridges and town gates"}}))
        for name, lines in parts.items():
            assert lines and all(line.strip() and "\n" not in line for line in lines)
            pack.writestr(FOLDER+name+".mcfunction","\n".join(lines)+"\n")
    with ZipFile(path) as pack:
        assert pack.testzip() is None


if __name__ == "__main__":
    build()
