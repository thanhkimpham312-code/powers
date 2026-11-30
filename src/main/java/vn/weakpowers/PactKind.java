package vn.weakpowers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Binding vows are generic strategic tradeoffs, independent of the chosen
 * power. Numerical multipliers apply to ordinary and engineered gene powers.
 */
public enum PactKind {
    BLOOD("blood", "blood_pact", 1.80, 1.0, 1.0, 1.35),
    HUNGER("hunger", "hunger_pact", 1.20, 1.25, 1.60, 1.0),
    EXPERIENCE("experience", "experience_pact", 1.15, 1.75, 1.10, 1.25),
    VOID("void", "void_pact", 1.30, 2.0, 0.70, 1.15),
    EMBER("ember", "ember_pact", 1.75, 1.15, 0.70, 1.30),
    CRYSTAL("crystal", "crystal_pact", 1.50, 1.35, 1.50, 1.50),
    SKY("sky", "sky_pact", 1.15, 1.30, 0.80, 0.55);

    public final String key, itemId;
    public final double potency, range, duration, cooldown;
    PactKind(String key, String id, double potency, double range, double duration, double cooldown) {
        this.key=key; itemId=id;
        this.potency=potency; this.range=range;
        this.duration=duration; this.cooldown=cooldown;
    }
    public static PactKind byKey(String key) {
        for (PactKind p: values()) if (p.key.equals(key)) return p;
        return null;
    }
    private static int count(ServerPlayer p, Item item) {
        int n=0;
        for (int i=0;i<p.getInventory().getContainerSize();i++) {
            ItemStack stack=p.getInventory().getItem(i);
            if(stack.is(item)) n+=stack.getCount();
        }
        return n;
    }
    private static void consume(ServerPlayer p, Item item, int n) {
        if (p.getAbilities().instabuild) return;
        for(int i=0;i<p.getInventory().getContainerSize() && n>0;i++) {
            ItemStack stack=p.getInventory().getItem(i);
            if(!stack.is(item)) continue;
            int use=Math.min(stack.getCount(),n); stack.shrink(use); n-=use;
        }
    }
    public boolean canPay(ServerPlayer p) {
        if (p.getAbilities().instabuild) return true;
        return switch(this) {
            case BLOOD -> p.getHealth()>8;
            case HUNGER -> p.getFoodData().getFoodLevel()>=10;
            case EXPERIENCE -> p.experienceLevel>=5;
            case VOID -> count(p,Items.ENDER_PEARL)>=2;
            case EMBER -> count(p,Items.BLAZE_POWDER)>=3;
            case CRYSTAL -> count(p,Items.AMETHYST_SHARD)>=4;
            case SKY -> count(p,Items.FEATHER)>=6;
        };
    }
    public void pay(ServerPlayer p) {
        if (!p.getAbilities().instabuild) {
            switch(this) {
                case BLOOD -> p.setHealth(p.getHealth()-8);
                case HUNGER -> p.getFoodData().setFoodLevel(p.getFoodData().getFoodLevel()-10);
                case EXPERIENCE -> p.giveExperienceLevels(-5);
                case VOID -> consume(p,Items.ENDER_PEARL,2);
                case EMBER -> consume(p,Items.BLAZE_POWDER,3);
                case CRYSTAL -> consume(p,Items.AMETHYST_SHARD,4);
                case SKY -> consume(p,Items.FEATHER,6);
            }
        }
        // A tactical drawback applied immediately to the user, on top of
        // the technique's reduced duration or extended cooldown.
        switch(this) {
            case BLOOD -> p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 1));
            case HUNGER -> p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 400, 1));
            case EXPERIENCE -> p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 500, 0));
            case VOID -> p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160, 0));
            case EMBER -> p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, 1));
            case CRYSTAL -> p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 500, 1));
            case SKY -> p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 1));
        }
    }
}
