"""Western Ping'an tofu shop and its street-side stone mill."""

import json

from nbtlib import Byte, Compound, List, String


ANCHORS = {
    "entrance": (12, 1, 11),
    "road": (12, 0, 15),
    "customer_aisle": (13, 1, 8),
    "mill": (3, 1, 11),
    "hitching": (18, 0, 11),
    "footprint_min": (8, 0, 3),
    "footprint_max": (16, 0, 11),
}


def build_tofu_shop():
    blocks = {}

    def put(x, y, z, spec):
        blocks[x, y, z] = f"minecraft:{spec}"

    def fill(xs, ys, zs, spec):
        for x in xs:
            for y in ys:
                for z in zs:
                    put(x, y, z, spec)

    post = "stripped_dark_oak_log[axis=y]"
    beam_x = "stripped_dark_oak_log[axis=x]"
    beam_z = "stripped_dark_oak_log[axis=z]"
    for x in range(8, 17):
        for z in range(3, 12):
            stone = x in (8, 16) or z in (3, 11)
            put(x, 0, z, "andesite" if stone else "spruce_planks")
    put(12, 0, 11, "spruce_planks")
    put(12, 0, 12, "andesite_slab[type=bottom,waterlogged=false]")

    for z in (3, 11):
        fill(range(8, 17), (1, 2), (z,), "white_terracotta")
        fill(range(8, 17), (3,), (z,), beam_x)
        for x in (8, 16):
            fill((x,), (1, 2), (z,), post)
    for x in (8, 16):
        fill((x,), (1, 2), range(4, 11), "white_terracotta")
        fill((x,), (3,), range(4, 11), beam_z)
        fill((x,), (1, 2), (7,), post)
    for x in (11, 13):
        fill((x,), (1, 2), (11,), post)
    for y, half in ((1, "lower"), (2, "upper")):
        put(12, y, 11, f"spruce_door[facing=north,half={half},hinge=left,open=true,powered=false]")
    lattice = "spruce_fence[east=true,north=false,south=false,waterlogged=false,west=true]"
    for x in (9, 10, 14, 15):
        put(x, 2, 3, lattice)
    for x in (9, 10, 14, 15):
        put(x, 2, 11, lattice)
    for z in (5, 6):
        put(16, 2, z, "spruce_fence[east=false,north=true,south=true,waterlogged=false,west=false]")

    for x in (8, 16):
        fill((x,), (4,), range(4, 11), "spruce_planks")
        fill((x,), (5,), range(5, 10), "spruce_planks")
        fill((x,), (6,), range(6, 9), "spruce_planks")
    for z in (2, 12):
        fill(range(7, 18), (4,), (z,), "deepslate_tile_slab[type=bottom,waterlogged=false]")
    for z in (4, 10):
        fill(range(7, 18), (4,), (z,), "deepslate_tiles")
    for distance, y in ((4, 4), (2, 5), (1, 6)):
        for z, facing in ((7 - distance, "south"), (7 + distance, "north")):
            fill(range(7, 18), (y,), (z,), f"deepslate_tile_stairs[facing={facing},half=bottom,shape=straight,waterlogged=false]")
    fill(range(7, 18), (7,), (7,), "deepslate_tiles")

    # The counter stops at the aisle. Taller fixtures stay against the walls.
    fill(range(9, 13), (1,), (8,), "dark_oak_planks")
    put(10, 2, 8, "white_carpet")
    fill((14,), (1,), range(4, 7), "oak_planks")
    put(14, 2, 4, "white_carpet")
    put(14, 2, 6, "white_carpet")
    put(15, 1, 4, "barrel[facing=up,open=false]")
    put(12, 1, 4, "barrel[facing=south,open=false]")
    fill((9,), (1, 2), (4,), "bookshelf")
    put(9, 3, 4, "lantern[hanging=false,waterlogged=false]")

    # The mill sits in a low, open-sided pavilion at the front west corner.
    for x in (1, 5):
        for z in (9, 13):
            fill((x,), (0, 1, 2), (z,), post)
    for x in range(1, 6):
        for z in range(9, 14):
            edge = x in (1, 5) or z in (9, 13)
            put(x, 3 if edge else 4, z,
                "spruce_slab[type=top,waterlogged=false]" if edge else "spruce_planks")
    put(3, 5, 11, "spruce_slab[type=bottom,waterlogged=false]")
    put(3, 0, 11, "smooth_stone")
    for x, z in ((2, 11), (4, 11), (3, 10), (3, 12)):
        put(x, 0, z, "smooth_stone_slab[type=bottom,waterlogged=false]")
    put(3, 1, 11, "polished_andesite_slab[type=bottom,waterlogged=false]")
    put(4, 1, 11, "spruce_trapdoor[facing=east,half=bottom,open=false,powered=false,waterlogged=false]")

    put(6, 0, 7, "cobblestone")
    put(6, 1, 7, "andesite")
    put(6, 2, 7, "andesite_slab[type=bottom,waterlogged=false]")
    put(6, 1, 8, "spruce_wall_sign[facing=south,waterlogged=false]")
    put(18, 0, 10, "spruce_fence[east=false,north=false,south=false,waterlogged=false,west=false]")
    messages = List[String]([String(json.dumps({"text": line}, ensure_ascii=False)) for line in ("", "豆腐店", "", "")])
    sign = Compound({
        "id": String("minecraft:sign"),
        "front_text": Compound({"messages": messages, "color": String("black"), "has_glowing_text": Byte(0)}),
        "is_waxed": Byte(1),
    })
    return blocks, {(6, 1, 8): sign}
