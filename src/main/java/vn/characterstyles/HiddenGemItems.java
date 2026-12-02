package vn.characterstyles;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * One-time consumable character unlock. Right-click to equip the Assassin.
 * No GUI is required; the selected character persists through relogging.
 */
public final class HiddenGemItems {
    public static final Item TOANDADEN=register("hidden_gem_toandaden");
    private HiddenGemItems(){}

    private static Item register(String id){
        ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(CharacterMod.MOD_ID,id));
        return Registry.register(BuiltInRegistries.ITEM,key,
                new HiddenGem(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.EPIC)));
    }
    public static void initialize(){
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register(entries->entries.accept(TOANDADEN));
    }
    private static final class HiddenGem extends Item {
        private HiddenGem(Properties properties){super(properties);}
        @Override public InteractionResult use(Level level,Player user,InteractionHand hand){
            if(user.isSpectator())return InteractionResult.PASS;
            if(level.isClientSide())return InteractionResult.SUCCESS;
            if(!(user instanceof ServerPlayer player))return InteractionResult.PASS;
            boolean firstUnlock=CharacterEngine.activateGem(player);
            if(firstUnlock&&!player.getAbilities().instabuild)
                player.getItemInHand(hand).shrink(1);
            CharacterEngine.sendState(player);
            return InteractionResult.SUCCESS;
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext ctx,
                TooltipDisplay display,Consumer<Component> lines,TooltipFlag flag){
            super.appendHoverText(stack,ctx,display,lines,flag);
            lines.accept(Component.translatable("tooltip.characterstyles.hidden_gem_toandaden.1")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            lines.accept(Component.translatable("tooltip.characterstyles.hidden_gem_toandaden.2")
                    .withStyle(ChatFormatting.GRAY));
            lines.accept(Component.translatable("tooltip.characterstyles.hidden_gem_toandaden.3")
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
