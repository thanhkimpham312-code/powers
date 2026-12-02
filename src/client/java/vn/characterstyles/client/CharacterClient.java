package vn.characterstyles.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import vn.characterstyles.network.CharacterActionPayload;

/** Only one key: 1 uses SON or SONHUB; no menu or character choice. */
public final class CharacterClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("characterstyles","controls"));
    private static final KeyMapping CAST=KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.characterstyles.cast",
                    InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_1,CATEGORY));
    @Override public void onInitializeClient(){
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            while(CAST.consumeClick()){
                if(client.player!=null&&client.screen==null
                        &&ClientPlayNetworking.canSend(CharacterActionPayload.TYPE)){
                    ClientPlayNetworking.send(new CharacterActionPayload("cast"));
                }
            }
        });
    }
}
