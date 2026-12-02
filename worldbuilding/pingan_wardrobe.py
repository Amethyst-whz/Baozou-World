"""Reuse the player's wardrobe in building generators or export a recolored NBT."""

import argparse
from pathlib import Path

import nbtlib


TEMPLATE = Path(__file__).parent / "furniture" / "pingan_wardrobe.nbt"
WOODS = ("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove",
         "cherry", "bamboo", "crimson", "warped")
DIRECTIONS = ("north", "east", "south", "west")


def wardrobe_blocks(origin=(0, 0, 0), *, wood="spruce", front="east"):
    """Return blocks keyed by position; origin is the rotated box's minimum XYZ."""
    if wood not in WOODS or front not in DIRECTIONS:
        raise ValueError(f"Unsupported wardrobe palette or front: {wood}, {front}")
    turns = (DIRECTIONS.index(front) - DIRECTIONS.index("east")) % 4
    template = nbtlib.load(TEMPLATE)
    width, _, depth = map(int, template["size"])
    blocks = {}
    for row in template["blocks"]:
        state = template["palette"][row["state"]]
        name = str(state["Name"]).replace("minecraft:spruce_", f"minecraft:{wood}_")
        props = {key: str(value) for key, value in state["Properties"].items()}
        if "facing" in props:
            props["facing"] = DIRECTIONS[(DIRECTIONS.index(props["facing"]) + turns) % 4]
        x, y, z = map(int, row["pos"])
        w, d = width, depth
        for _ in range(turns):
            x, z = d - 1 - z, x
            w, d = d, w
        position = origin[0] + x, origin[1] + y, origin[2] + z
        blocks[position] = name + "[" + ",".join(f"{k}={v}" for k, v in sorted(props.items())) + "]"
    return blocks


if __name__ == "__main__":
    from generate import structure_file, verify_structure

    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    parser.add_argument("--wood", choices=WOODS, default="spruce")
    parser.add_argument("--front", choices=DIRECTIONS, default="east")
    args = parser.parse_args()
    if args.output.resolve() == TEMPLATE.resolve():
        parser.error("Choose an output separate from the captured wardrobe.")
    blocks = wardrobe_blocks(wood=args.wood, front=args.front)
    size = tuple(max(axis) + 1 for axis in zip(*blocks))
    data = structure_file(blocks, size)
    verify_structure(data, blocks, size)
    args.output.write_bytes(data)
