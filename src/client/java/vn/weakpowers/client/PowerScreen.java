package vn.weakpowers.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.weakpowers.PowerKind;

/**
 * Compact, resolution-aware menu. Text panels and controls never share Y space.
 * Browse unlimited collected normal abilities; compare only GEN swaps.
 */
public final class PowerScreen extends Screen {
    private static String geneId="",pendingId="",vow="";
    private static int fragments=0;
    private static long cooldown=0;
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
            int count=Integer.parseInt(fields[2]);
            long sec=Long.parseLong(fields[6]);
            geneId=fields[0];pendingId=fields[1];
            fragments=count;cooldown=sec;vow=fields[5];
            normals.clear();waived.clear();
            for(String id:fields[3].split(",")){
                PowerKind kind=PowerKind.byId(id);
                if(kind!=null&&!kind.isGene())normals.add(kind);
            }
            for(String pair:fields[4].split(",")){
                String[] entry=pair.split(":");
                if(entry.length==2)waived.put(entry[0],Integer.parseInt(entry[1]));
            }
            if(index>=normals.size())index=Math.max(0,normals.size()-1);
        }catch(NumberFormatException ignored){}
    }
    public void refreshFromServer(){rebuildWidgets();}
    private PowerKind selected(){
        return normals.isEmpty()?null:normals.get(Math.min(index,normals.size()-1));
    }
    private int panelHeight(){return Math.max(77,Math.min(148,height-134));}
    private int controlsY(){return 30+panelHeight()+8;}
    private int columnWidth(){return Math.max(98,Math.min(176,(width-28)/2));}

    @Override protected void init(){
        int cy=controlsY(),cx=width/2,w=columnWidth();
        PowerKind old=PowerKind.byId(geneId), next=PowerKind.byId(pendingId);
        if(next!=null){
            addRenderableWidget(Button.builder(Component.literal("GIỮ GEN CŨ"),
                    b->WeakPowersClient.sendAction("keep"))
                    .bounds(cx-w-4,cy,w,20).build());
            addRenderableWidget(Button.builder(Component.literal("THAY GEN MỚI"),
                    b->WeakPowersClient.sendAction("replace"))
                    .bounds(cx+4,cy,w,20).build());
            addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                    b->onClose()).bounds(cx-54,cy+24,108,20).build());
        }else{
            addRenderableWidget(Button.builder(Component.literal("◀ DỊ NĂNG"),
                    b->{if(!normals.isEmpty()){index=(index+normals.size()-1)%normals.size();rebuildWidgets();}})
                    .bounds(cx-w-4,cy,w,20).build());
            addRenderableWidget(Button.builder(Component.literal("DỊ NĂNG ▶"),
                    b->{if(!normals.isEmpty()){index=(index+1)%normals.size();rebuildWidgets();}})
                    .bounds(cx+4,cy,w,20).build());

            PowerKind current=selected();
            if(current!=null&&waived.getOrDefault(current.id,-1)==-1&&fragments>0){
                addRenderableWidget(Button.builder(Component.literal("XÓA ĐK 1"),
                        b->WeakPowersClient.sendAction("waive0:"+current.id))
                        .bounds(cx-w-4,cy+24,w,20).build());
                addRenderableWidget(Button.builder(Component.literal("XÓA ĐK 2"),
                        b->WeakPowersClient.sendAction("waive1:"+current.id))
                        .bounds(cx+4,cy+24,w,20).build());
                if(current.hasThirdCondition()){
                    addRenderableWidget(Button.builder(Component.literal("XÓA ĐK 3"),
                            b->WeakPowersClient.sendAction("waive2:"+current.id))
                            .bounds(cx-w-4,cy+48,w,20).build());
                }
            }
            addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                    b->onClose()).bounds(cx+4,cy+48,w,20).build());
        }
    }

    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        // No second blur pass; draw the panels BEFORE buttons.
        g.fill(0,0,width,height,0xAD000000);
        g.drawCenteredString(font,title,width/2,10,0xFFFFD775);
        int w=columnWidth(),px=width/2-w-4,py=30,h=panelHeight();
        PowerKind old=PowerKind.byId(geneId),next=PowerKind.byId(pendingId);
        if(next!=null){
            panel(g,px,py,w,h,"GEN HIỆN TẠI",old,-1,0xFF82D1F5);
            panel(g,width/2+4,py,w,h,"GEN MỚI",next,-1,0xFFFFCD79);
        }else{
            PowerKind selected=selected();
            panel(g,px,py,w,h,"DỊ NĂNG "+(normals.isEmpty()?0:index+1)+"/"+normals.size(),
                    selected,selected==null?-1:waived.getOrDefault(selected.id,-1),0xFF82D1F5);
            panel(g,width/2+4,py,w,h,"GEN DUY NHẤT",old,-1,0xFFFFCD79);
        }
        // Buttons occupy a dedicated band below the panels; never overdraw them.
        super.render(g,mx,my,delta);
        int footerY=Math.min(height-12,controlsY()+72);
        if(next==null && footerY>controlsY()+67){
            String status="Mảnh: "+fragments+"   |   Khế ước: "+vow;
            g.drawCenteredString(font,Component.literal(status),width/2,footerY,0xFFDBD3EF);
        }
    }

    private void panel(GuiGraphics g,int x,int y,int w,int h,String caption,
                       PowerKind power,int removed,int tint){
        g.fill(x,y,x+w,y+h,0xEB192235);
        g.fill(x,y,x+w,y+2,tint);
        line(g,x+6,y+7,caption,tint);
        int bottom=y+h-17;
        g.enableScissor(x+4,y+23,x+w-4,bottom);
        int yy=y+26;
        if(power==null){
            yy+=wrap(g,"Chưa có năng lực thuộc nhóm này.",x+6,yy,w-12,0xFFCDCFD8);
        }else{
            yy+=wrap(g,power.title,x+6,yy,w-12,0xFFFFD885);
            yy+=3;
            yy+=wrap(g,power.effect,x+6,yy,w-12,0xFFCAE3F7);
            yy+=5;
            if(power.isGene()){
                yy+=wrap(g,"Ổn định - dùng phím G, không cần điều kiện.",x+6,yy,w-12,0xFFB5ECAA);
            }else{
                yy+=wrap(g,"1. "+power.conditionA+(removed==0?" [ĐÃ XÓA]":""),x+6,yy,w-12,
                        removed==0?0xFF9CEDAA:0xFFEBEBEB);
                yy+=wrap(g,"2. "+power.conditionB+(removed==1?" [ĐÃ XÓA]":""),x+6,yy,w-12,
                        removed==1?0xFF9CEDAA:0xFFEBEBEB);
                if(power.hasThirdCondition()){
                    yy+=wrap(g,"3. "+power.conditionC+(removed==2?" [ĐÃ XÓA]":""),x+6,yy,w-12,
                            removed==2?0xFF9CEDAA:0xFFEBEBEB);
                }
            }
        }
        g.disableScissor();
        if(power!=null){
            String text=power.cooldownSeconds==0?"Không hồi chiêu":
                    "Hồi chiêu: "+power.cooldownSeconds+"s";
            line(g,x+6,y+h-14,text,0xFFF7C997);
        }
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
    private void line(GuiGraphics g,int x,int y,String s,int color){
        g.drawString(font,Component.literal(s),x,y,color,false);
    }
    @Override public void onClose(){minecraft.setScreen(null);}
    @Override public boolean isPauseScreen(){return false;}
}
