package vn.weakpowers.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record PowerActionPayload(String action) implements CustomPacketPayload {
    public static final Type<PowerActionPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("weakpowers", "power_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PowerActionPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8,
                    PowerActionPayload::action, PowerActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
