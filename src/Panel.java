package local.aepriority;
import appeng.container.implementations.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import org.lwjgl.opengl.GL11;
import java.util.*;
public final class Panel {
    private static final int[] STEP={1,10,100,1000};
    private static final String[] ACTION={"还原","取消","保存"};
    public boolean open;
    private String id,name,title,input,error;
    private boolean replace,reset;
    private int lastX,lastY,display,sort;
    private static boolean inside(int x,int y,int a,int b,int w,int h){
        return x>=a&&y>=b&&x<a+w&&y<b+h;
    }
    public static String key(CraftingCPUStatus row){
        if(row==null)return "";
        String loc=((Located)row).aepriority$key();
        if(loc!=null&&!loc.isEmpty())return loc;
        String n=row.getName();
        return n==null||n.trim().isEmpty()||n.startsWith("@AECPU:")?"":n;
    }
    public static boolean unique(ContainerCPUTable table,String key){
        if(key.isEmpty())return false;
        int count=0;
        for(CraftingCPUStatus row:table.getCPUs())if(key.equals(key(row)))count++;
        return count==1;
    }
    public static int value(String id,String name){
        String saved=WorldRules.snapshot().getProperty(id);
        return saved==null?Factory.display(name):Order.clamp(Integer.parseInt(saved));
    }
    public void begin(CraftingCPUStatus row){
        display=View.mode;sort=View.sort;id=key(row);name=row.getName();
        title=name==null||name.isEmpty()?"CPU #"+row.getSerial():name;
        input=""+value(id,name);open=true;replace=true;reset=false;error="";
    }
    private void delta(int d){
        try{long next=(long)Integer.parseInt(input)+d;
            input=Long.toString(Order.clamp(next));
            reset=false;replace=true;error="";
        }catch(NumberFormatException e){error="请输入有效整数";}
    }
    public boolean keypress(char c,int code){
        if(!open)return false;
        if(code==1){open=false;return true;}
        if(code==28||code==156){error="请点击保存";return true;}
        if(code==14||code==211||c=='-'||(c>='0'&&c<='9')){
            if(replace||code==211)input="";
            replace=false;reset=false;error="";
            if(code==14){if(input.length()>0)input=input.substring(0,input.length()-1);}
            else if(code!=211&&input.length()<11&&(c!='-'||input.isEmpty()))input+=c;
        }
        return true;
    }
    public boolean click(ContainerCPUTable table,int x,int y,int button){
        if(!WorldRules.enabled()){open=false;return false;}
        if(!open){
            if(button!=0||!inside(x,y,-53,3,32,15))return false;
            CraftingCPUStatus row=table.getSelectedCPU();
            if(row!=null&&unique(table,key(row)))begin(row);
            return true;
        }
        if(button!=0)return true;
        x-=lastX;y-=lastY;
        if(inside(x,y,10,127,78,17)){display=(display+1)%3;return true;}
        if(inside(x,y,92,127,78,17)){sort=(sort+1)%3;return true;}
        if(inside(x,y,10,49,160,18)){replace=true;return true;}
        for(int i=0;i<4;i++){
            if(inside(x,y,10+41*i,29,37,17))delta(STEP[i]);
            if(inside(x,y,10+41*i,70,37,17))delta(-STEP[i]);
        }
        for(int i=0;i<3;i++)if(inside(x,y,10+55*i,105,50,18)){
            if(i==1){open=false;break;}
            if(i==0){
                reset=true;replace=true;error="";
                input=""+((id.startsWith("@AECPU:")||id.startsWith("@TEMP:"))?Factory.display(name):new Order<String>(s->s,Factory.defaults()).base(name));
                break;
            }
            if(!unique(table,id)||!id.equals(key(table.getSelectedCPU()))){error="CPU 已变化，请取消后重选";break;}
            try{
                Integer v=reset?null:Integer.valueOf(input);
                if(v!=null&&Order.clamp(v)!=v){error="范围为 -999 到 999";return true;}
                if(WorldRules.set(id,v)){View.save(display,sort);open=false;}else error="未能保存，请检查日志";
            }catch(NumberFormatException e){error="范围为 -999 到 999";}
        }
        return true;
    }
    private static void rect(int x,int y,int w,int h,int color){Gui.func_73734_a(x,y,x+w,y+h,color);}
    private static FontRenderer font(){return Minecraft.func_71410_x().field_71466_p;}
    private static void text(String s,int x,int y,int color){font().func_78276_b(s,x,y,color);}
    private static void center(String s,int x,int y,int color){text(s,x-font().func_78256_a(s)/2,y,color);}
    private static void frame(int x,int y,int w,int h,int fill){
        rect(x,y,w,h,0xff292a39);rect(x+1,y+1,w-2,h-2,Skin.light);
        rect(x+2,y+2,w-3,h-3,Skin.shadow);rect(x+2,y+2,w-4,h-4,fill);
    }
    private static void button(String s,int x,int y,int w,int h,int mx,int my,boolean active){
        boolean over=active&&inside(mx,my,x,y,w,h);
        frame(x,y,w,h,over?0xff435b99:active?Skin.button:0xff878da2);
        center(s,x+w/2,y+(h-8)/2,over?0xffffff:active?(Skin.luma(Skin.button)<130?0xffffff:0x141830):0x434655);
    }
    public void draw(ContainerCPUTable table,int left,int top,int width,int height,int mx,int my){
        if(!WorldRules.enabled())return;
        GL11.glPushAttrib(0x000fffff);
        try{
            GL11.glDisable(2929);GL11.glDisable(2896);GL11.glColor4f(1,1,1,1);
            CraftingCPUStatus row=table.getSelectedCPU();
            String k=key(row);
            boolean ok=unique(table,k);
            button("优先级",left-53,top+3,32,15,mx,my,ok);
            if(!open){
                if(inside(mx,my,left-53,top+3,32,15)){
                    String t=row==null?"请先选择 CPU":!ok?"无固定位置，请设置唯一名称":"执行优先级  "+value(k,row.getName());
                    int w=font().func_78256_a(t)+12;
                    rect(left-53,top+19,w,18,0xf0211833);text(t,left-47,top+24,0xbceaff);
                }
                return;
            }
            rect(left-94,top,width+94,height,0x990a1020);
            lastX=(width-180)/2;lastY=(height-152)/2;
            int x=left+lastX,y=top+lastY;
            frame(x,y,180,152,Skin.base);
            text("执行优先级",x+10,y+6,Skin.ink);
            String shortName=title;
            while(shortName.length()>0&&font().func_78256_a(shortName)>145)shortName=shortName.substring(0,shortName.length()-1);
            text(shortName+(shortName.equals(title)?"":"..."),x+10,y+17,Skin.muted);
            for(int i=0;i<4;i++){
                button("+"+STEP[i],x+10+41*i,y+29,37,17,mx,my,true);
                button("-"+STEP[i],x+10+41*i,y+70,37,17,mx,my,true);
            }
            rect(x+10,y+49,160,18,0xff777d92);rect(x+11,y+50,158,16,0xff202639);
            center(input+(replace?"":"_"),x+90,y+54,0xb2f4ff);
            center(!error.isEmpty()?error:reset?"保存后还原默认值":id.startsWith("@TEMP:")?"临时 CPU · 仅当前实例有效":(id.startsWith("@AECPU:")||id.startsWith("@TEMP:"))?"按位置保存 · 数值越大越优先":"按名称保存 · 同名 CPU 共享",x+90,y+92,error.isEmpty()?Skin.muted:(Skin.dark?0xff9381:0xb32232));
            button("显示 "+View.MODES[display],x+10,y+127,78,17,mx,my,true);
            button("排序 "+View.ORDERS[sort],x+92,y+127,78,17,mx,my,true);
            for(int i=0;i<3;i++)button(ACTION[i],x+10+55*i,y+105,50,18,mx,my,true);
        }finally{GL11.glPopAttrib();}
    }
}
