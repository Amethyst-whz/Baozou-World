package dev.jianghu;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class ArrivalTerminal extends HorizontalDirectionalBlock {
    static final ResourceKey<Level> ARRIVAL_WORLD =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("jianghu", "central_plains"));

    private static final VoxelShape NORTH = cabinet(1, 2, 15, 15, 3, 0, 13, 2);
    private static final VoxelShape SOUTH = cabinet(1, 1, 15, 14, 3, 14, 13, 16);
    private static final VoxelShape EAST = cabinet(1, 1, 14, 15, 14, 3, 16, 13);
    private static final VoxelShape WEST = cabinet(2, 1, 15, 15, 0, 3, 2, 13);

    private static VoxelShape cabinet(int bx, int bz, int tx, int tz, int kx, int kz, int ex, int ez) {
        return Shapes.or(box(0, 0, 0, 16, 2, 16), box(bx, 2, bz, tx, 16, tz), box(kx, 5, kz, ex, 7, ez));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    public ArrivalTerminal(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<ArrivalTerminal> codec() {
        return simpleCodec(ArrivalTerminal::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.dimension().equals(Level.OVERWORLD) && !level.dimension().equals(ARRIVAL_WORLD)) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {

            boolean returning = level.dimension().equals(ARRIVAL_WORLD);
            ArrivalProfile saved = serverPlayer.getData(BaozouWorld.PROFILE.get());
            ArrivalProfile profile = saved.valid() ? saved : ArrivalProfile.EMPTY;
            ArrivalGold gold = ArrivalGold.forPlayer(serverPlayer, profile);
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inventory, owner) -> new ArrivalMenu(id, ContainerLevelAccess.create(level, pos), returning, profile, gold),
                    Component.translatable("screen.baozou_world.arrival")), buffer -> {
                        buffer.writeBoolean(returning);
                        ArrivalProfile.STREAM_CODEC.encode(buffer, profile);
                        ArrivalGold.STREAM_CODEC.encode(buffer, gold);
                    });
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void arrive(ServerPlayer player, ArrivalProfile submitted, BlockPos terminal) {
        if (!submitted.valid() || !player.serverLevel().dimension().equals(Level.OVERWORLD)) {
            player.sendSystemMessage(Component.translatable("message.baozou_world.invalid_profile"));
            return;
        }
        ArrivalGold gold = ArrivalGold.forPlayer(player, player.getData(BaozouWorld.PROFILE.get()));
        int price = gold.totalDue(submitted);
        if (ArrivalGold.carriedBy(player.getInventory()) < price) {
            player.sendSystemMessage(Component.translatable("message.baozou_world.insufficient_gold", price));
            return;
        }

        ServerLevel destination = player.serverLevel().getServer().getLevel(ARRIVAL_WORLD);
        if (destination == null) {
            player.sendSystemMessage(Component.translatable("message.baozou_world.missing_dimension"));
            return;
        }

        BlockPos spawn = StarterVillage.safeLanding(destination);
        if (spawn == null) {
            player.sendSystemMessage(Component.translatable("message.baozou_world.blocked_landing"));
            return;
        }

        if (!ArrivalGold.spend(player.getInventory(), price)) {
            player.sendSystemMessage(Component.translatable("message.baozou_world.insufficient_gold", price));
            return;
        }

        player.closeContainer();
        teleport(player, destination, spawn, StarterVillage.terminalPosition(destination));
        if (player.serverLevel() != destination) {
            ArrivalGold.refund(player.getInventory(), price);
            player.sendSystemMessage(Component.translatable("message.baozou_world.arrival_cancelled"));
            return;
        }
        if (terminal != null) {
            player.setData(BaozouWorld.RETURN_TERMINAL.get(), terminal);
        }
        player.setData(BaozouWorld.ARRIVAL_GOLD.get(), gold.unlock(submitted));
        player.setData(BaozouWorld.PROFILE.get(), submitted);
        ArrivalRewards.grant(player, gold.rewardedBackground(), submitted.background());
        JianghuStats.apply(player);
        player.sendSystemMessage(Component.translatable("message.baozou_world.arrived", submitted.nickname()));
    }

    static void rescueFallingPlayer(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.serverLevel().dimension().equals(ARRIVAL_WORLD)
                && player.getY() < player.serverLevel().getMinBuildHeight()) {
            BlockPos spawn = StarterVillage.safeLanding(player.serverLevel());
            if (spawn != null) {
                teleport(player, player.serverLevel(), spawn, StarterVillage.terminalPosition(player.serverLevel()));
            } else {
                returnToOverworld(player);
            }
        }
    }

    static void returnToOverworld(ServerPlayer player) {
        if (!player.serverLevel().dimension().equals(ARRIVAL_WORLD)) {
            return;
        }
        ServerLevel overworld = player.serverLevel().getServer().overworld();
        BlockPos terminal = player.hasData(BaozouWorld.RETURN_TERMINAL.get())
                ? player.getData(BaozouWorld.RETURN_TERMINAL.get()) : null;
        BlockPos spawn = terminal == null ? null : landingByTerminal(overworld, terminal);
        if (spawn == null) {
            terminal = null;
            BlockPos origin = overworld.getSharedSpawnPos();
            for (BlockPos check : BlockPos.spiralAround(origin, 4, Direction.EAST, Direction.SOUTH)) {
                BlockPos surface = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, check);
                if (canLand(overworld, surface)) {
                    spawn = surface;
                    break;
                }
            }
            if (spawn == null) {
                player.sendSystemMessage(Component.translatable("message.baozou_world.blocked_landing"));
                return;
            }
        }
        player.closeContainer();
        teleport(player, overworld, spawn, terminal);
        JianghuStats.apply(player);
    }

    static BlockPos landingByTerminal(ServerLevel level, BlockPos terminal) {
        BlockState state = level.getBlockState(terminal);
        if (!state.is(BaozouWorld.TERMINAL.get())) {
            return null;
        }
        Direction front = state.getValue(FACING);
        Direction[] sides = {front, front.getClockWise(), front.getCounterClockWise(), front.getOpposite()};
        for (Direction side : sides) {
            BlockPos spot = terminal.relative(side);
            if (canLand(level, spot)) {
                return spot;
            }
        }
        return null;
    }

    static boolean canLand(ServerLevel level, BlockPos spot) {
        BlockPos support = spot.below();
        return level.getWorldBorder().isWithinBounds(spot)
                && level.isEmptyBlock(spot) && level.isEmptyBlock(spot.above())
                && level.getFluidState(support).isEmpty()
                && level.getBlockState(support).isFaceSturdy(level, support, Direction.UP);
    }

    private static void teleport(ServerPlayer player, ServerLevel target, BlockPos spot, BlockPos terminal) {
        float yaw = terminal == null ? 180.0F : (float) Math.toDegrees(
                Math.atan2(spot.getX() - terminal.getX(), terminal.getZ() - spot.getZ()));
        player.setDeltaMovement(0, 0, 0);
        player.fallDistance = 0.0F;
        player.teleportTo(target, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, yaw, 0.0F);
    }
}
