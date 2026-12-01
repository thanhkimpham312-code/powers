package vn.weakpowers;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import vn.weakpowers.network.PowerStatePayload;

/**
 * Three permanent non-potion talents maximum, no fragment item or gene.
 * Distinct fourth rolls are compared and assigned to a chosen slot.
 */
public final class PowerState {
    public static final int MAX_NORMALS=3;
    private static final String OWNED="weakpowers.owned.";
    private static final String PENDING="weakpowers.pending.";
    private PowerState(){}

    private static void message(ServerPlayer p,String s){
        p.displayClientMessage(Component.literal(s),false);
    }
    private static String pendingValue(ServerPlayer p){
        for(String tag:p.getTags())if(tag.startsWith(PENDING))
            return tag.substring(PENDING.length());
        return "";
    }
    public static PowerKind pending(ServerPlayer p){
        return PowerKind.byId(pendingValue(p));
    }
    private static void setPending(ServerPlayer p,PowerKind kind){
        for(String tag:new ArrayList<>(p.getTags()))
            if(tag.startsWith(PENDING))p.removeTag(tag);
        if(kind!=null)p.addTag(PENDING+kind.id);
    }
    public static boolean hasNormal(ServerPlayer p,PowerKind power){
        return power!=null&&p.getTags().contains(OWNED+power.id);
    }
    public static List<PowerKind> ownedNormals(ServerPlayer p){
        List<PowerKind> powers=new ArrayList<>();
        for(PowerKind power:PowerKind.GACHA_POOL)
            if(hasNormal(p,power))powers.add(power);
        return powers;
    }
    private static void give(ServerPlayer p,Item item,int count){
        if(count<=0||p.getAbilities().instabuild)return;
        ItemStack stack=new ItemStack(item,count);
        if(!p.getInventory().add(stack))p.drop(stack,false);
    }

    /**
     * Equal probabilities across currently unowned powers. Duplicates are
     * automatically excluded because the fragment reward system is removed.
     */
    public static boolean gacha(ServerPlayer p){
        if(pending(p)!=null){
            message(p,"§eHãy chọn giữ hoặc thay dị năng đang chờ trong menu phím 1.");
            return false;
        }
        List<PowerKind> available=new ArrayList<>();
        for(PowerKind kind:PowerKind.GACHA_POOL)
            if(!hasNormal(p,kind))available.add(kind);
        if(available.isEmpty())return false;
        PowerKind rolled=available.get(p.getRandom().nextInt(available.size()));
        if(ownedNormals(p).size()<MAX_NORMALS){
            p.addTag(OWNED+rolled.id);
            message(p,"§aNhận dị năng "+rolled.title+" ("+ownedNormals(p).size()+"/3).");
        }else{
            setPending(p,rolled);
            message(p,"§bRoll được "+rolled.title+". Nhấn 1, chọn dị năng cũ cần thay.");
        }
        return true;
    }

    /** One-time conversion of old builds; no former tier or shard remains. */
    public static void migrateLegacyData(ServerPlayer p){
        int refund=0;
        for(String tag:new ArrayList<>(p.getTags())){
            if(tag.startsWith(OWNED)){
                if(PowerKind.byId(tag.substring(OWNED.length()))==null){
                    p.removeTag(tag);refund++;
                }
            }else if(tag.startsWith("weakpowers.active.")){
                p.removeTag(tag);refund++;
            }else if(tag.startsWith("weakpowers.waiver.")
                    ||tag.startsWith("weakpowers.vow.")
                    ||tag.equals("weakpowers.roll_from_fragments")){
                p.removeTag(tag);
            }else if(tag.equals("weakpowers.supergene")){
                p.removeTag(tag);refund++;
            }
        }
        if(!pendingValue(p).isEmpty()&&pending(p)==null){
            setPending(p,null);
            refund++;
        }
        List<PowerKind> owned=ownedNormals(p);
        for(int i=MAX_NORMALS;i<owned.size();i++){
            p.removeTag(OWNED+owned.get(i).id);
            refund++;
        }
        if(refund>0){
            give(p,ModItems.CORE,refund);
            message(p,"§eĐã hoàn trả "+refund+" Lõi Dị Năng từ sức mạnh không còn hỗ trợ.");
        }
    }

    public static void handleAction(ServerPlayer p,String action){
        if(action==null||action.length()>64)return;
        if(action.startsWith("replace:")){
            PowerKind rolled=pending(p);
            PowerKind old=PowerKind.byId(action.substring("replace:".length()));
            if(rolled!=null&&old!=null&&hasNormal(p,old)
                    &&ownedNormals(p).size()==MAX_NORMALS&&!hasNormal(p,rolled)){
                p.removeTag(OWNED+old.id);
                p.addTag(OWNED+rolled.id);
                setPending(p,null);
                message(p,"§aĐã thay "+old.title+" bằng "+rolled.title+".");
            }
        }else if(action.equals("keep")){
            if(pending(p)!=null){
                setPending(p,null);
                give(p,ModItems.CORE,1);
                message(p,"§aGiữ 3 dị năng cũ. Đã hoàn 1 Lõi Dị Năng.");
            }
        }
        sendState(p);
    }
    public static void sendState(ServerPlayer p){
        PowerKind pending=pending(p);
        StringBuilder ids=new StringBuilder();
        for(PowerKind power:ownedNormals(p)){
            if(ids.length()>0)ids.append(",");
            ids.append(power.id);
        }
        ServerPlayNetworking.send(p,new PowerStatePayload(
                (pending==null?"":pending.id)+"|"+ids));
    }
}
