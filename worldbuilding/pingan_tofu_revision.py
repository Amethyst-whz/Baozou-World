"""Revise the captured player build; keep furniture and frame payloads verbatim."""

from pathlib import Path

import nbtlib

from pingan_tofu_plaque import apply_rock_plaque


SOURCE = Path(__file__).parent / "sources/pingan_tofu_shop_player_edits.nbt"
MILL = (3, 0, 11)


def build_revised_shop():
    root = nbtlib.load(SOURCE)
    palette = []
    for state in root["palette"]:
        spec = str(state["Name"])
        properties = state.get("Properties", {})
        if properties:
            spec += "[" + ",".join(f"{k}={v}" for k, v in sorted(properties.items())) + "]"
        palette.append(spec)
    blocks = {tuple(row["pos"]): palette[row["state"]] for row in root["blocks"]}
    block_entities = {tuple(row["pos"]): row["nbt"] for row in root["blocks"] if "nbt" in row}
    entities = list(root["entities"])

    # Only replace the seven cells of the prototype mill. Its pavilion is hand-edited.
    for pos in (MILL, (2, 0, 11), (4, 0, 11), (3, 0, 10), (3, 0, 12),
                (3, 1, 11), (4, 1, 11)):
        del blocks[pos]
    blocks[MILL] = "baozou_world:stone_mill"
    entities.extend(apply_rock_plaque(blocks, block_entities))
    return blocks, block_entities, entities
