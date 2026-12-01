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
 * Three specialty talents. On a fourth roll choose precisely which slot
 * gets replaced, or keep all three and recover the consumed core.
 */
public final class PowerScreen extends Screen {
    private static String pendingId="";
    private static final List<PowerKind> owned=new ArrayList<>();
    private static int selectedIndex=0;
    public PowerScreen(){super(Component.literal("SIÊU NĂNG LỰC SIÊU YẾU"));}

    public static void receive(String raw){
        String[] parts=raw.split("\\|",-1);
        if(parts.length!=2)return;
        pendingId=parts[0];owned.clear();
        for(String id:parts[1].split(",")){
            PowerKind power=PowerKind.byId(id);
            if(power!=null)owned.add(power);
        }
        ClientPowerCache.update(parts[1]);
        if(selectedIndex>=owned.size())selectedIndex=Math.max(0,owned.size()-1);
    }
    public void refreshFromServer(){rebuildWidgets();}
    private PowerKind current(){
        return owned.isEmpty()?null:owned.get(Math.min(selectedIndex,owned.size()-1));
    }
    private PowerKind pending(){return PowerKind.byId(pendingId);}
    private int panelWidth(){return Math.max(100,Math.min(176,(width-28)/2));}
    private int panelHeight(){return Math.max(80,Math.min(146,height-145));}
    private int buttonsY(){return 30+panelHeight()+8;}
    private void choose(int delta){
        if(owned.isEmpty())return;
        selectedIndex=(selectedIndex+owned.size()+delta)%owned.size();
        rebuildWidgets();
    }
    @Override protected void init(){
        int cx=width/2,w=panelWidth(),y=buttonsY();
        addRenderableWidget(Button.builder(Component.literal("◀ Ô TRƯỚC"),
                b->choose(-1)).bounds(cx-w-4,y,w,20).build());
        addRenderableWidget(Button.builder(Component.literal("Ô TIẾP ▶"),
                b->choose(1)).bounds(cx+4,y,w,20).build());
        if(pending()!=null){
            PowerKind replaced=current();
            addRenderableWidget(Button.builder(Component.literal("THAY Ô NÀY"),
                    b->{if(replaced!=null)WeakPowersClient.sendAction("replace:"+replaced.id);})
                    .bounds(cx-w-4,y+24,w,20).build());
            addRenderableWidget(Button.builder(Component.literal("GIỮ + HOÀN LÕI"),
                    b->WeakPowersClient.sendAction("keep"))
                    .bounds(cx+4,y+24,w,20).build());
        }else{
            Button capacity=Button.builder(Component.literal("ĐÃ SỞ HỮU: "+owned.size()+"/3"),
                    b->{}).bounds(cx-w-4,y+24,w*2+8,20).build();
            capacity.active=false;addRenderableWidget(capacity);
        }
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                b->onClose()).bounds(cx-55,y+48,110,20).build());
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        g.fill(0,0,width,height,0xB0000000);
        g.drawCenteredString(font,title,width/2,10,0xFFFFD57A);
        int w=panelWidth(),y=30,h=panelHeight();
        drawPanel(g,width/2-w-4,y,w,h,
                "DỊ NĂNG "+(owned.isEmpty()?0:selectedIndex+1)+"/"+owned.size(),
                current(),0xFF83D5FF);
        if(pending()!=null)
            drawPanel(g,width/2+4,y,w,h,"DỊ NĂNG VỪA ROLL",
                    pending(),0xFFFBD27E);
        else drawCollection(g,width/2+4,y,w,h);
        super.render(g,mouseX,mouseY,delta);
        int footerY=Math.min(height-10,buttonsY()+76);
        if(footerY>buttonsY()+70){
            g.drawCenteredString(font,Component.literal(
                    pending()==null?"Nội tại đặc thù • Khế ước là nguồn buff duy nhất."
                            :"Nếu giữ, được hoàn lại 1 Lõi Dị Năng."),
                    width/2,footerY,0xFFE3DEF1);
        }
    }
    private void drawCollection(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x,y,x+w,y+h,0xEC192337);
        g.fill(x,y,x+w,y+2,0xFFFBD27E);
        line(g,x+7,y+8,"BỘ SƯU TẬP 3 Ô",0xFFFFD57A);
        g.enableScissor(x+5,y+24,x+w-5,y+h-5);
        for(int i=0;i<3;i++){
            String value=i<owned.size()?(i+1)+". "+owned.get(i).title:(i+1)+". [Ô TRỐNG]";
            wrap(g,value,x+7,y+30+i*32,w-14,i==selectedIndex?0xFFA6ECAF:0xFFE4E4E4);
        }
        g.disableScissor();
    }
    private void drawPanel(GuiGraphics g,int x,int y,int w,int h,String title,
                           PowerKind kind,int tint){
        g.fill(x,y,x+w,y+h,0xEC192337);
        g.fill(x,y,x+w,y+2,tint);
        line(g,x+7,y+8,title,tint);
        g.enableScissor(x+5,y+24,x+w-5,y+h-5);
        if(kind==null)wrap(g,"Chưa có dị năng. Dùng Lõi để gacha.",
                x+7,y+30,w-14,0xFFD0D5E1);
        else{
            int yy=y+30;
            yy+=wrap(g,kind.title,x+7,yy,w-14,0xFFFFD989);
            yy+=8;
            yy+=wrap(g,kind.effect,x+7,yy,w-14,0xFFCAE6F9);
            yy+=9;
            wrap(g,"NỘI TẠI • không cấp buff hoặc dùng phím kích hoạt.",
                    x+7,yy,w-14,0xFFACF0BC);
        }
        g.disableScissor();
    }
    private int wrap(GuiGraphics g,String s,int x,int y,int max,int color){
        StringBuilder line=new StringBuilder();int rows=0;
        for(String word:s.split(" ")){
            String trial=line.length()==0?word:line+" "+word;
            if(line.length()>0&&font.width(trial)>max){
                line(g,x,y+rows*11,line.toString(),color);
                rows++;line=new StringBuilder(word);
            }else line=new StringBuilder(trial);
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
