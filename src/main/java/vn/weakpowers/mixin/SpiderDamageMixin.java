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
        if((Object)this instanceof ServerPlayer defender){
            if(source.is(DamageTypeTags.IS_EXPLOSION)
                    &&PowerState.hasNormal(defender,PowerKind.BLAST_GUARD))amount*=.80f;
            if(source.is(DamageTypeTags.IS_PROJECTILE)
                    &&PowerState.hasNormal(defender,PowerKind.PROJECTILE_GUARD))amount*=.80f;
            if(source.is(DamageTypes.DROWN)
                    &&PowerState.hasNormal(defender,PowerKind.DROWN_GUARD))amount*=.60f;
            if(source.is(DamageTypes.FREEZE)
                    &&PowerState.hasNormal(defender,PowerKind.FROST_GUARD))amount*=.60f;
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
        // Ten additional narrowly targeted combat talents.
        if(type==EntityType.WITCH
                &&PowerState.hasNormal(attacker,PowerKind.WITCH_HUNTER))amount+=1.5f;
        if(type==EntityType.PHANTOM
                &&PowerState.hasNormal(attacker,PowerKind.PHANTOM_HUNTER))amount+=2.0f;
        if((type==EntityType.SLIME||type==EntityType.MAGMA_CUBE)
                &&PowerState.hasNormal(attacker,PowerKind.SLIME_HUNTER))amount+=1.5f;
        if((type==EntityType.GUARDIAN||type==EntityType.ELDER_GUARDIAN)
                &&PowerState.hasNormal(attacker,PowerKind.GUARDIAN_HUNTER))amount+=1.5f;
        if(type==EntityType.GHAST
                &&PowerState.hasNormal(attacker,PowerKind.GHAST_HUNTER))amount+=2.0f;
        if((type==EntityType.PIGLIN||type==EntityType.PIGLIN_BRUTE
                ||type==EntityType.ZOMBIFIED_PIGLIN)
                &&PowerState.hasNormal(attacker,PowerKind.PIGLIN_HUNTER))amount+=1.0f;
        if((type==EntityType.HOGLIN||type==EntityType.ZOGLIN)
                &&PowerState.hasNormal(attacker,PowerKind.HOGLIN_HUNTER))amount+=1.5f;
        if(type==EntityType.SHULKER
                &&PowerState.hasNormal(attacker,PowerKind.SHULKER_HUNTER))amount+=2.0f;
        if(type==EntityType.VEX
                &&PowerState.hasNormal(attacker,PowerKind.VEX_HUNTER))amount+=2.0f;
        if(type==EntityType.BREEZE
                &&PowerState.hasNormal(attacker,PowerKind.BREEZE_HUNTER))amount+=1.5f;
        return amount;
    }
}
