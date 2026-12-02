"""Draw a block-model review sheet and a floor plan with north at the top."""

import hashlib
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


BASE = {
    "brick": (105, 104, 91),
    "andesite": (125, 123, 114),
    "cobblestone": (109, 112, 106),
    "stone": (143, 139, 124),
    "tuff": (92, 106, 96),
    "deepslate": (66, 75, 70),
    "prismarine": (63, 91, 76),
    "terracotta": (205, 184, 148),
    "calcite": (213, 202, 175),
    "mushroom": (185, 165, 125),
    "sandstone": (195, 172, 133),
    "dark_oak": (79, 53, 36),
    "spruce": (117, 79, 44),
    "oak": (154, 114, 62),
    "barrel": (134, 88, 47),
    "lantern": (222, 155, 62),
    "bookshelf": (150, 101, 53),
    "hay": (190, 149, 62),
    "bamboo_mosaic": (190, 156, 77),
    "red_bed": (136, 65, 55),
    "brown_bed": (114, 65, 44),
    "arrival_terminal": (68, 98, 91),
    "red_wall_banner": (142, 49, 42),
    "potted_oxeye_daisy": (144, 127, 83),
    "chest": (154, 112, 65),
    "wool": (145, 64, 51),
    "carpet": (145, 64, 51),
    "brown_carpet": (127, 86, 59),
    "light_gray_carpet": (181, 177, 160),
    "green_carpet": (104, 115, 64),
    "white_carpet": (223, 212, 184),
    "glass": (157, 176, 164),
    "gravel": (153, 142, 121),
    "dirt": (151, 126, 86),
    "flower_pot": (159, 88, 52),
}


def material(spec):
    return spec.split("[", 1)[0].split(":", 1)[1]


def color(spec):
    name = material(spec)
    for token in sorted(BASE, key=len, reverse=True):
        if token in name:
            rgb = BASE[token]
            break
    else:
        rgb = (143, 125, 89)
    if "log" in name and "stripped" not in name:
        rgb = tuple(round(channel * 0.76) for channel in rgb)
    return rgb


def volume(position, spec):
    name = material(spec)
    properties = dict(pair.split("=") for pair in spec.split("[", 1)[-1].rstrip("]").split(",") if "=" in pair)
    facing = properties.get("facing")
    for u in range(2):
        for v in range(2):
            for w in range(2):
                if name.endswith("_slab") and properties.get("type") != "double":
                    if v != int(properties.get("type") == "top"):
                        continue
                if name.endswith("_stairs") and v != int(properties.get("half") == "top"):
                    side = {"east": u == 1, "west": u == 0, "south": w == 1, "north": w == 0}
                    if not side[facing]:
                        continue
                if name.endswith("_carpet") and v:
                    continue
                yield (2 * position[0] + u, 2 * position[1] + v, 2 * position[2] + w)


def isometric(blocks, scale, rear=False):
    cells = {}
    width = max(x for x, _, _ in blocks) + 1
    depth = max(z for _, _, z in blocks) + 1
    for position, spec in blocks.items():
        x, y, z = position
        noise = hashlib.blake2s(bytes(position), digest_size=1).digest()[0] % 13 - 6
        rgb = tuple(max(0, min(255, n + noise)) for n in color(spec))
        for a, b, c in volume((x, y, z), spec):
            key = (2 * width - 1 - a, b, 2 * depth - 1 - c) if rear else (a, b, c)
            cells[key] = rgb

    def project(x, y, z):
        return (x - z) * scale, round((x + z) * scale * 0.32 - y * scale * 0.98)

    points = [project(x + dx, y + dy, z + dz) for x, y, z in cells for dx, dy, dz in ((0, 0, 0), (1, 1, 1), (0, 0, 1), (1, 0, 0), (0, 1, 0))]
    left, top = min(x for x, _ in points), min(y for _, y in points)
    right, bottom = max(x for x, _ in points), max(y for _, y in points)
    image = Image.new("RGB", (right - left + 41, bottom - top + 41), "#ece5d7")
    draw = ImageDraw.Draw(image)
    faces = (
        ((1, 0, 0), ((1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)), 0.72),
        ((0, 0, 1), ((0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)), 0.88),
        ((0, 1, 0), ((0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)), 1.06),
    )
    for (x, y, z), rgb in sorted(cells.items(), key=lambda row: (sum(row[0]), row[0][1])):
        for (dx, dy, dz), offsets, light in faces:
            if (x + dx, y + dy, z + dz) in cells:
                continue
            polygon = [project(x + a, y + b, z + c) for a, b, c in offsets]
            draw.polygon([(a - left + 20, b - top + 20) for a, b in polygon],
                         fill=tuple(round(min(255, n * light)) for n in rgb))
    return image


def plan(blocks, grid, plan_height):
    width = max(x for x, _, _ in blocks) + 1
    depth = max(z for _, _, z in blocks) + 1
    image = Image.new("RGB", (width * grid + 38, depth * grid + 38), "#ece5d7")
    draw = ImageDraw.Draw(image)
    low = sorted(((x, y, z, spec) for (x, y, z), spec in blocks.items() if y <= plan_height), key=lambda cell: cell[1])
    for x, y, z, spec in low:
        x0, z0 = x * grid + 19, z * grid + 19
        rgb = color(spec)
        if y >= 2 and material(spec) == "spruce_planks":
            rgb = (167, 123, 75)
        draw.rectangle((x0, z0, x0 + grid - 1, z0 + grid - 1), fill=rgb)
        line = tuple(int(channel * 0.91) for channel in rgb)
        draw.line((x0, z0, x0 + grid - 1, z0), fill=line)
        draw.line((x0, z0, x0, z0 + grid - 1), fill=line)
    return image


def render_review(output, blocks, heading="PING'AN GENERAL STORE", plan_height=3, modded=False):
    title = ImageFont.load_default(size=27)
    caption = ImageFont.load_default(size=15)
    front = isometric(blocks, 10)
    rear = isometric(blocks, 6, rear=True)
    interior = plan(blocks, 12, plan_height)
    gap, header = 25, 101
    right = max(rear.width, interior.width)
    image = Image.new("RGB", (front.width + right + gap * 3, header + max(front.height + 30, rear.height + interior.height + 63) + gap), "#f7f2e8")
    draw = ImageDraw.Draw(image)
    draw.text((gap, 27), heading, fill="#2d382c", font=title)
    edition = "BAOZOU WORLD" if modded else "VANILLA BLOCK MODEL"
    draw.text((gap, 63), f"LEVEL 2  /  {edition}  /  JAVA 1.21.1", fill="#575346", font=caption)
    right_x = gap * 2 + front.width
    for x, y, detail, label in (
        (gap, header, front, "SOUTH / STREET"),
        (right_x, header, rear, "NORTH / REAR"),
        (right_x, header + rear.height + 31, interior, "FLOOR PLAN / NORTH UP"),
    ):
        draw.text((x, y), label, fill="#575346", font=caption)
        image.paste(detail, (x, y + 24))
    image.save(Path(output) / "review.png")
