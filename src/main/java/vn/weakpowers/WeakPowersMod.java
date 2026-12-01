package vn.weakpowers;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import vn.weakpowers.network.PowerActionPayload;
import vn.weakpowers.network.PowerStatePayload;

public final class WeakPowersMod implements ModInitializer {
    public static final String MOD_ID="weakpowers";
    @Override public void onInitialize(){
        ModItems.initialize();
        PayloadTypeRegistry.playC2S().register(PowerActionPayload.TYPE,PowerActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PowerStatePayload.TYPE,PowerStatePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PowerActionPayload.TYPE,
                (payload,context)->PowerState.handleAction(context.player(),payload.action()));
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
            PowerState.migrateLegacyData(handler.player);
            PowerState.sendState(handler.player);
        });
        // All gacha talents are handled directly by damage/mining hooks.
        // NO periodic potion effects are applied by abilities.
    }
}
