package vn.weakpowers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;

/**
 * Always-on situational talents. Conditions describe when their automatic
 * benefits matter; they are NOT manually activated skills.
 */
public final class PassiveEngine {
    private PassiveEngine(){}
    public static void tickPlayer(ServerPlayer p){
        if(p.tickCount%20!=0||!p.isAlive()||p.isSpectator())return;
        if(PowerState.hasNormal(p,PowerKind.NIGHT_EYES)){
            long daytime=p.level().getDayTime()%24000L;
            if(daytime>=13000&&daytime<=23000)
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,100,0,true,false));
        }
        if(PowerState.hasNormal(p,PowerKind.DEEP_BREATH)&&p.isUnderWater())
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,100,0,true,false));
        if(PowerState.hasNormal(p,PowerKind.RAIN_RUNNER)&&
                p.level().isRainingAt(p.blockPosition()))
            p.addEffect(new MobEffectInstance(MobEffects.SPEED,60,0,true,false));
        if(PowerState.hasNormal(p,PowerKind.FEATHER_STEP)&&p.fallDistance>2.0F)
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,60,0,true,false));
        var block=p.level().getBlockState(p.blockPosition().below());
        if(PowerState.hasNormal(p,PowerKind.SNOW_STEP)&&
                (block.is(Blocks.SNOW)||block.is(Blocks.SNOW_BLOCK)))
            p.addEffect(new MobEffectInstance(MobEffects.SPEED,60,0,true,false));
        if(PowerState.hasNormal(p,PowerKind.MAGMA_GUARD)&&block.is(Blocks.MAGMA_BLOCK))
            p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,80,0,true,false));
        if(PowerState.hasNormal(p,PowerKind.MUD_WALKER)&&block.is(Blocks.MUD))
            p.addEffect(new MobEffectInstance(MobEffects.SPEED,60,0,true,false));
        if(PowerState.hasNormal(p,PowerKind.WATER_GLIDER)&&p.isUnderWater())
            p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,80,0,true,false));
    }
}
