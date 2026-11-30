package vn.weakpowers;

/**
 * Conditional gacha powers are collectible (all can coexist).
 * Gen powers are crafted, predictable alternatives: at most ONE is equipped.
 */
public enum PowerKind {
    SWAP("hoan_vi","Hoán Vị Tức Thời","Đổi chỗ với quái gần nhất, kháng cự ngắn.","Cầm ngọc Ender","Máu tối đa 50%",0),
    STASIS("tri_hoan","Cấm Vực Trì Hoãn","Làm chậm quái và tăng tốc bản thân.","Đang cúi người","Cầm đồng hồ",20),
    GRAVITY("nghich_trong_luc","Nghịch Trọng Lực","Quái bay lên, bản thân rơi chậm.","Đang rơi nhanh","Cầm lông vũ",0),
    MIRROR("phan_chieu","Mặt Gương Phản Chiếu","Đẩy và làm yếu quái, nhận kháng cự.","Đứng dưới mưa","Cầm tấm kính",0),
    VOID("bat_kha_tri","Bất Khả Tri","Tàng hình và tăng tốc.","Ở Deep Dark","Đang cúi người",22),
    RESONANCE("cong_huong","Cộng Hưởng Tinh Thể","Xung kích, đào nhanh và hấp thụ.","Đứng trên Amethyst Block","Cầm Amethyst Shard",20),
    COMPRESS("nen_khong_gian","Nén Không Gian","Hút quái và tăng sức mạnh.","Độ cao Y <= 0","Cầm Eye of Ender",20),
    SATURATION("bao_hoa","Điểm Bão Hòa","Hồi máu, tăng no và hấp thụ.","Đói tối đa 6 điểm","Cầm chai mật ong",45),

    LIGHTNING("loi_dien","Lôi Điện Tụ Kích","Gọi sét thật vào quái gần nhất.","Trời có giông","Cầm thỏi đồng","Đứng trên khối đồng",0),
    WALL("ket_gioi","Kết Giới Địa Thạch","Kiến tạo tường đá 3x2.","Đứng trên đá","Cầm khiên","Có ít nhất 2 quái gần",0),
    ICE_PATH("bang_lo","Băng Lộ","Đóng băng vùng nước gần đó.","Đứng trên Packed Ice","Cầm cầu tuyết","Có nước trong phạm vi 4 khối",0),
    FIRE_RING("hoa_tran","Hỏa Trận","Tạo một vòng lửa phía trước.","Ở Nether","Cầm Blaze Rod","Đang cúi người",0),
    WIND_BURST("bao_phong","Bạo Phong","Hất quái ra xa bằng áp lực gió.","Độ cao trên Y=100","Cầm lông vũ","Đang chạy nước rút",0),
    VINE_SNARE("moc_tu","Mộc Tù","Dùng mạng nhện phong tỏa quái.","Đứng trên Moss Block","Cầm dây leo","Quái ở gần 6 khối",0),
    ECHO_PULSE("am_vuc","Âm Vực","Sóng âm làm suy yếu và phát sáng quái.","Ở Deep Dark","Cầm Sculk Sensor","Có quái gần",0),
    WATER_LIFT("thuy_trieu","Thủy Triều Nghịch","Đẩy quái lên bằng dòng nước.","Đang ở dưới nước","Cầm Nautilus Shell","Ở Ocean hoặc River",0),

    LEAF_MINER("lam_thu","Lâm Thủ","Phá mọi khối lá nhanh hơn 50%, luôn hoạt động.","Không cần điều kiện","Nội tại",0),
    SPIDER_HUNTER("sat_nhen","Khắc Tinh Nhện","Mỗi đòn đánh nhện thường hoặc nhện hang được cộng 1 sát thương.","Không cần điều kiện","Nội tại",0),

    GENE_GRAVITY("gen_trong_luc","Gen Trọng Lực","G: điều chỉnh trọng lực phạm vi gần.","","",32),
    GENE_TIME("gen_thoi_gian","Gen Dừng Thời Gian","G: gần như đứng yên quái trong 4 giây.","","",60),
    GENE_TELEPORT("gen_dich_chuyen","Gen Dịch Chuyển","G: lướt tức thời tới chỗ đáp an toàn.","","",24),
    GENE_SPACE("gen_khong_gian","Gen Không Gian","G: đẩy quái trong vùng xung kích.","","",25),
    GENE_FIRE("gen_hoa","Gen Hỏa Năng","G: đánh dấu và thiêu đốt quái.","","",28),
    GENE_ICE("gen_bang","Gen Băng Năng","G: đóng băng chuyển động quái.","","",32),
    GENE_ELECTRIC("gen_dien","Gen Điện Năng","G: làm choáng và phát sáng quái.","","",28),
    GENE_HEAL("gen_tai_tao","Gen Tái Tạo","G: hồi máu và hấp thụ vừa phải.","","",44);

    public static final PowerKind[] GACHA_POOL={
        SWAP,STASIS,GRAVITY,MIRROR,VOID,RESONANCE,COMPRESS,SATURATION,
        LIGHTNING,WALL,ICE_PATH,FIRE_RING,WIND_BURST,VINE_SNARE,ECHO_PULSE,WATER_LIFT,
        LEAF_MINER,SPIDER_HUNTER
    };
    public static final PowerKind[] GENE_POOL={
        GENE_GRAVITY,GENE_TIME,GENE_TELEPORT,GENE_SPACE,
        GENE_FIRE,GENE_ICE,GENE_ELECTRIC,GENE_HEAL
    };
    public final String id,title,effect,conditionA,conditionB,conditionC;
    public final int cooldownSeconds;

    PowerKind(String id,String title,String effect,String a,String b,int cooldown) {
        this(id,title,effect,a,b,"",cooldown);
    }
    PowerKind(String id,String title,String effect,String a,String b,String c,int cooldown) {
        this.id=id;this.title=title;this.effect=effect;
        conditionA=a;conditionB=b;conditionC=c;cooldownSeconds=cooldown;
    }
    public boolean isGene() {
        for(PowerKind gene:GENE_POOL) if(gene==this) return true;
        return false;
    }
    public boolean isPassive() { return this==LEAF_MINER || this==SPIDER_HUNTER; }
    public boolean isSpecial() {
        return this==SWAP||this==GRAVITY||this==MIRROR||this==LIGHTNING||this==WALL
                ||this==ICE_PATH||this==FIRE_RING||this==WIND_BURST
                ||this==VINE_SNARE||this==ECHO_PULSE||this==WATER_LIFT;
    }
    public boolean hasThirdCondition() {return !conditionC.isEmpty();}
    public static PowerKind byId(String s) {
        if(s==null)return null;
        return switch(s) {
            case "gen_sieu_nang" -> GENE_GRAVITY;
            case "gen_khi_tuong" -> GENE_TIME;
            case "gen_kien_tao" -> GENE_TELEPORT;
            case "gen_than_giao_cach_cam" -> GENE_GRAVITY;
            default -> {
                PowerKind found=null;
                for(PowerKind p:values())if(p.id.equals(s)){found=p;break;}
                yield found;
            }
        };
    }
}
