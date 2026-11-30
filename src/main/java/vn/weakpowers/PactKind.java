package vn.weakpowers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Binding vows exchange a PLAYER debuff or ABILITY limitation for a stronger
 * next activation. No diamonds, XP, food, health, or other resource costs.
 */
public enum PactKind {
    BLOOD("blood","Bộc Phát",
            1.85,1.0,1.0,1.0,0),
    HUNGER("hunger","Trường Hiệu",
            1.20,1.25,2.0,1.0,0),
    EXPERIENCE("experience","Viễn Vực",
            1.15,2.1,1.0,1.0,0),
    VOID("void","Ẩn Tầm",
            1.35,1.65,0.70,1.0,0),
    EMBER("ember","Quá Tải",
            1.7,1.0,0.65,1.0,0),
    CRYSTAL("crystal","Phong Ấn",
            1.5,1.3,1.4,1.9,15),
    SKY("sky","Gia Tốc",
            1.20,1.25,0.50,0.45,0);

    public final String key,title;
    public final double potency,range,duration,cooldown;
    /** Penalty applied to zero-cooldown conditional techniques only. */
    public final int extraCooldownSeconds;
    PactKind(String key,String title,double potency,double range,double duration,
             double cooldown,int extraCooldownSeconds){
        this.key=key;this.title=title;this.potency=potency;
        this.range=range;this.duration=duration;this.cooldown=cooldown;
        this.extraCooldownSeconds=extraCooldownSeconds;
    }
    public static PactKind byKey(String s){
        for(PactKind p:values())if(p.key.equals(s))return p;
        return null;
    }

    /** The vow itself is the only consumed item. The downside is a debuff. */
    public void applyDrawback(ServerPlayer p){
        switch(this){
            case BLOOD -> p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 1));
            case HUNGER -> p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 500, 1));
            case EXPERIENCE -> p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 140, 0));
            case VOID -> p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 260, 0));
            case EMBER -> {
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 240, 1));
                p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0));
            }
            case CRYSTAL -> p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 400, 1));
            case SKY -> p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 340, 1));
        }
    }
}
