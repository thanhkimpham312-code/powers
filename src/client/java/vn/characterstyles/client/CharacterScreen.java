package vn.characterstyles.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.characterstyles.CharacterKind;

/** Three compact cards. Buttons are outside description text areas. */
public final class CharacterScreen extends Screen {
    private static String selectedId="";
    private static long castLeft=0,changeLeft=0;
    public CharacterScreen(){
        super(Component.literal("CHỌN NHÂN VẬT"));
    }
    public static void reset(){
        selectedId="";castLeft=0;changeLeft=0;
    }
    public static void update(String wire){
        String[] fields=wire.split("\\|",-1);
        if(fields.length!=3)return;
        try{
            long skill=Long.parseLong(fields[1]),change=Long.parseLong(fields[2]);
            selectedId=fields[0];castLeft=skill;changeLeft=change;
        }catch(NumberFormatException ignored){}
    }
    public void refreshFromServer(){rebuildWidgets();}
    private int cardWidth(){return Math.max(196,Math.min(width-18,378));}
    private int cardHeight(){return Math.max(42,Math.min(65,(height-92)/3));}
    private int startY(){return 27;}
    @Override protected void init(){
        int left=(width-cardWidth())/2;
        for(int i=0;i<CharacterKind.values().length;i++){
            CharacterKind kind=CharacterKind.values()[i];
            int y=startY()+i*(cardHeight()+5);
            boolean isSelected=selectedId.equals(kind.id);
            Button select=Button.builder(Component.literal(isSelected?"ĐANG CHỌN":"CHỌN"),
                    b->CharacterClient.sendAction("select:"+kind.id))
                    .bounds(left+cardWidth()-79,y+10,72,20).build();
            select.active=!isSelected&&changeLeft==0;
            addRenderableWidget(select);
        }
        int bottom=Math.min(height-29,startY()+3*(cardHeight()+5)+2);
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG"),
                b->onClose()).bounds(width/2-49,bottom,98,20).build());
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        g.fill(0,0,width,height,0xB6080B13);
        g.drawCenteredString(font,title,width/2,9,0xFFFFE9BE);
        int cw=cardWidth(),left=(width-cw)/2;
        for(int i=0;i<CharacterKind.values().length;i++){
            CharacterKind kind=CharacterKind.values()[i];
            int y=startY()+i*(cardHeight()+5);
            int c=0xFF000000|kind.outfitColor;
            boolean active=selectedId.equals(kind.id);
            g.fill(left,y,left+cw,y+cardHeight(),active?0xF133394B:0xE51D2636);
            g.fill(left,y,left+4,y+cardHeight(),c);
            g.enableScissor(left+9,y+3,left+cw-85,y+cardHeight()-3);
            g.drawString(font,Component.literal(kind.title+(active?" ★":"")),
                    left+10,y+5,c,false);
            if(cardHeight()>=52){
                g.drawString(font,Component.literal(kind.passiveDescription),
                        left+10,y+21,0xFFB6E9BE,false);
                g.drawString(font,Component.literal(kind.skillDescription),
                        left+10,y+37,0xFFCDD8EA,false);
            }else{
                g.drawString(font,Component.literal(kind.skillName+" | "+kind.skillCooldownSeconds+"s"),
                        left+10,y+21,0xFFCDD8EA,false);
            }
            g.disableScissor();
        }
        super.render(g,mouseX,mouseY,delta);
        int after=startY()+3*(cardHeight()+5)+28;
        if(after<height-8){
            g.drawCenteredString(font,Component.literal(
                    "C: chọn nhân vật  •  R: kỹ năng  •  Hồi chiêu R: "+castLeft+
                    "s  •  Đổi nhân vật: "+changeLeft+"s"),width/2,after,0xFFE4DFF1);
        }
    }
    @Override public void onClose(){minecraft.setScreen(null);}
    @Override public boolean isPauseScreen(){return false;}
}
