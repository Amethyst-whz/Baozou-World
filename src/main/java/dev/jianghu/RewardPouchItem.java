package dev.jianghu;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

final class RewardPouchItem extends Item {
    private static final String SILVER = "silver";

    RewardPouchItem(Properties properties) {
        super(properties);
    }

    static ItemStack create(int silver, List<ItemStack> rewards) {
        ItemStack bag = new ItemStack(BaozouWorld.REWARD_POUCH.get());
        bag.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(rewards));
        CustomData.update(DataComponents.CUSTOM_DATA, bag, tag -> tag.putInt(SILVER, silver));
        return bag;
    }

    static int silverIn(ItemStack bag) {
        return Math.max(0, bag.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(SILVER));
    }

    static ItemContainerContents contents(ItemStack bag) {
        return bag.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        int silver = silverIn(bag);
        List<ItemStack> rewards = contents(bag).stream().filter(stack -> !stack.isEmpty()).toList();
        if (silver == 0 && rewards.isEmpty()) {
            return InteractionResultHolder.pass(bag);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            JianghuProgress progress = serverPlayer.getData(BaozouWorld.JIANGHU_PROGRESS.get());
            bag.shrink(1);
            if (silver > 0) {
                serverPlayer.setData(BaozouWorld.JIANGHU_PROGRESS.get(), progress.creditSilver(silver));
            }
            for (ItemStack stack : rewards) {
                serverPlayer.getInventory().placeItemBackInInventory(stack.copy());
            }
            serverPlayer.sendSystemMessage(Component.translatable("pouch.baozou_world.opened", silver));
        }
        return InteractionResultHolder.sidedSuccess(bag, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack bag, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int silver = silverIn(bag);
        if (silver > 0) {
            tooltip.add(Component.translatable("pouch.baozou_world.silver", silver));
        }
        for (ItemStack stack : contents(bag).nonEmptyItems()) {
            tooltip.add(Component.translatable("pouch.baozou_world.reward", stack.getHoverName()));
        }
        if (silver > 0 || contents(bag).nonEmptyItems().iterator().hasNext()) {
            tooltip.add(Component.translatable("pouch.baozou_world.open"));
        }
    }
}
