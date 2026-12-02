package vn.characterstyles;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import vn.characterstyles.network.CharacterActionPayload;

/** Standalone Hidden Gem SON / SONHUB mod. No character mechanics. */
public final class CharacterMod implements ModInitializer {
    public static final String MOD_ID="characterstyles";
    @Override public void onInitialize(){
        HiddenGemItems.initialize();
        PayloadTypeRegistry.playC2S().register(CharacterActionPayload.TYPE,CharacterActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CharacterActionPayload.TYPE,
                (packet,context)->{
                    if(packet.action().equals("cast"))SonEngine.cast(context.player());
                });
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->
                SonEngine.migrate(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->
                SonEngine.disconnect(handler.player));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(
                (victim,source,amount)->SonEngine.allowDamage(victim,source,amount));
        ServerTickEvents.END_SERVER_TICK.register(SonEngine::tick);
    }
}
