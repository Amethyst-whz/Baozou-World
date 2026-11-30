package dev.jianghu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;

final class MartialArena {
    private static final int EAST_EDGE = 29;
    private static final int SIDE_EDGE = 12;
    private static final int ROOF_TOP = 14;
    private static final int STAGE_Y = 3;

    private final ServerLevel level;
    private final BlockPos origin;

    private MartialArena(ServerLevel level, BlockPos origin) {
        this.level = level;
        this.origin = origin;
    }

    static boolean build(ServerLevel level, BlockPos origin) {
        MartialArena arena = new MartialArena(level, origin);
        if (origin.getY() + ROOF_TOP >= level.getMaxBuildHeight() || !arena.canBuild()) {
            return false;
        }
        arena.prepareCourtyard();
        arena.buildStage();
        arena.buildPavilion();
        arena.furnishCourtyard();
        return true;
    }

    private boolean canBuild() {
        // Only open the original courtyard wall if its three blocks still match the generated wall.
        for (int z = -1; z <= 1; z++) {
            if (!level.getBlockState(pos(-1, 1, z)).is(Blocks.SPRUCE_PLANKS)
                    || !level.isEmptyBlock(pos(-1, 2, z))) {
                return false;
            }
        }
        for (int x = 0; x <= EAST_EDGE; x++) {
            for (int z = -SIDE_EDGE; z <= SIDE_EDGE; z++) {
                int surface = surface(x, z);
                for (int y = 0; y <= Math.max(surface, ROOF_TOP); y++) {
                    if (!StarterVillage.isNaturalGround(level.getBlockState(pos(x, y, z)))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void prepareCourtyard() {
        for (int x = 0; x <= EAST_EDGE; x++) {
            for (int z = -SIDE_EDGE; z <= SIDE_EDGE; z++) {
                int surface = surface(x, z);
                for (int y = surface; y > 0; y--) {
                    put(x, y, z, Blocks.AIR);
                }
                for (int y = Math.max(surface + 1, -12); y < 0; y++) {
                    put(x, y, z, Blocks.COBBLESTONE);
                }
                boolean border = Math.abs(z) == SIDE_EDGE || x == EAST_EDGE;
                Block paving = border ? Blocks.STONE_BRICKS : Blocks.PACKED_MUD;
                if (x <= 4 && Math.abs(z) <= 1) {
                    paving = Blocks.ANDESITE;
                }
                put(x, 0, z, paving);
                if (border) {
                    put(x, 1, z, Blocks.STONE_BRICK_WALL);
                }
            }
        }
        for (int z = -1; z <= 1; z++) {
            put(-1, 1, z, Blocks.AIR);
        }
    }

    private void buildStage() {
        for (int x = 7; x <= 27; x++) {
            for (int z = -7; z <= 7; z++) {
                boolean rim = x == 7 || x == 27 || Math.abs(z) == 7;
                put(x, 1, z, Blocks.STONE_BRICKS);
                put(x, 2, z, rim ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
                int distance = Math.abs(x - 14) + Math.abs(z);
                Block surface = switch (distance) {
                    case 0 -> Blocks.CHISELED_STONE_BRICKS;
                    case 1, 2, 3 -> Blocks.RED_TERRACOTTA;
                    case 4 -> Blocks.YELLOW_TERRACOTTA;
                    default -> rim ? Blocks.POLISHED_GRANITE : Blocks.SMOOTH_STONE;
                };
                put(x, STAGE_Y, z, surface);
            }
        }
        // A solid plinth supports the flight from the street to the fighting floor.
        for (int step = 0; step < STAGE_Y; step++) {
            int x = 4 + step;
            for (int z = -2; z <= 2; z++) {
                for (int y = 1; y <= step; y++) {
                    put(x, y, z, Blocks.STONE_BRICKS);
                }
                stair(x, step + 1, z, Blocks.STONE_BRICK_STAIRS, Direction.EAST);
            }
        }
        for (int x : new int[]{8, 18}) {
            for (int z : new int[]{-7, 7}) {
                put(x, STAGE_Y + 1, z, Blocks.STONE_BRICK_WALL);
                put(x, STAGE_Y + 2, z, Blocks.LANTERN);
            }
        }
    }

    private void buildPavilion() {
        for (int x = 21; x <= 26; x++) {
            for (int z = -5; z <= 5; z++) {
                put(x, STAGE_Y, z, Blocks.DARK_OAK_PLANKS);
                for (int y = 4; y <= 7; y++) {
                    if ((x == 21 || x == 26) && (Math.abs(z) == 5 || (x == 21 && Math.abs(z) == 2))) {
                        put(x, y, z, Blocks.STRIPPED_MANGROVE_LOG);
                    } else if (x == 26 || Math.abs(z) == 5) {
                        put(x, y, z, y == 6 ? Blocks.DARK_OAK_FENCE : Blocks.WHITE_TERRACOTTA);
                    }
                }
            }
        }
        for (int z = -5; z <= 5; z++) {
            put(21, 8, z, Blocks.DARK_OAK_PLANKS);
        }
        for (int z : new int[]{-3, 3}) {
            stair(23, 4, z, Blocks.SPRUCE_STAIRS, Direction.EAST);
            put(21, 7, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        }
        for (int x = 22; x <= 25; x++) {
            for (int z = -4; z <= 4; z++) {
                put(x, 11, z, Math.abs(z) == 4 || x == 22 || x == 25 ? Blocks.WHITE_TERRACOTTA : Blocks.DARK_OAK_PLANKS);
            }
        }
        gabledRoof(19, 28, 7, 8);
        gabledRoof(21, 26, 5, 12);
    }

    private void gabledRoof(int west, int east, int overhang, int baseY) {
        for (int x = west; x <= east; x++) {
            int pitch = Math.min(x - west, east - x);
            int y = baseY + Math.min(pitch, 2);
            for (int z = -overhang; z <= overhang; z++) {
                boolean rim = Math.abs(z) == overhang;
                if (pitch < 2) {
                    stair(x, y, z, rim ? Blocks.DARK_OAK_STAIRS : Blocks.BRICK_STAIRS,
                            x - west < east - x ? Direction.EAST : Direction.WEST);
                } else {
                    put(x, y, z, rim ? Blocks.DARK_OAK_PLANKS : Blocks.BRICKS);
                }
            }
        }
    }

    private void furnishCourtyard() {
        put(1, 1, -3, Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 4));
        if (level.getBlockEntity(pos(1, 1, -3)) instanceof SignBlockEntity sign) {
            sign.updateText(lines -> lines.setMessage(1, Component.translatable("structure.baozou_world.martial_arena")), true);
        }
        for (int z : new int[]{-5, 5}) {
            put(5, 1, z, Blocks.DARK_OAK_FENCE);
            put(5, 2, z, Blocks.RED_TERRACOTTA);
            put(6, 2, z, Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
            put(5, 3, z, Blocks.MANGROVE_SLAB);
            put(8, 1, z, Blocks.STRIPPED_MANGROVE_LOG);
            put(8, 2, z, Blocks.LANTERN);
        }
        for (int x : new int[]{10, 16}) {
            put(x, 1, -9, Blocks.POLISHED_ANDESITE);
            put(x, 2, -9, Blocks.STRIPPED_OAK_LOG);
            put(x, 3, -9, Blocks.STRIPPED_OAK_LOG);
            put(x - 1, 2, -9, Blocks.OAK_FENCE);
            put(x + 1, 2, -9, Blocks.OAK_FENCE);
            put(x, 4, -9, Blocks.OAK_SLAB);
        }
        for (int x : new int[]{11, 16, 21}) {
            put(x, 1, 10, Blocks.DARK_OAK_FENCE);
            put(x, 2, 10, Blocks.LANTERN);
        }
    }

    private int surface(int x, int z) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos(x, 0, z)).getY() - origin.getY() - 1;
    }

    private BlockPos pos(int x, int y, int z) {
        return origin.offset(x, y, z);
    }

    private void stair(int x, int y, int z, Block block, Direction facing) {
        put(x, y, z, block.defaultBlockState().setValue(StairBlock.FACING, facing));
    }

    private void put(int x, int y, int z, Block block) {
        put(x, y, z, block.defaultBlockState());
    }

    private void put(int x, int y, int z, BlockState state) {
        level.setBlock(pos(x, y, z), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
}
