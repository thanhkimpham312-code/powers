package vn.weakpowers;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;

/**
 * Seven distinct positive buff contracts. Their ONLY price is meeting
 * challenging activation conditions. No negative effects, blood/XP/resource
 * charges, or cooldown penalties; the item is consumed only on success.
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
                             int seconds,int amplifier){
        p.addEffect(new MobEffectInstance(type,seconds*20,amplifier));
    }
    private boolean ready(ServerPlayer p){
        var level=p.level();
        var below=level.getBlockState(p.blockPosition().below());
        long time=level.getDayTime()%24000L;
        return switch(this){
            // A low-health close combat situation is a tactical risk.
            case BLOOD -> p.getHealth()<=p.getMaxHealth()*0.50f
                    &&level.getEntitiesOfClass(Monster.class,
                        new AABB(p.blockPosition()).inflate(7),Monster::isAlive).size()>=1;
            // Sprinting above ground while not starving.
            case HUNGER -> p.isSprinting()&&p.getFoodData().getFoodLevel()>=14
                    &&p.getBlockY()>=64;
            // Hold a shield in the off hand and be outnumbered.
            case EXPERIENCE -> p.getOffhandItem().is(Items.SHIELD)
                    &&level.getEntitiesOfClass(Monster.class,
                        new AABB(p.blockPosition()).inflate(8),Monster::isAlive).size()>=2;
            // Hide during real night while crouching; usable in single player.
            case VOID -> time>=13000&&time<=23000&&p.isShiftKeyDown();
            // Mining far below ground, pickaxe in off hand.
            case EMBER -> p.getBlockY()<=32&&p.getOffhandItem().is(Items.IRON_PICKAXE);
            // Injured and standing atop naturally obtainable amethyst.
            case CRYSTAL -> p.getHealth()<=p.getMaxHealth()*0.50f&&below.is(Blocks.AMETHYST_BLOCK);
            // A high perch and feather in the off hand.
            case SKY -> p.getBlockY()>=100&&p.getOffhandItem().is(Items.FEATHER);
        };
    }
    public boolean activate(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator())return false;
        if(!ready(p)){
            p.displayClientMessage(Component.literal("§eChưa đủ điều kiện kích hoạt "+title+
                    ". Xem yêu cầu trong mô tả vật phẩm."),true);
            return false;
        }
        switch(this){
            case BLOOD -> buff(p,MobEffects.STRENGTH,25,1);
            case HUNGER -> buff(p,MobEffects.SPEED,25,1);
            case EXPERIENCE -> buff(p,MobEffects.RESISTANCE,16,1);
            case VOID -> buff(p,MobEffects.INVISIBILITY,28,0);
            case EMBER -> buff(p,MobEffects.HASTE,45,2);
            case CRYSTAL -> {
                buff(p,MobEffects.REGENERATION,15,1);
                buff(p,MobEffects.ABSORPTION,30,0);
            }
            case SKY -> {
                buff(p,MobEffects.JUMP_BOOST,30,2);
                buff(p,MobEffects.SLOW_FALLING,30,0);
            }
        }
        p.displayClientMessage(Component.literal("§b"+title+"§a đã kích hoạt!"),true);
        return true;
    }
}
