package vn.weakpowers.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.weakpowers.ClientPowerCache;
import vn.weakpowers.PowerKind;

/**
 * Three passive-ability slots. On a fourth distinct roll, browse any existing
 * slot on the left and compare the pending roll on the right before replacing.
 */
public final class PowerScreen extends Screen {
    private static String pendingId="";
    private static int fragments=0;
    private static boolean pendingFromShards=false;
    private static final List<PowerKind> owned=new ArrayList<>();
    private static int selectedIndex=0;

    public PowerScreen(){
        super(Component.literal("SIÊU NĂNG LỰC SIÊU YẾU"));
    }
    public static void receive(String raw){
        String[] data=raw.split("\\|",-1);
        if(data.length!=4)return;
        try{
            int amount=Integer.parseInt(data[1]);
            pendingId=data[0];
            fragments=amount;
            pendingFromShards="1".equals(data[3]);
            owned.clear();
            for(String id:data[2].split(",")){
                PowerKind power=PowerKind.byId(id);
                if(power!=null)owned.add(power);
            }
            ClientPowerCache.update(data[2]);
            if(selectedIndex>=owned.size())selectedIndex=Math.max(0,owned.size()-1);
        }catch(NumberFormatException ignored){}
    }

    public void refreshFromServer(){rebuildWidgets();}
    private PowerKind selected(){
        return owned.isEmpty()?null:owned.get(Math.min(selectedIndex,owned.size()-1));
    }
    private PowerKind pending(){return PowerKind.byId(pendingId);}
    private int widthPerPanel(){return Math.max(95,Math.min(176,(width-28)/2));}
    private int panelHeight(){return Math.max(80,Math.min(146,height-145));}
    private int buttonsY(){return 30+panelHeight()+8;}
    private void changeSlot(int delta){
        if(owned.isEmpty())return;
        selectedIndex=(selectedIndex+owned.size()+delta)%owned.size();
        rebuildWidgets();
    }
    private void navButton(int center,int y,int w){
        addRenderableWidget(Button.builder(Component.literal("◀ Ô TRƯỚC"),
                b->changeSlot(-1)).bounds(center-w-4,y,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Ô TIẾP ▶"),
                b->changeSlot(1)).bounds(center+4,y,w,20).build());
    }
    private void closeButton(int center,int y){
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                b->onClose()).bounds(center-55,y,110,20).build());
    }
    @Override protected void init(){
        int center=width/2,y=buttonsY(),w=widthPerPanel();
        navButton(center,y,w);
        PowerKind candidate=pending();
        if(candidate!=null){
            PowerKind replaced=selected();
            addRenderableWidget(Button.builder(Component.literal("THAY Ô NÀY"),
                    b->{if(replaced!=null)WeakPowersClient.sendAction("replace:"+replaced.id);})
                    .bounds(center-w-4,y+24,w,20).build());
            addRenderableWidget(Button.builder(Component.literal("GIỮ + HOÀN PHÍ"),
                    b->WeakPowersClient.sendAction("keep"))
                    .bounds(center+4,y+24,w,20).build());
        }else{
            Button reroll=Button.builder(Component.literal("GACHA: 3 MẢNH"),
                    b->WeakPowersClient.sendAction("reroll"))
                    .bounds(center-w-4,y+24,w,20).build();
            reroll.active=fragments>=3;
            addRenderableWidget(reroll);
            Button count=Button.builder(Component.literal("ĐÃ SỞ HỮU: "+owned.size()+"/3"),
                    b->{}).bounds(center+4,y+24,w,20).build();
            count.active=false;
            addRenderableWidget(count);
        }
        closeButton(center,y+48);
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        g.fill(0,0,width,height,0xB0000000);
        g.drawCenteredString(font,title,width/2,10,0xFFFFD57A);
        int w=widthPerPanel(),y=30,h=panelHeight(),left=width/2-w-4;
        PowerKind current=selected(),next=pending();
        drawPanel(g,left,y,w,h,"Ô "+(owned.isEmpty()?0:selectedIndex+1)+"/"+owned.size(),
                current,0xFF83D5FF);
        if(next!=null){
            drawPanel(g,width/2+4,y,w,h,"DỊ NĂNG VỪA ROLL",next,0xFFFBD27E);
        }else{
            drawCollection(g,width/2+4,y,w,h);
        }
        // Buttons in their own region BELOW both panels.
        super.render(g,mouseX,mouseY,delta);
        int footerY=Math.min(height-10,buttonsY()+76);
        if(footerY>buttonsY()+70){
            String footer=next==null
                    ? "3 mảnh = 1 lần gacha mới. Mảnh chỉ nhận khi roll trùng."
                    : "Nếu giữ: hoàn "+(pendingFromShards?"3 mảnh":"1 Lõi Dị Năng")+".";
            g.drawCenteredString(font,Component.literal(footer),width/2,
                    footerY,0xFFDDDBF2);
        }
    }
    private void drawCollection(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x,y,x+w,y+h,0xEC192337);
        g.fill(x,y,x+w,y+2,0xFFFBD27E);
        line(g,x+7,y+8,"BỘ SƯU TẬP 3 Ô",0xFFFFD57A);
        g.enableScissor(x+5,y+24,x+w-5,y+h-5);
        for(int i=0;i<3;i++){
            String text=i<owned.size()
                    ? (i+1)+". "+owned.get(i).title
                    : (i+1)+". [Ô TRỐNG]";
            wrap(g,text,x+7,y+30+i*32,w-14,
                    i==selectedIndex?0xFFA6ECAF:0xFFE4E4E4);
        }
        g.disableScissor();
    }
    private void drawPanel(GuiGraphics g,int x,int y,int w,int h,String header,
                           PowerKind power,int tint){
        g.fill(x,y,x+w,y+h,0xEC192337);
        g.fill(x,y,x+w,y+2,tint);
        line(g,x+7,y+8,header,tint);
        g.enableScissor(x+5,y+24,x+w-5,y+h-5);
        if(power==null){
            wrap(g,"Chưa có dị năng. Hãy dùng Lõi Dị Năng để gacha.",
                    x+7,y+31,w-14,0xFFD5D5D5);
        }else{
            int yy=y+30;
            yy+=wrap(g,power.title,x+7,yy,w-14,0xFFFFD989);
            yy+=8;
            yy+=wrap(g,power.effect,x+7,yy,w-14,0xFFCAE6F9);
            yy+=9;
            wrap(g,"NỘI TẠI • không cần điều kiện hoặc hồi chiêu.",
                    x+7,yy,w-14,0xFFACF0BC);
        }
        g.disableScissor();
    }
    private int wrap(GuiGraphics g,String value,int x,int y,int max,int color){
        StringBuilder line=new StringBuilder();
        int rows=0;
        for(String word:value.split(" ")){
            String trial=line.length()==0?word:line+" "+word;
            if(line.length()>0&&font.width(trial)>max){
                line(g,x,y+rows*11,line.toString(),color);
                rows++;
                line=new StringBuilder(word);
            }else line=new StringBuilder(trial);
        }
        if(line.length()>0){line(g,x,y+rows*11,line.toString(),color);rows++;}
        return rows*11;
    }
    private void line(GuiGraphics g,int x,int y,String value,int color){
        g.drawString(font,Component.literal(value),x,y,color,false);
    }
    @Override public void onClose(){minecraft.setScreen(null);}
    @Override public boolean isPauseScreen(){return false;}
}
