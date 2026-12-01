package vn.characterstyles.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CharacterActionPayload(String action) implements CustomPacketPayload {
    public static final Type<CharacterActionPayload> TYPE=new Type<>(
            Identifier.fromNamespaceAndPath("characterstyles","action"));
    public static final StreamCodec<RegistryFriendlyByteBuf,CharacterActionPayload> CODEC=
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8,
                    CharacterActionPayload::action,CharacterActionPayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
