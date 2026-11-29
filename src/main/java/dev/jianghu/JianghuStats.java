package dev.jianghu;

import java.util.Random;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

record JianghuStats(int strength, int agility, int constitution, int insight, int age, int fortune) {
    private static final ResourceLocation ATTACK = BaozouWorld.id("jianghu_attack");
    static final ResourceLocation HEALTH = BaozouWorld.id("jianghu_health");
    static final ResourceLocation MOVEMENT = BaozouWorld.id("jianghu_movement");

    static JianghuStats calculate(ServerPlayer player, ArrivalProfile profile, JianghuProgress progress) {
        long day = JianghuProgress.worldDay(player);
        int age = progress.age(day);
        int ageStrength = 2 * (Math.min(22, age) - 13);
        int fortune = new Random(player.getUUID().getLeastSignificantBits() ^ day * 0x9E3779B97F4A7C15L).nextInt(101);
        return new JianghuStats(profile.strength() + profile.talentBonus(0) + ageStrength,
                profile.agility() + profile.talentBonus(1), profile.constitution() + profile.talentBonus(2),
                profile.insight() + profile.talentBonus(3), age, fortune);
    }

    int healthRating() {
        return (strength + constitution) * 10 + 100 * (Math.min(age, 22) - 13);
    }

    int innerPowerLimit() {
        return constitution * 10;
    }

    int appearanceRating(ArrivalProfile profile, JianghuProgress progress) {
        return Math.clamp((profile.constitution() + profile.talentBonus(2) - 10) / 10
                + profile.appearance() - progress.scars(), 0, 5);
    }

    static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0
                && player.getExistingData(BaozouWorld.PROFILE.get()).filter(ArrivalProfile::valid).isPresent()) {
            apply(player);
            if (player.isSprinting() && player.serverLevel().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD)) {
                double strength = player.getAttributeValue(JianghuAttributes.STRENGTH);
                player.causeFoodExhaustion((float) (aboveBase(strength) * 0.002));
            }
        }
    }

    static void apply(ServerPlayer player) {
        ArrivalProfile profile = player.getData(BaozouWorld.PROFILE.get());
        if (!profile.valid()) {
            return;
        }
        boolean active = player.serverLevel().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD);
        JianghuStats stats = calculate(player, profile, player.getData(BaozouWorld.JIANGHU_PROGRESS.get()));
        setBase(player, JianghuAttributes.STRENGTH, stats.strength);
        setBase(player, JianghuAttributes.AGILITY, stats.agility);
        setBase(player, JianghuAttributes.CONSTITUTION, stats.constitution);
        setBase(player, JianghuAttributes.INSIGHT, stats.insight);
        double strength = player.getAttributeValue(JianghuAttributes.STRENGTH);
        double constitution = player.getAttributeValue(JianghuAttributes.CONSTITUTION);
        double agility = player.getAttributeValue(JianghuAttributes.AGILITY);
        double health = (aboveBase(strength) + aboveBase(constitution)) * 0.5 + (Math.min(stats.age, 22) - 13) * 5;
        modifier(player, Attributes.ATTACK_DAMAGE, ATTACK, active ? attackBonus(strength) : 0, AttributeModifier.Operation.ADD_VALUE);
        modifier(player, Attributes.MAX_HEALTH, HEALTH, active ? health : 0, AttributeModifier.Operation.ADD_VALUE);
        modifier(player, Attributes.MOVEMENT_SPEED, MOVEMENT, active ? aboveBase(agility) * 0.003 : 0,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void setBase(ServerPlayer player, Holder<Attribute> type, int value) {
        var attribute = player.getAttribute(type);
        if (attribute != null && attribute.getBaseValue() != value) {
            attribute.setBaseValue(value);
        }
    }

    private static double aboveBase(double value) {
        return Math.max(0, value - ArrivalProfile.BASE);
    }

    static double attackBonus(double strength) {
        return aboveBase(strength) * 0.2;
    }

    static double appliedBonus(Player player, Holder<Attribute> type, ResourceLocation id) {
        var attribute = player.getAttribute(type);
        var modifier = attribute == null ? null : attribute.getModifier(id);
        return modifier == null ? 0 : modifier.amount();
    }

    private static void modifier(ServerPlayer player, Holder<Attribute> type, ResourceLocation id, double amount,
                                 AttributeModifier.Operation operation) {
        var attribute = player.getAttribute(type);
        if (attribute == null) {
            return;
        }
        var current = attribute.getModifier(id);
        if (amount == 0) {
            if (current != null) {
                attribute.removeModifier(id);
            }
        } else if (current == null || current.amount() != amount) {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    static void onDeath(LivingDeathEvent event) {
        if (!event.getEntity().level().dimension().equals(ArrivalTerminal.ARRIVAL_WORLD)) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().getEntity() instanceof LivingEntity) {
            ArrivalProfile profile = player.getData(BaozouWorld.PROFILE.get());
            JianghuProgress progress = player.getData(BaozouWorld.JIANGHU_PROGRESS.get());
            if (profile.valid() && progress.age(JianghuProgress.worldDay(player)) < 16) {
                player.setData(BaozouWorld.JIANGHU_PROGRESS.get(), progress.addScar());
            }
        }
        if (event.getEntity() instanceof Villager && event.getSource().getEntity() instanceof ServerPlayer player
                && player.getData(BaozouWorld.PROFILE.get()).valid()) {
            JianghuProgress progress = player.getData(BaozouWorld.JIANGHU_PROGRESS.get());
            player.setData(BaozouWorld.JIANGHU_PROGRESS.get(), progress.addKarma(-5));
        }
    }

    static void registerCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("baozou").then(Commands.literal("stats").executes(context -> {
            ServerPlayer player = context.getSource().getPlayerOrException();
            ArrivalProfile profile = player.getData(BaozouWorld.PROFILE.get());
            if (!profile.valid()) {
                player.sendSystemMessage(text("no_profile"));
                return 0;
            }
            JianghuProgress progress = player.getData(BaozouWorld.JIANGHU_PROGRESS.get());
            JianghuStats stats = calculate(player, profile, progress);
            player.sendSystemMessage(text("identity", profile.nickname(), stats.age, progress.silver()));
            player.sendSystemMessage(text("attributes", stats.strength, stats.agility, stats.constitution, stats.insight));
            player.sendSystemMessage(text("capacity", stats.healthRating(), stats.innerPowerLimit(), stats.strength * 10));
            player.sendSystemMessage(text("training", stats.insight / 10, stats.insight, stats.constitution * 2 / 10.0, stats.agility));
            int hunger = player.getFoodData().getFoodLevel();
            Component build = text(hunger <= 5 ? "build.thin" : hunger >= 19 ? "build.stout" : "build.average");
            int karma = progress.karma();
            player.sendSystemMessage(text("reputation", stats.fortune, karma,
                    text(karma <= -20 ? "karma.evil" : karma >= 20 ? "karma.good" : "karma.neutral")));
            player.sendSystemMessage(text("appearance", text("appearance." + stats.appearanceRating(profile, progress)),
                    progress.scars(), build));
            return 1;
        })));
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("stats.baozou_world." + key, args);
    }
}
