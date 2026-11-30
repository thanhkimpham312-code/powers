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
    public static final Item FRAGMENT=register("power_fragment","fragment");
    public static final Item SUPERGENE=register("supergene","blank_gene");

    public static final Item GENE_GRAVITY=register("gene_gravity","gene_gravity");
    public static final Item GENE_TIME=register("gene_time","gene_time");
    public static final Item GENE_TELEPORT=register("gene_teleport","gene_teleport");
    public static final Item GENE_SPACE=register("gene_space","gene_space");
    public static final Item GENE_FIRE=register("gene_fire","gene_fire");
    public static final Item GENE_ICE=register("gene_ice","gene_ice");
    public static final Item GENE_ELECTRIC=register("gene_electric","gene_electric");
    public static final Item GENE_HEAL=register("gene_heal","gene_heal");

    public static final Item BLOOD_PACT=register("blood_pact","blood");
    public static final Item HUNGER_PACT=register("hunger_pact","hunger");
    public static final Item EXPERIENCE_PACT=register("experience_pact","experience");
    public static final Item VOID_PACT=register("void_pact","void");
    public static final Item EMBER_PACT=register("ember_pact","ember");
    public static final Item CRYSTAL_PACT=register("crystal_pact","crystal");
    public static final Item SKY_PACT=register("sky_pact","sky");

    private ModItems(){}
    private static Item register(String id,String useType){
        ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(WeakPowersMod.MOD_ID,id));
        return Registry.register(BuiltInRegistries.ITEM,key,
                new PowerItem(new Item.Properties().setId(key).stacksTo(16),useType));
    }
    public static Item geneItem(PowerKind gene) {
        if(gene==null)return null;
        return switch(gene){
            case GENE_GRAVITY -> GENE_GRAVITY;
            case GENE_TIME -> GENE_TIME;
            case GENE_TELEPORT -> GENE_TELEPORT;
            case GENE_SPACE -> GENE_SPACE;
            case GENE_FIRE -> GENE_FIRE;
            case GENE_ICE -> GENE_ICE;
            case GENE_ELECTRIC -> GENE_ELECTRIC;
            case GENE_HEAL -> GENE_HEAL;
            default -> null;
        };
    }
    public static void initialize(){
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries->{
            for(Item item:new Item[]{CORE,FRAGMENT,SUPERGENE,
                    GENE_GRAVITY,GENE_TIME,GENE_TELEPORT,GENE_SPACE,
                    GENE_FIRE,GENE_ICE,GENE_ELECTRIC,GENE_HEAL,
                    BLOOD_PACT,HUNGER_PACT,EXPERIENCE_PACT,VOID_PACT,
                    EMBER_PACT,CRYSTAL_PACT,SKY_PACT})entries.accept(item);
        });
    }
    public static final class PowerItem extends Item {
        private final String type;
        public PowerItem(Properties properties,String type){
            super(properties);this.type=type;
        }
        @Override public InteractionResult use(Level level,Player user,InteractionHand hand){
            if(user.isSpectator()||type.equals("fragment")||type.equals("blank_gene"))
                return InteractionResult.PASS;
            if(level.isClientSide())return InteractionResult.SUCCESS;
            if(!(user instanceof ServerPlayer p))return InteractionResult.PASS;

            boolean worked;
            if(type.equals("core"))worked=PowerState.gacha(p);
            else if(type.startsWith("gene_")){
                PowerKind gene=switch(type){
                    case "gene_gravity" -> PowerKind.GENE_GRAVITY;
                    case "gene_time" -> PowerKind.GENE_TIME;
                    case "gene_teleport" -> PowerKind.GENE_TELEPORT;
                    case "gene_space" -> PowerKind.GENE_SPACE;
                    case "gene_fire" -> PowerKind.GENE_FIRE;
                    case "gene_ice" -> PowerKind.GENE_ICE;
                    case "gene_electric" -> PowerKind.GENE_ELECTRIC;
                    case "gene_heal" -> PowerKind.GENE_HEAL;
                    default -> null;
                };
                worked=PowerState.installGene(p,gene);
            }else worked=PowerState.useContract(p,type);
            if(worked&&!p.getAbilities().instabuild)p.getItemInHand(hand).shrink(1);
            PowerState.sendState(p);
            return InteractionResult.SUCCESS;
        }
        @Override public InteractionResult useOn(UseOnContext context){
            Player p=context.getPlayer();
            if(p==null||type.equals("fragment")||type.equals("blank_gene"))
                return InteractionResult.PASS;
            return use(context.getLevel(),p,context.getHand());
        }
        @Override public void appendHoverText(ItemStack stack,TooltipContext context,
                TooltipDisplay display,Consumer<Component> tooltip,TooltipFlag flag){
            super.appendHoverText(stack,context,display,tooltip,flag);
            PactKind pact=PactKind.byKey(type);
            if(pact!=null){
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact."+type+".cost")
                        .withStyle(ChatFormatting.RED));
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact."+type+".reward")
                        .withStyle(ChatFormatting.AQUA));
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact.common")
                        .withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact.use")
                        .withStyle(ChatFormatting.GOLD));
            }else if(type.startsWith("gene_")){
                tooltip.accept(Component.translatable("tooltip.weakpowers.gene."+type+".power")
                        .withStyle(ChatFormatting.AQUA));
                tooltip.accept(Component.translatable("tooltip.weakpowers.gene.exclusive")
                        .withStyle(ChatFormatting.YELLOW));
                tooltip.accept(Component.translatable("tooltip.weakpowers.gene.use")
                        .withStyle(ChatFormatting.GOLD));
            }else if(type.equals("blank_gene")){
                tooltip.accept(Component.translatable("tooltip.weakpowers.gene.blank")
                        .withStyle(ChatFormatting.GRAY));
            }else if(type.equals("core")){
                tooltip.accept(Component.translatable("tooltip.weakpowers.core")
                        .withStyle(ChatFormatting.AQUA));
            }else if(type.equals("fragment")){
                tooltip.accept(Component.translatable("tooltip.weakpowers.fragment")
                        .withStyle(ChatFormatting.AQUA));
            }
        }
    }
}
