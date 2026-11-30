package vn.weakpowers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Independent contract costs/bonuses. Costs are charged only if a compatible,
 * off-cooldown conditional power is available. No post-buff penalties.
 */
public enum PactKind {
    BLOOD("blood", "blood_pact"),
    HUNGER("hunger", "hunger_pact"),
    EXPERIENCE("experience", "experience_pact"),
    VOID("void", "void_pact"),
    EMBER("ember", "ember_pact"),
    CRYSTAL("crystal", "crystal_pact"),
    SKY("sky", "sky_pact");

    public final String key;
    public final String itemId;
    PactKind(String key, String itemId) {
        this.key = key;
        this.itemId = itemId;
    }

    public static PactKind byKey(String key) {
        for (PactKind pact : values()) if (pact.key.equals(key)) return pact;
        return null;
    }

    private static int count(ServerPlayer p, Item item) {
        int total = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack stack = p.getInventory().getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static void consume(ServerPlayer p, Item item, int amount) {
        if (p.getAbilities().instabuild) return;
        for (int i = 0; i < p.getInventory().getContainerSize() && amount > 0; i++) {
            ItemStack stack = p.getInventory().getItem(i);
            if (!stack.is(item)) continue;
            int taken = Math.min(stack.getCount(), amount);
            stack.shrink(taken);
            amount -= taken;
        }
    }

    public boolean canPay(ServerPlayer p) {
        if (p.getAbilities().instabuild) return true;
        return switch (this) {
            case BLOOD -> p.getHealth() > 8.0f;
            case HUNGER -> p.getFoodData().getFoodLevel() >= 10;
            case EXPERIENCE -> p.experienceLevel >= 5;
            case VOID -> count(p, Items.ENDER_PEARL) >= 2;
            case EMBER -> count(p, Items.BLAZE_POWDER) >= 3;
            case CRYSTAL -> count(p, Items.AMETHYST_SHARD) >= 4;
            case SKY -> count(p, Items.FEATHER) >= 6;
        };
    }

    public void pay(ServerPlayer p) {
        if (p.getAbilities().instabuild) return;
        switch (this) {
            case BLOOD -> p.setHealth(p.getHealth() - 8.0f);
            case HUNGER -> p.getFoodData().setFoodLevel(p.getFoodData().getFoodLevel() - 10);
            case EXPERIENCE -> p.giveExperienceLevels(-5);
            case VOID -> consume(p, Items.ENDER_PEARL, 2);
            case EMBER -> consume(p, Items.BLAZE_POWDER, 3);
            case CRYSTAL -> consume(p, Items.AMETHYST_SHARD, 4);
            case SKY -> consume(p, Items.FEATHER, 6);
        }
    }

    private static void buff(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                             int seconds, int amplifier) {
        p.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier));
    }

    public void reward(ServerPlayer p) {
        switch (this) {
            case BLOOD -> buff(p, MobEffects.STRENGTH, 14, 1);
            case HUNGER -> buff(p, MobEffects.SPEED, 14, 1);
            case EXPERIENCE -> buff(p, MobEffects.RESISTANCE, 14, 1);
            case VOID -> {
                buff(p, MobEffects.INVISIBILITY, 16, 0);
                buff(p, MobEffects.SPEED, 16, 0);
            }
            case EMBER -> {
                buff(p, MobEffects.FIRE_RESISTANCE, 30, 0);
                buff(p, MobEffects.STRENGTH, 16, 0);
            }
            case CRYSTAL -> {
                buff(p, MobEffects.HASTE, 20, 2);
                buff(p, MobEffects.ABSORPTION, 20, 0);
            }
            case SKY -> {
                buff(p, MobEffects.SLOW_FALLING, 30, 0);
                buff(p, MobEffects.JUMP_BOOST, 20, 1);
            }
        }
    }
}
