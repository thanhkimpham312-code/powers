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
 * Persisted in vanilla scoreboard tags:
 *   all collected normal powers run independently,
 *   exactly one engineered gene occupies the gene slot,
 *   each normal power permanently allows one condition waiver.
 */
public final class PowerState {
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
        PowerKind gene=PowerKind.byId(value(p,PENDING));
        return gene!=null&&gene.isGene()?gene:null;
    }
    public static boolean hasNormal(ServerPlayer p,PowerKind power){
        return power!=null&&!power.isGene()&&p.getTags().contains(OWNED+power.id);
    }
    public static List<PowerKind> ownedNormals(ServerPlayer p){
        List<PowerKind> found=new ArrayList<>();
        for(PowerKind kind:PowerKind.GACHA_POOL)if(hasNormal(p,kind))found.add(kind);
        return found;
    }
    public static boolean hasAnyPower(ServerPlayer p){
        return active(p)!=null||!ownedNormals(p).isEmpty();
    }
    public static int waivedCondition(ServerPlayer p,PowerKind kind){
        if(kind==null||kind.isGene())return -1;
        String old=value(p,WAIVER+kind.id+".");
        return "0".equals(old)?0:"1".equals(old)?1:"2".equals(old)?2:-1;
    }
    private static int fragments(ServerPlayer p){
        int amount=0;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack stack=p.getInventory().getItem(i);
            if(stack.is(ModItems.FRAGMENT))amount+=stack.getCount();
        }
        return amount;
    }
    private static boolean consumeFragment(ServerPlayer p){
        if(fragments(p)==0)return false;
        if(p.getAbilities().instabuild)return true;
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            ItemStack stack=p.getInventory().getItem(i);
            if(stack.is(ModItems.FRAGMENT)){stack.shrink(1);return true;}
        }
        return false;
    }
    private static void refund(ServerPlayer p,Item item){
        if(item==null||p.getAbilities().instabuild)return;
        ItemStack stack=new ItemStack(item);
        if(!p.getInventory().add(stack))p.drop(stack,false);
    }

    public static boolean gacha(ServerPlayer p){
        PowerKind[] pool=PowerKind.GACHA_POOL;
        PowerKind kind=pool[p.getRandom().nextInt(pool.length)];
        if(hasNormal(p,kind)){
            ItemStack shard=new ItemStack(ModItems.FRAGMENT);
            if(!p.getInventory().add(shard))p.drop(shard,false);
            message(p,"§6Gacha trùng "+kind.title+": nhận 1 Mảnh Dị Năng.");
        }else{
            p.addTag(OWNED+kind.id);
            message(p,"§aĐã sưu tầm "+kind.title+"! Dị năng sẽ tự kích hoạt khi đủ điều kiện.");
        }
        return true;
    }

    public static boolean installGene(ServerPlayer p,PowerKind gene){
        if(gene==null||!gene.isGene())return false;
        if(pending(p)!=null){message(p,"§eHãy quyết định Gen đang chờ trước.");return false;}
        if(active(p)==gene){message(p,"§eGen này đang được trang bị.");return false;}
        if(active(p)==null){
            setOne(p,GENE,gene.id);
            message(p,"§aĐã trang bị "+gene.title+". Nhấn G để dùng.");
        }else{
            setOne(p,PENDING,gene.id);
            message(p,"§bGen mới "+gene.title+". Mở menu phím 1 để so sánh và lựa chọn.");
        }
        return true;
    }

    /** Non-destructive upgrade for saved worlds from versions 0.2-0.5. */
    public static void migrateLegacyGene(ServerPlayer p){
        String oldActive=value(p,GENE);
        PowerKind oldKind=PowerKind.byId(oldActive);
        if(oldKind!=null){
            if(oldKind.isGene())setOne(p,GENE,oldKind.id);
            else {p.addTag(OWNED+oldKind.id);setOne(p,GENE,"");}
        }else if(!oldActive.isEmpty())setOne(p,GENE,"");
        String oldPending=value(p,PENDING);
        PowerKind oldCandidate=PowerKind.byId(oldPending);
        if(oldCandidate!=null){
            if(oldCandidate.isGene())setOne(p,PENDING,oldCandidate.id);
            else {p.addTag(OWNED+oldCandidate.id);setOne(p,PENDING,"");}
        }else if(!oldPending.isEmpty())setOne(p,PENDING,"");
        if(p.getTags().contains(LEGACY_GENE)){
            p.removeTag(LEGACY_GENE);
            if(active(p)==null)setOne(p,GENE,PowerKind.GENE_GRAVITY.id);
            else refund(p,ModItems.GENE_GRAVITY);
        }
        // Genes formerly stored as OWNED are not independently stackable.
        for(String tag:new ArrayList<>(p.getTags()))if(tag.startsWith(OWNED)){
            PowerKind kind=PowerKind.byId(tag.substring(OWNED.length()));
            if(kind!=null&&kind.isGene())p.removeTag(tag);
        }
    }

    /** Binding Vows target the NEXT successful technique (normal OR gene). */
    public static boolean useContract(ServerPlayer p,String key){
        PactKind pact=PactKind.byKey(key);
        if(pact==null)return false;
        if(!hasAnyPower(p)){
            message(p,"§cCần có ít nhất một dị năng hoặc Gen để lập khế ước.");
            return false;
        }
        if(!PowerEngine.canSign(p)){
            message(p,"§eĐã có ràng buộc đang chờ, không được chồng khế ước.");
            return false;
        }
        return PowerEngine.sign(p,pact);
    }
    public static void handleAction(ServerPlayer p,String action){
        if(action==null||action.length()>64)return;
        if(action.startsWith("waive")&&action.contains(":")){
            String[] v=action.split(":",2);
            int which;
            try{which=Integer.parseInt(v[0].substring(5));}
            catch(NumberFormatException e){sendState(p);return;}
            PowerKind kind=PowerKind.byId(v[1]);
            if(kind==null||kind.isGene()||!hasNormal(p,kind)){
                message(p,"§cBạn chưa sở hữu dị năng đó.");
            }else if(which<0||which>2||(which==2&&!kind.hasThirdCondition())){
                message(p,"§cĐiều kiện không hợp lệ.");
            }else if(waivedCondition(p,kind)!=-1){
                message(p,"§eMỗi dị năng chỉ xóa được một điều kiện.");
            }else if(!consumeFragment(p)){
                message(p,"§cBạn cần 1 Mảnh Dị Năng.");
            }else{
                p.addTag(WAIVER+kind.id+"."+which);
                message(p,"§aĐã xóa điều kiện "+(which+1)+" của "+kind.title+".");
            }
            sendState(p);
            return;
        }
        switch(action){
            case "info" -> {}
            case "activate" -> PowerEngine.activateGene(p);
            case "keep" -> {
                PowerKind candidate=pending(p);
                if(candidate!=null){
                    setOne(p,PENDING,"");
                    refund(p,ModItems.geneItem(candidate));
                    message(p,"§aGiữ Gen hiện tại; đã hoàn trả vật phẩm Gen mới.");
                }
            }
            case "replace" -> {
                PowerKind candidate=pending(p);
                if(candidate!=null){
                    PowerKind old=active(p);
                    setOne(p,GENE,candidate.id);
                    setOne(p,PENDING,"");
                    if(old!=null)refund(p,ModItems.geneItem(old));
                    message(p,"§aĐã lắp "+candidate.title+". Gen cũ được trả vào túi đồ.");
                }
            }
            default -> {}
        }
        sendState(p);
    }
    public static void sendState(ServerPlayer p){
        PowerKind gene=active(p), next=pending(p);
        StringBuilder owned=new StringBuilder(),waivers=new StringBuilder();
        for(PowerKind kind:ownedNormals(p)){
            if(owned.length()>0)owned.append(",");
            owned.append(kind.id);
            if(waivers.length()>0)waivers.append(",");
            waivers.append(kind.id).append(":").append(waivedCondition(p,kind));
        }
        String payload=(gene==null?"":gene.id)+"|"
                +(next==null?"":next.id)+"|"+fragments(p)+"|"
                +owned+"|"+waivers+"|"
                +PowerEngine.vowDescription(p)+"|"
                +(gene==null?0:PowerEngine.remainingSeconds(p,gene));
        ServerPlayNetworking.send(p,new PowerStatePayload(payload));
    }
}
