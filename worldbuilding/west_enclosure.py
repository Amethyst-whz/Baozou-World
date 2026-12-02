"""Close the eastern extension of Ping'an West around the spring and its pool."""

WEST, EAST = 128, 242
NORTH, SOUTH = 0, 111
GATE = range(35, 42)


def commands():
    # Original wall ends at X223 on the north and south. Reuse both ends.
    columns = [(x, z) for z in (NORTH, SOUTH) for x in range(224, EAST + 1)]
    columns.extend((EAST, z) for z in range(NORTH + 1, SOUTH) if z not in GATE)
    lines = []
    for x, z in columns:
        guard = f"execute if block {x} -61 {z} minecraft:grass_block "
        guard += "".join(f"if block {x} {y} {z} minecraft:air " for y in range(-60, -56))
        # The cap goes first. Only place masonry under the matching cap in an empty shaft.
        lines.append(guard + f"run setblock {x} -57 {z} minecraft:deepslate_tile_slab[type=bottom]")
        lines.append(f"execute if block {x} -57 {z} minecraft:deepslate_tile_slab[type=bottom] "
                     f"if block {x} -60 {z} minecraft:air if block {x} -59 {z} minecraft:air "
                     f"if block {x} -58 {z} minecraft:air if block {x} -61 {z} minecraft:grass_block "
                     f"run fill {x} -60 {z} {x} -58 {z} minecraft:stone_bricks")
    # Continue the five-block carriageway through both seven-block openings.
    for x in (*range(125, WEST), *range(239, EAST + 4)):
        for z in range(36, 41):
            lines.append(f"execute if block {x} -61 {z} minecraft:grass_block "
                         f"if block {x} -60 {z} minecraft:air if block {x} -59 {z} minecraft:air "
                         f"run setblock {x} -61 {z} minecraft:dirt_path")
    return lines
