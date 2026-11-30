package vn.weakpowers.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vn.weakpowers.PowerKind;
import vn.weakpowers.PowerState;

/** An extra exactly 1 raw damage on player's attacks against spiders. */
@Mixin(LivingEntity.class)
public abstract class SpiderDamageMixin {
    @ModifyVariable(method="hurtServer",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private float weakpowers$spiderBonus(float amount,ServerLevel level,DamageSource source){
        if((Object)this instanceof Spider
                &&source.getEntity() instanceof ServerPlayer attacker
                &&PowerState.hasNormal(attacker,PowerKind.SPIDER_HUNTER)){
            return amount+1.0f;
        }
        return amount;
    }
}
