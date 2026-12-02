"""Compact review candidate based on the user's edits in the map save."""

from nbtlib import Byte, Compound, Double, Int, List, String

from pingan_shop import build_shop


ANCHORS = {
    "entrance": (9, 1, 14),
    "road": (9, 0, 18),
    "sales_floor": (9, 1, 9),
    "west_counter": (8, 1, 7),
    "east_counter": (10, 1, 7),
    "footprint_min": (3, 0, 3),
    "footprint_max": (15, 0, 15),
    "west_display": (1, 2, 14),
}


def build_compact_shop():
    # Keep the window bays and roof edges, remove two depth courses and the
    # lowest plinth layer. The walking lanes now measure two, three, two cells.
    x_cut = (5, 10, 11, 13, 14, 19)
    z_cut = (5, 15)
    blocks = {}
    for (x, y, z), spec in build_shop().items():
        if x in x_cut or z in z_cut or y == 0:
            continue
        blocks[x - sum(c < x for c in x_cut), y - 1, z - sum(c < z for c in z_cut)] = spec

    def put(x, y, z, state):
        blocks[x, y, z] = "minecraft:" + state

    # Restore the three-cell doorway and the short approach on the new grid.
    for x in (8, 9, 10):
        for y in (1, 2, 3):
            blocks.pop((x, y, 14), None)
        put(x, 4, 14, "stripped_dark_oak_log[axis=x]")
        put(x, 4, 15, "dark_oak_planks")
        put(x, 0, 16, "polished_andesite_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
    for x in (7, 11):
        for y in (1, 2, 3):
            put(x, y, 14, "stripped_dark_oak_log[axis=y]")
        put(x, 1, 5, "dark_oak_planks")
    for z in (5, 13):
        for x in range(2, 17):
            put(x, 6, z, "stripped_dark_oak_log[axis=x]")

    for x in (5, 6, 13):
        put(x, 1, 5, "spruce_planks")
    for x, z in ((5, 6), (6, 6), (5, 7)):
        put(x, 1, z, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    put(12, 1, 6, "chest[facing=south,type=single,waterlogged=false]")

    # Retain the original in-game fixture and its three plain banners.
    for y in (2, 3, 4):
        blocks.pop((13, y, 15), None)
    put(14, 4, 16, "lantern[hanging=true,waterlogged=false]")
    for x, z, facing in ((13, 16, "west"), (15, 16, "east"), (14, 17, "south")):
        put(x, 5, z, f"red_wall_banner[facing={facing}]")
    put(14, 0, 18, "composter[level=0]")

    # Street-side display to the left when looking into the south entrance.
    for x in (1, 2):
        put(x, 0, 14, "spruce_fence[east=false,north=false,south=false,waterlogged=false,west=false]")
        put(x, 1, 14, "spruce_slab[type=top,waterlogged=false]")
    put(1, 2, 14, "decorated_pot[cracked=false,facing=south,waterlogged=false]")
    # The road meets flat terrain. Its surface stays at the pre-existing level
    # and the candidate leaves the grass outside the platform intact.
    return blocks


def bowl_entities():
    return [Compound({
        "pos": List[Double]([2.5, 2.03125, 14.5]),
        "blockPos": List[Int]([2, 2, 14]),
        "nbt": Compound({
            "id": String("minecraft:item_frame"),
            "TileX": Int(2),
            "TileY": Int(2),
            "TileZ": Int(14),
            "Facing": Byte(1),
            "Invisible": Byte(1),
            "Fixed": Byte(1),
            "Item": Compound({"id": String("minecraft:bowl"), "count": Int(1)}),
        }),
    })]
