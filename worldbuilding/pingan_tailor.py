"""Ping'an tailor, facing the southern approach on map 1003."""
import json
from nbtlib import Byte, Compound, Double, Float, Int, List, String

from pingan_wardrobe import wardrobe_blocks

ANCHORS = {"entrance": (10, 1, 12), "road": (10, 0, 16), "cutting_table": (11, 1, 8),
           "garments": (13, 1, 4), "cloth_sign": (18, 3, 12)}


def display(pos, payload):
    return Compound({"pos": List[Double](pos), "blockPos": List[Int](int(v) for v in pos),
                     "nbt": Compound(payload)})


def build_tailor():
    blocks = {}
    entities = []

    def put(x, y, z, name):
        blocks[x, y, z] = "minecraft:" + name

    for x in range(4, 17):
        for z in range(2, 13):
            rim = x in (4, 16) or z in (2, 12)
            put(x, 0, z, "andesite" if rim else "spruce_planks")
            if rim:
                for y in range(1, 5):
                    if x in (4, 8, 12, 16) and z in (2, 12):
                        spec = "stripped_dark_oak_log[axis=y]"
                    elif y == 4:
                        spec = "stripped_spruce_log[axis=" + ("x]" if z in (2, 12) else "z]")
                    elif y == 2 and (z in (2, 12) and x in (6, 7, 13, 14)):
                        spec = "spruce_fence[east=true,west=true,north=false,south=false,waterlogged=false]"
                    else:
                        spec = "white_terracotta"
                    put(x, y, z, spec)
    for x in (9, 10, 11):
        for y in range(1, 4):
            del blocks[x, y, 12]
        put(x, 0, 13, "andesite_slab[type=bottom,waterlogged=false]")
    for z in range(1, 14):
        rise = (6-abs(z-7))//2
        y = 5 + rise
        for x in range(3,18):
            cloth = 9 <= x <= 11 and z >= 8
            tile = "deepslate_tiles" if (z-1)%2 or z==7 else "deepslate_tile_slab[type=top,waterlogged=false]"
            put(x,y,z,"red_wool" if cloth else tile)
            if z in (2, 4, 10, 12) and not cloth:
                put(x,y+1,z,"deepslate_tile_slab[type=bottom,waterlogged=false]")
        if z in range(2,13):
            for x in (4,16):
                for h in range(5,y):
                    put(x,h,z,"spruce_planks")
        if z in (1,13):
            for x in (3,17):
                put(x,6,z,"deepslate_tile_slab[type=bottom,waterlogged=false]")
    # Low cloth veranda with an unsupported centre for entering the shop.
    for x in range(8,13):
        put(x,4,13,"red_wool")
        put(x,4,14,"red_carpet")
        half = "double" if x in (8,12) else "top"
        put(x,3,14,f"spruce_slab[type={half},waterlogged=false]")
    for x in (8,12):
        for y in range(3):
            put(x,y,14,"spruce_fence")
    for z in range(6,11):
        for x in range(1,5):
            put(x,3 if x<=2 else 4,z,"cyan_wool")
    for z in (6,10):
        for y in range(3):
            put(1,y,z,"spruce_fence")
    # A pale cloth sign hung beyond the eastern eave.
    for y in range(6):
        put(17,y,12,"stripped_spruce_log[axis=y]")
    for x in (17,18,19):
        put(x,6,12,"stripped_spruce_log[axis=x]")
    for x in (18,19):
        for y in (3,4,5):
            put(x,y,12,"white_wool")
    entities.append(display((19.,3.45,13.017),{
        "id":String("minecraft:text_display"), "text":String(json.dumps({"text":"衣","bold":True,"color":"dark_red","font":"minecraft:uniform"},ensure_ascii=False)),
        "billboard":String("fixed"), "background":Int(0), "Rotation":List[Float]([0,0]),
        "transformation":Compound({"translation":List[Float]([0,0,0]),"scale":List[Float]([7,7,1]),
                                  "left_rotation":List[Float]([0,0,0,1]),"right_rotation":List[Float]([0,0,0,1])})}))
    blocks.update(wardrobe_blocks((5,1,3), wood="spruce", front="east"))
    for x in range(8,16):
        put(x,1,8,"dark_oak_planks")
    for z in (3,4,5):
        put(8,1,z,"spruce_planks")
    put(8,2,4,"red_carpet")
    put(8,2,3,"yellow_carpet")
    put(9,1,3,"loom[facing=south]")
    for x,color in ((11,0xc49b3f),(13,0xb4dce3),(15,0xe1a0c0)):
        tunic=Compound({"id":String("minecraft:leather_chestplate"),"count":Int(1),
                        "components":Compound({"minecraft:dyed_color":Compound({"rgb":Int(color)})})})
        entities.append(display((x+.5,1.,3.8),{"id":String("minecraft:armor_stand"),"Rotation":List[Float]([0,0]),
            "ShowArms":Byte(1),"NoGravity":Byte(1),"ArmorItems":List[Compound]([Compound(),Compound(),tunic,Compound()])}))
    for x,item in ((10,"shears"),(14,"string")):
        entities.append(display((x+.5,2.03125,8.5),{"id":String("minecraft:item_frame"),"Facing":Byte(1),
            "TileX":Int(x),"TileY":Int(2),"TileZ":Int(8),"Fixed":Byte(1),"Invisible":Byte(1),
            "Item":Compound({"id":String("minecraft:"+item),"count":Int(1)})}))
    return blocks, {}, entities
