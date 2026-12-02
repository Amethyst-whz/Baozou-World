"""Swap only the original bridge cells on both west-district crossings."""
from west_bridge import replacements


def commands():
    result = []
    for (x,y,z), stone in replacements().items():
        previous = ("spruce_slab[type=bottom,waterlogged=false]"
                    if y == -60 and 203 <= x <= 209 and 97 <= z <= 100 else "air")
        if stone == "air":
            wood = "air"
        elif stone == "stone_brick_wall":
            wood = "spruce_fence"
        elif stone.startswith("stone_brick_slab"):
            wood = "spruce_slab[type=bottom,waterlogged=false]"
        elif z in (36,40,97,100):
            wood = "stripped_spruce_log[axis=x]"
        else:
            wood = "spruce_planks"
        for expected in dict.fromkeys((previous, stone)):
            if expected != wood:
                result.append(f"execute if block {x} {y} {z} minecraft:{expected} run setblock {x} {y} {z} minecraft:{wood}")
    return result
