package vn.weakpowers;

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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class ModItems {
    public static final Item CORE=register("power_core","core");
    public static final Item BLOOD_PACT=register("blood_pact","blood");
    public static final Item HUNGER_PACT=register("hunger_pact","hunger");
    public static final Item EXPERIENCE_PACT=register("experience_pact","experience");
    public static final Item VOID_PACT=register("void_pact","void");
    public static final Item EMBER_PACT=register("ember_pact","ember");
    public static final Item CRYSTAL_PACT=register("crystal_pact","crystal");
    public static final Item SKY_PACT=register("sky_pact","sky");

    private ModItems(){}
    private static Item register(String id,String type){
        ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(WeakPowersMod.MOD_ID,id));
        return Registry.register(BuiltInRegistries.ITEM,key,
                new ContractItem(new Item.Properties().setId(key).stacksTo(16),type));
    }
    public static void initialize(){
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries->{
            for(Item item:new Item[]{CORE,BLOOD_PACT,HUNGER_PACT,
                    EXPERIENCE_PACT,VOID_PACT,EMBER_PACT,CRYSTAL_PACT,SKY_PACT})
                entries.accept(item);
        });
    }
    public static final class ContractItem extends Item {
        private final String type;
        ContractItem(Properties props,String type){super(props);this.type=type;}
        @Override public InteractionResult use(Level level,Player user,InteractionHand hand){
            if(user.isSpectator())return InteractionResult.PASS;
            if(level.isClientSide())return InteractionResult.SUCCESS;
            if(!(user instanceof ServerPlayer player))return InteractionResult.PASS;
            boolean success=type.equals("core")?PowerState.gacha(player)
                    : PactKind.byKey(type)!=null&&PactKind.byKey(type).activate(player);
            // Unmet vow conditions NEVER consume the item.
            if(success&&!player.getAbilities().instabuild)
                player.getItemInHand(hand).shrink(1);
            PowerState.sendState(player);
            return InteractionResult.SUCCESS;
        }
        @Override public InteractionResult useOn(UseOnContext context){
            Player player=context.getPlayer();
            if(player==null)return InteractionResult.PASS;
            return use(context.getLevel(),player,context.getHand());
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext context,
                TooltipDisplay display,Consumer<Component> lines,TooltipFlag flag){
            super.appendHoverText(stack,context,display,lines,flag);
            PactKind pact=PactKind.byKey(type);
            if(pact!=null){
                lines.accept(Component.translatable("tooltip.weakpowers.pact."+type+".reward")
                        .withStyle(ChatFormatting.AQUA));
                lines.accept(Component.translatable("tooltip.weakpowers.pact."+type+".condition")
                        .withStyle(ChatFormatting.YELLOW));
                lines.accept(Component.translatable("tooltip.weakpowers.pact.use")
                        .withStyle(ChatFormatting.GOLD));
            }else if(type.equals("core")){
                lines.accept(Component.translatable("tooltip.weakpowers.core")
                        .withStyle(ChatFormatting.AQUA));
            }
        }
    }
}
