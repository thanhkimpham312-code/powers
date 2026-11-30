package vn.weakpowers;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public final class ModItems {
    public static final Item CORE = register("power_core", "core");
    public static final Item FRAGMENT = register("power_fragment", "fragment");
    public static final Item SUPERGENE = register("supergene", "supergene");
    public static final Item BLOOD_PACT = register("blood_pact", "blood");
    public static final Item HUNGER_PACT = register("hunger_pact", "hunger");
    public static final Item EXPERIENCE_PACT = register("experience_pact", "experience");

    private ModItems() {}
    private static Item register(String path, String useType) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(WeakPowersMod.MOD_ID, path));
        return Registry.register(BuiltInRegistries.ITEM, key,
                new PowerItem(new Item.Properties().setId(key).stacksTo(16), useType));
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.accept(CORE);
            entries.accept(FRAGMENT);
            entries.accept(SUPERGENE);
            entries.accept(BLOOD_PACT);
            entries.accept(HUNGER_PACT);
            entries.accept(EXPERIENCE_PACT);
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
            boolean success = switch (type) {
                case "core" -> PowerState.gacha(player);
                case "supergene" -> PowerState.installGene(player);
                case "blood", "hunger", "experience" -> PowerState.useContract(player, type);
                default -> false;
            };
            if (success && !player.getAbilities().instabuild) {
                user.getItemInHand(hand).shrink(1);
            }
            PowerState.sendState(player);
            return InteractionResult.SUCCESS;
        }
    }
}
