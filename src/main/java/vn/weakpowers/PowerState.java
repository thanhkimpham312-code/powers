package vn.weakpowers;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import vn.weakpowers.network.PowerStatePayload;

public final class PowerState {
    private static final String ACTIVE = "weakpowers.active.";
    private static final String PENDING = "weakpowers.pending.";
    private static final String OWNED = "weakpowers.owned.";
    private static final String WAIVER = "weakpowers.waiver.";
    private static final String GENE = "weakpowers.supergene";
    private PowerState() {}

    private static String findTagValue(ServerPlayer player, String prefix) {
        for (String tag : player.getTags()) {
            if (tag.startsWith(prefix)) return tag.substring(prefix.length());
        }
        return "";
    }

    public static PowerKind active(ServerPlayer player) {
        return PowerKind.byId(findTagValue(player, ACTIVE));
    }
    public static PowerKind pending(ServerPlayer player) {
        return PowerKind.byId(findTagValue(player, PENDING));
    }

    private static void setOne(ServerPlayer player, String prefix, String value) {
        List<String> remove = new ArrayList<>();
        for (String tag : player.getTags()) if (tag.startsWith(prefix)) remove.add(tag);
        for (String old : remove) player.removeTag(old);
        if (value != null && !value.isEmpty()) player.addTag(prefix + value);
    }

    public static int waivedCondition(ServerPlayer player, PowerKind kind) {
        if (kind == null) return -1;
        String value = findTagValue(player, WAIVER + kind.id + ".");
        return "0".equals(value) ? 0 : "1".equals(value) ? 1 : -1;
    }

    private static void message(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), false);
    }

    private static boolean hasFragment(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++)
            if (player.getInventory().getItem(i).is(ModItems.FRAGMENT)) return true;
        return false;
    }

    private static boolean removeFragment(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.FRAGMENT) && !stack.isEmpty()) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    private static int countFragments(ServerPlayer player) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.FRAGMENT)) total += stack.getCount();
        }
        return total;
    }

    public static boolean gacha(ServerPlayer player) {
        if (pending(player) != null) {
            message(player, "§eHãy chọn GIỮ hoặc THAY THẾ năng lực đang chờ trong menu phím 1.");
            return false;
        }
        PowerKind[] pool = PowerKind.values();
        PowerKind rolled = pool[player.getRandom().nextInt(pool.length)];
        if (player.getTags().contains(OWNED + rolled.id)) {
            player.getInventory().add(new ItemStack(ModItems.FRAGMENT));
            message(player, "§6Gacha trùng " + rolled.title + "! Nhận 1 Mảnh Dị Năng.");
        } else if (active(player) == null) {
            setOne(player, ACTIVE, rolled.id);
            player.addTag(OWNED + rolled.id);
            message(player, "§aĐã thức tỉnh " + rolled.title + ". Nhấn 1 để xem thông tin.");
        } else {
            setOne(player, PENDING, rolled.id);
            message(player, "§bGacha được " + rolled.title + ". Nhấn 1 để GIỮ hoặc THAY THẾ.");
        }
        return true;
    }

    public static boolean installGene(ServerPlayer player) {
        if (player.getTags().contains(GENE)) {
            message(player, "§eBạn đã cấy Gen Siêu Năng, không thể cấy lần hai.");
            return false;
        }
        player.addTag(GENE);
        message(player, "§aGen Siêu Năng: Tốc Độ I và Nhìn Trong Bóng Tối vĩnh viễn.");
        return true;
    }

    public static boolean useContract(ServerPlayer player, String type) {
        PowerKind power = active(player);
        if (power == null) {
            message(player, "§cCần có một dị năng trước khi lập khế ước.");
            return false;
        }
        if (!PowerEngine.ready(player, power)) {
            message(player, "§eDị năng vẫn đang hồi chiêu.");
            return false;
        }

        switch (type) {
            case "blood" -> {
                if (player.getHealth() <= 8f) {
                    message(player, "§cKhế Ước Sinh Mệnh cần hơn 4 tim máu.");
                    return false;
                }
                player.setHealth(player.getHealth() - 8f);
            }
            case "hunger" -> {
                if (player.getFoodData().getFoodLevel() < 10) {
                    message(player, "§cKhế Ước Sinh Tồn cần ít nhất 5 đùi thức ăn.");
                    return false;
                }
                player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() - 10);
            }
            case "experience" -> {
                if (player.experienceLevel < 5) {
                    message(player, "§cKhế Ước Tri Thức cần ít nhất 5 cấp kinh nghiệm.");
                    return false;
                }
                player.giveExperienceLevels(-5);
            }
            default -> { return false; }
        }
        PowerEngine.activate(player, power, true);
        switch (type) {
            case "blood" -> PowerEngine.giveEffect(player, "strength", 14, 1);
            case "hunger" -> PowerEngine.giveEffect(player, "speed", 14, 1);
            case "experience" -> PowerEngine.giveEffect(player, "resistance", 14, 1);
            default -> {}
        }
        message(player, "§dKhế ước đã thực hiện: bỏ qua điều kiện lần này. Không có phản tác dụng.");
        return true;
    }

    public static void handleAction(ServerPlayer player, String action) {
        if (action == null || action.length() > 32) return;
        PowerKind candidate = pending(player);
        PowerKind power = active(player);
        switch (action) {
            case "info" -> {}
            case "keep" -> {
                if (candidate != null) {
                    setOne(player, PENDING, "");
                    message(player, "§aĐã giữ năng lực cũ.");
                }
            }
            case "replace" -> {
                if (candidate != null) {
                    setOne(player, ACTIVE, candidate.id);
                    setOne(player, PENDING, "");
                    player.addTag(OWNED + candidate.id);
                    message(player, "§aĐã đổi sang " + candidate.title + "!");
                }
            }
            case "waive0", "waive1" -> {
                int idx = "waive0".equals(action) ? 0 : 1;
                if (power == null) {
                    message(player, "§cBạn chưa có dị năng.");
                } else if (waivedCondition(player, power) != -1) {
                    message(player, "§eMỗi dị năng chỉ có thể xóa vĩnh viễn MỘT điều kiện.");
                } else if (!hasFragment(player)) {
                    message(player, "§cCần 1 Mảnh Dị Năng từ gacha trùng.");
                } else if (removeFragment(player)) {
                    player.addTag(WAIVER + power.id + "." + idx);
                    message(player, "§aĐã xóa vĩnh viễn điều kiện " + (idx + 1)
                            + " của " + power.title + ".");
                }
            }
            default -> {}
        }
        sendState(player);
    }

    public static void sendState(ServerPlayer player) {
        PowerKind power = active(player);
        PowerKind waiting = pending(player);
        String payload = (power == null ? "" : power.id) + "|"
                + (waiting == null ? "" : waiting.id) + "|"
                + waivedCondition(player, power) + "|"
                + countFragments(player) + "|"
                + (player.getTags().contains(GENE) ? "1" : "0") + "|"
                + (power == null ? 0 : PowerEngine.remainingSeconds(player, power));
        ServerPlayNetworking.send(player, new PowerStatePayload(payload));
    }

    public static boolean hasGene(ServerPlayer player) {
        return player.getTags().contains(GENE);
    }
}
