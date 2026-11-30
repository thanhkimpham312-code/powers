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
    private static final String LEGACY_GENE = "weakpowers.supergene";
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
        if (kind == null || kind.isGene()) return -1;
        String value = findTagValue(player, WAIVER + kind.id + ".");
        return "0".equals(value) ? 0 : "1".equals(value) ? 1 : "2".equals(value) ? 2 : -1;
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
        PowerKind[] pool = PowerKind.GACHA_POOL;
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

    /**
     * A craftable ninth power, not an additive buff and not in the gacha pool.
     * If another power is equipped, use the existing Keep/Replace menu.
     */
    /**
     * Engineered supergenes are THREE separate selectable abilities, not a
     * generic passive buff and not stackable with regular gacha abilities.
     */
    public static boolean installGene(ServerPlayer player, PowerKind gene) {
        if (gene == null || !gene.isGene()) return false;
        if (pending(player) != null) {
            message(player, "§eQuyết định Giữ/Thay dị năng đang chờ trước.");
            return false;
        }
        if (active(player) == gene) {
            message(player, "§eBạn đã sở hữu " + gene.title + ".");
            return false;
        }
        if (active(player) == null) {
            setOne(player, ACTIVE, gene.id);
            player.addTag(OWNED + gene.id);
            message(player, "§aĐã lắp " + gene.title + ". Nhấn G để thi triển.");
        } else {
            setOne(player, PENDING, gene.id);
            message(player, "§bĐã tạo " + gene.title + ". Nhấn phím 1 để so sánh và Giữ/Thay.");
        }
        return true;
    }

    /** Migrate v0.2.x - v0.3.x generic gene saves to gravity supergene. */
    public static void migrateLegacyGene(ServerPlayer player) {
        if (findTagValue(player, ACTIVE).equals("gen_sieu_nang")) {
            setOne(player, ACTIVE, PowerKind.GENE_GRAVITY.id);
            player.addTag(OWNED + PowerKind.GENE_GRAVITY.id);
        }
        if (findTagValue(player, PENDING).equals("gen_sieu_nang")) {
            setOne(player, PENDING, PowerKind.GENE_GRAVITY.id);
        }
        if (findTagValue(player, ACTIVE).equals("gen_khi_tuong"))
            setOne(player, ACTIVE, PowerKind.GENE_TIME.id);
        if (findTagValue(player, PENDING).equals("gen_khi_tuong"))
            setOne(player, PENDING, PowerKind.GENE_TIME.id);
        if (findTagValue(player, ACTIVE).equals("gen_kien_tao"))
            setOne(player, ACTIVE, PowerKind.GENE_TELEPORT.id);
        if (findTagValue(player, PENDING).equals("gen_kien_tao"))
            setOne(player, PENDING, PowerKind.GENE_TELEPORT.id);
        if (!player.getTags().contains(LEGACY_GENE)) return;
        player.removeTag(LEGACY_GENE);
        if (active(player) == PowerKind.GENE_GRAVITY) return;
        if (active(player) == null) {
            setOne(player, ACTIVE, PowerKind.GENE_GRAVITY.id);
            player.addTag(OWNED + PowerKind.GENE_GRAVITY.id);
        } else if (pending(player) == null) {
            setOne(player, PENDING, PowerKind.GENE_GRAVITY.id);
            message(player, "§eGen đời cũ được đổi thành Gen Trọng Lực, nhấn 1 để lựa chọn.");
        } else {
            player.getInventory().add(new ItemStack(ModItems.GENE_GRAVITY));
        }
    }

    /** Binding Vow: prepaid 60-second enhancement, NOT a free activation. */
    public static boolean useContract(ServerPlayer player, String type) {
        PactKind pact = PactKind.byKey(type);
        PowerKind kind = active(player);
        if (pact == null) return false;
        if (kind == null) {
            message(player, "§cCần có một dị năng (thường hoặc Gen) trước khi lập khế ước.");
            return false;
        }
        if (!PowerEngine.ready(player, kind)) {
            message(player, "§eChờ hết hồi chiêu trước khi ký ràng buộc.");
            return false;
        }
        if (!pact.canPay(player)) {
            message(player, "§cKhông đủ cái giá quy định; xem mô tả khế ước.");
            return false;
        }
        if (!PowerEngine.canSign(player, kind)) {
            message(player, "§eĐã có khế ước chờ kích hoạt; không được chồng nhiều khế ước.");
            return false;
        }
        return PowerEngine.sign(player, kind, pact);
    }

    public static void handleAction(ServerPlayer player, String action) {
        if (action == null || action.length() > 32) return;
        PowerKind candidate = pending(player);
        PowerKind power = active(player);
        switch (action) {
            case "info" -> {}
            case "activate" -> PowerEngine.activateGene(player);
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
            case "waive0", "waive1", "waive2" -> {
                int idx = "waive0".equals(action) ? 0 : "waive1".equals(action) ? 1 : 2;
                if (power == null) {
                    message(player, "§cBạn chưa có dị năng.");
                } else if (power.isGene()) {
                    message(player, "§eGen Siêu Năng không có điều kiện để xóa.");
                } else if (idx == 2 && !power.hasThirdCondition()) {
                    message(player, "§eDị năng này chỉ có 2 điều kiện.");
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
                + (power != null && power.isGene() ? "1" : "0") + "|"
                + (power == null ? 0 : PowerEngine.remainingSeconds(player, power)) + "|"
                + waivedCondition(player, waiting) + "|"
                + PowerEngine.vowDescription(player);
        ServerPlayNetworking.send(player, new PowerStatePayload(payload));
    }

    public static boolean hasGene(ServerPlayer player) {
        return active(player) != null && active(player).isGene();
    }
}
