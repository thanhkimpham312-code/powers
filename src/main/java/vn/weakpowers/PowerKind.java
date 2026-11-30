package vn.weakpowers;

/**
 * All gacha abilities are permanent, situational passive talents.
 * No activation conditions, cooldowns, gene tier, or world-manipulation spell.
 * Up to three may be held at a time; every talent has equal roll odds.
 */
public enum PowerKind {
    LEAF_MINER("lam_thu","Lâm Thủ","Đào lá nhanh hơn 50%."),
    LOG_SPLITTER("tho_go","Thớ Gỗ","Đốn mọi loại thân gỗ nhanh hơn 35%."),
    STONE_MINER("thach_cong","Thạch Công","Đào khối dùng cuốc chim nhanh hơn 20%."),
    SAND_DIGGER("cat_hanh","Cát Hành","Đào cát và sỏi nhanh hơn 50%."),
    OBSIDIAN_MINER("tram_thach","Trầm Thạch","Đào obsidian và crying obsidian nhanh hơn 25%."),
    GLASS_BREAKER("tinh_kinh","Tinh Kính","Phá kính và tấm kính nhanh hơn 40%."),
    NETHER_MINER("dia_nhiet","Địa Nhiệt","Đào netherrack nhanh hơn 40%."),
    ICE_BREAKER("bang_thu","Băng Thủ","Đào băng thường, băng cứng và băng xanh nhanh hơn 35%."),

    SPIDER_HUNTER("sat_nhen","Khắc Tinh Nhện","Đánh nhện hoặc nhện hang thêm 1 sát thương."),
    SKELETON_HUNTER("pha_cot","Phá Cốt","Đánh bộ xương, stray hoặc wither skeleton thêm 1 sát thương."),
    ZOMBIE_HUNTER("tang_anh","Táng Ảnh","Đánh zombie, husk và drowned thêm 1 sát thương."),
    CREEPER_HUNTER("tieu_no","Tiêu Nổ","Đánh creeper thêm 1,5 sát thương."),
    ENDER_HUNTER("doan_gioi","Đoạn Giới","Đánh Enderman thêm 2 sát thương."),
    BLAZE_HUNTER("diet_hoa","Diệt Hỏa","Đánh Blaze thêm 1,5 sát thương."),
    BUG_HUNTER("sat_con","Sát Côn","Đánh silverfish và endermite thêm 1,5 sát thương."),
    RAIDER_HUNTER("ve_thanh","Vệ Thành","Đánh illager (Pillager/Vindicator/Evoker) thêm 1 sát thương."),

    NIGHT_EYES("da_nhan","Dạ Nhãn","Tự nhận Nhìn Trong Bóng Tối khi trời đêm."),
    DEEP_BREATH("thuy_phoi","Thủy Phổi","Tự nhận Thở Dưới Nước khi lặn."),
    RAIN_RUNNER("vu_bo","Vũ Bộ","Tự nhận Tốc Độ I khi đứng dưới mưa."),
    FEATHER_STEP("vu_lac","Vũ Lạc","Tự nhận Rơi Chậm khi bắt đầu rơi cao."),
    SNOW_STEP("tuyet_hanh","Tuyết Hành","Tự nhận Tốc Độ I trên khối tuyết."),
    MAGMA_GUARD("nham_giap","Nham Giáp","Tự nhận Kháng Lửa khi đứng trên magma."),
    MUD_WALKER("ne_hanh","Nê Hành","Tự nhận Tốc Độ I khi bước trên bùn."),
    WATER_GLIDER("luot_thuy","Lướt Thủy","Tự nhận Ân Huệ Cá Heo khi bơi dưới nước.");

    public static final PowerKind[] GACHA_POOL = values();

    public final String id, title, effect;
    PowerKind(String id,String title,String effect){
        this.id=id;this.title=title;this.effect=effect;
    }
    public static PowerKind byId(String id){
        if(id==null||id.isBlank())return null;
        for(PowerKind power:values())if(power.id.equals(id))return power;
        return null;
    }
}
