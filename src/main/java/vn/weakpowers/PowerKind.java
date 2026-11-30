package vn.weakpowers;

/** Equal-chance conditional gacha powers and separate engineered supergenes. */
public enum PowerKind {
    SWAP("hoan_vi", "Hoán Vị Tức Thời", "Đổi vị trí với quái gần nhất, nhận Kháng Cự I.", "Cầm ngọc Ender", "Máu tối đa 50%", 90),
    STASIS("tri_hoan", "Cấm Vực Trì Hoãn", "Làm chậm quái quanh bạn, tăng Tốc Độ II.", "Đang cúi người", "Cầm đồng hồ", 90),
    GRAVITY("nghich_trong_luc", "Nghịch Trọng Lực", "Cho quái bay lên, bản thân Rơi Chậm.", "Đang rơi nhanh", "Cầm lông vũ", 85),
    MIRROR("phan_chieu", "Mặt Gương Phản Chiếu", "Đẩy lùi và làm yếu kẻ địch; Kháng Cự II.", "Đứng dưới mưa", "Cầm tấm kính", 85),
    VOID("bat_kha_tri", "Bất Khả Tri", "Tàng Hình và Tốc Độ II.", "Ở quần xã Deep Dark", "Đang cúi người", 95),
    RESONANCE("cong_huong", "Cộng Hưởng Tinh Thể", "Xung kích, Đào Nhanh III và Hấp Thụ.", "Đứng trên khối thạch anh tím", "Cầm mảnh thạch anh tím", 90),
    COMPRESS("nen_khong_gian", "Nén Không Gian", "Hút quái, làm chậm chúng và tăng Sức Mạnh II.", "Độ cao Y ≤ 0", "Cầm mắt Ender", 85),
    SATURATION("bao_hoa", "Điểm Bão Hòa", "Tái Sinh II, bổ sung no và Hấp Thụ.", "Thanh đói ≤ 6 điểm", "Cầm chai mật ong", 100),
    LIGHTNING("loi_dien", "Lôi Điện Tụ Kích", "Gọi tia sét thực sự xuống quái gần nhất.", "Trời đang có giông", "Cầm thỏi đồng", 110),
    WALL("ket_gioi", "Kết Giới Địa Thạch", "Tạo bức tường đá 3×2 chắn đường phía trước.", "Đứng trên đá", "Cầm khiên", 90),
    GENE_GRAVITY("gen_trong_luc", "Gen Trọng Lực", "Phím G: nâng quái quanh bạn, tự rơi chậm.", "Không điều kiện", "Điều khiển bằng G", 65),
    GENE_WEATHER("gen_khi_tuong", "Gen Khí Tượng", "Phím G: gọi giông và tia sét vào kẻ địch.", "Không điều kiện", "Điều khiển bằng G", 90),
    GENE_MATTER("gen_kien_tao", "Gen Kiến Tạo", "Phím G: dựng tường đá 5×3 theo hướng nhìn.", "Không điều kiện", "Điều khiển bằng G", 65);

    public static final PowerKind[] GACHA_POOL = {
        SWAP, STASIS, GRAVITY, MIRROR, VOID, RESONANCE, COMPRESS, SATURATION, LIGHTNING, WALL
    };

    public final String id, title, effect, conditionA, conditionB;
    public final int cooldownSeconds;
    PowerKind(String id, String title, String effect, String a, String b, int cooldown) {
        this.id=id; this.title=title; this.effect=effect;
        this.conditionA=a; this.conditionB=b; this.cooldownSeconds=cooldown;
    }
    public boolean isGene() {
        return this == GENE_GRAVITY || this == GENE_WEATHER || this == GENE_MATTER;
    }
    public static PowerKind byId(String id) {
        if (id == null) return null;
        // Migrate generic gene from v0.3.0 to stable gravity supergene.
        if (id.equals("gen_sieu_nang")) return GENE_GRAVITY;
        for (PowerKind power : values()) if (power.id.equals(id)) return power;
        return null;
    }
}
