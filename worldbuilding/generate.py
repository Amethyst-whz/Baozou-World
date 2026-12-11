"""Build and verify Ping'an review packs for Minecraft Java 1.21.1."""

import argparse
import gzip
import hashlib
import io
import json
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

from nbtlib import Compound, File, Int, List, String

from pingan_shop import ANCHORS, build_shop
from preview import render_review


DATA_VERSION = 3955
PACK_FORMAT = 48
STRUCTURE_ID = "pingan_general_store"


def block_state(spec):
    name, bracket, properties = spec.partition("[")
    if not name.startswith(("minecraft:", "baozou_world:")):
        raise ValueError(f"Unexpected block namespace: {spec}")
    state = Compound({"Name": String(name)})
    if bracket:
        entries = (pair.split("=", 1) for pair in properties.removesuffix("]").split(","))
        state["Properties"] = Compound({key: String(value) for key, value in entries})
    return state


def structure_file(blocks, size, entities=(), block_entities=None):
    block_entities = block_entities or {}
    # The template places load-bearing full blocks before shapes that depend on neighbors.
    def placement_order(entry):
        (x, y, z), spec = entry
        return ("[" in spec and "_log[" not in spec, y, x, z)

    palette = sorted(set(blocks.values()))
    indices = {spec: index for index, spec in enumerate(palette)}
    rows = [
        Compound({"pos": List[Int](position), "state": Int(indices[spec])})
        for position, spec in sorted(blocks.items(), key=placement_order)
    ]
    for row in rows:
        if tuple(row["pos"]) in block_entities:
            row["nbt"] = block_entities[tuple(row["pos"])]
    root = File({
        "DataVersion": Int(DATA_VERSION),
        "size": List[Int](size),
        "palette": List[Compound]([block_state(spec) for spec in palette]),
        "blocks": List[Compound](rows),
        "entities": List[Compound](entities),
    })
    output = io.BytesIO()
    root.write(output, byteorder="big")
    return gzip.compress(output.getvalue(), mtime=0)


def verify_structure(data, blocks, size, entities=(), block_entities=None):
    root = File.parse(io.BytesIO(gzip.decompress(data)), byteorder="big")
    if int(root["DataVersion"]) != DATA_VERSION or tuple(root["size"]) != size:
        raise ValueError("Structure header changed while serializing")
    expected = {position: block_state(spec) for position, spec in blocks.items()}
    rows = root["blocks"]
    decoded = {tuple(row["pos"]): root["palette"][row["state"]] for row in rows}
    decoded_nbt = {tuple(row["pos"]): row["nbt"] for row in rows if "nbt" in row}
    # NBT Float tags round to binary32 on disk, including display transforms.
    expected_entities = io.BytesIO()
    List[Compound](entities).write(expected_entities)
    expected_entities.seek(0)
    restored_entities = List[Compound].parse(expected_entities)
    if (len(rows) != len(decoded) or decoded != expected
            or root["entities"] != restored_entities or decoded_nbt != (block_entities or {})):
        raise ValueError("Structure blocks did not round-trip")


def write_pack(path, data, structure_id, title, extra_structures=None, functions=None):
    metadata = {"pack": {"pack_format": PACK_FORMAT, "description": f"{title} | Java 1.21.1"}}
    nbt_entry = f"data/jianghu_builds/structure/{structure_id}.nbt"
    entries = {"pack.mcmeta": json.dumps(metadata).encode(), nbt_entry: data}
    for name, lines in (functions or {}).items():
        entries[f"data/jianghu_builds/function/{name}.mcfunction"] = ("\n".join(lines) + "\n").encode()
    for name, payload in (extra_structures or {}).items():
        entries[f"data/jianghu_builds/structure/{name}.nbt"] = payload
    with ZipFile(path, "w") as pack:
        for name, contents in entries.items():
            pack.writestr(ZipInfo(name), contents, compress_type=ZIP_DEFLATED)
    with ZipFile(path) as pack:
        if pack.testzip() is not None or any(pack.read(name) != payload for name, payload in entries.items()):
            raise ValueError("Datapack contents did not round-trip")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path)
    variant = parser.add_mutually_exclusive_group()
    variant.add_argument("--compact", action="store_true")
    variant.add_argument("--home", action="store_true")
    variant.add_argument("--home-narrow", action="store_true")
    variant.add_argument("--granny", action="store_true")
    variant.add_argument("--tofu", action="store_true")
    variant.add_argument("--tofu-revised", action="store_true")
    variant.add_argument("--tailor", action="store_true")
    args = parser.parse_args()
    structure_id, anchors, entities = STRUCTURE_ID, ANCHORS, []
    title, folder = "Ping'an General Store", "dist"
    block_entities = {}
    source_maps = {"exterior": 1008, "interior": 1009, "door_xy": [520, 440]}
    if args.tailor:
        from pingan_tailor import ANCHORS as anchors, build_tailor
        structure_id, folder = "pingan_tailor", "dist-tailor"
        title = "Ping'an Tailor Shop"
        source_maps = {"exterior": 1003, "interior": 1006, "door_xy": [360, 440], "return_xy": [360, 920]}
        blocks, block_entities, entities = build_tailor()
    elif args.tofu or args.tofu_revised:
        from pingan_tofu_shop import ANCHORS as TOFU_ANCHORS, build_tofu_shop
        structure_id, anchors = "pingan_tofu_shop", TOFU_ANCHORS
        title, folder = "Ping'an Tofu Shop", "dist-tofu"
        source_maps = {"exterior": 1003, "interior": 1007, "door_xy": [680, 360], "return_xy": [360, 920]}
        if args.tofu_revised:
            from pingan_tofu_revision import MILL, build_revised_shop
            structure_id, folder = "pingan_tofu_shop_revised", "dist-tofu-revised"
            anchors = {**anchors, "mill": MILL}
            blocks, block_entities, entities = build_revised_shop()
        else:
            blocks, block_entities = build_tofu_shop()
    elif args.granny:
        from pingan_granny_home import ANCHORS as GRANNY_ANCHORS, build_granny_home
        structure_id, anchors = "pingan_granny_home_low_coop", GRANNY_ANCHORS
        title, folder = "Ping'an Granny's Home", "dist-granny-low"
        source_maps = {"exterior": 1003, "interior": 1005, "door_xy": [200, 1240], "return_xy": [360, 920]}
        blocks = build_granny_home()
    elif args.home or args.home_narrow:
        from pingan_home import ANCHORS as HOME_ANCHORS, build_home
        structure_id, anchors = "pingan_player_home", HOME_ANCHORS
        title, folder = "Ping'an Player Home", "dist-home"
        source_maps = {"exterior": 1003, "interior": 1004, "door_xy": [520, 1080], "return_xy": [360, 920]}
        if args.home_narrow:
            from pingan_home import build_narrow_home
            blocks, block_entities, anchors = build_narrow_home()
            structure_id, folder = f"{structure_id}_narrow", "dist-home-narrow"
            title = f"{title} (narrow)"
        else:
            blocks = build_home()
    elif args.compact:
        from pingan_shop_compact import ANCHORS as COMPACT_ANCHORS, bowl_entities, build_compact_shop
        structure_id, anchors, entities = f"{STRUCTURE_ID}_compact", COMPACT_ANCHORS, bowl_entities()
        folder = "dist-compact"
        blocks = build_compact_shop()
    else:
        blocks = build_shop()
    if not blocks or any(min(position) < 0 for position in blocks):
        raise ValueError("Expected a non-empty building with non-negative coordinates")
    positions = [*blocks, *(tuple(entity["blockPos"]) for entity in entities)]
    size = tuple(max(axis) + 1 for axis in zip(*positions))
    if max(size) > 48:
        raise ValueError("Building exceeds the 48-block structure-block envelope")
    data = structure_file(blocks, size, entities, block_entities)
    verify_structure(data, blocks, size, entities, block_entities)
    output = args.output or Path(__file__).parent / folder
    output.mkdir(parents=True, exist_ok=True)
    nbt_path = output / f"{structure_id}.nbt"
    nbt_path.write_bytes(data)
    pack = output / f"{structure_id}-datapack.zip"
    extras = {}
    if args.tofu_revised:
        wardrobe = Path(__file__).parent / "furniture/pingan_wardrobe.nbt"
        extras["furniture/pingan_wardrobe"] = wardrobe.read_bytes()
    write_pack(pack, data, structure_id, title, extras)
    plan_height = 2 if args.tofu or args.tofu_revised else 1 if args.home or args.home_narrow or args.granny else 3
    render_review(output, blocks, title.upper(), plan_height=plan_height, modded=args.home_narrow or args.tofu_revised)
    manifest = {
        "minecraft": "1.21.1",
        "data_version": DATA_VERSION,
        "structure": f"jianghu_builds:{structure_id}",
        "size_x_y_z": size,
        "placed_blocks": len(blocks),
        "distinct_states": len(set(blocks.values())),
        "front": "south",
        "air_policy": "omitted positions preserve existing blocks",
        "anchors_local_x_y_z": anchors,
        "source_maps": source_maps,
        "sha256": {
            path.name: hashlib.sha256(path.read_bytes()).hexdigest()
            for path in (pack, nbt_path)
        },
    }
    if block_entities:
        manifest["block_entities"] = len(block_entities)
    if entities:
        manifest["entities"] = len(entities)
    if args.tofu_revised:
        manifest["required_block"] = "baozou_world:stone_mill"
    (output / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    print(f"{size} | {len(blocks)} blocks | {output.resolve()}")


if __name__ == "__main__":
    main()
