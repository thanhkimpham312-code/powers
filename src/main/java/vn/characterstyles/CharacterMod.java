package vn.characterstyles;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import vn.characterstyles.network.CharacterActionPayload;
import vn.characterstyles.network.CharacterStatePayload;

public final class CharacterMod implements ModInitializer {
    public static final String MOD_ID="characterstyles";
    @Override public void onInitialize(){
        PayloadTypeRegistry.playC2S().register(CharacterActionPayload.TYPE,CharacterActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CharacterStatePayload.TYPE,CharacterStatePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CharacterActionPayload.TYPE,
                (packet,ctx)->CharacterEngine.onAction(ctx.player(),packet.action()));
        HiddenGemItems.initialize();
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
            CharacterEngine.migrateLegacyAssassin(handler.player);
            CharacterEngine.sendState(handler.player);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->
                CharacterEngine.clearRuntime(handler.player));
        ServerTickEvents.END_SERVER_TICK.register(server->
                server.getPlayerList().getPlayers().forEach(CharacterEngine::tick));
        // Fail-closed: only consume SON for a real incoming damage event.
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim,source,amount)->{
            if(amount<=0 || !(victim instanceof ServerPlayer player))return true;
            return !CharacterEngine.consumeSonBlock(player,source);
        });
    }
}
