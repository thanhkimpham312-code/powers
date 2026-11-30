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
        return kind != null && ready(player, kind) && vow(player) == null;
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
            (waived == 1 || condition(player, power, 1)) &&
            (!power.hasThirdCondition() || waived == 2 || condition(player, power, 2))) {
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
            case LIGHTNING -> index == 0 ? level.isThundering()
                    : index == 1 ? holding(p, Items.COPPER_INGOT)
                    : level.getBlockState(p.blockPosition().below()).is(Blocks.COPPER_BLOCK);
            case WALL -> index == 0 ? level.getBlockState(p.blockPosition().below()).is(Blocks.STONE)
                    : index == 1 ? holding(p, Items.SHIELD)
                    : enemies(p, 8).size() >= 2;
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
    private static double potency(Vow v) {return v == null ? 1.0 : v.pact.potency;}
    private static double areaFactor(Vow v) {return v == null ? 1.0 : v.pact.range;}
    private static double durationFactor(Vow v) {return v == null ? 1.0 : v.pact.duration;}
    private static double cooldownFactor(Vow v) {return v == null ? 1.0 : v.pact.cooldown;}

    private static int time(int ticks, Vow v) {
        return Math.max(1, (int)Math.round(ticks * durationFactor(v)));
    }
    private static int amp(int base, Vow v) {
        return Math.max(base, (int)Math.ceil((base + 1) * potency(v)) - 1);
    }
    private static double radius(Vow v) {
        return 8.0 * areaFactor(v);
    }
    private static int cooldownTicks(PowerKind power, Vow v) {
        return Math.max(20, (int)Math.round(power.cooldownSeconds * 20.0 * cooldownFactor(v)));
    }
    private static int wallWidth(int baseWidth, Vow v) {
        int width = Math.max(baseWidth, (int)Math.ceil(baseWidth * potency(v)));
        return width % 2 == 0 ? width + 1 : width;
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
                        time(100, boost), 0));
                effect(p, MobEffects.SLOW_FALLING, time(240, boost), 0);
            }
            case MIRROR -> {
                for (Monster mob : mobs) {
                    Vec3 delta = mob.position().subtract(p.position()).normalize();
                    double knock = 1.8 * potency(boost);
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
                int times = Math.min(4, (int)Math.ceil(potency(boost)));
                for (int i = 0; i < times; i++) strike(p.level(), nearest.position());
            }
            case WALL -> {
                int width = wallWidth(3, boost);
                int height = Math.min(5, (int)Math.ceil(2 * potency(boost)));
                int distance = Math.min(8, Math.max(3, (int)Math.round(3 * areaFactor(boost))));
                if (wall(p, width, height, distance) == 0) return;
            }
            default -> { return; }
        }

        // One tactical vow is consumed only if a technique actually succeeded.
        if (boost != null) p.removeTag(boost.tag);
        NEXT_USE.put(p.getUUID(), p.level().getGameTime() + cooldownTicks(power, boost));
        p.displayClientMessage(Component.literal("§dKỹ thuật: " + power.title +
                (boost != null ? " §6[KHẾ ƯỚC TĂNG CƯỜNG]" : "")), true);
        PowerState.sendState(p);
    }

    /** Teleport horizontally to the farthest safe, loaded location. Never enter solid blocks. */
    private static boolean teleportForward(ServerPlayer player, int maxDistance) {
        ServerLevel level = player.level();
        Vec3 look = player.getLookAngle();
        double h = Math.hypot(look.x, look.z);
        if (h < 0.01) return false;
        for (int d = maxDistance; d >= 3; d--) {
            BlockPos anchor = BlockPos.containing(
                    player.getX() + look.x / h * d, player.getY(),
                    player.getZ() + look.z / h * d);
            for (int dy = 1; dy >= -1; dy--) {
                BlockPos feet = anchor.above(dy);
                if (!level.hasChunkAt(feet) || !level.hasChunkAt(feet.below())) continue;
                if (level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir()
                        && !level.getBlockState(feet.below()).getCollisionShape(level, feet.below()).isEmpty()) {
                    player.teleportTo(level, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                            Set.of(), player.getYRot(), player.getXRot(), false);
                    return true;
                }
            }
        }
        return false;
    }

    /** Manual key G: strong crafted supergenes, no world-state triggers. */
    public static void activateGene(ServerPlayer player) {
        PowerKind power = PowerState.active(player);
        if (power == null || !power.isGene() || !player.isAlive() || player.isSpectator()) return;
        if (!ready(player, power)) {
            player.displayClientMessage(Component.literal("§eGen còn hồi " +
                    remainingSeconds(player, power) + " giây."), true);
            return;
        }
        Vow signed = vow(player);
        Vow boost = signed != null && signed.boundPower == power ? signed : null;
        ServerLevel level = player.level();
        switch (power) {
            case GENE_GRAVITY -> {
                for (Monster mob : enemies(player, 15 * areaFactor(boost))) {
                    mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION,
                            time(160, boost), amp(1, boost)));
                }
                effect(player, MobEffects.SLOW_FALLING, time(300, boost), 0);
            }
            case GENE_TIME -> {
                List<Monster> mobs = enemies(player, 14 * areaFactor(boost));
                if (mobs.isEmpty()) {
                    player.displayClientMessage(Component.literal("§eKhông có quái để đình chỉ chuyển động."), true);
                    return;
                }
                for (Monster mob : mobs) {
                    // Slowness V+ simulates a near-stop without freezing server ticks.
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, time(160, boost), 5));
                    mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, time(160, boost), amp(3, boost)));
                }
                effect(player, MobEffects.RESISTANCE, time(160, boost), amp(1, boost));
            }
            case GENE_TELEPORT -> {
                int reach = Math.min(32, (int)Math.round(14 * areaFactor(boost) * potency(boost)));
                if (!teleportForward(player, reach)) {
                    player.displayClientMessage(Component.literal("§eKhông có điểm đáp an toàn trước mặt."), true);
                    return;
                }
                effect(player, MobEffects.RESISTANCE, time(100, boost), amp(0, boost));
            }
            case GENE_TELEKINESIS -> {
                List<Monster> mobs = enemies(player, 16 * areaFactor(boost));
                if (mobs.isEmpty()) {
                    player.displayClientMessage(Component.literal("§eKhông có quái để điều khiển."), true);
                    return;
                }
                for (Monster mob : mobs) {
                    Vec3 pull = player.position().subtract(mob.position()).normalize();
                    double force = 1.9 * potency(boost);
                    mob.push(pull.x * force, 0.45, pull.z * force);
                    mob.addEffect(new MobEffectInstance(MobEffects.LEVITATION,
                            time(90, boost), amp(0, boost)));
                }
                effect(player, MobEffects.RESISTANCE, time(100, boost), amp(0, boost));
            }
            default -> {return;}
        }
        if (boost != null) player.removeTag(boost.tag);
        NEXT_USE.put(player.getUUID(), level.getGameTime() + cooldownTicks(power, boost));
        player.displayClientMessage(Component.literal("§bGen: " + power.title +
                (boost != null ? " §6[KHẾ ƯỚC TĂNG CƯỜNG]" : "")), true);
        PowerState.sendState(player);
    }
}
