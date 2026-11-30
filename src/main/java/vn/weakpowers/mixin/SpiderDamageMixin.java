package vn.weakpowers.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vn.weakpowers.PowerKind;
import vn.weakpowers.PowerState;

/** Eight monster-specific raw-damage niches. No extra hit, no effect on players. */
@Mixin(LivingEntity.class)
public abstract class SpiderDamageMixin {
    @ModifyVariable(method="hurtServer",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private float weakpowers$hunterBonus(float amount,ServerLevel level,DamageSource source){
        if(!(source.getEntity() instanceof ServerPlayer attacker)
                ||source.getDirectEntity()!=attacker)return amount;
        EntityType<?> type=((LivingEntity)(Object)this).getType();
        if((type==EntityType.SPIDER||type==EntityType.CAVE_SPIDER)
                &&PowerState.hasNormal(attacker,PowerKind.SPIDER_HUNTER))return amount+1.0f;
        if((type==EntityType.SKELETON||type==EntityType.STRAY||type==EntityType.WITHER_SKELETON)
                &&PowerState.hasNormal(attacker,PowerKind.SKELETON_HUNTER))return amount+1.0f;
        if((type==EntityType.ZOMBIE||type==EntityType.HUSK||type==EntityType.DROWNED)
                &&PowerState.hasNormal(attacker,PowerKind.ZOMBIE_HUNTER))return amount+1.0f;
        if(type==EntityType.CREEPER
                &&PowerState.hasNormal(attacker,PowerKind.CREEPER_HUNTER))return amount+1.5f;
        if(type==EntityType.ENDERMAN
                &&PowerState.hasNormal(attacker,PowerKind.ENDER_HUNTER))return amount+2.0f;
        if(type==EntityType.BLAZE
                &&PowerState.hasNormal(attacker,PowerKind.BLAZE_HUNTER))return amount+1.5f;
        if((type==EntityType.SILVERFISH||type==EntityType.ENDERMITE)
                &&PowerState.hasNormal(attacker,PowerKind.BUG_HUNTER))return amount+1.5f;
        if((type==EntityType.PILLAGER||type==EntityType.VINDICATOR||type==EntityType.EVOKER)
                &&PowerState.hasNormal(attacker,PowerKind.RAIDER_HUNTER))return amount+1.0f;
        return amount;
    }
}
