package vn.weakpowers;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Seven immediately usable buff contracts, each with its own strategic
 * drawback. They do not manipulate the chosen passive powers.
 * Consuming the contract item is the only material cost on right-click.
 */
public enum PactKind {
    BLOOD("blood","Khế Ước Dũng Lực"),
    HUNGER("hunger","Khế Ước Tốc Hành"),
    EXPERIENCE("experience","Khế Ước Thiết Bích"),
    VOID("void","Khế Ước Hư Ảnh"),
    EMBER("ember","Khế Ước Khai Phá"),
    CRYSTAL("crystal","Khế Ước Tái Sinh"),
    SKY("sky","Khế Ước Phi Hành");

    public final String key,title;
    PactKind(String key,String title){this.key=key;this.title=title;}
    public static PactKind byKey(String key){
        for(PactKind pact:values())if(pact.key.equals(key))return pact;
        return null;
    }
    private static void buff(ServerPlayer p,net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> type,
                             int seconds,int amp){
        p.addEffect(new MobEffectInstance(type,seconds*20,amp));
    }
    public boolean activate(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator())return false;
        switch(this){
            case BLOOD -> {
                buff(p,MobEffects.STRENGTH,25,1);
                buff(p,MobEffects.SLOWNESS,15,1);
            }
            case HUNGER -> {
                buff(p,MobEffects.SPEED,25,1);
                buff(p,MobEffects.HUNGER,30,0);
            }
            case EXPERIENCE -> {
                buff(p,MobEffects.RESISTANCE,16,1);
                buff(p,MobEffects.SLOWNESS,20,1);
            }
            case VOID -> {
                buff(p,MobEffects.INVISIBILITY,28,0);
                buff(p,MobEffects.BLINDNESS,6,0);
            }
            case EMBER -> {
                buff(p,MobEffects.HASTE,45,2);
                buff(p,MobEffects.WEAKNESS,30,0);
            }
            case CRYSTAL -> {
                buff(p,MobEffects.REGENERATION,15,1);
                buff(p,MobEffects.ABSORPTION,30,0);
                buff(p,MobEffects.MINING_FATIGUE,20,0);
            }
            case SKY -> {
                buff(p,MobEffects.JUMP_BOOST,30,2);
                buff(p,MobEffects.SLOW_FALLING,30,0);
                buff(p,MobEffects.WEAKNESS,30,0);
            }
        }
        p.displayClientMessage(Component.literal("§b"+title+"§7: đã nhận buff và cái giá tương ứng."),true);
        return true;
    }
}
