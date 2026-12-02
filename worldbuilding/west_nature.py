"""Grow vanilla trees on clear plots and populate the existing map 1003."""
from random import Random
from uuid import NAMESPACE_URL, uuid5
from struct import unpack


def commands():
    result = []
    # Compare each crown envelope with the empty sky directly above the same plot.
    # Skip a site if the owner has built there since the Anvil survey.
    for x,z,wood in ((163,10,"cherry"),(197,6,"oak"),(187,96,"birch")):
        p = f"{x} -60 {z}"
        check = (f"execute if block {x} -61 {z} minecraft:grass_block "
                 f"if blocks {x-5} 260 {z-5} {x+5} 273 {z+5} "
                 f"{x-5} -60 {z-5} all run ")
        result.append(check + f"setblock {p} minecraft:{wood}_sapling[stage=1]")
        # A configured feature uses vanilla's random trunk and foliage placers.
        # If immediate growth fails, the stage-1 sapling can grow normally.
        result.append(f"execute if block {p} minecraft:{wood}_sapling[stage=1] "
                      f"run place feature minecraft:{wood} {p}")

    rng = Random(1003)
    roaming = rng.sample([(191,32),(193,32),(190,32),(185,32),(187,32)], 2)
    animals = [("cow","tailor_cow",166,12),("sheep","east_sheep",213,8),
               ("chicken","coop_1",156,77),("chicken","coop_2",155,79),
               ("chicken","lane_chicken",*roaming[0]),("wolf","lane_dog",*roaming[1])]
    for kind,role,x,z in animals:
        tag="pingan_west_"+role
        uuid=unpack(">4i",uuid5(NAMESPACE_URL,"jianghu_builds/"+tag).bytes)
        nbt='{UUID:[I;'+','.join(map(str,uuid))+'],PersistenceRequired:1b,Tags:["'+tag+'"]}'
        result.append(f"execute unless entity @e[tag={tag},limit=1] "
                      f"if block {x} -61 {z} minecraft:grass_block "
                      f"if block {x} -60 {z} minecraft:air if block {x} -59 {z} minecraft:air "
                      f"run summon minecraft:{kind} {x+.5} -60 {z+.5} {nbt}")
    result.append("execute if entity @s[type=minecraft:player] as @e[type=minecraft:wolf,tag=pingan_west_lane_dog,limit=1] run data modify entity @s Owner set from entity @p UUID")
    return result


