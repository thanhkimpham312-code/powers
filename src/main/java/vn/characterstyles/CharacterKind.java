package vn.characterstyles;

/** Exactly one playable character per player, each with a different combat role. */
public enum CharacterKind {
    ASSASSIN("toandaden","toandaden (Sát Thủ)","SON",
            "5 tim; tối đa 15 đói; Speed II + Hero of the Village III; enchant +1 cấp với xác suất 80%.",
            "Phím 1: SON chắn 1 đòn tấn công tiếp theo từ quái hoặc người chơi.",
            0x161616,60),
    WIND("wind","Kiếm Khách Gió","Lướt Phong",
            "Chạy nước rút nhận Tốc Độ I.","R: xung lực gió đẩy quái, tăng tốc trong chốc lát.",
            0x70D5ED,14),
    FLAME("flame","Pháp Sư Lửa","Viêm Hoàn",
            "Tự kháng lửa và dung nham.","R: đốt quái trong bán kính 8 khối.",
            0xE95837,22),
    STONE("stone","Hộ Vệ Đá","Địa Chấn",
            "Kháng Cự I thường trực.","R: tạo giáp hấp thụ và làm chậm quái xung quanh.",
            0x9297A7,26);

    public final String id,title,skillName,passiveDescription,skillDescription;
    public final int outfitColor,skillCooldownSeconds;
    CharacterKind(String id,String title,String skillName,String passive,
                  String skill,int color,int cd){
        this.id=id;this.title=title;this.skillName=skillName;
        passiveDescription=passive;skillDescription=skill;
        outfitColor=color;skillCooldownSeconds=cd;
    }
    public static CharacterKind byId(String id){
        for(CharacterKind kind:values())if(kind.id.equals(id))return kind;
        return null;
    }
}
