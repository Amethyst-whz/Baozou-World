package dev.jianghu;

import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

final class ArrivalRewards {
    private static final int[] SILVER_BY_BACKGROUND = {0, 10000, 100000, 1000000};

    private ArrivalRewards() {}

    static void grant(ServerPlayer player, int previousTier, int selectedTier) {
        JianghuProgress progress = player.getData(BaozouWorld.JIANGHU_PROGRESS.get());
        player.setData(BaozouWorld.JIANGHU_PROGRESS.get(), progress.establish(JianghuProgress.worldDay(player)));
        if (selectedTier <= previousTier) {
            return;
        }

        int silver = SILVER_BY_BACKGROUND[selectedTier] - SILVER_BY_BACKGROUND[previousTier];
        var rewards = new ArrayList<ItemStack>();
        if (selectedTier >= 2 && previousTier < 2) {
            rewards.add(new ItemStack(BaozouWorld.SANDALWOOD_FAN.get()));
        }
        if (selectedTier == 3) {
            rewards.add(new ItemStack(BaozouWorld.FUR_COAT.get()));
            rewards.add(new ItemStack(BaozouWorld.DIAMOND_RING.get()));
            rewards.add(new ItemStack(BaozouWorld.JADE_BRACELET.get()));
        }
        player.getInventory().placeItemBackInInventory(RewardPouchItem.create(silver, rewards));
    }
}
