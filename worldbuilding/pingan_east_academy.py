"""Generate the first Ping'an East review build for Java 1.21.1."""

from collections import deque
from hashlib import sha256
from itertools import product
import json
from pathlib import Path

from nbtlib import Byte, Compound, List, String

from generate import structure_file, verify_structure, write_pack
from preview import render_review, volume


NAME = "pingan_east_academy"
SIZE = (23, 11, 21)
REVIEW_ORIGIN = (6144, -60, -160)
ANCHORS = {"hall_entrance": [11, 1, 18], "south_road": [11, 0, 20]}
STONE = "minecraft:stone_bricks"
FLOOR = "minecraft:spruce_planks"
TIMBER = "minecraft:stripped_dark_oak_log"
WALL = "minecraft:white_terracotta"
TILE = "minecraft:deepslate_tiles"
VOID = "minecraft:air"


def build():
    blocks = {}

    def box(xs, ys, zs, state):
        blocks.update(dict.fromkeys(product(xs, ys, zs), state))

    box(range(2, 21), range(1), range(2, 19), FLOOR)
    for x, z in product(range(2, 21), range(2, 19)):
        if x in (2, 20) or z in (2, 18):
            box((x,), range(1, 5), (z,), WALL)
            blocks[x, 0, z] = STONE
            blocks[x, 4, z] = f"{TIMBER}[axis={'z' if x in (2, 20) else 'x'}]"
    for x, z in (*product((2, 20), (2, 7, 13, 18)), *product((8, 14), (2, 18))):
        box((x,), range(1, 5), (z,), f"{TIMBER}[axis=y]")

    for x in (5, 6, 16, 17):
        blocks[x, 2, 18] = "minecraft:spruce_fence[east=true,north=false,south=false,west=true,waterlogged=false]"
    for x in (2, 20):
        for z in (4, 5, 9, 10, 15, 16):
            blocks[x, 2, z] = "minecraft:spruce_fence[east=false,north=true,south=true,west=false,waterlogged=false]"
    for x in range(10, 13):
        blocks[x, 0, 18] = FLOOR
        blocks[x, 0, 19] = "minecraft:stone_brick_slab[type=bottom,waterlogged=false]"
        for y in range(1, 4):
            del blocks[x, y, 18]

    # Full ceiling is also the principal bearing surface for the lights.
    box(range(2, 21), (5,), range(2, 19), FLOOR)
    for z in range(SIZE[2]):
        inset = min(z, SIZE[2] - 1 - z)
        y = 5 + inset // 2
        facing = "south" if z < 10 else "north"
        step = f"minecraft:deepslate_tile_stairs[facing={facing},half=bottom,shape=straight,waterlogged=false]"
        roof = step if inset % 2 == 0 and inset != 10 else TILE
        if inset >= 2 and inset % 2 == 0:
            box(range(SIZE[0]), (y - 1,), (z,), TILE)
        box(range(SIZE[0]), (y,), (z,), roof)
        if y > 6:
            box((2, 20), range(6, y - (inset % 2 == 0)), (z,), FLOOR)

    # Lecturer's desk, shelving and six two-seat writing stations.
    box((10, 11, 12), (1,), (5,), "minecraft:dark_oak_planks")
    blocks[11, 2, 5] = "minecraft:lectern[facing=south,has_book=false,powered=false]"
    box((4, 5, 6, 16, 17, 18), (1, 2), (3,), "minecraft:bookshelf")
    for start, z in product((5, 15), (8, 11, 14)):
        for x in (start, start + 1):
            blocks[x, 1, z] = "minecraft:dark_oak_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]"
            blocks[x, 1, z + 1] = "minecraft:spruce_slab[type=bottom,waterlogged=false]"
    blocks[6, 1, 8] = "minecraft:dark_oak_planks"
    blocks[16, 1, 11] = "minecraft:dark_oak_planks"
    blocks[6, 2, 8] = "minecraft:flower_pot"
    blocks[16, 2, 11] = "minecraft:flower_pot"
    for x, z in product((5, 9, 13, 17), (5, 8, 12, 16)):
        blocks[x, 4, z] = "minecraft:lantern[hanging=true,waterlogged=false]"
    for x, z in ((3, 4), (19, 4), (3, 16), (19, 16), (9, 19), (13, 19)):
        blocks[x, 1, z] = STONE
        blocks[x, 2, z] = "minecraft:lantern[hanging=false,waterlogged=false]"

    sign = (11, 4, 19)
    blocks[sign] = "minecraft:dark_oak_wall_sign[facing=south,waterlogged=false]"
    block_entities = {sign: Compound({
        "id": String("minecraft:sign"), "is_waxed": Byte(1),
        "front_text": Compound({
            "messages": List[String]([String(json.dumps(s, ensure_ascii=False)) for s in ("", "平安学馆", "", "")]),
            "color": String("yellow"), "has_glowing_text": Byte(0),
        }),
    })}
    return blocks, block_entities


def audit(blocks):
    for pos in blocks:
        if not all(0 <= value < limit for value, limit in zip(pos, SIZE)):
            raise ValueError(f"Block outside structure at {pos}")
    for x, z in product(range(3, 20), range(3, 18)):
        if len(list(volume((x, 5, z), blocks[x, 5, z]))) != 8:
            raise ValueError(f"Gap in ceiling at {(x, 5, z)}")
    main_aisle = set(product(range(10, 13), range(1, 4), range(6, 21)))
    if main_aisle.intersection(blocks):
        raise ValueError("The main aisle has an obstruction below three blocks")

    for x in range(SIZE[0]):
        cross_section = {cell for pos, state in blocks.items() if pos[0] == x and state.startswith("minecraft:deepslate_tile")
                         for cell in volume(pos, state)}
        for z in range(2 * SIZE[2] - 1):
            if not any((2 * x, y, z) in cross_section and (2 * x, y, z + 1) in cross_section
                       for y in range(10, 22)):
                raise ValueError(f"Adjacent roof pieces lack a full shared edge at {(x, z / 2)}")

    lights = {pos: 15 for pos, state in blocks.items() if state.startswith("minecraft:lantern[")}
    for (x, y, z) in lights:
        support = (x, y + 1, z) if "hanging=true" in blocks[x, y, z] else (x, y - 1, z)
        if len(list(volume(support, blocks[support]))) != 8:
            raise ValueError(f"Lantern lacks a full supporting face at {(x, y, z)}")
    queue = deque(lights)
    while queue:
        x, y, z = queue.popleft()
        light = lights[x, y, z] - 1
        for dx, dy, dz in ((1,0,0), (-1,0,0), (0,1,0), (0,-1,0), (0,0,1), (0,0,-1)):
            dest = x + dx, y + dy, z + dz
            if dest not in blocks and light > lights.get(dest, 0):
                lights[dest] = light
                queue.append(dest)
    floor = [(x, 1, z) for x, z in product(range(3, 20), range(3, 18))
             if (x, 1, z) not in blocks and (x, 2, z) not in blocks]
    minima = {key: min((lights.get((x, y + dy, z), 0), (x, y + dy, z)) for x, y, z in floor)
              for key, dy in (("feet", 0), ("eyes", 1))}
    if min(light for light, _ in minima.values()) < 8:
        raise ValueError(f"Dim floor or eye level in academy: {minima}")
    return minima


def export():
    blocks, block_entities = build()
    minima = audit(blocks)
    data = structure_file(blocks, SIZE, block_entities=block_entities)
    verify_structure(data, blocks, SIZE, block_entities=block_entities)
    out = Path(__file__).parent / "dist-east-academy"
    out.mkdir(exist_ok=True)
    (out / f"{NAME}.nbt").write_bytes(data)
    pack = out / f"{NAME}-datapack.zip"
    x, y, z = REVIEW_ORIGIN
    # A fresh grass test plot is required. After the first placement its floor blocks prevent a rerun.
    guards = " ".join(f"if block {x + dx} {y - 1} {z + dz} minecraft:grass_block "
                      f"if block {x + dx} {y} {z + dz} {VOID}" for dx, dz in ((2, 2), (20, 18), (11, 10)))
    write_pack(pack, data, NAME, "Ping'an East Academy", functions={f"place_{NAME}": [
        f"execute in minecraft:overworld {guards} run place template jianghu_builds:{NAME} {x} {y} {z}",
    ]})
    render_review(out, blocks, heading="PING'AN EAST ACADEMY", plan_height=2)
    manifest = {"structure": NAME, "size": SIZE, "blocks": len(blocks), "block_entities": len(block_entities),
                "review_origin": REVIEW_ORIGIN, "anchors": ANCHORS, "no_skylight_minima": minima,
                "structure_sha256": sha256(data).hexdigest(), "pack_sha256": sha256(pack.read_bytes()).hexdigest()}
    (out / f"{NAME}.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(manifest))


if __name__ == "__main__":
    export()
