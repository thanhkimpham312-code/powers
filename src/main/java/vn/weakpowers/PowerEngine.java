package vn.weakpowers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Eight original abilities with separate conditional triggers. */
public final class PowerEngine {
    private static final Map<UUID, Long> NEXT_USE = new HashMap<>();

    private PowerEngine() {}

    public static void tickPlayer(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        PowerKind power = PowerState.active(player);
        // Supergene is its own selected ability, never an extra passive buff.
        if (power == PowerKind.GENE) {
            // Server scan runs once every 10 ticks, not necessarily aligned
            // with each player's tick count. Refresh unconditionally so the
            // passive gene really stays active after logging in mid-world.
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 280, 0, true, false));
            return; // Exclusive power: no conditions and no cooldown.
        }
        if (power == null || !ready(player, power)) return;
        int waived = PowerState.waivedCondition(player, power);
        boolean a = check(player, power, 0);
        boolean b = check(player, power, 1);
        if ((a || waived == 0) && (b || waived == 1)) activate(player, power, false);
    }

    public static boolean ready(ServerPlayer player, PowerKind power) {
        return player.level().getGameTime() >= NEXT_USE.getOrDefault(player.getUUID(), 0L);
    }
    public static long remainingSeconds(ServerPlayer player, PowerKind power) {
        return Math.max(0L, (NEXT_USE.getOrDefault(player.getUUID(), 0L)
                - player.level().getGameTime() + 19L) / 20L);
    }
    private static boolean holding(ServerPlayer player, net.minecraft.world.item.Item item) {
        return player.getMainHandItem().is(item) || player.getOffhandItem().is(item);
    }

    private static boolean check(ServerPlayer player, PowerKind power, int condition) {
        ServerLevel level = player.level();
        return switch (power) {
            case SWAP -> condition == 0 ? holding(player, Items.ENDER_PEARL)
                    : player.getHealth() <= player.getMaxHealth() / 2f;
            case STASIS -> condition == 0 ? player.isShiftKeyDown()
                    : holding(player, Items.CLOCK);
            case GRAVITY -> condition == 0 ? !player.onGround() && player.getDeltaMovement().y < -0.45
                    : holding(player, Items.FEATHER);
            case MIRROR -> condition == 0 ? level.isRainingAt(player.blockPosition())
                    : holding(player, Items.GLASS_PANE);
            case VOID -> condition == 0 ? level.getBiome(player.blockPosition()).is(Biomes.DEEP_DARK)
                    : player.isShiftKeyDown();
            case RESONANCE -> condition == 0
                    ? level.getBlockState(player.blockPosition().below())
                            .is(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)
                    : holding(player, Items.AMETHYST_SHARD);
            case COMPRESS -> condition == 0 ? player.blockPosition().getY() <= 0
                    : holding(player, Items.ENDER_EYE);
            case SATURATION -> condition == 0 ? player.getFoodData().getFoodLevel() <= 6
                    : holding(player, Items.HONEY_BOTTLE);
            case GENE -> true;
        };
    }

    private static List<Monster> enemies(ServerPlayer player, double radius) {
        return player.level().getEntitiesOfClass(Monster.class,
                new AABB(player.blockPosition()).inflate(radius), mob -> mob.isAlive());
    }

    public static void activate(ServerPlayer player, PowerKind power, boolean contract) {
        if (!ready(player, power)) return;
        ServerLevel level = player.level();
        List<Monster> monsters = enemies(player, 8);
        switch (power) {
            case SWAP -> {
                if (monsters.isEmpty()) {
                    if (!contract) return;
                } else {
                    Monster target = monsters.stream().min(
                            (a, b) -> Double.compare(player.distanceToSqr(a), player.distanceToSqr(b)))
                            .orElse(null);
                    if (target != null) {
                        Vec3 from = player.position();
                        Vec3 to = target.position();
                        player.teleportTo(level, to.x, to.y, to.z, Set.of(),
                                player.getYRot(), player.getXRot(), false);
                        target.setPos(from.x, from.y, from.z);
                    }
                }
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 0));
            }
            case STASIS -> {
                for (Monster mob : monsters) mob.addEffect(
                        new MobEffectInstance(MobEffects.SLOWNESS, 160, 4));
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 1));
            }
            case GRAVITY -> {
                for (Monster mob : monsters) mob.addEffect(
                        new MobEffectInstance(MobEffects.LEVITATION, 100, 0));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 240, 0));
            }
            case MIRROR -> {
                for (Monster mob : monsters) {
                    Vec3 away = mob.position().subtract(player.position()).normalize();
                    mob.push(away.x * 1.8, 0.35, away.z * 1.8);
                    mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
                }
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 1));
            }
            case VOID -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 300, 0));
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 300, 1));
            }
            case RESONANCE -> {
                for (Monster mob : monsters) {
                    Vec3 away = mob.position().subtract(player.position()).normalize();
                    mob.push(away.x * 1.5, 0.25, away.z * 1.5);
                }
                player.addEffect(new MobEffectInstance(MobEffects.HASTE, 320, 2));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 320, 0));
            }
            case COMPRESS -> {
                for (Monster mob : monsters) {
                    Vec3 toward = player.position().subtract(mob.position()).normalize();
                    mob.push(toward.x * 1.6, 0.1, toward.z * 1.6);
                    mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 220, 1));
                }
                player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 220, 1));
            }
            case GENE -> { return; } // Passive only, contracts cannot target this power.
            case SATURATION -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 1));
                player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 1, 0));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 0));
            }
        }
        NEXT_USE.put(player.getUUID(), level.getGameTime() + power.cooldownSeconds * 20L);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "§dKích hoạt: " + power.title + " (" + power.cooldownSeconds + "s hồi chiêu)"), true);
        PowerState.sendState(player);
    }

    public static void giveEffect(ServerPlayer player, String id, int seconds, int amplifier) {
        var effect = switch (id) {
            case "strength" -> MobEffects.STRENGTH;
            case "speed" -> MobEffects.SPEED;
            default -> MobEffects.RESISTANCE;
        };
        player.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier));
    }
}
