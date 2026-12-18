package local.aepriority;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.*;
import net.minecraft.util.ResourceLocation;
public final class Skin implements IResourceManagerReloadListener {
    public static int base=0xffcacdd9,ink=0x25293c,muted=0x404969,button=0xffabb1c8,light=0xfff4f5ff,shadow=0xff606477;
    public static boolean dark;
    static {
        IResourceManager manager=Minecraft.func_71410_x().func_110442_L();
        Skin skin=new Skin();
        if(manager instanceof IReloadableResourceManager)((IReloadableResourceManager)manager).func_110542_a(skin);
        else skin.func_110549_a(manager);
    }
    public void func_110549_a(IResourceManager manager){
        int bg=0xffcacdd9,btn=0xffabb1c8;
        try(InputStream stream=manager.func_110536_a(new ResourceLocation("appliedenergistics2","textures/guis/priority.png")).func_110527_b()){
            BufferedImage image=ImageIO.read(stream);
            int b=image.getRGB(image.getWidth()/8,image.getHeight()/8);
            int field=image.getRGB(image.getWidth()*90/256,image.getHeight()*60/256);
            if((b>>>24)>180)bg=b|0xff000000;
            if((field>>>24)>180)btn=field|0xff000000;
        }catch(IOException|RuntimeException ignored){}
        base=bg;dark=luma(bg)<130;
        ink=dark?0xf6f7ff:0x222637;muted=dark?0xc6d6fa:0x35405a;
        button=btn;light=dark?0xff858998:0xfff4f5ff;shadow=dark?0xff151621:0xff606477;
    }
    public static int luma(int rgb){return ((rgb>>16&255)*30+(rgb>>8&255)*59+(rgb&255)*11)/100;}
}
