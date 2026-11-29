package dev.jianghu;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;

record JianghuProgress(long birthDay, long silver, int scars, int karma) {
    static final JianghuProgress EMPTY = new JianghuProgress(-1, 0, 0, 0);
    static final Codec<JianghuProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("birth_day").forGetter(JianghuProgress::birthDay),
            Codec.LONG.fieldOf("silver").forGetter(JianghuProgress::silver),
            Codec.INT.fieldOf("scars").forGetter(JianghuProgress::scars),
            Codec.INT.fieldOf("karma").forGetter(JianghuProgress::karma)
    ).apply(instance, JianghuProgress::new));

    static long worldDay(ServerPlayer player) {
        return player.serverLevel().getServer().overworld().getGameTime() / 24000;
    }

    JianghuProgress establish(long day) {
        return birthDay < 0 ? new JianghuProgress(day, silver, scars, karma) : this;
    }

    JianghuProgress creditSilver(int amount) {
        return new JianghuProgress(birthDay, silver + amount, scars, karma);
    }

    int age(long day) {
        return birthDay < 0 ? 13 : 13 + (int) Math.clamp((day - birthDay) / 7, 0, 987);
    }

    JianghuProgress addScar() {
        return new JianghuProgress(birthDay, silver, Math.min(scars + 1, 20), karma);
    }

    JianghuProgress addKarma(int amount) {
        return new JianghuProgress(birthDay, silver, scars, Math.clamp(karma + amount, -100, 100));
    }
}
