package dev.jianghu;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class StarterVillage extends SavedData {
    private static final int ORIGINAL_GROUND_Y = 63;
    private static final int ORIGINAL_CENTER_X = 96;
    private static final int EAST_ROAD_START = 25;
    private static final int TRAINING_WEST = 29;
    private static final int TRAINING_EAST = 51;
    private static final int TRAINING_EDGE = 8;
    private static final int[][] CANDIDATES = {{96, 0}, {192, 0}, {96, 96}, {0, 0}, {96, -96},
            {288, 0}, {192, 96}, {0, 96}, {192, -96}, {0, -96}};
    private static final Factory<StarterVillage> FACTORY =
            new Factory<>(StarterVillage::new, StarterVillage::load);

    private boolean built;
    private boolean trainingGroundBuilt;
    private boolean martialArenaBuilt;
    private int centerX = ORIGINAL_CENTER_X;
    private int centerZ;
    private int groundY = ORIGINAL_GROUND_Y;

    static BlockPos safeLanding(ServerLevel level) {
        StarterVillage village = getOrBuild(level);
        BlockPos terminal = village.pos(-4, 1, 16);
        BlockPos adjacent = ArrivalTerminal.landingByTerminal(level, terminal);
        if (adjacent != null) {
            return adjacent;
        }
        BlockPos spawn = village.pos(0, 1, 15);
        for (BlockPos landing : new BlockPos[]{spawn, spawn.west(2), spawn.east(2), spawn.south(3), spawn.north(3)}) {
            if (ArrivalTerminal.canLand(level, landing)) {
                return landing;
            }
        }
        return null;
    }

    static BlockPos terminalPosition(ServerLevel level) {
        BlockPos pos = getOrBuild(level).pos(-4, 1, 16);
        return level.getBlockState(pos).is(BaozouWorld.TERMINAL.get()) ? pos : null;
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.serverLevel().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD)) {
            getOrBuild(player.serverLevel());
        }
    }

    private static StarterVillage getOrBuild(ServerLevel level) {
        StarterVillage village = level.getDataStorage().computeIfAbsent(FACTORY, "jianghu_starter_village");
        if (!village.built) {
            village.selectSite(level);
            village.build(level);
            village.built = true;
            village.setDirty();
        }
        if (!village.trainingGroundBuilt && village.buildTrainingGround(level)) {
            village.trainingGroundBuilt = true;
            village.setDirty();
        }
        if (village.trainingGroundBuilt && !village.martialArenaBuilt
                && MartialArena.build(level, village.pos(TRAINING_EAST + 1, 0, 2))) {
            village.martialArenaBuilt = true;
            village.setDirty();
        }
        return village;
    }

    private static StarterVillage load(CompoundTag tag, HolderLookup.Provider registries) {
        StarterVillage village = new StarterVillage();
        village.built = tag.getBoolean("built");
        village.trainingGroundBuilt = tag.getBoolean("trainingGroundBuilt");
        village.martialArenaBuilt = tag.getBoolean("martialArenaBuilt");
        if (tag.contains("groundY")) {
            village.centerX = tag.getInt("centerX");
            village.centerZ = tag.getInt("centerZ");
            village.groundY = tag.getInt("groundY");
        }
        return village;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("built", built);
        tag.putBoolean("trainingGroundBuilt", trainingGroundBuilt);
        tag.putBoolean("martialArenaBuilt", martialArenaBuilt);
        tag.putInt("centerX", centerX);
        tag.putInt("centerZ", centerZ);
        tag.putInt("groundY", groundY);
        return tag;
    }

    private void selectSite(ServerLevel level) {
        int bestScore = Integer.MAX_VALUE;
        for (int[] candidate : CANDIDATES) {
            int[] heights = new int[5];
            int wetSamples = 0;
            int index = 0;
            for (int[] offset : new int[][]{{0, 0}, {-20, -20}, {-20, 20}, {20, -20}, {20, 20}}) {
                BlockPos surface = surfaceAt(level, candidate[0] + offset[0], candidate[1] + offset[1]);
                heights[index++] = surface.getY();
                if (!level.getFluidState(surface).isEmpty()) {
                    wetSamples++;
                }
            }
            Arrays.sort(heights);
            int score = wetSamples * 30 + heights[4] - heights[0];
            if (score < bestScore) {
                bestScore = score;
                centerX = candidate[0];
                centerZ = candidate[1];
                groundY = Math.clamp(heights[2], level.getSeaLevel(), level.getMaxBuildHeight() - 16);
            }
            if (score <= 7) {
                break;
            }
        }
    }

    private static BlockPos surfaceAt(ServerLevel level, int x, int z) {
        level.getChunk(Math.floorDiv(x, 16), Math.floorDiv(z, 16));
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).below();
    }

    private void build(ServerLevel level) {
        for (int chunkX = Math.floorDiv(centerX - 33, 16); chunkX <= Math.floorDiv(centerX + 33, 16); chunkX++) {
            for (int chunkZ = Math.floorDiv(centerZ - 31, 16); chunkZ <= Math.floorDiv(centerZ + 33, 16); chunkZ++) {
                level.getChunk(chunkX, chunkZ);
            }
        }

        gradeSite(level);
        floor(level, -2, 2, -23, 25, Blocks.DIRT_PATH);
        floor(level, -24, 24, -2, 2, Blocks.DIRT_PATH);
        floor(level, -7, 7, -6, 7, Blocks.STONE_BRICKS);
        floor(level, -3, 3, 12, 21, Blocks.COBBLESTONE);
        floor(level, -12, 12, 23, 24, Blocks.DIRT_PATH);

        house(level, -18, -16, 12, 8, Direction.SOUTH);
        house(level, 7, -16, 12, 8, Direction.SOUTH);
        house(level, -17, 7, 10, 7, Direction.EAST);
        house(level, 8, 7, 10, 7, Direction.WEST);

        well(level);
        field(level);
        gate(level);
        put(level, -4, 1, 16, BaozouWorld.TERMINAL.get().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        for (int z : new int[]{-5, 5, 15, 22}) {
            lamp(level, -3, z);
            lamp(level, 3, z);
        }
        for (int z = -14; z <= -9; z++) {
            put(level, -4, 0, z, Blocks.GRAVEL);
            put(level, 4, 0, z, Blocks.GRAVEL);
        }
    }

    private void gradeSite(ServerLevel level) {
        for (int x = -32; x <= 32; x++) {
            for (int z = -30; z <= 32; z++) {
                int fringe = Math.max(Math.abs(x) - 25, Math.max(-23 - z, z - 25));
                if (fringe >= 7) {
                    continue;
                }
                BlockPos column = pos(x, 0, z);
                int surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).getY() - 1;
                int target = fringe <= 0 ? groundY : groundY + (surface - groundY) * fringe / 7;
                for (int y = surface; y > target; y--) {
                    put(level, x, y - groundY, z, Blocks.AIR);
                }
                int fillFrom = Math.max(surface + 1, target - 12);
                for (int y = fillFrom; y < target; y++) {
                    put(level, x, y - groundY, z, Blocks.DIRT);
                }
                if (target != surface || fringe <= 0) {
                    put(level, x, target - groundY, z, Blocks.GRASS_BLOCK);
                }
            }
        }
    }

    private boolean buildTrainingGround(ServerLevel level) {
        for (int x = EAST_ROAD_START; x <= TRAINING_EAST; x++) {
            int edge = trainingEdge(x);
            for (int z = -edge; z <= edge; z++) {
                BlockPos column = pos(x, 0, z);
                int surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).getY() - groundY - 1;
                for (int y = 0; y <= Math.max(8, surface); y++) {
                    BlockState state = level.getBlockState(pos(x, y, z));
                    if (!isNaturalGround(state)) {
                        return false;
                    }
                }
            }
        }

        for (int x = EAST_ROAD_START; x <= TRAINING_EAST; x++) {
            int edge = trainingEdge(x);
            for (int z = -edge; z <= edge; z++) {
                BlockPos column = pos(x, 0, z);
                int surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).getY() - groundY - 1;
                for (int y = Math.max(8, surface); y > 0; y--) {
                    if (!level.isEmptyBlock(pos(x, y, z))) {
                        put(level, x, y, z, Blocks.AIR);
                    }
                }
                // Use footings following the slope where the courtyard extends beyond the original village pad.
                for (int y = Math.max(surface + 1, -12); y < 0; y++) {
                    put(level, x, y, z, Blocks.COBBLESTONE);
                }
                put(level, x, 0, z, x < TRAINING_WEST ? Blocks.DIRT_PATH : Blocks.PACKED_MUD);
            }
        }

        for (int x = TRAINING_WEST; x <= TRAINING_EAST; x++) {
            for (int z = -TRAINING_EDGE; z <= TRAINING_EDGE; z++) {
                if (Math.abs(z) == TRAINING_EDGE || x == TRAINING_EAST || (x == TRAINING_WEST && Math.abs(z) >= 2)) {
                    put(level, x, 0, z, Blocks.STONE_BRICKS);
                    put(level, x, 1, z, Blocks.SPRUCE_PLANKS);
                }
            }
        }
        for (int z : new int[]{-2, 2}) {
            lamp(level, TRAINING_WEST, z);
        }
        BlockPos signPos = pos(TRAINING_WEST - 1, 2, -2);
        put(level, TRAINING_WEST - 1, 2, -2, Blocks.SPRUCE_WALL_SIGN.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        if (level.getBlockEntity(signPos) instanceof SignBlockEntity sign) {
            sign.updateText(lines -> lines.setMessage(1, Component.translatable("structure.baozou_world.training_ground")), true);
        }

        floor(level, 34, 44, -4, 4, Blocks.SMOOTH_STONE);
        floor(level, 35, 43, -3, 3, Blocks.MUD_BRICKS);
        for (int z : new int[]{-4, 0, 4}) {
            put(level, 48, 1, z, Blocks.HAY_BLOCK);
            put(level, 48, 2, z, Blocks.TARGET);
        }
        for (int x : new int[]{33, 39, 45}) {
            lamp(level, x, 7);
        }

        floor(level, 34, 44, -7, -5, Blocks.SPRUCE_PLANKS);
        for (int x : new int[]{34, 44}) {
            for (int z : new int[]{-7, -5}) {
                for (int y = 1; y <= 3; y++) {
                    put(level, x, y, z, Blocks.STRIPPED_SPRUCE_LOG);
                }
            }
        }
        roof(level, 33, 45, -8, -4, 4);
        put(level, 37, 1, -7, Blocks.CRAFTING_TABLE);
        put(level, 38, 1, -7, Blocks.SMITHING_TABLE);
        put(level, 39, 1, -7, Blocks.BLAST_FURNACE.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        put(level, 42, 1, -7, Blocks.GRINDSTONE.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        return true;
    }

    private static int trainingEdge(int x) {
        if (x >= TRAINING_WEST) {
            return TRAINING_EDGE;
        }
        return x == TRAINING_WEST - 1 ? 2 : 1;
    }

    static boolean isNaturalGround(BlockState state) {
        return state.isAir() || state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.WATER)
                || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN) || state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.SANDSTONE) || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.DEAD_BUSH) || state.is(Blocks.VINE)
                || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS);
    }

    private void house(ServerLevel level, int x, int z, int width, int depth, Direction doorSide) {
        int east = x + width - 1;
        int south = z + depth - 1;
        floor(level, x, east, z, south, Blocks.SPRUCE_PLANKS);
        BlockPos opening = switch (doorSide) {
            case SOUTH -> new BlockPos(x + width / 2, 0, south);
            case EAST -> new BlockPos(east, 0, z + depth / 2);
            default -> new BlockPos(x, 0, z + depth / 2);
        };
        for (int i = x; i <= east; i++) {
            for (int j = z; j <= south; j++) {
                boolean edgeX = i == x || i == east;
                boolean edgeZ = j == z || j == south;
                if (!edgeX && !edgeZ) {
                    continue;
                }
                for (int y = 1; y <= 4; y++) {
                    if (i == opening.getX() && j == opening.getZ() && y <= 2) {
                        put(level, i, y, j, Blocks.AIR);
                    } else if (edgeX && edgeZ || y == 1 || y == 4) {
                        put(level, i, y, j, Blocks.STRIPPED_SPRUCE_LOG);
                    } else if (y == 3 && (edgeX ? (j - z) % 3 == 2 : (i - x) % 3 == 2)) {
                        put(level, i, y, j, Blocks.GLASS);
                    } else {
                        put(level, i, y, j, Blocks.WHITE_TERRACOTTA);
                    }
                }
            }
        }
        roof(level, x - 1, east + 1, z - 1, south + 1, 5);
        put(level, x + 1, 1, z + 1, Blocks.CRAFTING_TABLE);
        put(level, east - 1, 1, south - 1, Blocks.BARREL);
        put(level, x + 2, 1, z + 1, Blocks.LANTERN);
        put(level, opening.getX() + doorSide.getStepX(), 0, opening.getZ() + doorSide.getStepZ(), Blocks.COBBLESTONE);
    }

    private void roof(ServerLevel level, int west, int east, int north, int south, int firstY) {
        while (north < south) {
            for (int x = west; x <= east; x++) {
                put(level, x, firstY, north, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
                put(level, x, firstY, south, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                if (x == west || x == east) {
                    for (int z = north + 1; z < south; z++) {
                        put(level, x, firstY, z, Blocks.DARK_OAK_PLANKS);
                    }
                }
            }
            north++;
            south--;
            firstY++;
        }
        if (north == south) {
            for (int x = west; x <= east; x++) {
                put(level, x, firstY, north, Blocks.DARK_OAK_PLANKS);
            }
        }
    }

    private void well(ServerLevel level) {
        floor(level, -1, 1, -1, 1, Blocks.MOSSY_STONE_BRICKS);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                put(level, x, 1, z, x == 0 && z == 0 ? Blocks.WATER : Blocks.MOSSY_STONE_BRICKS);
                put(level, x, 4, z, Blocks.DARK_OAK_PLANKS);
            }
        }
        for (int x : new int[]{-1, 1}) {
            for (int z : new int[]{-1, 1}) {
                put(level, x, 2, z, Blocks.STRIPPED_SPRUCE_LOG);
                put(level, x, 3, z, Blocks.STRIPPED_SPRUCE_LOG);
            }
        }
    }

    private void field(ServerLevel level) {
        floor(level, 11, 21, 17, 23, Blocks.DIRT_PATH);
        for (int x = 12; x <= 20; x++) {
            for (int z = 18; z <= 22; z++) {
                if (x == 16) {
                    put(level, x, 0, z, Blocks.WATER);
                } else {
                    put(level, x, 0, z, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
                    put(level, x, 1, z, Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7,
                            Math.floorMod(x + z, 4) + 3));
                }
            }
        }
    }

    private void gate(ServerLevel level) {
        for (int x : new int[]{-5, 5}) {
            for (int y = 1; y <= 5; y++) {
                put(level, x, y, 23, y == 1 ? Blocks.STONE_BRICKS : Blocks.STRIPPED_SPRUCE_LOG);
            }
        }
        for (int x = -6; x <= 6; x++) {
            put(level, x, 5, 23, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        }
        roof(level, -7, 7, 21, 25, 6);
    }

    private void lamp(ServerLevel level, int x, int z) {
        put(level, x, 1, z, Blocks.STRIPPED_SPRUCE_LOG);
        put(level, x, 2, z, Blocks.STRIPPED_SPRUCE_LOG);
        put(level, x, 3, z, Blocks.LANTERN);
    }

    private void floor(ServerLevel level, int west, int east, int north, int south, Block material) {
        for (int x = west; x <= east; x++) {
            for (int z = north; z <= south; z++) {
                put(level, x, 0, z, material);
            }
        }
    }

    private BlockPos pos(int x, int y, int z) {
        return new BlockPos(centerX + x, groundY + y, centerZ + z);
    }

    private void put(ServerLevel level, int x, int y, int z, Block block) {
        put(level, x, y, z, block.defaultBlockState());
    }

    private void put(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(pos(x, y, z), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
}
