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

/**
 * No character menu or selection key. Hidden Gem unlocks the Assassin.
 * R is retained solely for users who already had a legacy active class.
 */
public final class CharacterClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("characterstyles","controls"));
    private static final KeyMapping CAST=KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.characterstyles.cast",
                    InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_R,CATEGORY));
    private static String selectedId="";

    @Override public void onInitializeClient(){
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->selectedId="");
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            while(CAST.consumeClick()){
                if(client.player!=null&&client.screen==null
                        &&!selectedId.equals("toandaden")
                        &&ClientPlayNetworking.canSend(CharacterActionPayload.TYPE))
                    ClientPlayNetworking.send(new CharacterActionPayload("cast"));
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(CharacterStatePayload.TYPE,(packet,context)->
                context.client().execute(()->{
                    String[] fields=packet.summary().split("\\|",-1);
                    if(fields.length>=1)selectedId=fields[0];
                }));
    }
}
