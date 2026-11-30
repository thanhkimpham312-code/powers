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
 * Exclusive build paths: up to three regular powers OR exactly one Gen.
 * All choices are validated on the server; clients never grant abilities.
 */
public final class PowerState {
    public static final int MAX_NORMALS=3;
    private static final String GENE="weakpowers.active.";
    private static final String PENDING="weakpowers.pending.";
    private static final String OWNED="weakpowers.owned.";
    private static final String WAIVER="weakpowers.waiver.";
    private static final String LEGACY_GENE="weakpowers.supergene";
    private PowerState(){}

    private static String value(ServerPlayer p,String prefix){
        for(String tag:p.getTags())if(tag.startsWith(prefix))
            return tag.substring(prefix.length());
        return "";
    }
    private static void setOne(ServerPlayer p,String prefix,String id){
        for(String tag:new ArrayList<>(p.getTags()))
            if(tag.startsWith(prefix))p.removeTag(tag);
        if(id!=null&&!id.isBlank())p.addTag(prefix+id);
    }
    private static void message(ServerPlayer p,String text){
        p.displayClientMessage(Component.literal(text),false);
    }
    public static PowerKind active(ServerPlayer p){
        PowerKind gene=PowerKind.byId(value(p,GENE));
        return gene!=null&&gene.isGene()?gene:null;
    }
    public static PowerKind pending(ServerPlayer p){
        return PowerKind.byId(value(p,PENDING));
    }
    public static boolean hasNormal(ServerPlayer p,PowerKind kind){
        return kind!=null&&!kind.isGene()&&p.getTags().contains(OWNED+kind.id);
    }
    public static List<PowerKind> ownedNormals(ServerPlayer p){
        List<PowerKind> result=new ArrayList<>();
        for(PowerKind kind:PowerKind.GACHA_POOL)
            if(hasNormal(p,kind))result.add(kind);
        return result;
    }
    public static boolean hasAnyPower(ServerPlayer p){
        return active(p)!=null||!ownedNormals(p).isEmpty();
    }
    public static int waivedCondition(ServerPlayer p,PowerKind kind){
        if(kind==null||kind.isGene()||kind.isPassive())return -1;
        String v=value(p,WAIVER+kind.id+".");
        return "0".equals(v)?0:"1".equals(v)?1:"2".equals(v)?2:-1;
    }
    private static int fragments(ServerPlayer p){
        int n=0;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack item=p.getInventory().getItem(i);
            if(item.is(ModItems.FRAGMENT))n+=item.getCount();
        }
        return n;
    }
    private static boolean consumeFragment(ServerPlayer p){
        if(fragments(p)==0)return false;
        if(p.getAbilities().instabuild)return true;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack item=p.getInventory().getItem(i);
            if(item.is(ModItems.FRAGMENT)){item.shrink(1);return true;}
        }
        return false;
    }
    private static void give(ServerPlayer p,Item item){
        if(item==null||p.getAbilities().instabuild)return;
        ItemStack stack=new ItemStack(item);
        if(!p.getInventory().add(stack))p.drop(stack,false);
    }
    private static void clearNormals(ServerPlayer p){
        for(String tag:new ArrayList<>(p.getTags()))
            if(tag.startsWith(OWNED))p.removeTag(tag);
    }

    /** A duplicate is one CURRENTLY owned, distinct from a reroll of a lost power. */
    public static boolean gacha(ServerPlayer p){
        if(pending(p)!=null){
            message(p,"§eGiải quyết lựa chọn năng lực đang chờ trong menu phím 1 trước.");
            return false;
        }
        PowerKind[] pool=PowerKind.GACHA_POOL;
        PowerKind rolled=pool[p.getRandom().nextInt(pool.length)];
        if(hasNormal(p,rolled)){
            give(p,ModItems.FRAGMENT);
            message(p,"§6Gacha trùng "+rolled.title+": nhận 1 Mảnh Dị Năng.");
        }else if(active(p)==null&&ownedNormals(p).size()<MAX_NORMALS){
            p.addTag(OWNED+rolled.id);
            message(p,"§aNhận "+rolled.title+" ("+ownedNormals(p).size()+"/3).");
        }else{
            setOne(p,PENDING,rolled.id);
            message(p,"§bRoll được "+rolled.title+". Nhấn 1 chọn dị năng bị thay hoặc giữ nguyên.");
        }
        return true;
    }

    public static boolean installGene(ServerPlayer p,PowerKind candidate){
        if(candidate==null||!candidate.isGene())return false;
        if(pending(p)!=null){
            message(p,"§eHãy quyết định năng lực chờ trước khi dùng Gen mới.");
            return false;
        }
        if(active(p)==candidate){
            message(p,"§eBạn đã trang bị Gen này.");
            return false;
        }
        if(active(p)==null&&ownedNormals(p).isEmpty()){
            setOne(p,GENE,candidate.id);
            message(p,"§aĐã lắp "+candidate.title+" (chỉ có 1 Gen, không có dị năng thường).");
        }else{
            setOne(p,PENDING,candidate.id);
            message(p,"§bGen mới: "+candidate.title+". Nhấn 1 để so sánh, quyết định thay.");
        }
        return true;
    }

    /**
     * On worlds upgraded from earlier mods:
     * - inherited regular powers are capped at three (extra copies refunded in cores)
     * - if a gene and regular powers coexist, keep regular powers, refund the gene item.
     * - no old abilities disappear silently.
     */
    public static void migrateLegacyGene(ServerPlayer p){
        String oldActive=value(p,GENE);
        PowerKind oldKind=PowerKind.byId(oldActive);
        if(oldKind!=null){
            if(oldKind.isGene())setOne(p,GENE,oldKind.id);
            else {p.addTag(OWNED+oldKind.id);setOne(p,GENE,"");}
        }else if(!oldActive.isBlank())setOne(p,GENE,"");
        String oldPending=value(p,PENDING);
        PowerKind oldCandidate=PowerKind.byId(oldPending);
        if(oldCandidate!=null)setOne(p,PENDING,oldCandidate.id);
        else if(!oldPending.isBlank())setOne(p,PENDING,"");
        if(p.getTags().contains(LEGACY_GENE)){
            p.removeTag(LEGACY_GENE);
            if(active(p)==null&&ownedNormals(p).isEmpty())
                setOne(p,GENE,PowerKind.GENE_GRAVITY.id);
            else give(p,ModItems.GENE_GRAVITY);
        }
        for(String tag:new ArrayList<>(p.getTags()))if(tag.startsWith(OWNED)){
            PowerKind kind=PowerKind.byId(tag.substring(OWNED.length()));
            if(kind!=null&&kind.isGene())p.removeTag(tag);
        }
        List<PowerKind> current=ownedNormals(p);
        int extras=Math.max(0,current.size()-MAX_NORMALS);
        for(int i=MAX_NORMALS;i<current.size();i++){
            p.removeTag(OWNED+current.get(i).id);
            give(p,ModItems.CORE);
        }
        if(extras>0)message(p,"§eGiới hạn mới: 3 dị năng. Đã hoàn trả "+extras+" Lõi Dị Năng cho ô dư.");
        PowerKind gene=active(p);
        if(gene!=null&&!ownedNormals(p).isEmpty()){
            setOne(p,GENE,"");
            give(p,ModItems.geneItem(gene));
            message(p,"§eKhông thể dùng Gen và dị năng đồng thời. Gen đã trả vào túi đồ.");
        }
    }

    public static boolean useContract(ServerPlayer p,String key){
        PactKind pact=PactKind.byKey(key);
        if(pact==null)return false;
        if(!hasAnyPower(p)){
            message(p,"§cCần ít nhất một dị năng hoặc Gen để lập khế ước.");
            return false;
        }
        if(!PowerEngine.canSign(p)){
            message(p,"§eĐã có ràng buộc đang chờ.");
            return false;
        }
        return PowerEngine.sign(p,pact);
    }

    public static void handleAction(ServerPlayer p,String action){
        if(action==null||action.length()>64)return;
        if(action.startsWith("waive")&&action.contains(":")){
            String[] parts=action.split(":",2);
            int which;
            try{which=Integer.parseInt(parts[0].substring(5));}
            catch(NumberFormatException ignored){sendState(p);return;}
            PowerKind kind=PowerKind.byId(parts[1]);
            if(kind==null||kind.isGene()||kind.isPassive()||!hasNormal(p,kind))
                message(p,"§cKhông có điều kiện nào có thể xóa.");
            else if(which<0||which>2||(which==2&&!kind.hasThirdCondition()))
                message(p,"§cĐiều kiện không tồn tại.");
            else if(waivedCondition(p,kind)!=-1)
                message(p,"§eDị năng này đã được xóa một điều kiện.");
            else if(!consumeFragment(p))
                message(p,"§cCần 1 Mảnh Dị Năng.");
            else{
                p.addTag(WAIVER+kind.id+"."+which);
                message(p,"§aĐã xóa điều kiện "+(which+1)+" của "+kind.title+".");
            }
            sendState(p);return;
        }
        if(action.startsWith("replace:")){
            PowerKind candidate=pending(p),replaced=PowerKind.byId(action.substring(8));
            if(candidate!=null&&!candidate.isGene()&&replaced!=null
                    &&hasNormal(p,replaced)&&active(p)==null){
                p.removeTag(OWNED+replaced.id);
                p.addTag(OWNED+candidate.id);
                setOne(p,PENDING,"");
                message(p,"§aĐổi "+replaced.title+" → "+candidate.title+" (3/3).");
            }
            sendState(p);return;
        }
        switch(action){
            case "info" -> {}
            case "activate" -> PowerEngine.activateGene(p);
            case "keep" -> {
                PowerKind next=pending(p);
                if(next!=null){
                    setOne(p,PENDING,"");
                    if(next.isGene())give(p,ModItems.geneItem(next));
                    message(p,"§aĐã giữ bộ năng lực hiện tại.");
                }
            }
            case "replace" -> {
                PowerKind next=pending(p);
                if(next!=null){
                    if(next.isGene()){
                        for(PowerKind normal:ownedNormals(p)){
                            p.removeTag(OWNED+normal.id);
                            give(p,ModItems.CORE);
                        }
                        PowerKind previous=active(p);
                        setOne(p,GENE,next.id);
                        if(previous!=null)give(p,ModItems.geneItem(previous));
                        setOne(p,PENDING,"");
                        message(p,"§aĐã lắp "+next.title+"; bộ dị năng cũ được hoàn trả bằng Lõi.");
                    }else if(active(p)!=null){
                        PowerKind previous=active(p);
                        setOne(p,GENE,"");
                        give(p,ModItems.geneItem(previous));
                        p.addTag(OWNED+next.id);
                        setOne(p,PENDING,"");
                        message(p,"§aĐổi Gen sang "+next.title+"; Gen trả vào túi đồ.");
                    }
                }
            }
            default -> {}
        }
        sendState(p);
    }

    public static void sendState(ServerPlayer p){
        PowerKind gene=active(p),next=pending(p);
        StringBuilder owned=new StringBuilder(),removed=new StringBuilder();
        for(PowerKind kind:ownedNormals(p)){
            if(owned.length()>0)owned.append(",");
            owned.append(kind.id);
            if(removed.length()>0)removed.append(",");
            removed.append(kind.id).append(":").append(waivedCondition(p,kind));
        }
        String data=(gene==null?"":gene.id)+"|"
                +(next==null?"":next.id)+"|"+fragments(p)+"|"
                +owned+"|"+removed+"|"
                +PowerEngine.vowDescription(p)+"|"
                +(gene==null?0:PowerEngine.remainingSeconds(p,gene));
        ServerPlayNetworking.send(p,new PowerStatePayload(data));
    }
}
