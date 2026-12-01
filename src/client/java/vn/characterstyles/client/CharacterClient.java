package vn.characterstyles.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import vn.characterstyles.network.CharacterActionPayload;
import vn.characterstyles.network.CharacterStatePayload;

/** C = character chooser, 1 = assassin SON, R = other character skills. */
public final class CharacterClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("characterstyles","controls"));
    private static final KeyMapping MENU=KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.characterstyles.menu",
                    InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_C,CATEGORY));
    private static final KeyMapping CAST=KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.characterstyles.cast",
                    InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_R,CATEGORY));
    private static final KeyMapping SON=KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.characterstyles.son",
                    InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_1,CATEGORY));
    @Override public void onInitializeClient(){
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->
                CharacterScreen.reset());
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            while(MENU.consumeClick()){
                if(client.player!=null&&client.screen==null){
                    client.setScreen(new CharacterScreen());
                    sendAction("state");
                }
            }
            while(CAST.consumeClick()){
                if(client.player!=null&&client.screen==null
                        &&!CharacterScreen.isAssassinSelected())sendAction("cast");
            }
            while(SON.consumeClick()){
                if(client.player!=null&&client.screen==null
                        &&CharacterScreen.isAssassinSelected())sendAction("cast");
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(CharacterStatePayload.TYPE,(packet,context)->
                context.client().execute(()->{
                    CharacterScreen.update(packet.summary());
                    if(context.client().screen instanceof CharacterScreen screen)
                        screen.refreshFromServer();
                }));
    }
    public static void sendAction(String action){
        if(ClientPlayNetworking.canSend(CharacterActionPayload.TYPE))
            ClientPlayNetworking.send(new CharacterActionPayload(action));
    }
}
