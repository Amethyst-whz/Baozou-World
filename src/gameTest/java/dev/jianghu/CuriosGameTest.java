package dev.jianghu;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

final class CuriosGameTest {
    private CuriosGameTest() {}

    static void verify(GameTestHelper helper) {
        ServerPlayer player = ArrivalGameTest.mockPlayer(helper);
        var inventory = CuriosApi.getCuriosInventory(player).orElseThrow();
        helper.assertTrue(inventory.getStacksHandler("ring").isPresent()
                        && inventory.getStacksHandler("bracelet").isPresent()
                        && inventory.getStacksHandler("charm").isPresent(),
                "Curios must add the ring, bracelet and charm slots to the test player");

        ItemStack ring = new ItemStack(BaozouWorld.DIAMOND_RING.get());
        ItemStack bracelet = new ItemStack(BaozouWorld.JADE_BRACELET.get());
        ItemStack talisman = new ItemStack(BaozouWorld.CLOTH_TALISMAN.get());
        ItemStack bracer = new ItemStack(BaozouWorld.COPPER_BRACER.get());
        helper.assertTrue(fits(player, "ring", ring), "The diamond ring must fit the standard ring slot");
        helper.assertTrue(fits(player, "bracelet", bracelet), "The jade bracelet must fit the standard bracelet slot");
        helper.assertTrue(!fits(player, "bracelet", ring)
                && !fits(player, "ring", bracelet), "The two items must use distinct slots");
        helper.assertTrue(fits(player, "bracelet", bracer)
                && fits(player, "charm", talisman)
                && fits(player, "ring", new ItemStack(BaozouWorld.BRASS_RING.get())),
                "All three starter accessories must fit their standard slots");
        var bronzeRing = new ItemStack(BuiltInRegistries.ITEM.get(BaozouWorld.id("bronze_ring")));
        var bronzeBracer = new ItemStack(BuiltInRegistries.ITEM.get(BaozouWorld.id("bronze_handguard")));
        var bronzeNecklace = new ItemStack(BuiltInRegistries.ITEM.get(BaozouWorld.id("bronze_necklace")));
        helper.assertTrue(fits(player, "ring", bronzeRing)
                        && fits(player, "bracelet", bronzeBracer)
                        && fits(player, "charm", bronzeNecklace),
                "Catalog accessories must fit their assigned slots");
        Map<String, String> additionalAccessories = Map.of(
                "equipment_2204", "bracelet", "equipment_2403", "charm", "equipment_2501", "ring");
        for (var entry : additionalAccessories.entrySet()) {
            var stack = new ItemStack(BuiltInRegistries.ITEM.get(BaozouWorld.id(entry.getKey())));
            helper.assertTrue(fits(player, entry.getValue(), stack),
                    "Additional accessory must fit its assigned slot: " + entry.getKey());
        }

        inventory.addTransientSlotModifier("ring", BaozouWorld.id("test_second_ring_slot"), 1,
                AttributeModifier.Operation.ADD_VALUE);
        inventory.setEquippedCurio("ring", 0, ring);
        inventory.setEquippedCurio("bracelet", 0, bracelet);
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.assertTrue(player.getAttributeValue(JianghuAttributes.STRENGTH) == 12,
                            "Wearing the ring must give two strength");
                    helper.assertTrue(player.getAttributeValue(JianghuAttributes.CONSTITUTION) == 12,
                            "Wearing the bracelet must give two constitution");
                    helper.assertTrue(inventory.getStacksHandler("ring").orElseThrow().getSlots() >= 2,
                            "An additional ring slot must be available for the regression test");
                    inventory.setEquippedCurio("ring", 1, ring.copy());
                })
                .thenExecuteAfter(5, () -> {
                    helper.assertTrue(player.getAttributeValue(JianghuAttributes.STRENGTH) == 14,
                            "Identical rings equipped in different slots must have independent modifiers");
                    inventory.setEquippedCurio("ring", 0, ItemStack.EMPTY);
                    inventory.setEquippedCurio("bracelet", 0, bracer);
                    inventory.setEquippedCurio("charm", 0, talisman);
                })
                .thenExecuteAfter(5, () -> {
                    helper.assertTrue(player.getAttributeValue(JianghuAttributes.STRENGTH) == 12,
                            "Removing one ring must preserve the other ring's modifier");
                    helper.assertTrue(player.getAttributeValue(JianghuAttributes.CONSTITUTION) == 11,
                            "Only the starter talisman constitution bonus must remain");
                    helper.assertTrue(player.getAttributeValue(JianghuAttributes.ACCURACY) == 2,
                            "The starter bracer must give two accuracy");
                    inventory.setEquippedCurio("ring", 1, ItemStack.EMPTY);
                })
                .thenExecuteAfter(5, () -> helper.assertTrue(player.getAttributeValue(JianghuAttributes.STRENGTH) == 10,
                        "Removing both rings must restore baseline strength"))
                .thenSucceed();
    }

    private static boolean fits(ServerPlayer player, String slot, ItemStack stack) {
        return CuriosApi.isStackValid(new SlotContext(slot, player, 0, false, true), stack);
    }
}
