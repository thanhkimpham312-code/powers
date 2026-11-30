package vn.weakpowers;

import java.util.ArrayList;
import java.util.Comparator;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Conditional powers trigger automatically. Supergenes are stable, exclusive
 * techniques cast with G and never check status/biome/material conditions.
 *
 * A binding vow costs a resource up front and arms exactly ONE enhanced
 * activation within 60s. It NEVER bypasses conditions or cooldown.
 */
public final class PowerEngine {
    private static final Map<UUID, Long> NEXT_USE = new HashMap<>();
    private static final String VOW_PREFIX = "weakpowers.vow.";
    private static final int VOW_TICKS = 20 * 60;

    private PowerEngine() {}

    private record Vow(PactKind pact, PowerKind boundPower, long expires, String tag) {}

    private static Vow vow(ServerPlayer player) {
        for (String tag : new ArrayList<>(player.getTags())) {
            if (!tag.startsWith(VOW_PREFIX)) continue;
            String[] data = tag.substring(VOW_PREFIX.length()).split(":", 3);
            if (data.length != 3) { player.removeTag(tag); continue; }
            PactKind pact = PactKind.byKey(data[0]);
            PowerKind kind = PowerKind.byId(data[1]);
            long expiry;
            try { expiry = Long.parseLong(data[2]); }
            catch (NumberFormatException ignored) { player.removeTag(tag); continue; }
            if (pact == null || kind == null || player.level().getGameTime() >= expiry ||
                    PowerState.active(player) != kind) {
                player.removeTag(tag);
                continue;
            }
            return new Vow(pact, kind, expiry, tag);
        }
        return null;
    }

    public static String vowDescription(ServerPlayer player) {
        Vow current = vow(player);
        if (current == null) return "Không";
        long seconds = Math.max(0, (current.expires - player.level().getGameTime() + 19) / 20);
        return current.pact.key + " (" + seconds + " giây)";
    }

    /** Validate eligibility before any item or player resource is consumed. */
    public static boolean canSign(ServerPlayer player, PowerKind kind) {
        return kind != null && !kind.isGene() && ready(player, kind) && vow(player) == null;
    }

    public static boolean sign(ServerPlayer player, PowerKind kind, PactKind pact) {
        if (!canSign(player, kind) || !pact.canPay(player)) return false;
        // The payment is the trade-off. No refund if the vow expires unused.
        pact.pay(player);
        long expiry = player.level().getGameTime() + VOW_TICKS;
        player.addTag(VOW_PREFIX + pact.key + ":" + kind.id + ":" + expiry);
        player.displayClientMessage(Component.literal("§dĐã lập ràng buộc " + pact.key +
                ": 60 giây để kích hoạt đúng điều kiện, sau đó kỹ thuật được cường hóa."), false);
        return true;
    }

    public static void tickPlayer(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        // Clean expired vows and those attached to a replaced power.
        vow(player);
        PowerKind power = PowerState.active(player);
        if (power == null || power.isGene() || !ready(player, power)) return;
        int waived = PowerState.waivedCondition(player, power);
        if ((waived == 0 || condition(player, power, 0)) &&
            (waived == 1 || condition(player, power, 1))) {
            activate(player, power);
        }
    }

    public static boolean ready(ServerPlayer player, PowerKind power) {
        return player.level().getGameTime() >= NEXT_USE.getOrDefault(player.getUUID(), 0L);
    }
    public static long remainingSeconds(ServerPlayer p, PowerKind power) {
        return Math.max(0, (NEXT_USE.getOrDefault(p.getUUID(), 0L)
                - p.level().getGameTime() + 19) / 20);
    }
    private static boolean holding(ServerPlayer p, Item item) {
        return p.getMainHandItem().is(item) || p.getOffhandItem().is(item);
    }

    private static boolean condition(ServerPlayer p, PowerKind k, int index) {
        ServerLevel level = p.level();
        return switch(k) {
            case SWAP -> index == 0 ? holding(p, Items.ENDER_PEARL)
                    : p.getHealth() <= p.getMaxHealth() / 2;
            case STASIS -> index == 0 ? p.isShiftKeyDown() : holding(p, Items.CLOCK);
            case GRAVITY -> index == 0 ? !p.onGround() && p.getDeltaMovement().y < -0.45
                    : holding(p, Items.FEATHER);
            case MIRROR -> index == 0 ? level.isRainingAt(p.blockPosition())
                    : holding(p, Items.GLASS_PANE);
            case VOID -> index == 0 ? level.getBiome(p.blockPosition()).is(Biomes.DEEP_DARK)
                    : p.isShiftKeyDown();
            case RESONANCE -> index == 0
                    ? level.getBlockState(p.blockPosition().below()).is(Blocks.AMETHYST_BLOCK)
                    : holding(p, Items.AMETHYST_SHARD);
            case COMPRESS -> index == 0 ? p.blockPosition().getY() <= 0
                    : holding(p, Items.ENDER_EYE);
            case SATURATION -> index == 0 ? p.getFoodData().getFoodLevel() <= 6
                    : holding(p, Items.HONEY_BOTTLE);
            case LIGHTNING -> index == 0 ? level.isThundering() : holding(p, Items.COPPER_INGOT);
            case WALL -> index == 0 ? level.getBlockState(p.blockPosition().below()).is(Blocks.STONE)
                    : holding(p, Items.SHIELD);
            default -> false;
        };
    }

    private static List<Monster> enemies(ServerPlayer p, double distance) {
        return p.level().getEntitiesOfClass(Monster.class,
                new AABB(p.blockPosition()).inflate(distance), Monster::isAlive);
    }
    private static void effect(ServerPlayer p, net.minecraft.core.Holder<MobEffect> type,
                               int ticks, int amp) {
        p.addEffect(new MobEffectInstance(type, ticks, amp));
    }
    private static int time(int ticks, Vow v) {
        if (v == null) return ticks;
        return switch(v.pact) {
            case HUNGER -> ticks * 2;
            case BLOOD, EXPERIENCE, CRYSTAL, SKY -> (int)(ticks * 1.3);
            default -> ticks;
        };
    }
    private static int amp(int base, Vow v) {
        if (v == null) return base;
        return (v.pact == PactKind.BLOOD || v.pact == PactKind.CRYSTAL) ? base + 1 : base;
    }
    private static double radius(Vow v) {
        if (v == null) return 8;
        return switch(v.pact) {
            case EXPERIENCE -> 14;
            case VOID -> 17;
            default -> 8;
        };
    }
    private static void strike(ServerLevel level, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.setPos(pos.x, pos.y, pos.z);
            level.addFreshEntity(bolt);
        }
    }

    /** Create a material barrier only in air and loaded chunks, preserving chests/buildings. */
    private static int wall(ServerPlayer p, int width, int height, int distance) {
        ServerLevel level = p.level();
        Direction forward = p.getDirection();
        Direction side = forward.getClockWise();
        BlockPos base = p.blockPosition().relative(forward, distance);
        int placed = 0;
        for (int dx = -(width / 2); dx <= width / 2; dx++) {
            for (int dy = 0; dy < height; dy++) {
                BlockPos at = base.relative(side, dx).above(dy);
                if (!level.hasChunkAt(at) || !level.getBlockState(at).isAir()) continue;
                level.setBlockAndUpdate(at, Blocks.STONE_BRICKS.defaultBlockState());
                placed++;
            }
        }
        return placed;
    }

    /** Normal powers only. Vow applies to the next SUCCESSFUL activation. */
    private static void activate(ServerPlayer p, PowerKind power) {
        if (!ready(p, power) || power.isGene()) return;
        Vow bound = vow(p);
        Vow boost = bound != null && bound.boundPower == power ? bound : null;
        double r = radius(boost);
        List<Monster> mobs = enemies(p, r);
        int ticks;
        switch (power) {
            case SWAP -> {
                if (mobs.isEmpty()) return;
                Monster target = mobs.stream().min(Comparator.comparingDouble(p::distanceToSqr))
                        .orElse(null);
                if (target == null) return;
                Vec3 before = p.position(), destination = target.position();
                p.teleportTo(p.level(), destination.x, destination.y, destination.z,
                        Set.of(), p.getYRot(), p.getXRot(), false);
                target.setPos(before.x, before.y, before.z);
                effect(p, MobEffects.RESISTANCE, time(160, boost), amp(0, boost));
            }
            case STASIS -> {
                for (Monster mob : mobs) mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,
                        time(160, boost), amp(4, boost)));
                effect(p, MobEffects.SPEED, time(160, boost), amp(1, boost));
            }
            case GRAVITY -> {
                for (Monster mob : mobs) mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION,
                        time(boost != null && boost.pact == PactKind.SKY ? 200 : 100, boost), 0));
                effect(p, MobEffects.SLOW_FALLING, time(240, boost), 0);
            }
            case MIRROR -> {
                for (Monster mob : mobs) {
                    Vec3 delta = mob.position().subtract(p.position()).normalize();
                    double knock = boost != null && boost.pact == PactKind.BLOOD ? 3 : 1.8;
                    mob.push(delta.x * knock, 0.35, delta.z * knock);
                    mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                            time(200, boost), amp(1, boost)));
                }
                effect(p, MobEffects.RESISTANCE, time(200, boost), amp(1, boost));
            }
            case VOID -> {
                effect(p, MobEffects.INVISIBILITY, time(300, boost), 0);
                effect(p, MobEffects.SPEED, time(300, boost), amp(1, boost));
            }
            case RESONANCE -> {
                for (Monster mob : mobs) {
                    Vec3 d = mob.position().subtract(p.position()).normalize();
                    mob.push(d.x * 1.5, 0.25, d.z * 1.5);
                }
                effect(p, MobEffects.HASTE, time(320, boost), amp(2, boost));
                effect(p, MobEffects.ABSORPTION, time(320, boost), amp(0, boost));
            }
            case COMPRESS -> {
                for (Monster mob : mobs) {
                    Vec3 d = p.position().subtract(mob.position()).normalize();
                    mob.push(d.x * 1.6, 0.1, d.z * 1.6);
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,
                            time(220, boost), amp(1, boost)));
                }
                effect(p, MobEffects.STRENGTH, time(220, boost), amp(1, boost));
            }
            case SATURATION -> {
                effect(p, MobEffects.REGENERATION, time(240, boost), amp(1, boost));
                effect(p, MobEffects.SATURATION, 1, 0);
                effect(p, MobEffects.ABSORPTION, time(240, boost), amp(0, boost));
            }
            case LIGHTNING -> {
                if (mobs.isEmpty()) return;
                Monster nearest = mobs.stream().min(Comparator.comparingDouble(p::distanceToSqr))
                        .orElse(null);
                if (nearest == null) return;
                strike(p.level(), nearest.position());
                if (boost != null && (boost.pact == PactKind.EMBER || boost.pact == PactKind.BLOOD)) {
                    strike(p.level(), nearest.position());
                }
            }
            case WALL -> {
                int width = boost != null && boost.pact == PactKind.CRYSTAL ? 7 : 3;
                if (wall(p, width, boost != null && boost.pact == PactKind.BLOOD ? 3 : 2, 
                        boost != null && boost.pact == PactKind.VOID ? 5 : 3) == 0) return;
            }
            default -> { return; }
        }

        // Every pact modifies technique effectiveness, not just unrelated potion buffs.
        if (boost != null) {
            if (boost.pact == PactKind.EMBER) {
                for (Monster mob : mobs) mob.setRemainingFireTicks(100);
            } else if (boost.pact == PactKind.SKY) {
                effect(p, MobEffects.SLOW_FALLING, 300, 0);
            } else if (boost.pact == PactKind.VOID) {
                effect(p, MobEffects.SPEED, 200, 0);
            } else if (boost.pact == PactKind.EXPERIENCE && mobs.isEmpty()) {
                effect(p, MobEffects.HASTE, 200, 0);
            }
            p.removeTag(boost.tag);
        }
        NEXT_USE.put(p.getUUID(), p.level().getGameTime() + power.cooldownSeconds * 20L);
        p.displayClientMessage(Component.literal("§dKỹ thuật: " + power.title +
                (boost != null ? " §6[RÀNG BUỘC TĂNG CƯỜNG]" : "")), true);
        PowerState.sendState(p);
    }

    /** Manual key G: stable, explicit supergene technique without activation conditions. */
    public static void activateGene(ServerPlayer player) {
        PowerKind kind = PowerState.active(player);
        if (kind == null || !kind.isGene()) return;
        if (!ready(player, kind)) {
            player.displayClientMessage(Component.literal("§eGen còn hồi " +
                    remainingSeconds(player, kind) + " giây."), true);
            return;
        }
        ServerLevel level = player.level();
        switch (kind) {
            case GENE_GRAVITY -> {
                for (Monster mob : enemies(player, 12)) {
                    mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 140, 1));
                }
                effect(player, MobEffects.SLOW_FALLING, 300, 0);
            }
            case GENE_WEATHER -> {
                // Stable weather control: works with one key press.
                level.setWeatherParameters(0, 600, true, true);
                List<Monster> mobs = enemies(player, 16);
                Vec3 point = mobs.isEmpty()
                        ? player.position().add(player.getLookAngle().scale(7))
                        : mobs.stream().min(Comparator.comparingDouble(player::distanceToSqr))
                                .orElseThrow().position();
                strike(level, point);
                effect(player, MobEffects.FIRE_RESISTANCE, 300, 0);
            }
            case GENE_MATTER -> {
                if (wall(player, 5, 3, 4) == 0) {
                    player.displayClientMessage(Component.literal(
                            "§eKhông có vị trí trống để kiến tạo tường."), true);
                    return;
                }
            }
            default -> { return; }
        }
        NEXT_USE.put(player.getUUID(), level.getGameTime() + kind.cooldownSeconds * 20L);
        player.displayClientMessage(Component.literal("§bGen ổn định: " + kind.title), true);
        PowerState.sendState(player);
    }
}
