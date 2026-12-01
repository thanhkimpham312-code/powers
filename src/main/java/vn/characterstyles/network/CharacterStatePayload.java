package vn.characterstyles.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CharacterStatePayload(String summary) implements CustomPacketPayload {
    public static final Type<CharacterStatePayload> TYPE=new Type<>(
            Identifier.fromNamespaceAndPath("characterstyles","state"));
    public static final StreamCodec<RegistryFriendlyByteBuf,CharacterStatePayload> CODEC=
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8,
                    CharacterStatePayload::summary,CharacterStatePayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
