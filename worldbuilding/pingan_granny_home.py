"""Granny's cottage and the detached chicken house behind it."""


ANCHORS = {
    "entrance": (7, 1, 18),
    "road": (7, 0, 21),
    "footprint_min": (3, 0, 9),
    "footprint_max": (11, 0, 18),
    "coop_door": (14, 0, 6),
    "pen_gate": (15, 0, 12),
}


def build_granny_home():
    blocks = {}

    def put(x, y, z, spec):
        blocks[x, y, z] = f"minecraft:{spec}"

    def fill(xs, ys, zs, spec):
        for x in xs:
            for y in ys:
                for z in zs:
                    put(x, y, z, spec)

    # Low stone-footed cottage, with the southern gable facing the road.
    for x in range(3, 12):
        for z in range(9, 19):
            edge = x in (3, 11) or z in (9, 18)
            stone = "mossy_cobblestone" if (x + 2 * z) % 5 < 3 else "cobblestone"
            put(x, 0, z, stone if edge else "spruce_planks")
    put(7, 0, 18, "spruce_planks")
    put(7, 0, 19, "cobblestone_slab[type=bottom,waterlogged=false]")

    post = "stripped_dark_oak_log[axis=y]"
    beam_x = "stripped_dark_oak_log[axis=x]"
    beam_z = "stripped_dark_oak_log[axis=z]"
    for z in (9, 18):
        fill(range(3, 12), (1, 2), (z,), "white_terracotta")
        fill(range(3, 12), (3,), (z,), beam_x)
        for x in (3, 11):
            fill((x,), (1, 2, 3), (z,), post)
    for x in (3, 11):
        fill((x,), (1, 2), range(10, 18), "white_terracotta")
        fill((x,), (3,), range(10, 18), beam_z)
        fill((x,), (1, 2), (13,), post)
    for x in (4, 10):
        put(x, 1, 18, "mossy_cobblestone")
    for x in (6, 8):
        fill((x,), (1, 2), (18,), post)
    for y, half in ((1, "lower"), (2, "upper")):
        put(7, y, 18, f"spruce_door[facing=north,half={half},hinge=left,open=true,powered=false]")
    for x in (4, 5, 9, 10):
        put(x, 2, 9, "spruce_fence[east=true,north=false,south=false,waterlogged=false,west=true]")

    for z in (9, 18):
        fill(range(5, 10), (4,), (z,), "spruce_planks")
        fill(range(6, 9), (5,), (z,), "spruce_planks")
        put(7, 6, z, post)
    for x, direction in ((2, "east"), (12, "west")):
        fill((x,), (4,), range(8, 20), "bamboo_mosaic_slab[type=bottom,waterlogged=false]")
        inward = 1 if direction == "east" else -1
        for step, y in ((1, 4), (3, 5), (4, 6)):
            for z in range(8, 20):
                if step >= 3 and (z + x + step) % 5 < 2 and z not in (8, 19):
                    roof = "hay_block[axis=x]"
                else:
                    roof = f"bamboo_mosaic_stairs[facing={direction},half=bottom,shape=straight,waterlogged=false]"
                put(x + step * inward, y, z, roof)
        for z in range(8, 20):
            put(x + 2 * inward, 4, z, "hay_block[axis=x]" if z % 5 < 3 else "bamboo_mosaic")
    for z in range(8, 20):
        put(7, 7, z, "stripped_spruce_log[axis=z]" if z in (8, 19) else "hay_block[axis=z]")

    # One room with the photographable entrance axis left clear.
    put(4, 1, 11, "red_bed[facing=west,occupied=false,part=head]")
    put(5, 1, 11, "red_bed[facing=west,occupied=false,part=foot]")
    put(4, 1, 10, "red_bed[facing=west,occupied=false,part=head]")
    put(5, 1, 10, "red_bed[facing=west,occupied=false,part=foot]")
    put(10, 1, 10, "chest[facing=south,type=single,waterlogged=false]")
    put(4, 1, 13, "loom[facing=east]")
    for y in (1, 2):
        put(4, y, 14, "barrel[facing=east,open=false]")
    for z in (13, 16):
        put(10, 1, z, "barrel[facing=up,open=false]")
    put(4, 1, 17, "barrel[facing=east,open=false]")
    put(10, 1, 15, "smoker[facing=west,lit=false]")
    for x, z in ((4, 14), (4, 17), (10, 12)):
        put(x, 3, z, "lantern[hanging=true,waterlogged=false]")
    put(10, 1, 17, "lever[face=floor,facing=north,powered=false]")

    # Ground-level coop and pen. Their existing grass floor is outside the template.
    for z in (2, 6):
        fill(range(11, 17), (0,), (z,), "mossy_cobblestone")
    for x in (11, 16):
        fill((x,), (0,), range(2, 7), "cobblestone")
    for x in (11, 16):
        for z in (2, 6):
            put(x, 1, z, post)
        fill((x,), (1,), range(3, 6),
             "spruce_fence[east=false,north=true,south=true,waterlogged=false,west=false]")
    fill(range(12, 16), (1,), (2, 6), "spruce_planks")
    put(14, 0, 6, "spruce_fence_gate[facing=north,in_wall=false,open=false,powered=false]")
    blocks.pop((14, 1, 6))
    for z, direction in ((2, "south"), (6, "north")):
        fill(range(10, 18), (2,), (z,), f"bamboo_mosaic_stairs[facing={direction},half=bottom,shape=straight,waterlogged=false]")
    for z in (1, 7):
        fill(range(10, 18), (2,), (z,), "bamboo_mosaic_slab[type=bottom,waterlogged=false]")
    fill(range(10, 18), (2,), (3, 5), "bamboo_mosaic")
    fill(range(10, 18), (3,), (4,), "hay_block[axis=x]")
    for x in (12, 15):
        put(x, 0, 3, "hay_block[axis=z]")
    put(13, 0, 4, "spruce_slab[type=bottom,waterlogged=false]")
    put(14, 0, 4, "spruce_slab[type=bottom,waterlogged=false]")

    pen = {(12, z) for z in range(7, 13)} | {(17, z) for z in range(6, 13)}
    pen |= {(x, 12) for x in range(13, 17)}
    for x, z in pen - {(15, 12)}:
        neighbors = {"east": (x + 1, z), "west": (x - 1, z),
                     "north": (x, z - 1), "south": (x, z + 1)}
        links = ",".join(f"{name}={str(pos in pen or pos in {(12, 6), (16, 6)}).lower()}" for name, pos in neighbors.items())
        put(x, 0, z, f"spruce_fence[{links},waterlogged=false]")
    put(15, 0, 12, "spruce_fence_gate[facing=south,in_wall=false,open=false,powered=false]")
    put(16, 0, 9, "water_cauldron[level=2]")
    put(13, 0, 7, "hay_block[axis=x]")
    return blocks
