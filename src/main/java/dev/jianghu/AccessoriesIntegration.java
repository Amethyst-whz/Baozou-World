package dev.jianghu;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

final class AccessoriesIntegration {
    private AccessoriesIntegration() {}

    static void register() {
        register(BaozouWorld.DIAMOND_RING.get(), JianghuAttributes.STRENGTH, "diamond_ring_strength", 2);
        register(BaozouWorld.JADE_BRACELET.get(), JianghuAttributes.CONSTITUTION, "jade_bracelet_constitution", 2);
        register(BaozouWorld.COPPER_BRACER.get(), JianghuAttributes.ACCURACY, "copper_bracer_accuracy", 2);
        register(BaozouWorld.CLOTH_TALISMAN.get(), JianghuAttributes.CONSTITUTION, "cloth_talisman_constitution", 1);
        register(BaozouWorld.BRASS_RING.get(), JianghuAttributes.STRENGTH, "brass_ring_strength", 1);
    }

    private static void register(Item item, Holder<Attribute> attribute, String modifier, double amount) {
        AccessoriesAPI.registerAccessory(item, new StatAccessory(attribute, BaozouWorld.id(modifier), amount));
    }

    private record StatAccessory(Holder<Attribute> attribute, ResourceLocation modifier, double amount) implements Accessory {
        @Override
        public void getDynamicModifiers(ItemStack stack, SlotReference reference, AccessoryAttributeBuilder builder) {
            builder.addExclusive(attribute, modifier, amount, AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
