package dev.jianghu;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class StoneMillBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            box(4, 0, 3, 12, 2, 13),
            box(3, 2, 1, 13, 6, 15), box(1, 2, 3, 15, 6, 13),
            box(2, 2, 2, 14, 6, 14), box(7, 2, 14, 10, 4, 16),
            box(4, 6, 2, 12, 11, 14), box(2, 6, 4, 14, 11, 12),
            box(3, 6, 3, 13, 11, 13), box(11, 11, 7, 13, 16, 9));

    StoneMillBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
