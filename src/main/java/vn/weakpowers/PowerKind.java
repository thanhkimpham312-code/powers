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
    WATER_GLIDER("luot_thuy","Lướt Thủy","Khi đang lặn, đánh quái trực tiếp thêm 1 sát thương."),

    HAY_REAPER("dao_rom","Đạo Rơm","Phá khối rơm nhanh hơn 50%."),
    BASALT_SHAPER("tac_nham","Tạc Nham","Đào basalt và smooth basalt nhanh hơn 40%."),
    BLACKSTONE_CRAFTER("hac_thach","Hắc Thạch","Đào blackstone nhanh hơn 35%."),
    DEEPSLATE_SHAPER("tham_thach","Thâm Thạch","Đào deepslate và cobbled deepslate nhanh hơn 30%."),
    ENDSTONE_MASON("vi_thach","Vi Thạch","Đào End Stone nhanh hơn 45%."),
    WOOL_CUTTER("tiet_len","Tiết Len","Phá khối len nhanh hơn 45%."),
    ORE_EXPERT("quang_su","Quặng Sư","Đào mọi loại quặng nhanh hơn 15%."),
    SCULK_BREAKER("am_thach","Âm Thạch","Đào các khối sculk nhanh hơn 40%."),
    WART_HARVESTER("nam_u","Nấm U","Phá khối nấm Nether nhanh hơn 50%."),
    COPPER_SHAPER("dong_mai","Đồng Mài","Đào quặng đồng và khối đồng nhanh hơn 35%."),
    BRICK_BREAKER("pha_trach","Phá Trạch","Phá khối gạch xây nhanh hơn 40%."),
    SOUL_DIGGER("hon_cat","Hồn Cát","Đào Soul Sand và Soul Soil nhanh hơn 50%."),
    WITCH_HUNTER("sac_duoc","Sắc Dược","Đánh phù thủy thêm 1,5 sát thương."),
    PHANTOM_HUNTER("truy_da","Truy Dạ","Đánh Phantom thêm 2 sát thương."),
    SLIME_HUNTER("tan_dich","Tán Dịch","Đánh Slime và Magma Cube thêm 1,5 sát thương."),
    GUARDIAN_HUNTER("bien_tran","Biển Trấn","Đánh Guardian và Elder Guardian thêm 1,5 sát thương."),
    GHAST_HUNTER("linh_pha","Linh Phá","Đánh Ghast thêm 2 sát thương."),
    PIGLIN_HUNTER("tram_vang","Trảm Vàng","Đánh các loại Piglin thêm 1 sát thương."),
    HOGLIN_HUNTER("nanh_thu","Nanh Thú","Đánh Hoglin và Zoglin thêm 1,5 sát thương."),
    SHULKER_HUNTER("pha_giap","Phá Giáp","Đánh Shulker thêm 2 sát thương."),
    VEX_HUNTER("doan_hon","Đoạn Hồn","Đánh Vex thêm 2 sát thương."),
    BREEZE_HUNTER("tram_phong","Trảm Phong","Đánh Breeze thêm 1,5 sát thương."),
    BLAST_GUARD("kien_bao","Kiên Bạo","Giảm 20% sát thương do vụ nổ."),
    PROJECTILE_GUARD("khang_tien","Kháng Tiễn","Giảm 20% sát thương từ vật phóng."),
    DROWN_GUARD("thi_nuoc","Thị Nước","Giảm 40% sát thương ngạt nước."),
    FROST_GUARD("khang_han","Kháng Hàn","Giảm 40% sát thương đóng băng.");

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
