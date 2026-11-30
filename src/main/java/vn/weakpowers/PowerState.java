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
 * Maximum three permanent passive talents. A fourth distinct roll opens a
 * server-authoritative replacement choice. No gene or active spell system.
 */
public final class PowerState {
    public static final int MAX_NORMALS=3;
    private static final String OWNED="weakpowers.owned.";
    private static final String PENDING="weakpowers.pending.";
    private static final String SHARD_ROLL="weakpowers.roll_from_fragments";
    private static final String[] OBSOLETE_TAG_PREFIXES={
        "weakpowers.active.", "weakpowers.waiver.", "weakpowers.vow."
    };
    private PowerState(){}

    private static String tagValue(ServerPlayer p,String prefix){
        for(String tag:p.getTags())if(tag.startsWith(prefix))
            return tag.substring(prefix.length());
        return "";
    }
    private static void setPending(ServerPlayer p,PowerKind kind,boolean fromShards){
        for(String tag:new ArrayList<>(p.getTags()))
            if(tag.startsWith(PENDING)||tag.equals(SHARD_ROLL))p.removeTag(tag);
        if(kind!=null){
            p.addTag(PENDING+kind.id);
            if(fromShards)p.addTag(SHARD_ROLL);
        }
    }
    private static void message(ServerPlayer p,String msg){
        p.displayClientMessage(Component.literal(msg),false);
    }
    public static PowerKind pending(ServerPlayer p){
        return PowerKind.byId(tagValue(p,PENDING));
    }
    public static boolean hasNormal(ServerPlayer p,PowerKind kind){
        return kind!=null&&p.getTags().contains(OWNED+kind.id);
    }
    public static List<PowerKind> ownedNormals(ServerPlayer p){
        List<PowerKind> talents=new ArrayList<>();
        for(PowerKind kind:PowerKind.GACHA_POOL)
            if(hasNormal(p,kind))talents.add(kind);
        return talents;
    }
    private static int fragments(ServerPlayer p){
        int n=0;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack stack=p.getInventory().getItem(i);
            if(stack.is(ModItems.FRAGMENT))n+=stack.getCount();
        }
        return n;
    }
    private static boolean spendFragments(ServerPlayer p,int amount){
        if(fragments(p)<amount)return false;
        if(p.getAbilities().instabuild)return true;
        for(int i=0;i<p.getInventory().getContainerSize()&&amount>0;i++){
            ItemStack stack=p.getInventory().getItem(i);
            if(!stack.is(ModItems.FRAGMENT))continue;
            int use=Math.min(amount,stack.getCount());
            stack.shrink(use);amount-=use;
        }
        return true;
    }
    private static void give(ServerPlayer p,Item item,int count){
        if(count<=0||item==null||p.getAbilities().instabuild)return;
        ItemStack stack=new ItemStack(item,count);
        if(!p.getInventory().add(stack))p.drop(stack,false);
    }
    private static void rollbackPending(ServerPlayer p){
        if(pending(p)==null)return;
        if(p.getTags().contains(SHARD_ROLL))
            give(p,ModItems.FRAGMENT,3);
        else
            give(p,ModItems.CORE,1);
        setPending(p,null,false);
    }

    /** No rarity tiers: uniform random roll over ALL niche abilities. */
    private static boolean roll(ServerPlayer p,boolean fromShards){
        if(pending(p)!=null){
            message(p,"§eBạn cần giải quyết dị năng chờ bằng phím 1 trước khi gacha.");
            return false;
        }
        PowerKind[] pool=PowerKind.GACHA_POOL;
        PowerKind result=pool[p.getRandom().nextInt(pool.length)];
        if(hasNormal(p,result)){
            give(p,ModItems.FRAGMENT,1);
            message(p,"§6Gacha trùng "+result.title+": nhận 1 Mảnh Dị Năng.");
        }else if(ownedNormals(p).size()<MAX_NORMALS){
            p.addTag(OWNED+result.id);
            message(p,"§aNhận nội tại "+result.title+" ("+ownedNormals(p).size()+"/3).");
        }else{
            setPending(p,result,fromShards);
            message(p,"§bRoll được "+result.title+". Phím 1: chọn ô để thay hoặc nhận lại chi phí.");
        }
        return true;
    }
    public static boolean gacha(ServerPlayer p){return roll(p,false);}

    /**
     * Migration from v0.7.x: replace retired conditional spells and old
     * equipped tiers with an equal number of core refunds where possible.
     * Re-run safely: cleared tags are never refunded twice.
     */
    public static void migrateLegacyData(ServerPlayer p){
        int refund=0;
        for(String tag:new ArrayList<>(p.getTags())){
            if(tag.startsWith(OWNED)){
                String id=tag.substring(OWNED.length());
                if(PowerKind.byId(id)==null){p.removeTag(tag);refund++;}
            }
            for(String prefix:OBSOLETE_TAG_PREFIXES){
                if(tag.startsWith(prefix)){
                    p.removeTag(tag);
                    if(prefix.equals("weakpowers.active."))refund++;
                    break;
                }
            }
        }
        if(p.getTags().contains("weakpowers.supergene")){
            // Remove using scoreboard API; no old powers remain equipped.
            p.removeTag("weakpowers.supergene");
            refund++;
        }
        String pendingName=tagValue(p,PENDING);
        if(!pendingName.isBlank()&&PowerKind.byId(pendingName)==null){
            setPending(p,null,false);
            refund++;
        }
        if(p.getTags().contains(SHARD_ROLL)&&pending(p)==null)
            p.removeTag(SHARD_ROLL);
        List<PowerKind> owned=ownedNormals(p);
        for(int i=MAX_NORMALS;i<owned.size();i++){
            p.removeTag(OWNED+owned.get(i).id);
            refund++;
        }
        if(refund>0){
            give(p,ModItems.CORE,refund);
            message(p,"§eCập nhật hệ dị năng mới: hoàn lại "+refund+" Lõi Dị Năng cho sức mạnh cũ.");
        }
    }

    public static void handleAction(ServerPlayer p,String action){
        if(action==null||action.length()>64)return;
        if(action.startsWith("replace:")){
            PowerKind newPower=pending(p);
            PowerKind oldPower=PowerKind.byId(action.substring("replace:".length()));
            if(newPower!=null&&oldPower!=null&&hasNormal(p,oldPower)
                    &&ownedNormals(p).size()==MAX_NORMALS&&!hasNormal(p,newPower)){
                p.removeTag(OWNED+oldPower.id);
                p.addTag(OWNED+newPower.id);
                setPending(p,null,false);
                message(p,"§aĐã thay "+oldPower.title+" → "+newPower.title+".");
            }
            sendState(p);
            return;
        }
        switch(action){
            case "info" -> {}
            case "keep" -> {
                if(pending(p)!=null){
                    rollbackPending(p);
                    message(p,"§aGiữ nguyên 3 dị năng. Đã hoàn trả chi phí gacha.");
                }
            }
            case "reroll" -> {
                if(pending(p)!=null){
                    message(p,"§eGiải quyết dị năng đang chờ trước.");
                }else if(spendFragments(p,3)){
                    roll(p,true);
                }else{
                    message(p,"§cCần 3 Mảnh Dị Năng để gacha thêm.");
                }
            }
            default -> {}
        }
        sendState(p);
    }
    public static void sendState(ServerPlayer p){
        PowerKind next=pending(p);
        StringBuilder owned=new StringBuilder();
        for(PowerKind kind:ownedNormals(p)){
            if(owned.length()>0)owned.append(",");
            owned.append(kind.id);
        }
        String summary=(next==null?"":next.id)+"|"+fragments(p)+"|"
                +owned+"|"+(p.getTags().contains(SHARD_ROLL)?"1":"0");
        ServerPlayNetworking.send(p,new PowerStatePayload(summary));
    }
}
