package vn.weakpowers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A binding vow is a PAID, timed commitment to strengthen the NEXT successful
 * activation of the player's current conditional power. It does not bypass
 * activation conditions and it is lost if unused within 60 seconds.
 */
public enum PactKind {
    BLOOD("blood", "blood_pact"), HUNGER("hunger", "hunger_pact"),
    EXPERIENCE("experience", "experience_pact"), VOID("void", "void_pact"),
    EMBER("ember", "ember_pact"), CRYSTAL("crystal", "crystal_pact"),
    SKY("sky", "sky_pact");

    public final String key, itemId;
    PactKind(String key,String id) {this.key=key;this.itemId=id;}
    public static PactKind byKey(String key) {
        for (PactKind p: values()) if (p.key.equals(key)) return p;
        return null;
    }

    private static int count(ServerPlayer p, Item item) {
        int n=0;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack s=p.getInventory().getItem(i);
            if(s.is(item)) n+=s.getCount();
        }
        return n;
    }
    private static void consume(ServerPlayer p, Item item, int amount) {
        if(p.getAbilities().instabuild) return;
        for(int i=0;i<p.getInventory().getContainerSize() && amount>0;i++){
            ItemStack s=p.getInventory().getItem(i);
            if(!s.is(item)) continue;
            int take=Math.min(s.getCount(),amount); s.shrink(take); amount-=take;
        }
    }
    public boolean canPay(ServerPlayer p) {
        if(p.getAbilities().instabuild) return true;
        return switch(this){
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
        if(p.getAbilities().instabuild) return;
        switch(this){
            case BLOOD -> p.setHealth(p.getHealth()-8);
            case HUNGER -> p.getFoodData().setFoodLevel(p.getFoodData().getFoodLevel()-10);
            case EXPERIENCE -> p.giveExperienceLevels(-5);
            case VOID -> consume(p,Items.ENDER_PEARL,2);
            case EMBER -> consume(p,Items.BLAZE_POWDER,3);
            case CRYSTAL -> consume(p,Items.AMETHYST_SHARD,4);
            case SKY -> consume(p,Items.FEATHER,6);
        }
    }
}
