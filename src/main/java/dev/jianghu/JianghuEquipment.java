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

    static Item staff(String name, Tier tier, int accuracy) {
        return extendedReachWeapon(name, tier, 4, -2.6F, accuracy);
    }

    static Item whip(String name, Tier tier, int accuracy) {
        return extendedReachWeapon(name, tier, 2, -2.7F, accuracy);
    }

    private static Item extendedReachWeapon(String name, Tier tier, float damage, float speed, int accuracy) {
        var modifiers = weaponModifiers(name, tier, damage, speed, accuracy)
                .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE, modifier(name, "reach", 1), EquipmentSlotGroup.MAINHAND);
        return new MeleeWeaponItem(tier, new Item.Properties().attributes(modifiers));
    }

    static Item weapon(String name, Tier tier, float damage, float speed, int accuracy) {
        return new MeleeWeaponItem(tier, new Item.Properties().attributes(weaponModifiers(name, tier, damage, speed, accuracy)));
    }

    private static ItemAttributeModifiers weaponModifiers(String name, Tier tier, float damage, float speed, int accuracy) {
        return SwordItem.createAttributes(tier, damage, speed)
                .withModifierAdded(JianghuAttributes.ACCURACY, modifier(name, "accuracy", accuracy), EquipmentSlotGroup.MAINHAND);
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
