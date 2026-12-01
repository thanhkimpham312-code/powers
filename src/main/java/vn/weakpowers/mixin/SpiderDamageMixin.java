package vn.weakpowers.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vn.weakpowers.PowerKind;
import vn.weakpowers.PowerState;

/** Targeted damage + environment-specific resistance, no status buffs. */
@Mixin(LivingEntity.class)
public abstract class SpiderDamageMixin {
    @ModifyVariable(method="hurtServer",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private float weakpowers$specialtyDamage(float amount,ServerLevel level,DamageSource source){
        if((Object)this instanceof ServerPlayer victim){
            if(source.is(DamageTypes.FALL)
                    &&PowerState.hasNormal(victim,PowerKind.FEATHER_STEP))amount*=.70f;
            if(source.is(DamageTypeTags.IS_FIRE)
                    &&PowerState.hasNormal(victim,PowerKind.MAGMA_GUARD))amount*=.70f;
        }
        if(!(source.getEntity() instanceof ServerPlayer attacker)
                ||source.getDirectEntity()!=attacker)return amount;
        EntityType<?> type=((LivingEntity)(Object)this).getType();
        if((type==EntityType.SPIDER||type==EntityType.CAVE_SPIDER)
                &&PowerState.hasNormal(attacker,PowerKind.SPIDER_HUNTER))amount+=1.0f;
        if((type==EntityType.SKELETON||type==EntityType.STRAY||type==EntityType.WITHER_SKELETON)
                &&PowerState.hasNormal(attacker,PowerKind.SKELETON_HUNTER))amount+=1.0f;
        if((type==EntityType.ZOMBIE||type==EntityType.HUSK||type==EntityType.DROWNED)
                &&PowerState.hasNormal(attacker,PowerKind.ZOMBIE_HUNTER))amount+=1.0f;
        if(type==EntityType.CREEPER
                &&PowerState.hasNormal(attacker,PowerKind.CREEPER_HUNTER))amount+=1.5f;
        if(type==EntityType.ENDERMAN
                &&PowerState.hasNormal(attacker,PowerKind.ENDER_HUNTER))amount+=2.0f;
        if(type==EntityType.BLAZE
                &&PowerState.hasNormal(attacker,PowerKind.BLAZE_HUNTER))amount+=1.5f;
        if((type==EntityType.SILVERFISH||type==EntityType.ENDERMITE)
                &&PowerState.hasNormal(attacker,PowerKind.BUG_HUNTER))amount+=1.5f;
        if((type==EntityType.PILLAGER||type==EntityType.VINDICATOR||type==EntityType.EVOKER)
                &&PowerState.hasNormal(attacker,PowerKind.RAIDER_HUNTER))amount+=1.0f;
        if(attacker.isUnderWater()&&((Object)this instanceof Monster)
                &&PowerState.hasNormal(attacker,PowerKind.WATER_GLIDER))amount+=1.0f;
        return amount;
    }
}
