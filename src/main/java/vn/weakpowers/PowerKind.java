package vn.weakpowers;

/**
 * Permanent, narrow passive talents: no potion effects, active skill buttons,
 * rarity tiers, cooldowns, or engineered genes. Up to three owned at once.
 */
public enum PowerKind {
    LEAF_MINER("lam_thu","Lâm Thủ","Đào lá cây nhanh hơn 50%."),
    LOG_SPLITTER("tho_go","Thớ Gỗ","Chặt thân gỗ nhanh hơn 35%."),
    STONE_MINER("thach_cong","Thạch Công","Đào khối dùng cuốc chim nhanh hơn 20%."),
    SAND_DIGGER("cat_hanh","Cát Hành","Đào cát và sỏi nhanh hơn 50%."),
    OBSIDIAN_MINER("tram_thach","Trầm Thạch","Đào obsidian nhanh hơn 25%."),
    GLASS_BREAKER("tinh_kinh","Tinh Kính","Phá kính và tấm kính nhanh hơn 40%."),
    NETHER_MINER("dia_nhiet","Địa Nhiệt","Đào netherrack nhanh hơn 40%."),
    ICE_BREAKER("bang_thu","Băng Thủ","Đào băng nhanh hơn 35%."),

    SPIDER_HUNTER("sat_nhen","Khắc Tinh Nhện","Đánh nhện hoặc nhện hang thêm 1 sát thương."),
    SKELETON_HUNTER("pha_cot","Phá Cốt","Đánh bộ xương và biến thể thêm 1 sát thương."),
    ZOMBIE_HUNTER("tang_anh","Táng Ảnh","Đánh zombie, husk và drowned thêm 1 sát thương."),
    CREEPER_HUNTER("tieu_no","Tiêu Nổ","Đánh creeper thêm 1,5 sát thương."),
    ENDER_HUNTER("doan_gioi","Đoạn Giới","Đánh Enderman thêm 2 sát thương."),
    BLAZE_HUNTER("diet_hoa","Diệt Hỏa","Đánh Blaze thêm 1,5 sát thương."),
    BUG_HUNTER("sat_con","Sát Côn","Đánh silverfish và endermite thêm 1,5 sát thương."),
    RAIDER_HUNTER("ve_thanh","Vệ Thành","Đánh illager thêm 1 sát thương."),

    NIGHT_EYES("da_nhan","Dạ Khai","Ban đêm, đào khối nhanh hơn 25%."),
    DEEP_BREATH("thuy_phoi","Thủy Phôi","Khi đang lặn dưới nước, đào khối nhanh hơn 30%."),
    RAIN_RUNNER("vu_bo","Vũ Công","Đứng dưới mưa, đào khối nhanh hơn 20%."),
    FEATHER_STEP("vu_lac","Vũ Lạc","Giảm 30% sát thương rơi."),
    SNOW_STEP("tuyet_hanh","Tuyết Hành","Đào tuyết nhanh hơn 50%."),
    MAGMA_GUARD("nham_giap","Nham Giáp","Giảm 30% sát thương từ lửa và dung nham."),
    MUD_WALKER("ne_hanh","Nê Công","Đào bùn và đất sét nhanh hơn 40%."),
    WATER_GLIDER("luot_thuy","Lướt Thủy","Khi đang lặn, đánh quái trực tiếp thêm 1 sát thương.");

    public static final PowerKind[] GACHA_POOL=values();
    public final String id,title,effect;
    PowerKind(String id,String title,String effect){
        this.id=id;this.title=title;this.effect=effect;
    }
    public static PowerKind byId(String id){
        if(id==null||id.isBlank())return null;
        for(PowerKind talent:values())if(talent.id.equals(id))return talent;
        return null;
    }
}
