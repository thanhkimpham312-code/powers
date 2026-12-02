package vn.characterstyles;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/**
 * Gem-only powers (no character, costumes, enchant bonuses or selectable GUI).
 * One gem = SON. Second gem = SONHUB, which replaces the key-1 action.
 * All combat decisions are executed on the server.
 */
public final class SonEngine {
    private static final String UNLOCK="characterstyles.son.unlocked";
    private static final String ULTIMATE="characterstyles.son.ultimate";
    private static final String OLD_UNLOCK="characterstyles.unlocked.toandaden";
    private static final String LEGACY_SELECTED="characterstyles.selected.toandaden";
    private static final String TEAM_NAME="songlowred";
    private static final int SON_INTERRUPTED_COOLDOWN=10*20;
    private static final int DOMAIN_DURATION=20*20;
    private static final double SON_RANGE=20.0;
    private static final double DOMAIN_RADIUS=20.0;
    private static final DustParticleOptions DOMAIN_RED=new DustParticleOptions(0xFA263B,1.6f);

    /** A mark remains active without a timer until the target attacks. */
    private record Mark(LivingEntity target) {}
    private static final class Highlight {
        final LivingEntity entity;
        final String originalTeam;
        final boolean originalGlow;
        final Set<UUID> owners=new HashSet<>();
        Highlight(LivingEntity e,String originalTeam,boolean originalGlow){
            this.entity=e;this.originalTeam=originalTeam;this.originalGlow=originalGlow;
        }
    }
    private record Domain(ServerLevel level,Vec3 origin,long expiresAt) {}

    private static final Map<UUID,Mark> MARKS=new HashMap<>();
    private static final Map<UUID,Highlight> HIGHLIGHTS=new HashMap<>();
    private static final Map<UUID,Long> SON_COOLDOWNS=new HashMap<>();
    private static final Map<UUID,Domain> DOMAINS=new HashMap<>();

    private SonEngine(){}

    public static boolean unlocked(ServerPlayer player){
        return player.getTags().contains(UNLOCK);
    }
    public static boolean ultimate(ServerPlayer player){
        return player.getTags().contains(ULTIMATE);
    }
    /** Old worlds with toandaden keep their first-gem progress. */
    public static void migrate(ServerPlayer player){
        if(player.getTags().contains(OLD_UNLOCK)
                ||player.getTags().contains(LEGACY_SELECTED)){
            player.addTag(UNLOCK);
        }
        // Restore health values / hunger behavior naturally by removing the
        // previous character system. No attributes or status effects applied.
    }
    private static void notify(ServerPlayer player,String text){
        player.displayClientMessage(Component.literal(text),true);
    }
    public static boolean useGem(ServerPlayer player){
        if(!player.isAlive()||player.isSpectator())return false;
        if(!unlocked(player)){
            player.addTag(UNLOCK);
            notify(player,"§dHidden Gem – SON §ađã mở khóa. Phím 1 để ngắm mục tiêu.");
            return true;
        }
        if(!ultimate(player)){
            player.addTag(ULTIMATE);
            clearMark(player.getUUID());
            SON_COOLDOWNS.remove(player.getUUID());
            notify(player,"§cSONHUB ULTIMATE! §ePhím 1 tạo lãnh địa 20 khối / 20 giây.");
            return true;
        }
        notify(player,"§eBạn đã có đủ hai Hidden Gem – SON. Không tiêu hao thêm.");
        return false;
    }

    /** Closest hostile entity/player in a narrow forward cone with clear LOS. */
    private static LivingEntity findTarget(ServerPlayer player){
        Vec3 eye=player.getEyePosition();
        Vec3 look=player.getLookAngle().normalize();
        double best=Double.POSITIVE_INFINITY;
        LivingEntity chosen=null;
        AABB search=player.getBoundingBox().inflate(SON_RANGE);
        for(LivingEntity living:player.level().getEntitiesOfClass(LivingEntity.class,search,
                e->e.isAlive()&&e!=player
                        &&(e instanceof Monster||e instanceof ServerPlayer))){
            Vec3 delta=living.getBoundingBox().getCenter().subtract(eye);
            double distance=delta.length();
            if(distance<0.4||distance>SON_RANGE)continue;
            double facing=look.dot(delta.scale(1.0/distance));
            if(facing<0.965||!player.hasLineOfSight(living))continue;
            double score=distance+(1.0-facing)*80.0;
            if(score<best){best=score;chosen=living;}
        }
        return chosen;
    }

    /** Red glowing outline uses vanilla Glowing and a red scoreboard team. */
    private static void highlight(ServerPlayer owner,LivingEntity target){
        UUID id=target.getUUID();
        Highlight h=HIGHLIGHTS.get(id);
        if(h==null){
            Scoreboard scoreboard=owner.level().getServer().getScoreboard();
            String name=target.getScoreboardName();
            PlayerTeam old=scoreboard.getPlayersTeam(name);
            h=new Highlight(target,old==null?null:old.getName(),target.hasGlowingTag());
            HIGHLIGHTS.put(id,h);
            PlayerTeam red=scoreboard.getPlayerTeam(TEAM_NAME);
            if(red==null)red=scoreboard.addPlayerTeam(TEAM_NAME);
            red.setColor(ChatFormatting.RED);
            scoreboard.addPlayerToTeam(name,red);
            target.setGlowingTag(true);
        }
        h.owners.add(owner.getUUID());
    }
    private static void unhighlight(UUID owner,LivingEntity target){
        Highlight h=HIGHLIGHTS.get(target.getUUID());
        if(h==null)return;
        h.owners.remove(owner);
        if(!h.owners.isEmpty())return;
        HIGHLIGHTS.remove(target.getUUID());
        Scoreboard board=((ServerLevel)target.level()).getServer().getScoreboard();
        String name=target.getScoreboardName();
        PlayerTeam current=board.getPlayersTeam(name);
        if(current!=null&&current.getName().equals(TEAM_NAME)){
            board.removePlayerFromTeam(name);
            if(h.originalTeam!=null){
                PlayerTeam original=board.getPlayerTeam(h.originalTeam);
                if(original!=null)board.addPlayerToTeam(name,original);
            }
        }
        target.setGlowingTag(h.originalGlow);
    }
    private static void clearMark(UUID owner){
        Mark mark=MARKS.remove(owner);
        if(mark!=null)unhighlight(owner,mark.target());
    }
    private static long cooldownLeft(ServerPlayer player){
        return Math.max(0,(SON_COOLDOWNS.getOrDefault(player.getUUID(),0L)
                -player.level().getGameTime()+19)/20);
    }

    public static void cast(ServerPlayer player){
        if(!unlocked(player)||!player.isAlive()||player.isSpectator()){
            notify(player,"§eCần dùng Hidden Gem – SON trước khi sử dụng phím 1.");
            return;
        }
        if(ultimate(player)){
            castDomain(player);
            return;
        }
        if(MARKS.containsKey(player.getUUID())){
            notify(player,"§cSON đang khóa mục tiêu, chỉ kết thúc khi nó tấn công.");
            return;
        }
        long left=cooldownLeft(player);
        if(left>0){
            notify(player,"§eSON hồi chiêu còn "+left+" giây do bị đánh gián đoạn.");
            return;
        }
        LivingEntity target=findTarget(player);
        if(target==null){
            notify(player,"§eKhông có kẻ địch trong tầm nhìn 20 khối phía trước.");
            return;
        }
        MARKS.put(player.getUUID(),new Mark(target));
        highlight(player,target);
        notify(player,"§cSON: đã khóa "+target.getName().getString()+
                " §7(viền đỏ, chặn đòn tiếp theo của mục tiêu).");
    }

    private static void castDomain(ServerPlayer player){
        Domain old=DOMAINS.get(player.getUUID());
        long now=player.level().getGameTime();
        if(old!=null&&old.level()==player.level()&&old.expiresAt()>now){
            notify(player,"§eLãnh địa SONHUB vẫn đang hoạt động.");
            return;
        }
        DOMAINS.put(player.getUUID(),
                new Domain(player.level(),player.position(),now+DOMAIN_DURATION));
        notify(player,"§cSONHUB: Lãnh địa bán kính 20 khối mở trong 20 giây!");
        domainParticles(player.level(),player.position());
    }

    private static boolean inDomain(Monster attacker){
        ServerLevel level=(ServerLevel)attacker.level();
        long now=level.getGameTime();
        for(Domain domain:DOMAINS.values()){
            if(domain.level()==level && domain.expiresAt()>now
                    && domain.origin().distanceToSqr(attacker.position())<=DOMAIN_RADIUS*DOMAIN_RADIUS)
                return true;
        }
        return false;
    }

    /**
     * Damage check order:
     *  1) If a marked enemy strikes ANY victim, its next attack is canceled,
     *     all matching SON marks disappear and those casters recharge instantly.
     *  2) All attacks by monsters INSIDE active SONHUB domains are canceled.
     *  3) If an unmarked enemy hits the SON caster while locking a target,
     *     remove the red mark, let the hit land, and give SON 10s cooldown.
     */
    public static boolean allowDamage(LivingEntity victim,DamageSource source,float amount){
        if(amount<=0)return true;
        var attacker=source.getEntity();
        if(attacker!=null){
            List<UUID> blockedOwners=new ArrayList<>();
            for(var mark:MARKS.entrySet()){
                if(mark.getValue().target()==attacker)
                    blockedOwners.add(mark.getKey());
            }
            if(!blockedOwners.isEmpty()){
                for(UUID owner:blockedOwners){
                    clearMark(owner);
                    SON_COOLDOWNS.remove(owner);
                }
                if(attacker.level() instanceof ServerLevel level)
                    level.sendParticles(DOMAIN_RED,attacker.getX(),attacker.getY()+1,attacker.getZ(),
                            28,0.6,0.8,0.6,0.03);
                if(victim instanceof ServerPlayer p)
                    notify(p,"§aSON đã vô hiệu hóa hoàn toàn đòn của kẻ bị khóa!");
                return false;
            }
            if(attacker instanceof Monster monster&&inDomain(monster)){
                if(monster.level() instanceof ServerLevel level)
                    level.sendParticles(DOMAIN_RED,victim.getX(),victim.getY()+0.6,victim.getZ(),
                            5,.3,.3,.3,.005);
                return false;
            }
            if(victim instanceof ServerPlayer player
                    &&(attacker instanceof Monster||attacker instanceof ServerPlayer)
                    &&attacker!=victim&&MARKS.containsKey(player.getUUID())){
                clearMark(player.getUUID());
                SON_COOLDOWNS.put(player.getUUID(),
                        player.level().getGameTime()+SON_INTERRUPTED_COOLDOWN);
                notify(player,"§cSON bị gián đoạn bởi đòn khác! Hồi 10 giây.");
            }
        }
        return true;
    }

    private static void domainParticles(ServerLevel level,Vec3 pos){
        // 36 red dust points on the 20-block circle; 3 height accents.
        for(int i=0;i<36;i++){
            double rad=Math.PI*2*i/36.0;
            double x=pos.x+Math.cos(rad)*DOMAIN_RADIUS;
            double z=pos.z+Math.sin(rad)*DOMAIN_RADIUS;
            level.sendParticles(DOMAIN_RED,x,pos.y+0.15,z,2,.1,.16,.1,0);
            if(i%6==0)
                level.sendParticles(DOMAIN_RED,x,pos.y+2.3,z,3,.1,.3,.1,0);
        }
    }
    public static void tick(MinecraftServer server){
        for(var e:new ArrayList<>(MARKS.entrySet())){
            LivingEntity target=e.getValue().target();
            if(!target.isAlive()||target.isRemoved()||!(target.level() instanceof ServerLevel))
                clearMark(e.getKey());
        }
        for(var e:new ArrayList<>(DOMAINS.entrySet())){
            Domain domain=e.getValue();
            if(domain.expiresAt()<=domain.level().getGameTime()){
                DOMAINS.remove(e.getKey());
                ServerPlayer owner=server.getPlayerList().getPlayer(e.getKey());
                if(owner!=null)notify(owner,"§7SONHUB đã kết thúc sau 20 giây.");
            }else if(server.getTickCount()%10==0){
                domainParticles(domain.level(),domain.origin());
            }
        }
    }
    public static void disconnect(ServerPlayer player){
        clearMark(player.getUUID());
        DOMAINS.remove(player.getUUID());
        SON_COOLDOWNS.remove(player.getUUID());
    }
}
