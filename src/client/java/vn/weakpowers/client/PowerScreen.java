package vn.weakpowers.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.weakpowers.PowerKind;

public final class PowerScreen extends Screen {
    private static String current = "";
    private static String pending = "";
    private static int waived = -1;
    private static int fragments = 0;
    private static boolean gene = false;
    private static long cooldown = 0;

    public PowerScreen() {
        super(Component.literal("SIÊU NĂNG LỰC SIÊU YẾU"));
    }

    public static void receive(String data) {
        String[] fields = data.split("\\|", -1);
        if (fields.length != 6) return;
        current = fields[0];
        pending = fields[1];
        try {
            waived = Integer.parseInt(fields[2]);
            fragments = Integer.parseInt(fields[3]);
            gene = "1".equals(fields[4]);
            cooldown = Long.parseLong(fields[5]);
        } catch (NumberFormatException ignored) {
            waived = -1;
        }
    }

    @Override
    protected void init() {
        int center = width / 2;
        int y = Math.min(height - 70, 168);
        PowerKind power = PowerKind.byId(current);
        PowerKind candidate = PowerKind.byId(pending);

        if (candidate != null) {
            addRenderableWidget(Button.builder(Component.literal("GIỮ NĂNG LỰC CŨ"),
                    b -> WeakPowersClient.sendAction("keep")).bounds(center - 152, y, 148, 20).build());
            addRenderableWidget(Button.builder(Component.literal("THAY SANG NĂNG LỰC MỚI"),
                    b -> WeakPowersClient.sendAction("replace")).bounds(center + 4, y, 148, 20).build());
        } else if (power != null && !power.isGene() && waived == -1) {
            addRenderableWidget(Button.builder(Component.literal("XÓA ĐIỀU KIỆN 1 (1 mảnh)"),
                    b -> WeakPowersClient.sendAction("waive0")).bounds(center - 152, y, 148, 20).build());
            addRenderableWidget(Button.builder(Component.literal("XÓA ĐIỀU KIỆN 2 (1 mảnh)"),
                    b -> WeakPowersClient.sendAction("waive1")).bounds(center + 4, y, 148, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                b -> onClose()).bounds(center - 70, y + 26, 140, 20).build());
    }

    /** Refresh buttons after authoritative server data arrives without reopening the GUI. */
    public void refreshFromServer() {
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Minecraft 1.21.11 can apply menu blur globally; never invoke it twice.
        // A simple translucent overlay avoids a second blur pass and UI crash.
        g.fill(0, 0, width, height, 0xA9000000);
        super.render(g, mouseX, mouseY, delta);
        int left = width / 2 - 156;
        g.drawCenteredString(font, this.title, width / 2, 18, 0xFFFFD76A);
        PowerKind power = PowerKind.byId(current);
        PowerKind candidate = PowerKind.byId(pending);
        draw(g, left, 42, power == null ? "Chưa nhận được dị năng. Dùng Lõi Dị Năng để gacha."
                : "NĂNG LỰC: " + power.title, 0xFFFFFFFF);
        if (power != null) {
            draw(g, left, 59, power.effect, 0xFFB2E7FF);
            if (power.isGene()) {
                draw(g, left, 81, "Không cần điều kiện kích hoạt.", 0xFF9FE29F);
                draw(g, left, 98, "Thụ động liên tục - không hồi chiêu.", 0xFF9FE29F);
            } else {
                draw(g, left, 81, (waived == 0 ? "✓ ĐÃ XÓA: " : "1. ") + power.conditionA,
                        waived == 0 ? 0xFF9FE29F : 0xFFFFFFFF);
                draw(g, left, 98, (waived == 1 ? "✓ ĐÃ XÓA: " : "2. ") + power.conditionB,
                        waived == 1 ? 0xFF9FE29F : 0xFFFFFFFF);
            }
            draw(g, left, 118, "Hồi chiêu: " + cooldown + " giây  |  Mảnh dị năng: " + fragments,
                    0xFFE6CF8D);
        }
        draw(g, left, 137, gene ? "ĐANG DÙNG GEN SIÊU NĂNG - dị năng độc lập"
                : "Gen Siêu Năng: chế tạo để đổi sang dị năng không điều kiện", 0xFFB4DEA9);
        if (candidate != null) {
            draw(g, left, 152, "Lõi mới: " + candidate.title + " — chọn GIỮ hoặc THAY THẾ", 0xFFFFC48A);
        } else if (power != null && !power.isGene() && waived == -1) {
            draw(g, left, 152, "Có thể xóa vĩnh viễn một trong hai điều kiện bằng 1 mảnh.", 0xFFCCCCCC);
        }
    }

    private void draw(GuiGraphics g, int x, int y, String text, int color) {
        g.drawString(font, Component.literal(text), x, y, color, true);
    }

    @Override
    public void onClose() { minecraft.setScreen(null); }

    @Override
    public boolean isPauseScreen() { return false; }
}
