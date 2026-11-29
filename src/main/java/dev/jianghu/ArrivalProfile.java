package dev.jianghu;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record ArrivalProfile(String nickname, int background, int appearance, int strength, int agility,
                             int constitution, int insight, boolean feminine, int talent) {
    public static final int BASE = 10;
    public static final int POINTS = 40;
    public static final int BONUS = 10;
    public static final int NICKNAME_LIMIT = 16;
    public static final int CHOICE_COUNT = 4;
    public static final int TALENT_COUNT = 5;
    public static final ArrivalProfile EMPTY = new ArrivalProfile("", 0, 0, BASE, BASE, BASE, BASE);

    public ArrivalProfile(String nickname, int background, int appearance, int strength,
                          int agility, int constitution, int insight) {
        this(nickname, background, appearance, strength, agility, constitution, insight, false, 0);
    }

    public static final Codec<ArrivalProfile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("nickname").forGetter(ArrivalProfile::nickname),
            Codec.INT.fieldOf("background").forGetter(ArrivalProfile::background),
            Codec.INT.fieldOf("appearance").forGetter(ArrivalProfile::appearance),
            Codec.INT.fieldOf("strength").forGetter(ArrivalProfile::strength),
            Codec.INT.fieldOf("agility").forGetter(ArrivalProfile::agility),
            Codec.INT.fieldOf("constitution").forGetter(ArrivalProfile::constitution),
            Codec.INT.fieldOf("insight").forGetter(ArrivalProfile::insight),
            Codec.BOOL.optionalFieldOf("feminine", false).forGetter(ArrivalProfile::feminine),
            Codec.INT.optionalFieldOf("talent", 0).forGetter(ArrivalProfile::talent)
    ).apply(instance, ArrivalProfile::new));

    public static final StreamCodec<FriendlyByteBuf, ArrivalProfile> STREAM_CODEC = StreamCodec.of(
            (buffer, profile) -> {
                buffer.writeUtf(profile.nickname(), NICKNAME_LIMIT);
                buffer.writeVarInt(profile.background());
                buffer.writeVarInt(profile.appearance());
                buffer.writeVarInt(profile.strength());
                buffer.writeVarInt(profile.agility());
                buffer.writeVarInt(profile.constitution());
                buffer.writeVarInt(profile.insight());
                buffer.writeBoolean(profile.feminine());
                buffer.writeVarInt(profile.talent());
            }, buffer -> new ArrivalProfile(buffer.readUtf(NICKNAME_LIMIT), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readBoolean(), buffer.readVarInt())
    );

    public boolean valid() {
        return !nickname.isBlank() && nickname.length() <= NICKNAME_LIMIT
                && nickname.codePoints().noneMatch(codePoint -> Character.isISOControl(codePoint) || codePoint == '§')
                && background >= 0 && background < CHOICE_COUNT
                && appearance >= 0 && appearance < CHOICE_COUNT
                && talent >= 0 && talent < TALENT_COUNT
                && validAttribute(strength) && validAttribute(agility)
                && validAttribute(constitution) && validAttribute(insight)
                && strength + agility + constitution + insight == 4 * BASE + POINTS;
    }

    public int talentBonus(int attributeIndex) {
        return talent == attributeIndex + 1 ? BONUS : 0;
    }

    private static boolean validAttribute(int value) {
        return value >= BASE && value <= BASE + POINTS;
    }
}
