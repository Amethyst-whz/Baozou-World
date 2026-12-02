"""Map 1003 at village scale. The road leaves the east edge for central Ping'an."""
import math
from random import Random

ORIGINS = {
    "pingan_tailor": (26, 3, 16),
    "pingan_tofu_shop": (57, 3, 11),
    "pingan_player_home": (45, 3, 64),
    "pingan_granny_home": (13, 3, 69),
}


def build_terrain():
    cells = {}
    def put(x, y, z, block):
        cells[x,y,z] = "minecraft:" + block

    def river_x(z):
        return round(76 + 2 * math.sin(z / 7))

    for x in range(96):
        for z in range(112):
            river = (10 <= x <= river_x(z) and abs(z- round(53 + 1.5*math.sin(x/8))) <= 1
                     or 53 <= z <= 95 and abs(x-river_x(z)) <= 1)
            path = (36 <= z <= 40 or 34 <= x <= 38 and 29 <= z <= 36
                    or 67 <= x <= 71 and 23 <= z <= 36
                    or 18 <= x <= 22 and 89 <= z <= 99
                    or 50 <= x <= 54 and 77 <= z <= 99
                    or 19 <= x <= 87 and 97 <= z <= 100
                    or 85 <= x <= 88 and 39 <= z <= 99)
            put(x,1,z,"gravel" if river else "dirt")
            put(x,2,z,"water[level=0]" if river else "dirt_path" if path else "grass_block[snowy=false]")
    # A shallow bend takes the eastern channel under the south lane.
    for z in range(93,105):
        for x in range(river_x(95)-1,river_x(95)+2):
            put(x,1,z,"gravel")
            put(x,2,z,"water[level=0]")
    for x in range(river_x(95)-3,river_x(95)+4):
        for z in range(97,101):
            put(x,3,z,"spruce_slab[type=bottom,waterlogged=false]")
    for x in range(96):
        for z in (0,111):
            for y in (3,4,5):
                put(x,y,z,"stone_bricks")
            put(x,6,z,"deepslate_tile_slab[type=bottom,waterlogged=false]")
    for z in range(1,111):
        if 35<=z<=41:
            continue
        for y in (3,4,5):
            put(0,y,z,"stone_bricks")
        put(0,6,z,"deepslate_tile_slab[type=bottom,waterlogged=false]")
    # Village well with a hollow water-filled shaft and stone coping.
    for x in range(43,46):
        for z in range(45,48):
            put(x,2,z,"water[level=0]" if (x,z)==(44,46) else "cobblestone")
            if (x,z)!=(44,46):
                put(x,3,z,"andesite_slab[type=bottom,waterlogged=false]")
    rng=Random(1003)
    for i,(cx,cz) in enumerate(((10,8),(22,12),(52,9),(84,12),(13,27),(6,49),(27,47),(59,46),(72,59),(34,60),(9,82),(66,89),(36,104),(86,105))):
        wood="oak" if i%4==0 else "cherry"
        for y in range(3,8):
            put(cx,y,cz,wood+"_log[axis=y]")
        for y,r in ((6,2),(7,3),(8,2),(9,1)):
            for dx in range(-r,r+1):
                for dz in range(-r,r+1):
                    if dx*dx+dz*dz<=r*r+1 and (dx or dz or y>=8) and rng.random()>.09:
                        put(cx+dx,y,cz+dz,wood+"_leaves[persistent=true,distance=1,waterlogged=false]")
    return cells
