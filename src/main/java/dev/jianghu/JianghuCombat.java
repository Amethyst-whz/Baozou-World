package dev.jianghu;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class JianghuCombat {
    private JianghuCombat() {}

    static double rating(LivingEntity entity, Holder<Attribute> equipmentAttribute) {
        double agility = entity.getAttributes().hasAttribute(JianghuAttributes.AGILITY)
                ? entity.getAttributeValue(JianghuAttributes.AGILITY) : ArrivalProfile.BASE;
        double equipmentBonus = entity.getAttributes().hasAttribute(equipmentAttribute)
                ? entity.getAttributeValue(equipmentAttribute) : 0;
        return Math.max(0, agility + equipmentBonus);
    }

    static double missChance(double accuracy, double dodge) {
        return Math.clamp((dodge - accuracy) * 0.01, 0, 0.25);
    }

    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        var source = event.getSource();
        if (!target.level().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD)
                || !(source.getEntity() instanceof LivingEntity attacker)
                || source.getDirectEntity() != attacker
                || (!(attacker instanceof ServerPlayer) && !(target instanceof ServerPlayer))
                || !(source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                     || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO))) {
            return;
        }
        double chance = missChance(rating(attacker, JianghuAttributes.ACCURACY), rating(target, JianghuAttributes.DODGE));
        if (chance > 0 && target.getRandom().nextDouble() < chance) {
            event.setCanceled(true);
            if (attacker instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("combat.baozou_world.missed"), true);
            }
            if (target instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("combat.baozou_world.dodged"), true);
            }
        }
    }
}
