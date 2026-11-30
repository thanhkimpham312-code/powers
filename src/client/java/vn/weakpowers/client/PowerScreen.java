package vn.weakpowers.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.weakpowers.PowerKind;

/** Compare two powers side-by-side before replacing the current one. */
public final class PowerScreen extends Screen {
    private static String current="", pending="", vow="Không";
    private static int waived=-1, newWaived=-1, fragments=0;
    private static long cooldown=0;
    public PowerScreen() {super(Component.literal("SIÊU NĂNG LỰC SIÊU YẾU"));}

    public static void receive(String raw) {
        String[] v=raw.split("\\|",-1);
        if(v.length!=8) return;
        try {
            int w=Integer.parseInt(v[2]), f=Integer.parseInt(v[3]), n=Integer.parseInt(v[6]);
            long c=Long.parseLong(v[5]);
            current=v[0]; pending=v[1]; waived=w; fragments=f;
            cooldown=c; newWaived=n; vow=v[7];
        } catch(NumberFormatException ignored) {}
    }
    public void refreshFromServer(){rebuildWidgets();}

    @Override protected void init(){
        int x=width/2, y=Math.min(height-76,260);
        PowerKind old=PowerKind.byId(current), next=PowerKind.byId(pending);
        if(next!=null){
            addRenderableWidget(Button.builder(Component.literal("GIỮ DỊ NĂNG HIỆN TẠI"),
                    b->WeakPowersClient.sendAction("keep"))
                    .bounds(x-160,y,156,20).build());
            addRenderableWidget(Button.builder(Component.literal("THAY BẰNG DỊ NĂNG MỚI"),
                    b->WeakPowersClient.sendAction("replace"))
                    .bounds(x+4,y,156,20).build());
        }else if(old!=null && !old.isGene() && waived==-1){
            addRenderableWidget(Button.builder(Component.literal("XÓA ĐIỀU KIỆN 1 (1 mảnh)"),
                    b->WeakPowersClient.sendAction("waive0"))
                    .bounds(x-160,y,156,20).build());
            addRenderableWidget(Button.builder(Component.literal("XÓA ĐIỀU KIỆN 2 (1 mảnh)"),
                    b->WeakPowersClient.sendAction("waive1"))
                    .bounds(x+4,y,156,20).build());
            if (old.hasThirdCondition()) {
                addRenderableWidget(Button.builder(Component.literal("XÓA ĐIỀU KIỆN 3 (1 mảnh)"),
                        b->WeakPowersClient.sendAction("waive2"))
                        .bounds(x-92,y+24,184,20).build());
            }
        }
        int closeY = old != null && next == null && old.hasThirdCondition() && waived == -1
                ? y + 49 : y + 25;
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                b->onClose()).bounds(x-60,closeY,120,20).build());
    }

    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        // Avoid triggering blur twice on Minecraft 1.21.11.
        g.fill(0,0,width,height,0xAA000000);
        super.render(g,mx,my,dt);
        g.drawCenteredString(font,title,width/2,12,0xFFFFD76A);
        PowerKind old=PowerKind.byId(current), next=PowerKind.byId(pending);
        if(next!=null){
            panel(g,width/2-160,34,156,old,waived,"HIỆN TẠI",0xFF82CDEB);
            panel(g,width/2+4,34,156,next,newWaived,"DỊ NĂNG MỚI",0xFFFFD778);
            g.drawCenteredString(font,"SO SÁNH TRƯỚC KHI THAY",width/2,225,0xFFE1E1F1);
        }else{
            panel(g,width/2-160,34,320,old,waived,"DỊ NĂNG CỦA BẠN",0xFF82CDEB);
            line(g,width/2-152,225,"Mảnh: "+fragments+" | Hồi chiêu: "+cooldown+" giây",0xFFFFD778);
            line(g,width/2-152,239,"Ràng buộc đang chờ: "+vow,0xFFD7BBF9);
        }
    }

    private void panel(GuiGraphics g,int x,int y,int w,PowerKind power,int removed,
                       String label,int color){
        int h=183;
        g.fill(x,y,x+w,y+h,0xD9242B3B);
        g.fill(x,y,x+w,y+2,color);
        line(g,x+8,y+8,label,color);
        if(power==null){
            wrap(g,"Chưa có dị năng. Hãy dùng Lõi Dị Năng.",x+8,y+30,w-16,0xFFFFFFFF);
            return;
        }
        int yy=y+25;
        yy+=wrap(g,power.title,x+8,yy,w-16,0xFFFFDF83);
        yy+=4;
        yy+=wrap(g,power.effect,x+8,yy,w-16,0xFFADDEFA);
        yy+=5;
        if(power.isGene()){
            yy+=wrap(g,"Gen ổn định: không có điều kiện kích hoạt.",x+8,yy,w-16,0xFFA6ECAB);
            yy+=wrap(g,"Nhấn G để thi triển.",x+8,yy,w-16,0xFFA6ECAB);
        }else{
            yy+=wrap(g,"1. "+power.conditionA+(removed==0?" [ĐÃ XÓA]":""),x+8,yy,w-16,
                    removed==0?0xFFA6ECAB:0xFFE4E4E4);
            yy+=wrap(g,"2. "+power.conditionB+(removed==1?" [ĐÃ XÓA]":""),x+8,yy,w-16,
                    removed==1?0xFFA6ECAB:0xFFE4E4E4);
            if(power.hasThirdCondition()) {
                yy+=wrap(g,"3. "+power.conditionC+(removed==2?" [ĐÃ XÓA]":""),x+8,yy,w-16,
                        removed==2?0xFFA6ECAB:0xFFE4E4E4);
            }
        }
        line(g,x+8,y+h-15,"Hồi chiêu: "+power.cooldownSeconds+" giây",0xFFF9CAA2);
    }

    private int wrap(GuiGraphics g,String msg,int x,int y,int max,int color){
        StringBuilder text=new StringBuilder();
        int rows=0;
        for(String part:msg.split(" ")){
            String trial=text.length()==0?part:text+" "+part;
            if(text.length()>0 && font.width(trial)>max){
                line(g,x,y+rows*11,text.toString(),color);
                rows++; text=new StringBuilder(part);
            }else text=new StringBuilder(trial);
        }
        if(text.length()>0){
            line(g,x,y+rows*11,text.toString(),color);rows++;
        }
        return rows*11;
    }
    private void line(GuiGraphics g,int x,int y,String text,int c){
        g.drawString(font,Component.literal(text),x,y,c,false);
    }
    @Override public void onClose(){minecraft.setScreen(null);}
    @Override public boolean isPauseScreen(){return false;}
}
