package dev.jianghu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

public final class ArrivalMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ArrivalProfile profile;
    private final boolean returning;
    private final ArrivalGold gold;

    public ArrivalMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, ContainerLevelAccess.NULL, data.readBoolean(), ArrivalProfile.STREAM_CODEC.decode(data),
                ArrivalGold.STREAM_CODEC.decode(data));
    }

    public ArrivalMenu(int id, ContainerLevelAccess access, boolean returning, ArrivalProfile profile, ArrivalGold gold) {
        super(BaozouWorld.ARRIVAL_MENU.get(), id);
        this.access = access;
        this.profile = profile;
        this.gold = gold;
        this.returning = returning;
    }

    public ArrivalProfile profile() {
        return profile;
    }

    ArrivalGold gold() {
        return gold;
    }

    public boolean returning() {
        return returning;
    }

    BlockPos terminalPosition() {
        return access.evaluate((level, pos) -> pos.immutable(), null);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, BaozouWorld.TERMINAL.get());
    }
}
