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

/**
 * Right-click usable cores, supergene and seven self-contained contracts.
 * Tooltips are localized and fully describe cost, bonus and usage.
 */
public final class ModItems {
    public static final Item CORE = register("power_core", "core");
    public static final Item FRAGMENT = register("power_fragment", "fragment");
    public static final Item SUPERGENE = register("supergene", "supergene");
    public static final Item BLOOD_PACT = register("blood_pact", "blood");
    public static final Item HUNGER_PACT = register("hunger_pact", "hunger");
    public static final Item EXPERIENCE_PACT = register("experience_pact", "experience");
    public static final Item VOID_PACT = register("void_pact", "void");
    public static final Item EMBER_PACT = register("ember_pact", "ember");
    public static final Item CRYSTAL_PACT = register("crystal_pact", "crystal");
    public static final Item SKY_PACT = register("sky_pact", "sky");

    private ModItems() {}

    private static Item register(String id, String type) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(WeakPowersMod.MOD_ID, id));
        return Registry.register(BuiltInRegistries.ITEM, key,
                new PowerItem(new Item.Properties().setId(key).stacksTo(16), type));
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.accept(CORE);
            entries.accept(FRAGMENT);
            entries.accept(SUPERGENE);
            entries.accept(BLOOD_PACT);
            entries.accept(HUNGER_PACT);
            entries.accept(EXPERIENCE_PACT);
            entries.accept(VOID_PACT);
            entries.accept(EMBER_PACT);
            entries.accept(CRYSTAL_PACT);
            entries.accept(SKY_PACT);
        });
    }

    public static final class PowerItem extends Item {
        private final String type;
        public PowerItem(Properties properties, String type) {
            super(properties);
            this.type = type;
        }

        @Override
        public InteractionResult use(Level level, Player user, InteractionHand hand) {
            if (user.isSpectator()) return InteractionResult.PASS;
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            if (!(user instanceof ServerPlayer player)) return InteractionResult.PASS;

            boolean success;
            if (type.equals("core")) success = PowerState.gacha(player);
            else if (type.equals("supergene")) success = PowerState.installGene(player);
            else success = PactKind.byKey(type) != null && PowerState.useContract(player, type);

            if (success && !player.getAbilities().instabuild) {
                player.getItemInHand(hand).shrink(1);
            }
            PowerState.sendState(player);
            return InteractionResult.SUCCESS;
        }

        /** Make contract signing work when right-clicking a normal block too. */
        @Override
        public InteractionResult useOn(UseOnContext context) {
            Player player = context.getPlayer();
            if (player == null || type.equals("fragment")) return InteractionResult.PASS;
            return use(context.getLevel(), player, context.getHand());
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context,
                                    TooltipDisplay display, Consumer<Component> tooltip,
                                    TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            PactKind pact = PactKind.byKey(type);
            if (pact != null) {
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact." + type + ".cost")
                        .withStyle(ChatFormatting.RED));
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact." + type + ".reward")
                        .withStyle(ChatFormatting.AQUA));
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact.common")
                        .withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("tooltip.weakpowers.pact.use")
                        .withStyle(ChatFormatting.GOLD));
            } else if (type.equals("supergene")) {
                tooltip.accept(Component.translatable("tooltip.weakpowers.gene.power")
                        .withStyle(ChatFormatting.AQUA));
                tooltip.accept(Component.translatable("tooltip.weakpowers.gene.exclusive")
                        .withStyle(ChatFormatting.YELLOW));
                tooltip.accept(Component.translatable("tooltip.weakpowers.gene.use")
                        .withStyle(ChatFormatting.GOLD));
            } else if (type.equals("core")) {
                tooltip.accept(Component.translatable("tooltip.weakpowers.core")
                        .withStyle(ChatFormatting.AQUA));
            } else if (type.equals("fragment")) {
                tooltip.accept(Component.translatable("tooltip.weakpowers.fragment")
                        .withStyle(ChatFormatting.AQUA));
            }
        }
    }
}
