package vn.weakpowers;

/**
 * Eight equally probable gacha powers plus one craftable, exclusive supergene
 * power. Supergene occupies the same active slot and cannot stack.
 */
public enum PowerKind {
    SWAP("hoan_vi", "Hoán Vị Tức Thời", "Đổi vị trí với quái địch gần nhất; Kháng Cự I trong 8 giây.", "Cầm ngọc Ender", "Máu còn tối đa 50%", 90),
    STASIS("tri_hoan", "Cấm Vực Trì Hoãn", "Làm chậm quái xung quanh trong 8 giây; Tốc Độ II.", "Đang cúi người", "Cầm đồng hồ", 90),
    GRAVITY("nghich_trong_luc", "Nghịch Trọng Lực", "Cho quái xung quanh bay lên; bản thân rơi chậm 12 giây.", "Đang rơi nhanh", "Cầm lông vũ", 85),
    MIRROR("phan_chieu", "Mặt Gương Phản Chiếu", "Đẩy lùi và làm suy yếu quái xung quanh; Kháng Cự II trong 10 giây.", "Đang đứng dưới mưa", "Cầm tấm kính", 85),
    VOID("bat_kha_tri", "Bất Khả Tri", "Tàng hình và Tốc Độ II trong 15 giây.", "Đang ở Deep Dark", "Đang cúi người", 95),
    RESONANCE("cong_huong", "Cộng Hưởng Tinh Thể", "Xung kích đẩy quái; Đào Nhanh III và Hấp Thụ trong 16 giây.", "Đứng trên khối thạch anh tím", "Cầm mảnh thạch anh tím", 90),
    COMPRESS("nen_khong_gian", "Nén Không Gian", "Kéo quái về phía bạn, làm chậm chúng và tăng Sức Mạnh II.", "Độ cao Y <= 0", "Cầm mắt Ender", 85),
    SATURATION("bao_hoa", "Điểm Bão Hòa", "Tái Sinh II, dinh dưỡng nhanh và Hấp Thụ trong 12 giây.", "Thanh đói tối đa 6 điểm", "Cầm chai mật ong", 100),
    GENE("gen_sieu_nang", "Gen Siêu Năng", "Tốc Độ I và Nhìn Trong Bóng Tối liên tục. Một dị năng riêng, không cộng dồn.", "", "", 0);

    /** Supergene is not obtainable from regular gacha. */
    public static final PowerKind[] GACHA_POOL = {
        SWAP, STASIS, GRAVITY, MIRROR, VOID, RESONANCE, COMPRESS, SATURATION
    };

    public final String id, title, effect, conditionA, conditionB;
    public final int cooldownSeconds;

    PowerKind(String id, String title, String effect, String a, String b, int cooldownSeconds) {
        this.id = id;
        this.title = title;
        this.effect = effect;
        this.conditionA = a;
        this.conditionB = b;
        this.cooldownSeconds = cooldownSeconds;
    }

    public boolean isGene() { return this == GENE; }

    public static PowerKind byId(String id) {
        for (PowerKind power : values()) if (power.id.equals(id)) return power;
        return null;
    }
}
