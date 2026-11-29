package dev.jianghu;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

record ArrivalGold(int background, int legacyAppearance, int cosmetics, int talents, int rewardedBackground) {
    private static final int[] BACKGROUND_PRICES = {0, 10, 100, 1000};
    private static final int[][] APPEARANCE_PRICES = {
            {0, 10, 30, 40},
            {0, 10, 30, 60},
            {0, 20, 40, 80},
            {0, 30, 70, 100}
    };
    private static final Codec<Integer> TIER = Codec.intRange(0, ArrivalProfile.CHOICE_COUNT - 1);
    static final ArrivalGold EMPTY = new ArrivalGold(0, 0, 0, 0, 0);
    static final Codec<ArrivalGold> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            TIER.fieldOf("background").forGetter(ArrivalGold::background),
            TIER.optionalFieldOf("appearance", 0).forGetter(ArrivalGold::legacyAppearance),
            Codec.intRange(0, 255).optionalFieldOf("cosmetics", 0).forGetter(ArrivalGold::cosmetics),
            Codec.intRange(0, 31).optionalFieldOf("talents", 0).forGetter(ArrivalGold::talents),
            TIER.optionalFieldOf("rewarded_background", 0).forGetter(ArrivalGold::rewardedBackground)
    ).apply(instance, ArrivalGold::new));

    static final StreamCodec<FriendlyByteBuf, ArrivalGold> STREAM_CODEC = StreamCodec.of(
            (buffer, gold) -> {
                buffer.writeVarInt(gold.background);
                buffer.writeVarInt(gold.legacyAppearance);
                buffer.writeVarInt(gold.cosmetics);
                buffer.writeVarInt(gold.talents);
                buffer.writeVarInt(gold.rewardedBackground);
            }, buffer -> new ArrivalGold(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt())
    );

    static ArrivalGold forPlayer(ServerPlayer player, ArrivalProfile currentProfile) {
        return player.getExistingData(BaozouWorld.ARRIVAL_GOLD.get())
                .orElseGet(() -> currentProfile.valid()
                        ? new ArrivalGold(currentProfile.background(), currentProfile.appearance(), 0, 0, 0)
                        : EMPTY);
    }

    int backgroundDue(int tier) {
        return additionalCost(BACKGROUND_PRICES, background, tier);
    }

    int appearanceDue(int origin, int tier) {
        int unlocked = Math.max(legacyAppearance, (cosmetics >> (origin * 2)) & 3);
        return additionalCost(APPEARANCE_PRICES[origin], unlocked, tier);
    }

    int talentDue(int talent) {
        return talent == 0 || (talents & 1 << talent) != 0 ? 0 : 100;
    }

    int totalDue(ArrivalProfile profile) {
        return backgroundDue(profile.background()) + appearanceDue(profile.background(), profile.appearance())
                + talentDue(profile.talent());
    }

    ArrivalGold unlock(ArrivalProfile profile) {
        int shift = profile.background() * 2;
        int highest = Math.max((cosmetics >> shift) & 3, profile.appearance());
        int updatedCosmetics = (cosmetics & ~(3 << shift)) | (highest << shift);
        return new ArrivalGold(Math.max(background, profile.background()), legacyAppearance, updatedCosmetics,
                talents | 1 << profile.talent(), Math.max(rewardedBackground, profile.background()));
    }

    private static int additionalCost(int[] prices, int unlockedTier, int selectedTier) {
        return Math.max(0, prices[selectedTier] - prices[unlockedTier]);
    }

    static int carriedBy(Inventory inventory) {
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.GOLD_INGOT)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    static boolean spend(Inventory inventory, int amount) {
        if (carriedBy(inventory) < amount) {
            return false;
        }
        for (int slot = 0; amount > 0 && slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(Items.GOLD_INGOT)) {
                amount -= inventory.removeItem(slot, amount).getCount();
            }
        }
        inventory.setChanged();
        return true;
    }

    static void refund(Inventory inventory, int amount) {
        while (amount > 0) {
            ItemStack stack = new ItemStack(Items.GOLD_INGOT, Math.min(amount, Items.GOLD_INGOT.getDefaultMaxStackSize()));
            amount -= stack.getCount();
            inventory.placeItemBackInInventory(stack);
        }
    }
}
