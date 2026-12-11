package dev.jianghu;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shares vanilla's paired placement, break, sound and hand interaction for both halves. */
final class WardrobeBlock extends DoorBlock {
    private static final MapCodec<WardrobeBlock> CODEC = simpleCodec(WardrobeBlock::new);
    private record Pose(Direction front, boolean upper, boolean open) {}
    private static final Map<Pose, VoxelShape> SHAPES = makeShapes();

    WardrobeBlock(Properties properties) {
        super(BlockSetType.SPRUCE, properties);
    }

    @Override
    public MapCodec<WardrobeBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(new Pose(state.getValue(FACING), state.getValue(HALF) == DoubleBlockHalf.UPPER, state.getValue(OPEN)));
    }

    private static Map<Pose, VoxelShape> makeShapes() {
        Map<Pose, VoxelShape> shapes = new HashMap<>();
        for (Direction front : Direction.Plane.HORIZONTAL) {
            for (boolean upper : new boolean[]{false, true}) {
                for (boolean open : new boolean[]{false, true}) {
                    VoxelShape shape = Shapes.or(
                            rotated(front, 0, 0, 8, 2, 16, 16),
                            rotated(front, 14, 0, 8, 16, 16, 16),
                            rotated(front, 2, upper ? 0 : 2, 15, 14, 16, 16),
                            rotated(front, 0, upper ? 14 : 2, 7, 16, upper ? 16 : 4, 16));
                    int bottom = upper ? 0 : 4;
                    int top = upper ? 14 : 16;
                    if (open) {
                        shape = Shapes.or(shape,
                                rotated(front, 1, bottom, 1, 2, top, 8),
                                rotated(front, 14, bottom, 1, 15, top, 8));
                    } else {
                        shape = Shapes.or(shape, rotated(front, 1, bottom, 7, 15, top, 8));
                    }
                    shapes.put(new Pose(front, upper, open), shape.optimize());
                }
            }
        }
        return Map.copyOf(shapes);
    }

    private static VoxelShape rotated(Direction front, int x1, int y1, int z1, int x2, int y2, int z2) {
        return switch (front) {
            case EAST -> box(16-z2, y1, x1, 16-z1, y2, x2);
            case SOUTH -> box(16-x2, y1, 16-z2, 16-x1, y2, 16-z1);
            case WEST -> box(z1, y1, 16-x2, z2, y2, 16-x1);
            default -> box(x1, y1, z1, x2, y2, z2);
        };
    }
}
