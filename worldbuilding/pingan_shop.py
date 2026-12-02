"""Original three-bay general store for Ping'an Town, map location 1009.

The street runs east-west along the south elevation (+Z). Anchor coordinates
refer to standing feet above the walking surface, except the footprint corners.
"""

ANCHORS = {
    "entrance": (12, 2, 16),
    "road": (12, 1, 20),
    "sales_floor": (12, 2, 10),
    "west_counter": (9, 2, 8),
    "east_counter": (15, 2, 8),
    "footprint_min": (3, 0, 3),
    "footprint_max": (21, 0, 17),
}


def build_shop() -> dict[tuple[int, int, int], str]:
    blocks: dict[tuple[int, int, int], str] = {}

    def put(x, y, z, state):
        blocks[x, y, z] = f"minecraft:{state}"

    def fill(x0, x1, y0, y1, z0, z1, state):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    put(x, y, z, state)

    # Stone platform, timber floor and a short, centered approach from the road.
    fill(3, 21, 0, 0, 3, 17, "cobbled_deepslate")
    fill(3, 21, 1, 1, 3, 17, "andesite")
    fill(4, 20, 1, 1, 4, 16, "spruce_planks")
    for z in (3, 17):
        fill(3, 21, 1, 1, z, z, "polished_andesite")
        for x in (6, 11, 13, 18):
            put(x, 0, z, "tuff_bricks")
    for x in (3, 21):
        fill(x, x, 1, 1, 4, 16, "polished_andesite")
        for z in (6, 10, 14):
            put(x, 0, z, "tuff_bricks")
    fill(10, 14, 0, 0, 18, 18, "andesite")
    stairs = "polished_andesite_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]"
    fill(10, 14, 1, 1, 18, 18, stairs)
    fill(11, 13, 0, 0, 19, 19, "andesite")
    fill(11, 13, 0, 0, 20, 20, "andesite")

    # White infill runs between exposed columns and sits on a low gray plinth.
    plaster = "white_terracotta"
    pillar = "stripped_dark_oak_log[axis=y]"
    transverse_beam = "stripped_dark_oak_log[axis=x]"
    longitudinal_beam = "stripped_dark_oak_log[axis=z]"
    for z in (4, 16):
        fill(4, 20, 2, 2, z, z, "tuff_bricks")
        fill(4, 20, 3, 5, z, z, plaster)
        fill(3, 21, 6, 6, z, z, transverse_beam)
    for x in (4, 20):
        fill(x, x, 2, 2, 4, 16, "tuff_bricks")
        fill(x, x, 3, 5, 4, 16, plaster)
        fill(x, x, 6, 6, 4, 16, longitudinal_beam)
    for x in (4, 9, 15, 20):
        for z in (4, 16):
            put(x, 2, z, "polished_andesite")
            fill(x, x, 3, 6, z, z, pillar)
    for x in (4, 20):
        put(x, 2, 10, "polished_andesite")
        fill(x, x, 3, 6, 10, 10, pillar)

    for x in (10, 14):
        fill(x, x, 2, 5, 16, 16, pillar)
    for x in (11, 12, 13):
        for y in (2, 3, 4):
            del blocks[x, y, 16]
        put(x, 5, 16, transverse_beam)
    for z in (4, 16):
        for start in (6, 17):
            fill(start, start + 1, 2, 2, z, z, "spruce_planks")
            fill(start, start + 1, 3, 4, z, z,
                 "spruce_fence[east=true,north=false,south=false,waterlogged=false,west=true]")
            fill(start, start + 1, 5, 5, z, z, transverse_beam)

    # Solid timber gables carry a ridge and purlins. Tiles extend past the gables.
    for x in (4, 20):
        fill(x, x, 7, 7, 4, 16, "spruce_planks")
        fill(x, x, 8, 8, 6, 14, "spruce_planks")
        fill(x, x, 9, 9, 7, 13, "spruce_planks")
        fill(x, x, 10, 10, 8, 12, "spruce_planks")
        fill(x, x, 11, 11, 9, 11, "spruce_planks")
        fill(x, x, 7, 11, 10, 10, pillar)
    for x in (4, 9, 15, 20):
        fill(x, x, 6, 6, 2, 18, longitudinal_beam)
    for z, y in ((5, 7), (15, 7), (7, 8), (13, 8), (10, 11)):
        fill(2, 22, y, y, z, z, transverse_beam)

    # At the eaves, a long shallow course transitions into the steeper upper roof.
    for z in (1, 19):
        fill(1, 23, 7, 7, z, z, "deepslate_tile_slab[type=bottom,waterlogged=false]")
    roof_courses = [(8, 7), (7, 7), (6, 7), (5, 8), (4, 8), (3, 9), (2, 10), (1, 11)]
    for distance, y in roof_courses:
        for z, facing in ((10 - distance, "south"), (10 + distance, "north")):
            for x in range(1, 24):
                tile = "tuff_brick" if x in (2, 22) else "deepslate_tile"
                if distance in (7, 6, 4):
                    put(x, y, z, f"{tile}s")
                else:
                    put(x, y, z, f"{tile}_stairs[facing={facing},half=bottom,shape=straight,waterlogged=false]")
    fill(1, 23, 12, 12, 10, 10, "deepslate_tiles")
    fill(2, 22, 13, 13, 10, 10, "deepslate_tile_slab[type=bottom,waterlogged=false]")
    for x, facing in ((1, "east"), (23, "west")):
        put(x, 13, 10, f"deepslate_tile_stairs[facing={facing},half=bottom,shape=straight,waterlogged=false]")

    # A framed, unlettered fascia and a muted vermilion shop marker.
    fill(11, 13, 5, 5, 17, 17, "dark_oak_planks")
    put(12, 5, 18, "spruce_trapdoor[facing=west,half=bottom,open=true,powered=false,waterlogged=false]")
    put(18, 5, 17, longitudinal_beam)
    fill(18, 18, 3, 4, 17, 17, "red_wool")

    # Parallel sales counters start by the two rear windows. The middle is clear.
    for x in (8, 16):
        fill(x, x, 2, 2, 5, 10, "spruce_planks")
        put(x, 2, 5, "dark_oak_planks")
        put(x, 2, 10, "dark_oak_planks")
    put(8, 3, 6, "brown_carpet")
    put(8, 3, 9, "light_gray_carpet")
    put(16, 3, 6, "green_carpet")
    put(16, 3, 9, "white_carpet")

    # Hang lights from the actual beams above the aisle edges.
    for x in (9, 15):
        for z in (8, 13):
            put(x, 5, z, "lantern[hanging=true,waterlogged=false]")

    # Stacked timber parcels and bales evoke the storage drawn along both sides.
    for x in (5, 19):
        fill(x, x, 2, 2, 5, 6, "spruce_planks")
        put(x, 3, 5, "brown_wool")
        put(x, 2, 12, "hay_block[axis=x]")
        put(x, 2, 13, "dark_oak_planks")
    return blocks
