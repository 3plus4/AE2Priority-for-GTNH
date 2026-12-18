package local.aepriority;
import appeng.container.implementations.CraftingCPUStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import org.lwjgl.opengl.GL11;
public final class Badge {
    public static String draw(CraftingCPUStatus row,String title){
        if(row==null||!WorldRules.enabled())return title;
        int v=Panel.value(Panel.key(row),row.getName());
        if(v==0||View.mode==2)return title;
        boolean before=View.mode==1;
        String label=(v>0?"+":"")+v;
        FontRenderer f=Minecraft.func_71410_x().field_71466_p;
        int width=f.func_78256_a(label);
        float scale=Math.min(1f,40f/Math.max(1,width));
        int box=Math.max(13,(int)Math.ceil(width*scale)+5);
        int left=before?0:77-box;
        GL11.glPushMatrix();
        try{
            Gui.func_73734_a(left,-1,left+box,9,Skin.dark?0xff121622:0xff293049);
            GL11.glTranslatef(left+(box-width*scale)/2,(8-8*scale)/2,0);
            GL11.glScalef(scale,scale,1);
            f.func_78276_b(label,0,0,v>0?0xffcf54:0x72e8ff);
        }finally{GL11.glPopMatrix();GL11.glColor4f(1,1,1,1);}
        String prefix="";
        if(before){int space=Math.max(1,f.func_78256_a(" "));for(int i=0;i<box+2;i+=space)prefix+=" ";}
        int room=before?77-f.func_78256_a(prefix):left-2;
        if(f.func_78256_a(title)<=room)return prefix+title;
        int end=title.length();
        while(end>0&&f.func_78256_a(title.substring(0,end)+"..")>room)
            end=title.offsetByCodePoints(end,-1);
        return prefix+title.substring(0,end)+"..";
    }
}
