package dev.jianghu;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class JianghuAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, BaozouWorld.ID);
    static final Holder<Attribute> STRENGTH = register("strength");
    static final Holder<Attribute> AGILITY = register("agility");
    static final Holder<Attribute> CONSTITUTION = register("constitution");
    static final Holder<Attribute> INSIGHT = register("insight");
    static final Holder<Attribute> ACCURACY = register("accuracy", 0, -1024);
    static final Holder<Attribute> DODGE = register("dodge", 0, -1024);

    private JianghuAttributes() {}

    private static Holder<Attribute> register(String name) {
        return register(name, ArrivalProfile.BASE, 0);
    }

    private static Holder<Attribute> register(String name, double base, double minimum) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute(
                "attribute.name.baozou_world." + name, base, minimum, 1024).setSyncable(true));
    }

    static void register(IEventBus bus) {
        ATTRIBUTES.register(bus);
        bus.addListener(JianghuAttributes::addToPlayer);
    }

    private static void addToPlayer(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, STRENGTH);
        event.add(EntityType.PLAYER, AGILITY);
        event.add(EntityType.PLAYER, CONSTITUTION);
        event.add(EntityType.PLAYER, INSIGHT);
        event.add(EntityType.PLAYER, ACCURACY);
        event.add(EntityType.PLAYER, DODGE);
    }
}
