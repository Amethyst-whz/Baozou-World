package dev.jianghu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record ArrivalPayload(int menuId, ArrivalProfile profile) implements CustomPacketPayload {
    public static final Type<ArrivalPayload> TYPE = new Type<>(BaozouWorld.id("confirm_arrival"));
    public static final StreamCodec<FriendlyByteBuf, ArrivalPayload> CODEC = StreamCodec.of(
            (buffer, message) -> {
                buffer.writeVarInt(message.menuId());
                ArrivalProfile.STREAM_CODEC.encode(buffer, message.profile());
            },
            buffer -> new ArrivalPayload(buffer.readVarInt(), ArrivalProfile.STREAM_CODEC.decode(buffer))
    );

    @Override
    public Type<ArrivalPayload> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("4").playToServer(TYPE, CODEC, (message, context) -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof ArrivalMenu menu
                    && menu.containerId == message.menuId()
                    && menu.stillValid(player)) {
                if (menu.returning()) {
                    ArrivalTerminal.returnToOverworld(player);
                } else {
                    ArrivalTerminal.arrive(player, message.profile(), menu.terminalPosition());
                }
            }
        });
    }
}
