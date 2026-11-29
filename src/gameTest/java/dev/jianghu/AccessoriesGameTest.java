package dev.jianghu;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

final class AccessoriesGameTest {
    private AccessoriesGameTest() {}

    static void verify(GameTestHelper helper) {
        ServerPlayer player = ArrivalGameTest.mockPlayer(helper);
        var capability = AccessoriesCapability.get(player);
        helper.assertTrue(capability != null, "Accessories must attach its inventory to the test player");
        var rings = capability.getContainers().get("ring").getAccessories();
        var wrists = capability.getContainers().get("wrist").getAccessories();
        var charms = capability.getContainers().get("charm").getAccessories();

        ItemStack ring = new ItemStack(BaozouWorld.DIAMOND_RING.get());
        ItemStack bracelet = new ItemStack(BaozouWorld.JADE_BRACELET.get());
        ItemStack talisman = new ItemStack(BaozouWorld.CLOTH_TALISMAN.get());
        ItemStack bracer = new ItemStack(BaozouWorld.COPPER_BRACER.get());
        var ringSlot = SlotReference.of(player, "ring", 0);
        var wristSlot = SlotReference.of(player, "wrist", 0);
        helper.assertTrue(AccessoriesAPI.canInsertIntoSlot(ring, ringSlot), "The diamond ring must fit the standard ring slot");
        helper.assertTrue(AccessoriesAPI.canInsertIntoSlot(bracelet, wristSlot), "The jade bracelet must fit the standard wrist slot");
        helper.assertTrue(!AccessoriesAPI.canInsertIntoSlot(ring, wristSlot)
                && !AccessoriesAPI.canInsertIntoSlot(bracelet, ringSlot), "The two items must use distinct slots");
        helper.assertTrue(AccessoriesAPI.canInsertIntoSlot(bracer, wristSlot)
                && AccessoriesAPI.canInsertIntoSlot(talisman, SlotReference.of(player, "charm", 0))
                && AccessoriesAPI.canInsertIntoSlot(new ItemStack(BaozouWorld.BRASS_RING.get()), ringSlot),
                "All three starter accessories must fit their standard slots");

        rings.setItem(0, ring);
        wrists.setItem(0, bracelet);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(player.getAttributeValue(JianghuAttributes.STRENGTH) == 12,
                    "Wearing the ring must give two strength");
            helper.assertTrue(player.getAttributeValue(JianghuAttributes.CONSTITUTION) == 12,
                    "Wearing the bracelet must give two constitution");
            rings.setItem(0, ItemStack.EMPTY);
            wrists.setItem(0, bracer);
            charms.setItem(0, talisman);
            helper.runAfterDelay(5, () -> {
                helper.assertTrue(player.getAttributeValue(JianghuAttributes.STRENGTH) == 10,
                        "Removing the ring must remove its strength modifier");
                helper.assertTrue(player.getAttributeValue(JianghuAttributes.CONSTITUTION) == 11,
                        "Only the starter talisman constitution bonus must remain");
                helper.assertTrue(player.getAttributeValue(JianghuAttributes.ACCURACY) == 2,
                        "The starter bracer must give two accuracy");
                helper.succeed();
            });
        });
    }
}
