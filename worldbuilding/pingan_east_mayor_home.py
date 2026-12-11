"""Build an original Ping'an East courtyard residence for Java 1.21.1."""

from collections import deque
from hashlib import sha256
from itertools import product
import json
from pathlib import Path

from generate import structure_file, verify_structure, write_pack
from preview import render_review, volume


NAME = "pingan_east_mayor_home"
SIZE = (29, 10, 23)
ORIGIN = (6400, -61, -160)
ANCHORS = {"road": [14, 0, 22], "courtyard_gate": [14, 1, 21], "hall": [14, 2, 14]}
PLASTER = "minecraft:white_terracotta"
FLOOR = "minecraft:spruce_planks"
BRICK = "minecraft:stone_bricks"
POST = "minecraft:stripped_spruce_log[axis=y]"
TILE = "minecraft:deepslate_tiles"
HANGING = "minecraft:lantern[hanging=true,waterlogged=false]"
STANDING = "minecraft:lantern[hanging=false,waterlogged=false]"
WALKWAY = "minecraft:dirt_path"


def slab(material, layer="bottom"):
    return f"minecraft:{material}_slab[type={layer},waterlogged=false]"


def stair(material, facing, half="bottom"):
    return f"minecraft:{material}_stairs[facing={facing},half={half},shape=straight,waterlogged=false]"


def build():
    blocks = {}

    def fill(xs, ys, zs, state):
        blocks.update(dict.fromkeys(product(xs, ys, zs), state))

    fill(range(3, 26), (1,), range(2, 17), FLOOR)
    for x, z in product(range(3, 26), range(2, 17)):
        if x in (3, 25) or z in (2, 16):
            blocks[x, 1, z] = BRICK
        if z <= 14 and (x in (3, 25) or z in (2, 14)):
            fill((x,), range(2, 6), (z,), PLASTER)
            axis = "z" if x in (3, 25) else "x"
            blocks[x, 5, z] = f"minecraft:stripped_spruce_log[axis={axis}]"

    for x, z in (*product((3, 25), (2, 8, 14)), *product((10, 18), (2, 14))):
        fill((x,), range(2, 6), (z,), POST)
    for x in (6, 7, 21, 22):
        for z in (2, 14):
            blocks[x, 4, z] = "minecraft:spruce_fence[east=true,north=false,south=false,west=true,waterlogged=false]"
    for x in (3, 25):
        for z in (4, 5, 10, 11):
            blocks[x, 4, z] = "minecraft:spruce_fence[east=false,north=true,south=true,west=false,waterlogged=false]"
    for x, y in product(range(13, 16), range(2, 5)):
        del blocks[x, y, 14]
    fill(range(13, 16), (1,), (17,), stair("stone_brick", "north"))

    # Full plank lid over each enclosed room. The descending porch roof is supported by four posts.
    fill(range(3, 26), (6,), range(2, 15), FLOOR)
    for z in range(1, 16):
        distance = min(z - 1, 15 - z)
        y = 6 + distance // 2
        facing = "south" if z < 8 else "north"
        outer_step = distance % 2 == 1 and z != 8
        backed = bool(distance and not outer_step)
        if backed:
            fill(range(1, 28), (y - 1,), (z,), TILE)
        for x in range(1, 28):
            trim = x in (1, 27)
            material = "polished_blackstone_brick" if trim else "deepslate_tile"
            blocks[x, y, z] = stair(material, facing) if outer_step else f"minecraft:{material}s"
        fill((3, 25), range(7, y - backed), (z,), FLOOR)
    fill(range(5, 24), (6,), (16,), TILE)
    fill(range(5, 24), (5,), (16,), TILE)
    fill(range(4, 25), (5,), (17,), slab("deepslate_tile"))
    for x in (5, 10, 18, 23):
        fill((x,), range(2, 5), (16,), POST)
    for x in (8, 14, 20):
        blocks[x, 5, 15] = HANGING

    # Offset doors keep both private rooms out of the view through the main entrance.
    fill(range(4, 25), range(2, 6), (8,), PLASTER)
    fill((14,), range(2, 6), range(3, 8), PLASTER)
    for x in (8, 20):
        for y, half in ((2, "lower"), (3, "upper")):
            blocks[x, y, 8] = f"minecraft:spruce_door[facing=south,half={half},hinge=left,open=false,powered=false]"
        blocks[x, 4, 8] = f"minecraft:stripped_spruce_log[axis=x]"
    fill(range(12, 17), range(2, 5), (9,), "minecraft:spruce_planks")
    fill((12, 16), range(2, 5), (9,), POST)

    fill(range(13, 16), (2,), (11,), "minecraft:dark_oak_planks")
    blocks[14, 3, 11] = "minecraft:potted_fern"
    for x, facing in ((11, "west"), (17, "east")):
        blocks[x, 2, 11] = stair("spruce", facing)
    for x in (7, 21):
        blocks[x, 2, 13] = "minecraft:barrel[facing=south,open=false]"
        blocks[x, 3, 13] = "minecraft:flower_pot"

    for z, part in ((3, "head"), (4, "foot")):
        blocks[5, 2, z] = f"minecraft:brown_bed[facing=north,occupied=false,part={part}]"
    blocks[6, 2, 3] = "minecraft:barrel[facing=up,open=false]"
    blocks[6, 3, 3] = STANDING
    for y, half in ((2, "lower"), (3, "upper")):
        blocks[11, y, 3] = f"baozou_world:wardrobe[facing=south,half={half},hinge=left,open=false,powered=false]"
    blocks[10, 2, 3] = "minecraft:chest[facing=south,type=single,waterlogged=false]"
    fill(range(17, 23), (2, 3), (3,), "minecraft:bookshelf")
    fill(range(19, 22), (2,), (5,), "minecraft:dark_oak_planks")
    blocks[20, 3, 5] = "minecraft:lectern[facing=south,has_book=false,powered=false]"
    blocks[20, 2, 6] = stair("spruce", "south")
    blocks[21, 3, 5] = STANDING
    for x, z in ((6, 6), (11, 5), (17, 5), (22, 6), (6, 10), (10, 11), (14, 12), (18, 11), (22, 10), (5, 13), (23, 13)):
        blocks[x, 5, z] = HANGING

    # Shallow courtyard with a three-wide street opening and planted beds beside the route.
    for x, z in product(range(1, 28), range(14, 22)):
        side_return = z == 14 and x in (2, 26)
        if x in (1, 27) or side_return or (z == 21 and x not in range(13, 16)):
            blocks[x, 1, z] = BRICK
            blocks[x, 2, z] = PLASTER
            blocks[x, 3, z] = slab("deepslate_tile")
    for x in (12, 16):
        fill((x,), range(1, 5), (21,), POST)
    fill(range(12, 17), (4,), (21,), "minecraft:stripped_spruce_log[axis=x]")
    fill(range(11, 18), (5,), (21,), slab("deepslate_tile"))
    fill(range(13, 16), (0,), range(17, 23), WALKWAY)
    for x in (5, 22):
        fill(range(x, x + 3), (0,), (19, 20), "minecraft:rooted_dirt")
        blocks[x, 1, 19] = "minecraft:fern"
        blocks[x + 1, 1, 20] = "minecraft:azure_bluet"
        blocks[x + 2, 1, 19] = "minecraft:pink_petals[flower_amount=3,facing=south]"
    for x in (11, 17):
        blocks[x, 1, 19] = BRICK
        blocks[x, 2, 19] = STANDING
    return blocks


def audit(blocks):
    if any(not all(0 <= value < limit for value, limit in zip(pos, SIZE)) for pos in blocks):
        raise ValueError("Block outside the structure bounds")
    for x, z in product(range(4, 25), range(3, 14)):
        pos = x, 6, z
        if len(list(volume(pos, blocks[pos]))) != 8:
            raise ValueError(f"Ceiling gap at {pos}")
    for x in range(1, 28):
        roof = {cell for pos, state in blocks.items() if pos[0] == x and pos[1] >= 6
                and state.startswith(("minecraft:deepslate_tile", "minecraft:polished_blackstone_brick"))
                for cell in volume(pos, state)}
        for z in range(2, 31):
            if not any((2 * x, y, z) in roof and (2 * x, y, z + 1) in roof for y in range(12, 20)):
                raise ValueError(f"Roof gap at X={x}, Z={z / 2}")
    for x in (5, 10, 18, 23):
        if blocks[x, 4, 16] != POST or blocks[x, 5, 16] != TILE:
            raise ValueError(f"Porch post at X={x} has no full seat")
    clearance = list(product(range(13, 16), range(2, 5), range(12, 18)))
    clearance += list(product(range(13, 16), range(1, 4), range(18, 23)))
    clearance += list(product((8, 20), range(2, 5), (7, 9, 10)))
    if any(pos in blocks for pos in clearance):
        raise ValueError("Walkway from the courtyard to the hall or private rooms is blocked")

    lights = {pos: 15 for pos, spec in blocks.items() if spec in (HANGING, STANDING)}
    for x, y, z in lights:
        offset = 1 if blocks[x, y, z] == HANGING else -1
        support = x, y + offset, z
        if len(list(volume(support, blocks[support]))) != 8:
            raise ValueError(f"Unsupported lantern at {(x, y, z)}")
    queue = deque(lights)
    while queue:
        x, y, z = queue.popleft()
        value = lights[x, y, z] - 1
        for dx, dy, dz in ((1,0,0), (-1,0,0), (0,1,0), (0,-1,0), (0,0,1), (0,0,-1)):
            pos = x + dx, y + dy, z + dz
            if pos not in blocks and value > lights.get(pos, 0):
                lights[pos] = value
                queue.append(pos)
    rooms = {"bedroom": (range(4, 14), range(3, 8)), "study": (range(15, 25), range(3, 8)),
             "hall": (range(4, 25), range(9, 14))}
    levels = {}
    for label, (xs, zs) in rooms.items():
        walking = [(x, z) for x, z in product(xs, zs) if (x, 2, z) not in blocks and (x, 3, z) not in blocks]
        levels[label] = {height: min(lights.get((x, y, z), 0) for x, z in walking)
                         for height, y in (("feet", 2), ("eyes", 3))}
        if min(levels[label].values()) < 8:
            raise ValueError(f"Insufficient nighttime light: {label} {levels[label]}")
    return levels


def export():
    blocks = build()
    minima = audit(blocks)
    data = structure_file(blocks, SIZE)
    verify_structure(data, blocks, SIZE)
    out = Path(__file__).parent / "dist-east-mayor-home"
    out.mkdir(exist_ok=True)
    (out / f"{NAME}.nbt").write_bytes(data)
    pack = out / f"{NAME}-datapack.zip"
    x, y, z = ORIGIN
    guards = " ".join(f"if block {x + dx} {y} {z + dz} minecraft:grass_block "
                      f"if block {x + dx} {y + 1} {z + dz} minecraft:air" for dx, dz in ((3, 2), (25, 16), (14, 20)))
    write_pack(pack, data, NAME, "Ping'an East Mayor's Residence", functions={f"place_{NAME}": [
        f"execute in minecraft:overworld {guards} run place template jianghu_builds:{NAME} {x} {y} {z}",
    ]})
    render_review(out, blocks, heading="PING'AN EAST  /  MAYOR'S RESIDENCE", plan_height=3, modded=True)
    manifest = {"structure": NAME, "size": SIZE, "block_states": len(blocks), "review_origin": ORIGIN,
                "anchors": ANCHORS, "no_skylight_minima": minima, "structure_sha256": sha256(data).hexdigest(),
                "pack_sha256": sha256(pack.read_bytes()).hexdigest()}
    (out / f"{NAME}.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(manifest))


if __name__ == "__main__":
    export()
