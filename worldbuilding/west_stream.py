"""East watercourse of map 1003. Coordinates are absolute in the test plot."""
import math


def layout():
    """Build a spring pool and the stream's eastward turn below the main road."""
    creek = set()
    for z in range(7, 56):
        center = 226 if 33 <= z <= 43 else round(227 + math.sin(z / 5))
        radius = 2 if 32 <= z <= 44 else 1
        creek.update((x, z) for x in range(center-radius, center+radius+1))
    for x in range(226, 236):
        creek.update((x, z) for z in range(53, 56))
    for cx, cz in ((227, 7), (235, 54)):
        creek.update((cx+dx, cz+dz) for dx in range(-3,4) for dz in range(-2,3)
                     if dx*dx/9 + dz*dz/4 <= 1)
    path = {(x,z) for x in range(224,239) for z in range(36,41)} - creek
    return creek, path


def commands():
    creek, path = layout()
    result = []
    for positions, target in ((creek, "water[level=0]"), (path, "dirt_path")):
        for x,z in sorted(positions):
            result.append(f"execute if block {x} -61 {z} minecraft:grass_block "
                          f"if block {x} -60 {z} minecraft:air "
                          f"if block {x} -62 {z} minecraft:dirt "
                          f"run setblock {x} -61 {z} minecraft:{target}")
    return result
