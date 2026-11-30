package vn.weakpowers.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.weakpowers.ClientPowerCache;
import vn.weakpowers.PowerKind;

/**
 * Three-slot power inventory; a pending fourth roll may replace ANY chosen slot.
 * Crafted Genes and normal powers are exclusive; every choice is server validated.
 */
public final class PowerScreen extends Screen {
    private static String geneId="",pendingId="",vow="Không";
    private static int fragments=0;
    private static long geneCooldown=0;
    private static final List<PowerKind> normals=new ArrayList<>();
    private static final Map<String,Integer> waived=new HashMap<>();
    private static int index=0;

    public PowerScreen(){
        super(Component.literal("SIÊU NĂNG LỰC SIÊU YẾU"));
    }
    public static void receive(String raw){
        String[] fields=raw.split("\\|",-1);
        if(fields.length!=7)return;
        try{
            int receivedFragments=Integer.parseInt(fields[2]);
            long receivedCooldown=Long.parseLong(fields[6]);
            geneId=fields[0]; pendingId=fields[1];
            fragments=receivedFragments;geneCooldown=receivedCooldown;vow=fields[5];
            normals.clear();waived.clear();
            for(String id:fields[3].split(",")){
                PowerKind kind=PowerKind.byId(id);
                if(kind!=null&&!kind.isGene())normals.add(kind);
            }
            for(String pair:fields[4].split(",")){
                String[] values=pair.split(":");
                if(values.length==2)waived.put(values[0],Integer.parseInt(values[1]));
            }
            ClientPowerCache.update(fields[3]);
            if(index>=normals.size())index=Math.max(0,normals.size()-1);
        }catch(NumberFormatException ignored){}
    }
    public void refreshFromServer(){rebuildWidgets();}
    private PowerKind chosen(){
        return normals.isEmpty()?null:normals.get(Math.min(index,normals.size()-1));
    }
    private PowerKind gene(){return PowerKind.byId(geneId);}
    private PowerKind pending(){return PowerKind.byId(pendingId);}
    private int panelHeight(){return Math.max(72,Math.min(152,height-146));}
    private int controlsY(){return 30+panelHeight()+8;}
    private int columnWidth(){return Math.max(92,Math.min(176,(width-28)/2));}
    private void move(int delta){
        if(normals.isEmpty())return;
        index=(index+normals.size()+delta)%normals.size();
        rebuildWidgets();
    }
    private void addClose(int x,int y){
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                b->onClose()).bounds(x-49,y,98,20).build());
    }
    private void addNavigator(int x,int y,int w){
        addRenderableWidget(Button.builder(Component.literal("◀ Ô TRƯỚC"),
                b->move(-1)).bounds(x-w-4,y,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Ô SAU ▶"),
                b->move(1)).bounds(x+4,y,w,20).build());
    }

    @Override protected void init(){
        int x=width/2,y=controlsY(),w=columnWidth();
        PowerKind candidate=pending();
        if(candidate!=null){
            if(!candidate.isGene()&&gene()==null&&normals.size()>=3){
                addNavigator(x,y,w);
                PowerKind target=chosen();
                addRenderableWidget(Button.builder(Component.literal("THAY Ô NÀY"),
                        b->{if(target!=null)WeakPowersClient.sendAction("replace:"+target.id);})
                        .bounds(x-w-4,y+24,w,20).build());
                addRenderableWidget(Button.builder(Component.literal("GIỮ 3 DỊ NĂNG"),
                        b->WeakPowersClient.sendAction("keep"))
                        .bounds(x+4,y+24,w,20).build());
                addClose(x,y+48);
            }else{
                String label=candidate.isGene()?"LẮP GEN MỚI":"ĐỔI SANG DỊ NĂNG";
                addRenderableWidget(Button.builder(Component.literal("GIỮ HIỆN TẠI"),
                        b->WeakPowersClient.sendAction("keep"))
                        .bounds(x-w-4,y,w,20).build());
                addRenderableWidget(Button.builder(Component.literal(label),
                        b->WeakPowersClient.sendAction("replace"))
                        .bounds(x+4,y,w,20).build());
                addClose(x,y+24);
            }
            return;
        }
        addNavigator(x,y,w);
        PowerKind current=chosen();
        if(current!=null&&!current.isPassive()
                &&waived.getOrDefault(current.id,-1)==-1&&fragments>0){
            addRenderableWidget(Button.builder(Component.literal("XÓA ĐK 1"),
                    b->WeakPowersClient.sendAction("waive0:"+current.id))
                    .bounds(x-w-4,y+24,w,20).build());
            addRenderableWidget(Button.builder(Component.literal("XÓA ĐK 2"),
                    b->WeakPowersClient.sendAction("waive1:"+current.id))
                    .bounds(x+4,y+24,w,20).build());
            if(current.hasThirdCondition()){
                addRenderableWidget(Button.builder(Component.literal("XÓA ĐK 3"),
                        b->WeakPowersClient.sendAction("waive2:"+current.id))
                        .bounds(x-w-4,y+48,w,20).build());
            }
        }
        addClose(x,y+48);
    }

    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        // Minecraft 1.21.11: do not invoke renderBackground() twice.
        g.fill(0,0,width,height,0xAF000000);
        g.drawCenteredString(font,title,width/2,10,0xFFFFD775);
        int w=columnWidth(),left=width/2-w-4,py=30,h=panelHeight();
        PowerKind candidate=pending(),gen=gene();
        if(candidate!=null){
            if(candidate.isGene()){
                panel(g,left,py,w,h,gen==null?"DỊ NĂNG HIỆN CÓ":"GEN HIỆN TẠI",
                        gen==null?chosen():gen,gen==null?waived.getOrDefault(chosen()==null?"":chosen().id,-1):-1,
                        0xFF82D1F5);
                panel(g,width/2+4,py,w,h,"GEN ĐANG CHỜ",candidate,-1,0xFFFFCD79);
            }else{
                PowerKind old=gen==null?chosen():gen;
                panel(g,left,py,w,h,gen==null?"Ô SẼ THAY":"GEN HIỆN TẠI",old,
                        old==null?-1:waived.getOrDefault(old.id,-1),0xFF82D1F5);
                panel(g,width/2+4,py,w,h,"DỊ NĂNG MỚI",candidate,-1,0xFFFFCD79);
            }
        }else{
            PowerKind current=chosen();
            panel(g,left,py,w,h,"DỊ NĂNG "+(normals.isEmpty()?0:index+1)+"/"+normals.size(),
                    current,current==null?-1:waived.getOrDefault(current.id,-1),0xFF82D1F5);
            panel(g,width/2+4,py,w,h,"GEN (TỐI ĐA 1)",gen,-1,0xFFFFCD79);
        }
        // Render actual buttons AFTER the panels and outside their bounds.
        super.render(g,mx,my,delta);
        int footY=Math.min(height-11,controlsY()+73);
        if(footY>controlsY()+66){
            String label="Dị năng: "+normals.size()+"/3 | Mảnh: "+fragments+" | Khế ước: "+vow;
            if(candidate!=null&&candidate.isGene()&&!normals.isEmpty())
                label="LẮP GEN: xóa dị năng thường, hoàn trả Lõi Dị Năng.";
            g.drawCenteredString(font,Component.literal(label),width/2,footY,0xFFE1D3EF);
        }
    }

    private void panel(GuiGraphics g,int x,int y,int w,int h,String caption,
                       PowerKind power,int removed,int tint){
        g.fill(x,y,x+w,y+h,0xEC1B2638);
        g.fill(x,y,x+w,y+2,tint);
        line(g,x+6,y+7,caption,tint);
        g.enableScissor(x+4,y+23,x+w-4,y+h-17);
        int yy=y+26;
        if(power==null){
            yy+=wrap(g,"Chưa trang bị. Gen và dị năng không thể dùng đồng thời.",
                    x+6,yy,w-12,0xFFBEC1C8);
        }else{
            yy+=wrap(g,power.title,x+6,yy,w-12,0xFFFFD887);
            yy+=4;
            yy+=wrap(g,power.effect,x+6,yy,w-12,0xFFC6E6F8);
            yy+=5;
            if(power.isGene()){
                yy+=wrap(g,"Không điều kiện; phím G thi triển.",x+6,yy,w-12,0xFFA8E9AD);
            }else if(power.isPassive()){
                yy+=wrap(g,"NỘI TẠI: luôn hoạt động, không cần điều kiện.",
                        x+6,yy,w-12,0xFFA8E9AD);
            }else{
                yy+=wrap(g,"1. "+power.conditionA+(removed==0?" [ĐÃ XÓA]":""),
                        x+6,yy,w-12,removed==0?0xFFA8E9AD:0xFFE7E7E7);
                yy+=wrap(g,"2. "+power.conditionB+(removed==1?" [ĐÃ XÓA]":""),
                        x+6,yy,w-12,removed==1?0xFFA8E9AD:0xFFE7E7E7);
                if(power.hasThirdCondition()){
                    yy+=wrap(g,"3. "+power.conditionC+(removed==2?" [ĐÃ XÓA]":""),
                            x+6,yy,w-12,removed==2?0xFFA8E9AD:0xFFE7E7E7);
                }
            }
        }
        g.disableScissor();
        if(power!=null)
            line(g,x+6,y+h-14,power.cooldownSeconds==0?"KHÔNG HỒI CHIÊU":
                    "Hồi chiêu: "+power.cooldownSeconds+"s",0xFFF4CC99);
    }

    private int wrap(GuiGraphics g,String text,int x,int y,int max,int color){
        StringBuilder line=new StringBuilder();int rows=0;
        for(String word:text.split(" ")){
            String next=line.length()==0?word:line+" "+word;
            if(line.length()>0&&font.width(next)>max){
                line(g,x,y+rows*11,line.toString(),color);
                rows++;line=new StringBuilder(word);
            }else line=new StringBuilder(next);
        }
        if(line.length()>0){line(g,x,y+rows*11,line.toString(),color);rows++;}
        return rows*11;
    }
    private void line(GuiGraphics g,int x,int y,String content,int color){
        g.drawString(font,Component.literal(content),x,y,color,false);
    }
    @Override public void onClose(){minecraft.setScreen(null);}
    @Override public boolean isPauseScreen(){return false;}
}
