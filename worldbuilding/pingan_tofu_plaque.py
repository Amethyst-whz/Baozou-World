"""Rock garden and south-facing carved inscription for the tofu shop."""

import json
import math

from nbtlib import Byte, Compound, Double, Float, Int, List, String


def _inscription_character(character, row):
    # In Java 1.21.1 uniform's 16px CJK glyph is oversampled 2x. Bold
    # adds 0.5 font pixels. TextDisplayRenderer scales 0.025 blocks/pixel
    # and draws a single line relative to a ten-pixel line box.
    font_scale = 0.025
    scale_x = 2 / (8.5 * font_scale)
    scale_y = 2 / (8 * font_scale)
    pos = (7.0, 6.0 - 2 * row, 14.0 + 1 / 64)
    # The bold run's advance ceil(9.5) = 10; its 8.5 pixel face spans
    # [-4, 4.5]. Centre it and leave a 3/8-block stone margin at the foot.
    transform = Compound({
        "translation": List[Float]([-0.25 * font_scale * scale_x, -0.125, 0]),
        "left_rotation": List[Float]([0, 0, 0, 1]),
        "scale": List[Float]([scale_x, scale_y, 1]),
        "right_rotation": List[Float]([0, 0, 0, 1]),
    })
    component = {"text": character, "font": "minecraft:uniform", "color": "white", "bold": True}
    data = Compound({
        "id": String("minecraft:text_display"),
        "Pos": List[Double](pos),
        "Rotation": List[Float]([0, 0]),
        "billboard": String("fixed"),
        "transformation": transform,
        "text": String(json.dumps(component, ensure_ascii=False, separators=(",", ":"))),
        "alignment": String("center"),
        "line_width": Int(32),
        "background": Int(0),
        "default_background": Byte(0),
        "shadow": Byte(0),
        "see_through": Byte(0),
        "text_opacity": Byte(-1),
        "Tags": List[String](["pingan_tofu_inscription"]),
    })
    return Compound({"pos": List[Double](pos), "blockPos": List[Int](map(math.floor, pos)), "nbt": data})


def apply_rock_plaque(blocks, block_entities):
    """Modify local block/state mappings and return four structure entity records."""
    blocks[6, 1, 8] = "minecraft:air"
    block_entities.pop((6, 1, 8), None)
    for y in range(3):
        blocks[6, y, 7] = "minecraft:air"

    # Heights of weathered rock columns, north to south. The half-height
    # crest and some smaller shoulders break the stair-step silhouette.
    rows = (
        (0, 1, 1, 2, 1),
        (1, 2, 3, 4, 2),
        (2, 3, 5, 4, 3),
        (1, 2, 4, 3, 2),
        (0, 1, 2, 2, 1),
    )
    for z, row in enumerate(rows, start=3):
        for x, height in enumerate(row, start=2):
            for y in range(height):
                stone = "tuff" if (x + z + y // 2) % 3 else "andesite"
                blocks[x, y, z] = f"minecraft:{stone}"
            if height and (x, z) in {(4, 5), (5, 4), (3, 6), (2, 5)}:
                blocks[x, height, z] = "minecraft:tuff_slab[type=bottom,waterlogged=false]"

    # The upright has a continuous flat face behind all four characters.
    # The mill roof blocks a road-side view of lettering on the mountain.
    # Set the tablet at the pavilion's southeast corner, beside the approach.
    for x in (6, 7):
        for y in range(8):
            blocks[x, y, 13] = "minecraft:polished_tuff"
        blocks[x, 8, 13] = "minecraft:polished_tuff_slab[type=bottom,waterlogged=false]"
    return [_inscription_character(character, row) for row, character in enumerate("百年豆腐")]
