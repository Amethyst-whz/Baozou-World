"""Southern lane crossing. The heights are in half-blocks above the bank.

The elevated centre span was informed by the online Stone Bridge layer guide:
https://mineblueprints.com/builds/stone-bridge/
The side profile also references the CC0 Anji bridge model:
https://commons.wikimedia.org/wiki/File:趙州橋模型.jpg
Original site-specific block layout; no third-party schematic or image is bundled.
"""


def _span(cx, first_z, last_z, half_water_width):
    changes = {}
    profile = [1, 2, 3, 4] + [5] * (2 * half_water_width + 1) + [4, 3, 2, 1]
    for x, height in enumerate(profile, start=cx - len(profile) // 2):
        for z in range(first_z, last_z + 1):
            base = -60
            # Fill the shore abutments, then step the soffit upwards over water.
            depth = abs(x - cx)
            underside = 2 if depth <= half_water_width else 1 if depth == half_water_width + 1 else 0
            top = base + (height - 1) // 2
            for y in range(base, top + 1):
                if y < base + underside:
                    block = 'air'
                elif y == top and height % 2:
                    block = 'stone_brick_slab[type=bottom]'
                else:
                    block = 'stone_bricks'
                changes[x,y,z] = block
            if z in (first_z, last_z) and depth <= half_water_width + 3:
                # Full outer edge beneath the parapet, flush at the deck side.
                changes[x,top,z] = 'stone_bricks'
                changes[x,top+1,z] = 'stone_brick_wall'
    return changes


def replacements():
    south = _span(206, 97, 100, 1)
    east = _span(226, 36, 40, 2)
    return {**south, **east}


def commands():
    lines = []
    for (x,y,z),target in replacements().items():
        old = ('spruce_slab[type=bottom,waterlogged=false]'
               if y == -60 and 203 <= x <= 209 else 'air')
        lines.append(f'execute if block {x} {y} {z} minecraft:{old} run setblock {x} {y} {z} minecraft:{target}')
    return lines

