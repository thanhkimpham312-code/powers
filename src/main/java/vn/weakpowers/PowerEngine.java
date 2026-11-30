package vn.weakpowers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * All collected normal abilities are checked independently, while one selected
 * gene casts on G. Special abilities have ZERO base cooldown and must be
 * rearmed by breaking at least one trigger condition between casts.
 */
public final class PowerEngine {
    private static final Map<String,Long> COOLDOWNS=new HashMap<>();
    private static final Map<UUID,Set<PowerKind>> ARMED=new HashMap<>();
    private static final String VOW_PREFIX="weakpowers.vow.";
    private static final int VOW_DURATION=20*60;
    private PowerEngine(){}

    private record Vow(PactKind pact,long expires,String tag){}

    private static Vow vow(ServerPlayer p){
        Vow result=null;
        for(String tag:new ArrayList<>(p.getTags())){
            if(!tag.startsWith(VOW_PREFIX))continue;
            String[] v=tag.substring(VOW_PREFIX.length()).split(":");
            if(v.length<2){p.removeTag(tag);continue;}
            PactKind kind=PactKind.byKey(v[0]);
            long expiry;
            try{expiry=Long.parseLong(v[v.length-1]);}
            catch(NumberFormatException e){p.removeTag(tag);continue;}
            if(kind==null||p.level().getGameTime()>=expiry){
                p.removeTag(tag);continue;
            }
            if(result==null)result=new Vow(kind,expiry,tag);
            else p.removeTag(tag); // never allow stacked vows
        }
        return result;
    }
    public static String vowDescription(ServerPlayer p){
        Vow v=vow(p);
        if(v==null)return "Không";
        long secs=Math.max(0,(v.expires-p.level().getGameTime()+19)/20);
        return v.pact.title+" ("+secs+"s)";
    }
    public static boolean canSign(ServerPlayer p){return vow(p)==null;}
    public static boolean sign(ServerPlayer p,PactKind kind){
        if(kind==null||!canSign(p))return false;
        // Cost is ONLY a negative status effect or power restriction.
        kind.applyDrawback(p);
        p.addTag(VOW_PREFIX+kind.key+":"+(p.level().getGameTime()+VOW_DURATION));
        p.displayClientMessage(Component.literal("§dĐã ký "+kind.title+
                ": kỹ thuật kế tiếp trong 60 giây được cường hóa, đổi lại debuff."),false);
        return true;
    }

    private static String key(ServerPlayer p,PowerKind power){
        return p.getUUID().toString()+":"+power.id;
    }
    public static boolean ready(ServerPlayer p,PowerKind power){
        return p.level().getGameTime()>=COOLDOWNS.getOrDefault(key(p,power),0L);
    }
    public static long remainingSeconds(ServerPlayer p,PowerKind power){
        return Math.max(0L,(COOLDOWNS.getOrDefault(key(p,power),0L)
                -p.level().getGameTime()+19)/20);
    }
    private static int cooldownTicks(PowerKind power,Vow v){
        if(v==null)return power.cooldownSeconds*20;
        if(power.cooldownSeconds==0)
            return v.pact.extraCooldownSeconds*20;
        return Math.max(0,(int)Math.round(power.cooldownSeconds*20*v.pact.cooldown));
    }
    private static double powerFactor(Vow v){return v==null?1:v.pact.potency;}
    private static double rangeFactor(Vow v){return v==null?1:v.pact.range;}
    private static int duration(int ticks,Vow v){
        return Math.max(1,(int)Math.round(ticks*(v==null?1:v.pact.duration)));
    }
    private static int amplifier(int base,Vow v){
        return Math.max(base,(int)Math.ceil((base+1)*powerFactor(v))-1);
    }
    private static void finish(ServerPlayer p,PowerKind power,Vow boost){
        if(boost!=null)p.removeTag(boost.tag);
        int ticks=cooldownTicks(power,boost);
        if(ticks>0)COOLDOWNS.put(key(p,power),p.level().getGameTime()+ticks);
        else COOLDOWNS.remove(key(p,power));
        p.displayClientMessage(Component.literal("§d"+power.title+
                (boost!=null?" §6[KHẾ ƯỚC: "+boost.pact.title+"]":"" )),true);
        PowerState.sendState(p);
    }
    private static boolean holding(ServerPlayer p,Item i){
        return p.getMainHandItem().is(i)||p.getOffhandItem().is(i);
    }
    private static List<Monster> enemies(ServerPlayer p,double range){
        return p.level().getEntitiesOfClass(Monster.class,
                new AABB(p.blockPosition()).inflate(range), Monster::isAlive);
    }
    private static boolean nearbyWater(ServerPlayer p){
        ServerLevel level=p.level();
        BlockPos pos=p.blockPosition();
        for(BlockPos at:BlockPos.betweenClosed(pos.offset(-4,-1,-4),pos.offset(4,0,4)))
            if(level.getBlockState(at).is(Blocks.WATER))return true;
        return false;
    }
    private static boolean oceanOrRiver(ServerPlayer p){
        var biome=p.level().getBiome(p.blockPosition());
        return biome.is(Biomes.OCEAN)||biome.is(Biomes.RIVER)
                ||biome.is(Biomes.DEEP_OCEAN)||biome.is(Biomes.COLD_OCEAN)
                ||biome.is(Biomes.WARM_OCEAN)||biome.is(Biomes.LUKEWARM_OCEAN);
    }
    private static boolean condition(ServerPlayer p,PowerKind power,int n){
        ServerLevel l=p.level();
        return switch(power){
            case SWAP -> n==0?holding(p,Items.ENDER_PEARL):p.getHealth()<=p.getMaxHealth()/2;
            case STASIS -> n==0?p.isShiftKeyDown():holding(p,Items.CLOCK);
            case GRAVITY -> n==0?!p.onGround()&&p.getDeltaMovement().y<-.45:holding(p,Items.FEATHER);
            case MIRROR -> n==0?l.isRainingAt(p.blockPosition()):holding(p,Items.GLASS_PANE);
            case VOID -> n==0?l.getBiome(p.blockPosition()).is(Biomes.DEEP_DARK):p.isShiftKeyDown();
            case RESONANCE -> n==0?l.getBlockState(p.blockPosition().below()).is(Blocks.AMETHYST_BLOCK)
                    :holding(p,Items.AMETHYST_SHARD);
            case COMPRESS -> n==0?p.blockPosition().getY()<=0:holding(p,Items.ENDER_EYE);
            case SATURATION -> n==0?p.getFoodData().getFoodLevel()<=6:holding(p,Items.HONEY_BOTTLE);
            case LIGHTNING -> n==0?l.isThundering():n==1?holding(p,Items.COPPER_INGOT)
                    :l.getBlockState(p.blockPosition().below()).is(Blocks.COPPER_BLOCK);
            case WALL -> n==0?l.getBlockState(p.blockPosition().below()).is(Blocks.STONE)
                    :n==1?holding(p,Items.SHIELD):enemies(p,8).size()>=2;
            case ICE_PATH -> n==0?l.getBlockState(p.blockPosition().below()).is(Blocks.PACKED_ICE)
                    :n==1?holding(p,Items.SNOWBALL):nearbyWater(p);
            case FIRE_RING -> n==0?l.dimension()==net.minecraft.world.level.Level.NETHER
                    :n==1?holding(p,Items.BLAZE_ROD):p.isShiftKeyDown();
            case WIND_BURST -> n==0?p.getBlockY()>100
                    :n==1?holding(p,Items.FEATHER):p.isSprinting();
            case VINE_SNARE -> n==0?l.getBlockState(p.blockPosition().below()).is(Blocks.MOSS_BLOCK)
                    :n==1?holding(p,Items.VINE):!enemies(p,6).isEmpty();
            case ECHO_PULSE -> n==0?l.getBiome(p.blockPosition()).is(Biomes.DEEP_DARK)
                    :n==1?holding(p,Items.SCULK_SENSOR):!enemies(p,10).isEmpty();
            case WATER_LIFT -> n==0?p.isUnderWater():n==1?holding(p,Items.NAUTILUS_SHELL)
                    :oceanOrRiver(p);
            default -> false;
        };
    }

    public static void tickPlayer(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator())return;
        vow(p); // clear expired vows; no periodic debuff when expired
        Set<PowerKind> fired=ARMED.computeIfAbsent(p.getUUID(),
                unused->EnumSet.noneOf(PowerKind.class));
        // Passive abilities are driven by the mining/damage hooks, not the
        // conditional world-action scan. They never need a cooldown.
        for(PowerKind power:PowerState.ownedNormals(p)){
            if(power.isPassive())continue;
            int waived=PowerState.waivedCondition(p,power);
            boolean all=true;
            int conditions=power.hasThirdCondition()?3:2;
            for(int n=0;n<conditions;n++){
                if(n!=waived&&!condition(p,power,n)){all=false;break;}
            }
            if(!all){fired.remove(power);continue;}
            if(!ready(p,power))continue;
            if(power.isSpecial()&&fired.contains(power))continue;
            Vow buff=vow(p);
            if(activateNormal(p,power,buff)) {
                if(power.isSpecial())fired.add(power);
                finish(p,power,buff);
            }
        }
    }

    private static void effect(ServerPlayer p,net.minecraft.core.Holder<MobEffect> effect,
                               int ticks,int amp){
        p.addEffect(new MobEffectInstance(effect,ticks,amp));
    }
    private static void strike(ServerLevel level,Vec3 pos){
        LightningBolt bolt=EntityType.LIGHTNING_BOLT.create(level,EntitySpawnReason.TRIGGERED);
        if(bolt!=null){bolt.setPos(pos.x,pos.y,pos.z);level.addFreshEntity(bolt);}
    }
    private static int wall(ServerPlayer p,int width,int height,int distance){
        ServerLevel level=p.level();
        Direction forward=p.getDirection(),side=forward.getClockWise();
        BlockPos base=p.blockPosition().relative(forward,distance);
        int count=0;
        for(int x=-width/2;x<=width/2;x++)
            for(int y=0;y<height;y++){
                BlockPos at=base.relative(side,x).above(y);
                if(level.hasChunkAt(at)&&level.getBlockState(at).isAir()){
                    level.setBlockAndUpdate(at,Blocks.STONE_BRICKS.defaultBlockState());count++;
                }
            }
        return count;
    }
    private static boolean freezeWater(ServerPlayer p,Vow v){
        ServerLevel level=p.level();
        BlockPos center=p.blockPosition();
        int count=0,max=(int)Math.min(8,4*rangeFactor(v));
        for(BlockPos at:BlockPos.betweenClosed(center.offset(-max,-1,-max),center.offset(max,0,max))){
            if(count>=Math.min(45,(int)(12*powerFactor(v)*rangeFactor(v))))break;
            if(level.hasChunkAt(at)&&level.getBlockState(at).is(Blocks.WATER)){
                level.setBlockAndUpdate(at,Blocks.FROSTED_ICE.defaultBlockState());count++;
            }
        }
        return count>0;
    }
    private static boolean fireRing(ServerPlayer p,Vow v){
        ServerLevel level=p.level();
        BlockPos center=p.blockPosition().relative(p.getDirection(),3);
        int amount=0,ring=(int)Math.max(1,Math.min(3,Math.ceil(rangeFactor(v))));
        for(int x=-ring;x<=ring;x++)for(int z=-ring;z<=ring;z++){
            if(Math.abs(x)!=ring&&Math.abs(z)!=ring)continue;
            BlockPos at=center.offset(x,0,z);
            if(level.hasChunkAt(at)&&level.getBlockState(at).isAir()
                    &&!level.getBlockState(at.below()).isAir()){
                level.setBlockAndUpdate(at,Blocks.FIRE.defaultBlockState());amount++;
            }
        }
        return amount>0;
    }
    private static boolean vineSnare(ServerPlayer p,Vow v){
        ServerLevel level=p.level();
        int placed=0;
        for(Monster mob:enemies(p,6*rangeFactor(v))){
            BlockPos at=mob.blockPosition();
            if(level.hasChunkAt(at)&&level.getBlockState(at).isAir()){
                level.setBlockAndUpdate(at,Blocks.COBWEB.defaultBlockState());placed++;
            }
        }
        return placed>0;
    }
    private static boolean activateNormal(ServerPlayer p,PowerKind power,Vow v){
        double area=8*rangeFactor(v),force=powerFactor(v);
        List<Monster> mobs=enemies(p,area);
        switch(power){
            case SWAP -> {
                if(mobs.isEmpty())return false;
                Monster mob=mobs.stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
                if(mob==null)return false;
                Vec3 from=p.position(),to=mob.position();
                p.teleportTo(p.level(),to.x,to.y,to.z,Set.of(),p.getYRot(),p.getXRot(),false);
                mob.setPos(from.x,from.y,from.z);
                effect(p,MobEffects.RESISTANCE,duration(160,v),amplifier(0,v));
            }
            case STASIS -> {
                for(Monster mob:mobs)
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,duration(160,v),
                            amplifier(4,v)));
                effect(p,MobEffects.SPEED,duration(160,v),amplifier(1,v));
            }
            case GRAVITY -> {
                if(mobs.isEmpty())return false;
                for(Monster mob:mobs)
                    mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION,duration(100,v),
                            amplifier(0,v)));
                effect(p,MobEffects.SLOW_FALLING,duration(240,v),0);
            }
            case MIRROR -> {
                if(mobs.isEmpty())return false;
                for(Monster mob:mobs){
                    Vec3 d=mob.position().subtract(p.position()).normalize();
                    mob.push(d.x*1.8*force,.35,d.z*1.8*force);
                    mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,duration(200,v),
                            amplifier(1,v)));
                }
                effect(p,MobEffects.RESISTANCE,duration(200,v),amplifier(1,v));
            }
            case VOID -> {
                effect(p,MobEffects.INVISIBILITY,duration(300,v),0);
                effect(p,MobEffects.SPEED,duration(300,v),amplifier(1,v));
            }
            case RESONANCE -> {
                for(Monster mob:mobs){
                    Vec3 d=mob.position().subtract(p.position()).normalize();
                    mob.push(d.x*1.5*force,.25,d.z*1.5*force);
                }
                effect(p,MobEffects.HASTE,duration(320,v),amplifier(2,v));
                effect(p,MobEffects.ABSORPTION,duration(320,v),amplifier(0,v));
            }
            case COMPRESS -> {
                for(Monster mob:mobs){
                    Vec3 d=p.position().subtract(mob.position()).normalize();
                    mob.push(d.x*1.6*force,.1,d.z*1.6*force);
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,duration(220,v),
                            amplifier(1,v)));
                }
                effect(p,MobEffects.STRENGTH,duration(220,v),amplifier(1,v));
            }
            case SATURATION -> {
                effect(p,MobEffects.REGENERATION,duration(240,v),amplifier(1,v));
                effect(p,MobEffects.SATURATION,1,0);
                effect(p,MobEffects.ABSORPTION,duration(240,v),amplifier(0,v));
            }
            case LIGHTNING -> {
                if(mobs.isEmpty())return false;
                Monster target=mobs.stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
                if(target==null)return false;
                for(int i=0;i<Math.min(3,(int)Math.ceil(force));i++)strike(p.level(),target.position());
            }
            case WALL -> {
                int width=(int)Math.ceil(3*force);
                if(width%2==0)width++;
                if(wall(p,Math.min(9,width),2,(int)Math.round(3*rangeFactor(v)))==0)return false;
            }
            case ICE_PATH -> {if(!freezeWater(p,v))return false;}
            case FIRE_RING -> {if(!fireRing(p,v))return false;}
            case WIND_BURST -> {
                if(mobs.isEmpty())return false;
                for(Monster mob:mobs){
                    Vec3 d=mob.position().subtract(p.position()).normalize();
                    mob.push(d.x*2.5*force,.45,d.z*2.5*force);
                }
            }
            case VINE_SNARE -> {if(!vineSnare(p,v))return false;}
            case ECHO_PULSE -> {
                if(mobs.isEmpty())return false;
                for(Monster mob:mobs){
                    mob.addEffect(new MobEffectInstance(MobEffects.GLOWING,duration(200,v),0));
                    mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,duration(200,v),amplifier(1,v)));
                }
            }
            case WATER_LIFT -> {
                if(mobs.isEmpty())return false;
                for(Monster mob:mobs)mob.addEffect(
                        new MobEffectInstance(MobEffects.LEVITATION,duration(120,v),amplifier(1,v)));
                effect(p,MobEffects.DOLPHINS_GRACE,duration(150,v),0);
            }
            default -> {return false;}
        }
        return true;
    }

    private static boolean teleportForward(ServerPlayer player,int maxDistance){
        ServerLevel level=player.level();
        Vec3 look=player.getLookAngle();
        double h=Math.hypot(look.x,look.z);
        if(h<.01)return false;
        Vec3 start=player.getEyePosition();
        Vec3 destination=start.add(look.x/h*maxDistance,0,look.z/h*maxDistance);
        BlockHitResult hit=level.clip(new ClipContext(start,destination,
                ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
        if(hit.getType()!=HitResult.Type.MISS)
            maxDistance=Math.max(0,Math.min(maxDistance,(int)start.distanceTo(hit.getLocation())-1));
        for(int d=maxDistance;d>=2;d--){
            BlockPos base=BlockPos.containing(player.getX()+look.x/h*d,
                    player.getY(),player.getZ()+look.z/h*d);
            for(int dy=1;dy>=-1;dy--){
                BlockPos feet=base.above(dy);
                if(!level.hasChunkAt(feet)||!level.hasChunkAt(feet.below()))continue;
                if(level.getBlockState(feet).isAir()
                        &&level.getBlockState(feet.above()).isAir()
                        &&!level.getBlockState(feet.below()).getCollisionShape(level,feet.below()).isEmpty()){
                    player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,
                            Set.of(),player.getYRot(),player.getXRot(),false);
                    return true;
                }
            }
        }
        return false;
    }

    /** Stable genes: no activation conditions; only one equipped gene is usable. */
    public static void activateGene(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator())return;
        PowerKind gene=PowerState.active(p);
        if(gene==null||!gene.isGene())return;
        if(!ready(p,gene)){
            p.displayClientMessage(Component.literal("§eGen đang hồi: "
                    +remainingSeconds(p,gene)+" giây."),true);
            return;
        }
        Vow boost=vow(p);
        double area=10*rangeFactor(boost),force=powerFactor(boost);
        List<Monster> mobs=enemies(p,area);
        switch(gene){
            case GENE_GRAVITY -> {
                for(Monster mob:mobs)mob.addEffect(new MobEffectInstance(
                        MobEffects.LEVITATION,duration(110,boost),amplifier(0,boost)));
                effect(p,MobEffects.SLOW_FALLING,duration(140,boost),0);
            }
            case GENE_TIME -> {
                if(mobs.isEmpty())return;
                for(Monster mob:mobs){
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,duration(80,boost),6));
                    mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,duration(80,boost),
                            amplifier(2,boost)));
                }
            }
            case GENE_TELEPORT -> {
                if(!teleportForward(p,Math.min(28,(int)Math.round(12*rangeFactor(boost)*force)))){
                    p.displayClientMessage(Component.literal("§eKhông có điểm đáp an toàn."),true);
                    return;
                }
                effect(p,MobEffects.RESISTANCE,duration(60,boost),0);
            }
            case GENE_SPACE -> {
                for(Monster mob:mobs){
                    Vec3 d=mob.position().subtract(p.position()).normalize();
                    mob.push(d.x*2*force,.3,d.z*2*force);
                }
                effect(p,MobEffects.RESISTANCE,duration(120,boost),0);
            }
            case GENE_FIRE -> {
                if(mobs.isEmpty())return;
                for(Monster mob:mobs)mob.setRemainingFireTicks(duration((int)(80*force),boost));
                effect(p,MobEffects.FIRE_RESISTANCE,duration(160,boost),0);
            }
            case GENE_ICE -> {
                if(mobs.isEmpty())return;
                for(Monster mob:mobs)
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,
                            duration(160,boost),amplifier(3,boost)));
            }
            case GENE_ELECTRIC -> {
                if(mobs.isEmpty())return;
                for(Monster mob:mobs){
                    mob.addEffect(new MobEffectInstance(MobEffects.GLOWING,duration(170,boost),0));
                    mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                            duration(170,boost),amplifier(1,boost)));
                    mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION,
                            duration(18,boost),0));
                }
            }
            case GENE_HEAL -> {
                effect(p,MobEffects.REGENERATION,duration(150,boost),amplifier(1,boost));
                effect(p,MobEffects.ABSORPTION,duration(150,boost),0);
            }
            default -> {return;}
        }
        finish(p,gene,boost);
    }
}
