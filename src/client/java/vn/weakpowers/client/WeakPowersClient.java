package vn.weakpowers.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import vn.weakpowers.ClientPowerCache;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import vn.weakpowers.network.PowerActionPayload;
import vn.weakpowers.network.PowerStatePayload;

public final class WeakPowersClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("weakpowers", "skills"));
    private static final KeyMapping OPEN_MENU = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.weakpowers.open", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_1, CATEGORY));

    private static final KeyMapping CAST_GENE = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.weakpowers.cast", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_G, CATEGORY));

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) ->
                ClientPowerCache.clear());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (CAST_GENE.consumeClick()) {
                if (client.player != null && client.screen == null) sendAction("activate");
            }
            while (OPEN_MENU.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    client.setScreen(new PowerScreen());
                    sendAction("info");
                }
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(PowerStatePayload.TYPE, (packet, context) ->
                context.client().execute(() -> {
                    PowerScreen.receive(packet.summary());
                    if (context.client().screen instanceof PowerScreen screen) {
                        screen.refreshFromServer();
                    }
                }));
    }

    public static void sendAction(String action) {
        if (ClientPlayNetworking.canSend(PowerActionPayload.TYPE))
            ClientPlayNetworking.send(new PowerActionPayload(action));
    }
}
