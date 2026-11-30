package vn.weakpowers;

/** Equal-probability gacha pool and exclusive, crafted superpower genes. */
public enum PowerKind {
    SWAP("hoan_vi", "Hoán Vị Tức Thời", "Đổi vị trí với quái gần nhất và được Kháng Cự I.", "Cầm ngọc Ender", "Máu tối đa 50%", 90),
    STASIS("tri_hoan", "Cấm Vực Trì Hoãn", "Làm chậm quái xung quanh và nhận Tốc Độ II.", "Đang cúi người", "Cầm đồng hồ", 90),
    GRAVITY("nghich_trong_luc", "Nghịch Trọng Lực", "Khiến quái bay lên, bản thân Rơi Chậm.", "Đang rơi nhanh", "Cầm lông vũ", 85),
    MIRROR("phan_chieu", "Mặt Gương Phản Chiếu", "Đẩy lùi quái, làm yếu chúng và được Kháng Cự II.", "Đứng dưới mưa", "Cầm tấm kính", 85),
    VOID("bat_kha_tri", "Bất Khả Tri", "Tàng Hình và Tốc Độ II.", "Ở quần xã Deep Dark", "Đang cúi người", 95),
    RESONANCE("cong_huong", "Cộng Hưởng Tinh Thể", "Xung kích, Đào Nhanh III và Hấp Thụ.", "Đứng trên khối thạch anh tím", "Cầm mảnh thạch anh tím", 90),
    COMPRESS("nen_khong_gian", "Nén Không Gian", "Kéo quái, làm chậm và nhận Sức Mạnh II.", "Độ cao Y ≤ 0", "Cầm mắt Ender", 85),
    SATURATION("bao_hoa", "Điểm Bão Hòa", "Tái Sinh II, bổ sung no và Hấp Thụ.", "Thanh đói ≤ 6 điểm", "Cầm chai mật ong", 100),

    LIGHTNING("loi_dien", "Lôi Điện Tụ Kích", "Gọi tia sét thật xuống kẻ địch gần nhất.",
            "Thời tiết có giông", "Cầm thỏi đồng", "Đứng trên khối đồng", 110),
    WALL("ket_gioi", "Kết Giới Địa Thạch", "Dựng bức tường gạch đá 3×2 trước mặt.",
            "Đứng trên đá", "Cầm khiên", "Có ít nhất 2 quái thù địch trong phạm vi 8 khối", 90),

    GENE_GRAVITY("gen_trong_luc", "Gen Trọng Lực", "G: đảo trọng lực quái trong bán kính 15 khối, bản thân rơi chậm.", "Không điều kiện", "Nhấn G", 65),
    GENE_TIME("gen_thoi_gian", "Gen Dừng Thời Gian", "G: gần như đóng băng và làm yếu quái trong 8 giây.", "Không điều kiện", "Nhấn G", 115),
    GENE_TELEPORT("gen_dich_chuyen", "Gen Dịch Chuyển", "G: dịch chuyển tức thời tối đa 14 khối tới vị trí an toàn.", "Không điều kiện", "Nhấn G", 45),
    GENE_TELEKINESIS("gen_than_giao_cach_cam", "Gen Điều Khiển Từ Xa", "G: kéo và nâng quái trong vùng ảnh hưởng.", "Không điều kiện", "Nhấn G", 70);

    public static final PowerKind[] GACHA_POOL = {
        SWAP, STASIS, GRAVITY, MIRROR, VOID, RESONANCE, COMPRESS, SATURATION, LIGHTNING, WALL
    };

    public final String id, title, effect, conditionA, conditionB, conditionC;
    public final int cooldownSeconds;

    PowerKind(String id, String title, String effect, String a, String b, int cooldown) {
        this(id,title,effect,a,b,"",cooldown);
    }
    PowerKind(String id, String title, String effect, String a, String b, String c, int cooldown) {
        this.id=id; this.title=title; this.effect=effect;
        conditionA=a; conditionB=b; conditionC=c; cooldownSeconds=cooldown;
    }
    public boolean hasThirdCondition() { return !conditionC.isEmpty(); }
    public boolean isGene() {
        return this == GENE_GRAVITY || this == GENE_TIME || this == GENE_TELEPORT
                || this == GENE_TELEKINESIS;
    }
    public static PowerKind byId(String id) {
        if (id == null) return null;
        return switch(id) {
            case "gen_sieu_nang" -> GENE_GRAVITY; // v0.2/0.3
            case "gen_khi_tuong" -> GENE_TIME; // retired v0.4 gene migration
            case "gen_kien_tao" -> GENE_TELEPORT; // retired v0.4 gene migration
            default -> {
                PowerKind result = null;
                for (PowerKind p : values()) if (p.id.equals(id)) {result=p; break;}
                yield result;
            }
        };
    }
}
