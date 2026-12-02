"""One-room starter cottage on the south bank of western Ping'an Town."""

import json
from pathlib import Path

from nbtlib import parse_nbt


ANCHORS = {
    "entrance": (8, 1, 11),
    "road": (8, 0, 14),
    "room_center": (8, 1, 7),
    "sleeping_area": (5, 1, 5),
    "footprint_min": (3, 0, 3),
    "footprint_max": (13, 0, 11),
    "front_stump": (2, 0, 12),
}


def build_home() -> dict[tuple[int, int, int], str]:
    blocks = {}

    def put(x, y, z, spec):
        blocks[x, y, z] = f"minecraft:{spec}"

    def fill(xs, ys, zs, spec):
        for x in xs:
            for y in ys:
                for z in zs:
                    put(x, y, z, spec)

    # One modest floor course on flat ground. The sill is reached from a half-step.
    for x in range(3, 14):
        for z in range(3, 12):
            on_edge = x in (3, 13) or z in (3, 11)
            stone = "mossy_cobblestone" if (3 * x + z) % 9 == 0 else "cobblestone"
            put(x, 0, z, stone if on_edge else "spruce_planks")
    put(8, 0, 11, "spruce_planks")
    put(8, 0, 12, "andesite_slab[type=bottom,waterlogged=false]")

    plaster = "white_terracotta"
    post = "stripped_dark_oak_log[axis=y]"
    beam_x = "stripped_dark_oak_log[axis=x]"
    beam_z = "stripped_dark_oak_log[axis=z]"
    for z in (3, 11):
        fill(range(3, 14), (1, 2), (z,), plaster)
        fill(range(3, 14), (3,), (z,), beam_x)
        for x in (3, 6, 10, 13):
            fill((x,), range(1, 4), (z,), post)
    for x in (3, 13):
        fill((x,), range(1, 4), range(4, 11), plaster)
        fill((x,), range(1, 4), (7,), post)
        fill((x,), (4,), range(4, 11), beam_z)

    lattice = "spruce_fence[east=true,north=false,south=false,waterlogged=false,west=true]"
    for x in (5, 6, 10, 11):
        put(x, 2, 3, lattice)
    for x in (11, 12):
        put(x, 2, 11, lattice)
    for x in (7, 9):
        fill((x,), range(1, 4), (11,), post)
    for y, half in ((1, "lower"), (2, "upper")):
        put(8, y, 11, f"spruce_door[facing=south,half={half},hinge=left,open=true,powered=false]")
    put(8, 3, 11, beam_x)

    # A continuous thatched roof. Gold-toned bamboo profiles soften the courses
    # and hay bundles provide the fibrous surface on the broad central strip.
    roof_full = "hay_block[axis=z]"
    roof_edge = "bamboo_mosaic_slab[type=bottom,waterlogged=false]"
    for x in (3, 13):
        for y, zs in ((4, range(4, 11)), (5, range(5, 10)), (6, range(6, 9))):
            fill((x,), (y,), zs, "spruce_planks")
    for z in (2, 12):
        fill(range(2, 15), (4,), (z,), roof_edge)
    for z, direction in ((3, "south"), (11, "north")):
        for x in range(2, 15):
            put(x, 4, z, f"bamboo_mosaic_stairs[facing={direction},half=bottom,shape=straight,waterlogged=false]")
    for z in (4, 10):
        for x in range(2, 15):
            put(x, 4, z, "bamboo_mosaic" if (x + z) % 5 < 2 else roof_full)
    for distance, y in ((2, 5), (1, 6)):
        for z, direction in ((7 - distance, "south"), (7 + distance, "north")):
            for x in range(2, 15):
                if (x + z) % 5 < 2 and x not in (2, 14):
                    put(x, y, z, roof_full)
                else:
                    put(x, y, z, f"bamboo_mosaic_stairs[facing={direction},half=bottom,shape=straight,waterlogged=false]")
    for x in range(2, 15):
        put(x, 7, 7, "stripped_spruce_log[axis=x]" if x in (2, 14) else roof_full)
    fill(range(4, 13), (3,), (6,), beam_x)
    put(10, 2, 6, "lantern[hanging=true,waterlogged=false]")

    # Room 1004's contents sit along the walls around the open center.
    put(4, 1, 5, "red_bed[facing=west,occupied=false,part=head]")
    put(5, 1, 5, "red_bed[facing=west,occupied=false,part=foot]")
    put(4, 1, 10, "chest[facing=south,type=single,waterlogged=false]")
    put(4, 1, 8, "barrel[facing=up,open=false]")
    put(12, 1, 7, "potted_oxeye_daisy")
    put(12, 1, 8, "barrel[facing=up,open=false]")
    put(12, 1, 10, "barrel[facing=west,open=false]")
    put(11, 1, 4, "brown_carpet")

    put(2, 0, 12, "stripped_oak_log[axis=y]")
    put(6, 2, 12, "red_wall_banner[facing=south]")
    return blocks


def build_narrow_home():
    cuts = (7, 9)

    def contract(x, y, z):
        return x - sum(cut < x for cut in cuts), y, z

    snapshot = json.loads(Path(__file__).with_name("home_player_edits.json").read_text(encoding="utf-8"))
    edited = build_home()
    for x, y, z, spec in snapshot["block_edits"]:
        if spec == "minecraft:air":
            edited.pop((x, y, z), None)
        else:
            edited[x, y, z] = spec
    blocks = {contract(*pos): spec for pos, spec in edited.items() if pos[0] not in cuts}
    block_entities = {}
    for x, y, z, payload in snapshot["block_entities"]:
        if x in cuts:
            raise ValueError(f"Cannot cut through a saved fixture at {(x, y, z)}")
        block_entities[contract(x, y, z)] = parse_nbt(payload)
    anchors = {name: contract(*pos) for name, pos in ANCHORS.items()}
    return blocks, block_entities, anchors
