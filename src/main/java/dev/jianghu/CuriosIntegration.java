package dev.jianghu;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

final class CuriosIntegration {
    private CuriosIntegration() {}

    static void register() {
        register(BaozouWorld.DIAMOND_RING.get(), "ring", JianghuAttributes.STRENGTH, "diamond_ring_strength", 2);
        register(BaozouWorld.JADE_BRACELET.get(), "bracelet", JianghuAttributes.CONSTITUTION, "jade_bracelet_constitution", 2);
        register(BaozouWorld.COPPER_BRACER.get(), "bracelet", JianghuAttributes.ACCURACY, "copper_bracer_accuracy", 2);
        register(BaozouWorld.CLOTH_TALISMAN.get(), "charm", JianghuAttributes.CONSTITUTION, "cloth_talisman_constitution", 1);
        register(BaozouWorld.BRASS_RING.get(), "ring", JianghuAttributes.STRENGTH, "brass_ring_strength", 1);
        for (var entry : BaozouWorld.BASIC_EQUIPMENT) {
            var attribute = entry.kind().accessoryAttribute();
            if (attribute != null) {
                String slot = switch (entry.kind()) {
                    case CHARM -> "charm";
                    case RING -> "ring";
                    case WRIST -> "bracelet";
                    default -> throw new IllegalStateException("Unexpected accessory kind: " + entry.kind());
                };
                register(entry.item().get(), slot, attribute, entry.id() + "_catalog_bonus", entry.grade());
            }
        }
    }

    private static void register(Item item, String slot, Holder<Attribute> attribute, String modifier, double amount) {
        var bonus = new AttributeModifier(BaozouWorld.id(modifier), amount, AttributeModifier.Operation.ADD_VALUE);
        CuriosApi.registerCurio(item, new StatCurio(slot, attribute, bonus));
    }

    private record StatCurio(String slot, Holder<Attribute> attribute, AttributeModifier bonus) implements ICurioItem {
        @Override
        public boolean canEquip(SlotContext context, ItemStack stack) {
            return slot.equals(context.identifier());
        }

        @Override
        public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
                SlotContext context, ResourceLocation id, ItemStack stack) {
            if (!canEquip(context, stack)) {
                return ImmutableMultimap.of();
            }
            // Curios supplies a stable identifier for each slot instance, including its index.
            var slotBonus = new AttributeModifier(bonus.id().withSuffix("/" + id.getPath()),
                    bonus.amount(), bonus.operation());
            return ImmutableMultimap.of(attribute, slotBonus);
        }
    }
}
