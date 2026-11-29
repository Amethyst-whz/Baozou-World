package dev.jianghu;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

final class JianghuEquipment {
    private JianghuEquipment() {}

    static Item weapon(String name, Tier tier, float damage, float speed, int accuracy) {
        ItemAttributeModifiers modifiers = SwordItem.createAttributes(tier, damage, speed)
                .withModifierAdded(JianghuAttributes.ACCURACY, modifier(name, "accuracy", accuracy), EquipmentSlotGroup.MAINHAND);
        return new SwordItem(tier, new Item.Properties().attributes(modifiers));
    }

    static Item leatherArmor(String name, ArmorItem.Type type, boolean grantsDodge,
                             Holder<Attribute> bonus, double amount) {
        return new ArmorItem(ArmorMaterials.LEATHER, type,
                new Item.Properties().durability(type.getDurability(5))) {
            @Override
            public ItemAttributeModifiers getDefaultAttributeModifiers() {
                EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(getEquipmentSlot());
                var modifiers = super.getDefaultAttributeModifiers()
                        .withModifierAdded(bonus, modifier(name, "character", amount), slot);
                return grantsDodge
                        ? modifiers.withModifierAdded(JianghuAttributes.DODGE, modifier(name, "dodge", 3), slot)
                        : modifiers;
            }
        };
    }

    static AttributeModifier modifier(String item, String stat, double amount) {
        return new AttributeModifier(BaozouWorld.id(item + "_" + stat), amount, AttributeModifier.Operation.ADD_VALUE);
    }
}
