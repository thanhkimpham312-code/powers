package vn.characterstyles.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.characterstyles.CharacterKind;

/** Four cards in a 2-by-2 grid: controls do not cover descriptions. */
public final class CharacterScreen extends Screen {
    private static String selectedId="";
    private static long castLeft=0,changeLeft=0;
    private static boolean assassinUnlocked=false;
    public CharacterScreen(){super(Component.literal("CHỌN NHÂN VẬT"));}
    public static void reset(){selectedId="";castLeft=0;changeLeft=0;assassinUnlocked=false;}
    public static boolean isAssassinSelected(){
        return selectedId.equals(CharacterKind.ASSASSIN.id);
    }
    public static void update(String wire){
        String[] fields=wire.split("\\|",-1);
        if(fields.length!=4)return;
        try{
            long skill=Long.parseLong(fields[1]),change=Long.parseLong(fields[2]);
            selectedId=fields[0];castLeft=skill;changeLeft=change;
            assassinUnlocked="1".equals(fields[3]);
        }catch(NumberFormatException ignored){}
    }
    public void refreshFromServer(){rebuildWidgets();}
    private int cardWidth(){return Math.max(128,(width-30)/2);}
    private int cardHeight(){return Math.max(69,Math.min(109,(height-99)/2));}
    private int startX(){return Math.max(5,(width-2*cardWidth()-8)/2);}
    private int startY(){return 29;}
    private int cardX(int i){return startX()+(i%2)*(cardWidth()+8);}
    private int cardY(int i){return startY()+(i/2)*(cardHeight()+6);}
    @Override protected void init(){
        for(int i=0;i<CharacterKind.values().length;i++){
            CharacterKind kind=CharacterKind.values()[i];
            int x=cardX(i),y=cardY(i);
            boolean isSelected=selectedId.equals(kind.id);
            Button select=Button.builder(Component.literal(isSelected?"ĐANG CHỌN":
                    kind==CharacterKind.ASSASSIN&&!assassinUnlocked?"CẦN GEM":"CHỌN"),
                    b->CharacterClient.sendAction("select:"+kind.id))
                    .bounds(x+cardWidth()-83,y+cardHeight()-23,76,19).build();
            select.active=!isSelected&&changeLeft==0
                    &&(kind!=CharacterKind.ASSASSIN||assassinUnlocked);
            addRenderableWidget(select);
        }
        int bottom=Math.min(height-24,startY()+2*(cardHeight()+6)+2);
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                b->onClose()).bounds(width/2-49,bottom,98,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        g.fill(0,0,width,height,0xC0080A0E);
        g.drawCenteredString(font,title,width/2,9,0xFFFFE9BE);
        CharacterKind[] all=CharacterKind.values();
        for(int i=0;i<all.length;i++){
            CharacterKind kind=all[i];
            int x=cardX(i),y=cardY(i),w=cardWidth(),h=cardHeight();
            int tint=0xFF000000|kind.outfitColor;
            boolean selected=selectedId.equals(kind.id);
            g.fill(x,y,x+w,y+h,selected?0xF12C3544:0xE51D2636);
            g.fill(x,y,x+3,y+h,tint);
            g.enableScissor(x+7,y+3,x+w-7,y+h-27);
            g.drawString(font,Component.literal(kind.title+(selected?" ★":"")),
                    x+8,y+5,tint,false);
            int infoY=y+19;
            infoY+=wrap(g,kind.passiveDescription,x+8,infoY,w-16,0xFFB8E4CB);
            infoY+=3;
            wrap(g,kind==CharacterKind.ASSASSIN
                    ? "SON tự động | hồi "+kind.skillCooldownSeconds+"s"
                    : kind.skillName+" | R | "+kind.skillCooldownSeconds+"s",
                    x+8,infoY,w-16,0xFFFFD995);
            g.disableScissor();
        }
        super.render(g,mx,my,delta);
        int footerY=Math.min(height-5,startY()+2*(cardHeight()+6)+24);
        if(footerY<height){
            g.drawCenteredString(font,Component.literal(
                    "C: chọn • "+(isAssassinSelected()?"SON tự động":"R: kỹ năng")+
                    " • Kỹ năng: "+castLeft+"s • Đổi: "+changeLeft+"s"),
                    width/2,footerY,0xFFD2CEDF);
        }
    }
    private int wrap(GuiGraphics g,String msg,int x,int y,int width,int color){
        StringBuilder line=new StringBuilder();int count=0;
        for(String word:msg.split(" ")){
            String next=line.isEmpty()?word:line+" "+word;
            if(!line.isEmpty()&&font.width(next)>width){
                g.drawString(font,Component.literal(line.toString()),x,y+count*11,color,false);
                line=new StringBuilder(word);count++;
            }else line=new StringBuilder(next);
        }
        if(!line.isEmpty()){
            g.drawString(font,Component.literal(line.toString()),x,y+count*11,color,false);
            count++;
        }
        return count*11;
    }
    @Override public void onClose(){minecraft.setScreen(null);}
    @Override public boolean isPauseScreen(){return false;}
}
