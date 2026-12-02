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

/** Two copies unlock tier 1 SON and tier 2 SONHUB (consumed on use). */
public final class HiddenGemItems {
    public static final Item SON=register("hidden_gem_son");
    // Legacy item ID remains valid in existing 0.3.x worlds.
    public static final Item LEGACY=register("hidden_gem_toandaden");
    private HiddenGemItems(){}

    private static Item register(String id){
        ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(CharacterMod.MOD_ID,id));
        return Registry.register(BuiltInRegistries.ITEM,key,
                new HiddenGem(new Item.Properties().setId(key).stacksTo(16).rarity(Rarity.EPIC)));
    }
    public static void initialize(){
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register(entries->entries.accept(SON));
    }
    private static final class HiddenGem extends Item {
        HiddenGem(Properties properties){super(properties);}
        @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
            if(player.isSpectator())return InteractionResult.PASS;
            if(level.isClientSide())return InteractionResult.SUCCESS;
            if(!(player instanceof ServerPlayer user))return InteractionResult.PASS;
            if(SonEngine.useGem(user)&&!user.getAbilities().instabuild)
                user.getItemInHand(hand).shrink(1);
            return InteractionResult.SUCCESS;
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext context,
                TooltipDisplay display,Consumer<Component> lines,TooltipFlag flags){
            super.appendHoverText(stack,context,display,lines,flags);
            lines.accept(Component.translatable("tooltip.characterstyles.hidden_gem_son.first")
                    .withStyle(ChatFormatting.RED));
            lines.accept(Component.translatable("tooltip.characterstyles.hidden_gem_son.second")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            lines.accept(Component.translatable("tooltip.characterstyles.hidden_gem_son.use")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
