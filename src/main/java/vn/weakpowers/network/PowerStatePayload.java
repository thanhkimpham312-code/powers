package vn.weakpowers.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record PowerStatePayload(String summary) implements CustomPacketPayload {
    public static final Type<PowerStatePayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("weakpowers", "power_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PowerStatePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8,
                    PowerStatePayload::summary, PowerStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
