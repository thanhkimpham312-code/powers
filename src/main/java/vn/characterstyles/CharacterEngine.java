package vn.characterstyles;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import vn.characterstyles.network.CharacterStatePayload;

/** Authoritative rules and persistent scoreboard-tag character choice. */
public final class CharacterEngine {
    private static final String SELECTED="characterstyles.selected.";
    private static final String COSTUME="characterstyles.costume.";
    private static final String ASSASSIN_UNLOCKED="characterstyles.unlocked.toandaden";
    private static final Identifier ASSASSIN_HP_ID=
            Identifier.fromNamespaceAndPath("characterstyles","toandaden_five_hearts");
    private static final AttributeModifier ASSASSIN_HP_MODIFIER=
            new AttributeModifier(ASSASSIN_HP_ID,-10.0,AttributeModifier.Operation.ADD_VALUE);
    private static final Map<UUID,Long> CAST_UNTIL=new HashMap<>();
    private static final Map<UUID,Long> CHANGE_UNTIL=new HashMap<>();
    private static final int CHANGE_LOCK=30*20;
    private CharacterEngine(){}

    public static boolean assassinUnlocked(ServerPlayer player){
        return player.getTags().contains(ASSASSIN_UNLOCKED);
    }
    /** Preserve existing players who already chose the assassin in 0.2.0. */
    public static void migrateLegacyAssassin(ServerPlayer player){
        if(selected(player)==CharacterKind.ASSASSIN)
            player.addTag(ASSASSIN_UNLOCKED);
    }
    public static CharacterKind selected(ServerPlayer player){
        for(String tag:player.getTags()){
            if(tag.startsWith(SELECTED)){
                CharacterKind kind=CharacterKind.byId(tag.substring(SELECTED.length()));
                if(kind!=null)return kind;
            }
        }
        return null;
    }
    private static void message(ServerPlayer p,String value){
        p.displayClientMessage(Component.literal(value),false);
    }
    public static long secondsLeft(ServerPlayer p){
        return Math.max(0,(CAST_UNTIL.getOrDefault(p.getUUID(),0L)-p.level().getGameTime()+19)/20);
    }
    public static long changeSecondsLeft(ServerPlayer p){
        return Math.max(0,(CHANGE_UNTIL.getOrDefault(p.getUUID(),0L)-p.level().getGameTime()+19)/20);
    }
    public static void sendState(ServerPlayer p){
        CharacterKind kind=selected(p);
        ServerPlayNetworking.send(p,new CharacterStatePayload(
                (kind==null?"":kind.id)+"|"+secondsLeft(p)+"|"+
                changeSecondsLeft(p)+"|"+(assassinUnlocked(p)?"1":"0")));
    }
    /**
     * Passive SON triggers automatically on the next qualifying hostile hit.
     * The cooldown begins when a hit is actually blocked, not when selecting
     * the character. No keybind, pending shield, or button is involved.
     */
    public static boolean consumeSonBlock(ServerPlayer p,DamageSource source){
        if(selected(p)!=CharacterKind.ASSASSIN || secondsLeft(p)>0)return false;
        if(!(source.getEntity() instanceof Monster)
                &&!(source.getEntity() instanceof ServerPlayer))return false;
        if(source.getEntity()==p)return false;
        CAST_UNTIL.put(p.getUUID(),p.level().getGameTime()+20L*60);
        p.level().sendParticles(ParticleTypes.SMOKE,p.getX(),p.getY()+1,p.getZ(),
                35,.5,.8,.5,.035);
        p.displayClientMessage(Component.literal("§8SON §ađã chặn một đòn! Hồi 60 giây."),true);
        sendState(p);
        return true;
    }

    /** The gem is consumed exactly once to unlock and equip toandaden. */
    public static boolean activateGem(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator())return false;
        if(assassinUnlocked(p)){
            p.displayClientMessage(Component.literal(
                    "§eĐã mở khóa toandaden. Có thể chọn lại trong menu C."),true);
            return false;
        }
        if(selected(p)!=null && changeSecondsLeft(p)>0){
            message(p,"§eChưa thể kích hoạt Gem: còn "+changeSecondsLeft(p)+
                    " giây trước khi được đổi nhân vật.");
            return false;
        }
        p.addTag(ASSASSIN_UNLOCKED);
        if(choose(p,CharacterKind.ASSASSIN)){
            message(p,"§8Hidden Gem – toandaden §ađã mở khóa Sát Thủ vĩnh viễn!");
            return true;
        }
        p.removeTag(ASSASSIN_UNLOCKED);
        return false;
    }

    /** Reversible, transient modifier; never overwrites vanilla max health. */
    private static void syncAssassinStats(ServerPlayer p,boolean enabled){
        AttributeInstance hp=p.getAttribute(Attributes.MAX_HEALTH);
        if(hp!=null){
            if(enabled&&!hp.hasModifier(ASSASSIN_HP_ID))
                hp.addTransientModifier(ASSASSIN_HP_MODIFIER);
            else if(!enabled&&hp.hasModifier(ASSASSIN_HP_ID))
                hp.removeModifier(ASSASSIN_HP_ID);
        }
        if(enabled){
            if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
            if(p.getFoodData().getFoodLevel()>15)p.getFoodData().setFoodLevel(15);
        }
    }

    private static void grantCostume(ServerPlayer p,CharacterKind kind){
        String key=COSTUME+kind.id;
        if(p.getTags().contains(key))return;
        p.addTag(key);
        ItemStack outfit=new ItemStack(Items.LEATHER_CHESTPLATE);
        outfit.set(DataComponents.DYED_COLOR,new DyedItemColor(kind.outfitColor));
        outfit.set(DataComponents.CUSTOM_NAME,Component.literal("Áo nhân vật: "+kind.title));
        if(!p.getInventory().add(outfit))p.drop(outfit,false);
        message(p,"§bĐã nhận áo ngoại hình của "+kind.title+
                " trong túi đồ (tự mặc nếu thích; không thay giáp hiện tại).");
    }
    public static boolean choose(ServerPlayer p,CharacterKind choice){
        if(choice==null||!p.isAlive()||p.isSpectator())return false;
        CharacterKind old=selected(p);
        if(choice==CharacterKind.ASSASSIN&&!assassinUnlocked(p)){
            message(p,"§cCần Hidden Gem – toandaden để mở khóa nhân vật này.");
            return false;
        }
        if(old==choice){
            message(p,"§eBạn đang chơi nhân vật này.");
            return false;
        }
        if(old!=null&&changeSecondsLeft(p)>0){
            message(p,"§eĐổi nhân vật sau "+changeSecondsLeft(p)+" giây.");
            return false;
        }
        for(String tag:new ArrayList<>(p.getTags()))
            if(tag.startsWith(SELECTED))p.removeTag(tag);
        p.addTag(SELECTED+choice.id);
        syncAssassinStats(p,choice==CharacterKind.ASSASSIN);
        // Switching never resets an existing skill cooldown.
        long now=p.level().getGameTime();
        CHANGE_UNTIL.put(p.getUUID(),now+CHANGE_LOCK);
        if(old!=null)CAST_UNTIL.put(p.getUUID(),
                Math.max(CAST_UNTIL.getOrDefault(p.getUUID(),0L),now+80));
        grantCostume(p,choice);
        message(p,"§aĐã chọn "+choice.title+"."+
                (choice==CharacterKind.ASSASSIN
                    ?" SON tự động chặn 1 đòn khi hết hồi chiêu."
                    :" Phím R: "+choice.skillName+"."));
        sendState(p);
        return true;
    }
    private static List<Monster> monsters(ServerPlayer p,int radius){
        return p.level().getEntitiesOfClass(Monster.class,
                new AABB(p.blockPosition()).inflate(radius),Monster::isAlive);
    }
    public static void cast(ServerPlayer p){
        CharacterKind kind=selected(p);
        if(kind==null){
            message(p,"§eNhấn C để chọn một nhân vật trước.");
            return;
        }
        if(!p.isAlive()||p.isSpectator())return;
        if(secondsLeft(p)>0){
            p.displayClientMessage(Component.literal("§eHồi chiêu: "+secondsLeft(p)+"s"),true);
            return;
        }
        ServerLevel level=p.level();
        List<Monster> targets;
        if(kind==CharacterKind.ASSASSIN){
            p.displayClientMessage(Component.literal("§eSON là nội tại tự động, không cần nhấn phím."),true);
            return;
        }
        switch(kind){
            case ASSASSIN -> { return; }
            case WIND -> {
                Vec3 direction=p.getLookAngle();
                Vec3 horizontal=new Vec3(direction.x,0,direction.z);
                if(horizontal.lengthSqr()<0.01)horizontal=new Vec3(0,0,1);
                horizontal=horizontal.normalize();
                // A short horizontal push rather than teleporting through walls.
                p.push(horizontal.x*1.35,0.18,horizontal.z*1.35);
                p.addEffect(new MobEffectInstance(MobEffects.SPEED,100,1));
                for(Monster mob:monsters(p,6)){
                    Vec3 away=mob.position().subtract(p.position());
                    if(away.lengthSqr()<0.01)continue;
                    away=away.normalize();
                    mob.push(away.x*1.75,0.32,away.z*1.75);
                }
                level.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+1,p.getZ(),
                        45,1.0,0.6,1.0,0.12);
            }
            case FLAME -> {
                targets=monsters(p,8);
                if(targets.isEmpty()){
                    p.displayClientMessage(Component.literal("§eKhông có quái gần để dùng Viêm Hoàn."),true);
                    return;
                }
                for(Monster mob:targets)mob.setRemainingFireTicks(120);
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,160,0));
                level.sendParticles(ParticleTypes.FLAME,p.getX(),p.getY()+1,p.getZ(),
                        75,2.6,1.0,2.6,0.09);
            }
            case STONE -> {
                targets=monsters(p,7);
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,180,1));
                p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,120,1));
                for(Monster mob:targets)
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,120,2));
                level.sendParticles(ParticleTypes.CRIT,p.getX(),p.getY()+0.8,p.getZ(),
                        65,1.7,0.7,1.7,0.1);
            }
        }
        CAST_UNTIL.put(p.getUUID(),p.level().getGameTime()+20L*kind.skillCooldownSeconds);
        p.displayClientMessage(Component.literal("§b"+kind.skillName+" §7("+
                kind.skillCooldownSeconds+"s hồi chiêu)"),true);
        sendState(p);
    }
    public static void tick(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator())return;
        CharacterKind kind=selected(p);
        // Restore temporary attributes after respawn and remove on class change.
        syncAssassinStats(p,kind==CharacterKind.ASSASSIN);
        if(kind==null)return;
        if(p.tickCount%20==0){
            switch(kind){
                case ASSASSIN -> {
                    p.addEffect(new MobEffectInstance(MobEffects.SPEED,60,1,true,false));
                    p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE,60,2,true,false));
                }
                case WIND -> {
                    if(p.isSprinting())
                        p.addEffect(new MobEffectInstance(MobEffects.SPEED,48,0,true,false));
                }
                case FLAME -> p.addEffect(
                        new MobEffectInstance(MobEffects.FIRE_RESISTANCE,60,0,true,false));
                case STONE -> p.addEffect(
                        new MobEffectInstance(MobEffects.RESISTANCE,60,0,true,false));
            }
        }
        if(p.tickCount%24==0){
            var particle=switch(kind){
                case ASSASSIN -> ParticleTypes.SMOKE;
                case WIND -> ParticleTypes.CLOUD;
                case FLAME -> ParticleTypes.FLAME;
                case STONE -> ParticleTypes.CRIT;
            };
            p.level().sendParticles(particle,p.getX(),p.getY()+1.1,p.getZ(),
                    2,.24,.35,.24,.012);
        }
    }
    public static void onAction(ServerPlayer player,String action){
        if(action==null||action.length()>36)return;
        if(action.equals("cast"))cast(player);
        else if(action.startsWith("select:"))
            choose(player,CharacterKind.byId(action.substring("select:".length())));
        sendState(player);
    }
    public static void clearRuntime(ServerPlayer p){
        CAST_UNTIL.remove(p.getUUID());
        CHANGE_UNTIL.remove(p.getUUID());
    }
}
