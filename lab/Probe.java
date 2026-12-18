package lab;
import appeng.me.cache.CraftingGridCache;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.api.util.WorldCoord;
import appeng.api.networking.IGrid;
import appeng.api.networking.energy.IEnergyGrid;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import java.io.*;
@Mod(modid="aeprioritylab",version="1",name="Priority Test Only",dependencies="required-after:ae2priority")
public class Probe { static void gui(PrintWriter out,Grid g,CPU a)throws Exception{
   java.nio.file.Path tmp=java.nio.file.Files.createTempDirectory("ae-priority-test");
   local.aepriority.WorldRules.open(tmp);
   try{
     Class<?> screen=Class.forName("appeng.client.gui.implementations.GuiCraftingStatus");
     if(!local.aepriority.HasPanel.class.isAssignableFrom(screen))throw new AssertionError("screen");
     out.println("GUI mixins OK");
     a.label="";a.physical=true;
     String key=local.aepriority.Position.key(a);
     out.println(key);
     if(!key.equals("@AECPU:180:-30:44:55"))throw new AssertionError("position");
     appeng.container.implementations.ContainerCPUTable ct=new appeng.container.implementations.ContainerCPUTable(null,null,false,null);
     appeng.container.implementations.CraftingCPUStatus cpu=new appeng.container.implementations.CraftingCPUStatus();
     Class<?> status=cpu.getClass();
     for(java.lang.reflect.Field f:status.getDeclaredFields()){
       f.setAccessible(true);
       if(f.getName().equals("name"))f.set(cpu,"");
       if(f.getName().contains("aepriority$id"))f.set(cpu,key);
     }
     net.minecraft.nbt.NBTTagCompound tag=new net.minecraft.nbt.NBTTagCompound();
     cpu.writeToNBT(tag);
     cpu=new appeng.container.implementations.CraftingCPUStatus(tag);
     if(!key.equals(((local.aepriority.Located)cpu).aepriority$key()))throw new AssertionError("NBT");
     out.println("CPU status NBT OK");
     java.lang.reflect.Field list=ct.getClass().getDeclaredField("cpus");list.setAccessible(true);
     ((java.util.List)list.get(ct)).add(cpu);ct.selectedCpuSerial=cpu.getSerial();
     Class<?> tableClass=Class.forName("appeng.client.gui.widgets.GuiCraftingCPUTable");
     Object table=tableClass.getConstructors()[0].newInstance(null,ct,null);
     java.lang.reflect.Method remember=null,label=null;
     for(java.lang.reflect.Method method:tableClass.getDeclaredMethods()){
       if(method.getName().contains("aepriority$remember"))remember=method;
       if(method.getName().contains("aepriority$label"))label=method;
     }
     remember.setAccessible(true);label.setAccessible(true);
     remember.invoke(table,cpu);
     local.aepriority.View.mode=0;local.aepriority.View.sort=0;
     out.println("Resource palette "+Integer.toHexString(local.aepriority.Skin.base)+" dark="+local.aepriority.Skin.dark);
     if(!label.invoke(table,"CPU #2").equals("CPU #2"))throw new AssertionError("zero");
     local.aepriority.View.adjust(cpu,1,false);
     local.aepriority.View.adjust(cpu,1,true);
     if(local.aepriority.View.rank(cpu)!=11)throw new AssertionError("wheel delta");
     local.aepriority.View.mode=1;
     if(!label.invoke(table,"CPU #2").toString().startsWith(" "))throw new AssertionError("badge");
     local.aepriority.View.mode=2;
     if(!label.invoke(table,"CPU #2").equals("CPU #2"))throw new AssertionError("hidden");
     local.aepriority.View.mode=0;
     appeng.container.implementations.CraftingCPUStatus other=new appeng.container.implementations.CraftingCPUStatus();
     java.lang.reflect.Field serial=status.getDeclaredField("serial");serial.setAccessible(true);serial.setInt(other,99);
     java.util.List<appeng.container.implementations.CraftingCPUStatus> rows=new java.util.ArrayList<>(java.util.Arrays.asList(other,cpu));
     local.aepriority.View view=new local.aepriority.View();local.aepriority.View.sort=1;
     view.order(rows,false);if(rows.get(0)!=cpu)throw new AssertionError("desc");
     view.freeze(rows);local.aepriority.WorldRules.set(key,-33);view.order(rows,true);
     if(rows.get(0)!=cpu)throw new AssertionError("freeze");
     view.order(rows,false);if(rows.get(0)!=other)throw new AssertionError("release");
     local.aepriority.View.sort=2;view.order(rows,false);if(rows.get(0)!=cpu)throw new AssertionError("asc");
     local.aepriority.View.sort=0;local.aepriority.WorldRules.set(key,1);
     out.println("Three modes, wheel steps, ascending, descending, freeze and release OK");

     if(!"CPU #2".equals(label.invoke(table,"CPU #2")))throw new AssertionError("short name");
     if(!label.invoke(table,"CPU 012345678901234567890").toString().endsWith(".."))throw new AssertionError("ellipsis");
     out.println("Row badge, normal and long titles OK");
     local.aepriority.WorldRules.set(key,null);
     local.aepriority.Panel panel=new local.aepriority.Panel();
     panel.click(ct,-45,10,0);if(!panel.open)throw new AssertionError("open");
     panel.draw(ct,100,10,180,152,0,0);out.println("Panel draw OK");
     panel.click(ct,102,33,0);panel.click(ct,124,110,0);
     if(panel.open)throw new AssertionError("save");
     g.test("AaCcBb",out);
     panel.click(ct,-45,10,0);panel.keypress('-',12);panel.keypress('7',8);panel.click(ct,125,110,0);
     g.test("CcBbAa",out);
     panel.click(ct,-45,10,0);panel.click(ct,127,35,0);panel.click(ct,70,110,0);
     g.test("CcBbAa",out);
     local.aepriority.WorldRules.open(null);local.aepriority.WorldRules.open(tmp);
     g.test("CcBbAa",out);
     panel.click(ct,-45,10,0);panel.click(ct,20,110,0);panel.click(ct,125,110,0);
     java.util.Properties saved=new java.util.Properties();try(java.io.Reader r=java.nio.file.Files.newBufferedReader(tmp.resolve("ae2priority-ui.properties"))){saved.load(r);}if(saved.containsKey(key))throw new AssertionError("reset");
     for(int score:new int[]{0,100,-7,Integer.MAX_VALUE,Integer.MIN_VALUE}){
       local.aepriority.WorldRules.set(key,score);
       if(local.aepriority.Panel.value(key,"")!=local.aepriority.Order.clamp(score))throw new AssertionError("value");
       label.invoke(table,"CPU #12");
     }
     local.aepriority.WorldRules.set(key,100);
     CPU rebuilt=new CPU('Z',"");rebuilt.physical=true;
     if(!key.equals(local.aepriority.Position.key(rebuilt)))throw new AssertionError("rebuild");
     CPU temp1=new CPU('T',""),temp2=new CPU('U',"");
     String first=local.aepriority.Position.key(temp1),second=local.aepriority.Position.key(temp2);
     if(first.equals(second))throw new AssertionError("collision");
     local.aepriority.WorldRules.set(first,-7);
     if(local.aepriority.Panel.value(second,"")!=0)throw new AssertionError("shared");
     local.aepriority.WorldRules.open(tmp);
     if(local.aepriority.Panel.value(first,"")!=0||local.aepriority.Panel.value(key,"")!=100)throw new AssertionError("persistence");
     out.println("Same location after rebuild, distinct unnamed CPUs, signed bounds OK");
     out.println("Button, +100, typed -7, cancel, reload, reset OK");
   }finally{local.aepriority.WorldRules.open(null);}
 }
 static Object quantum(String type,String name)throws Exception {
   Class<?> c=Class.forName(type);
   WorldCoord p=new WorldCoord(0,0,0);
   Object cpu=c.getConstructor(WorldCoord.class,WorldCoord.class).newInstance(p,p);
   c.getMethod("setName",String.class).invoke(cpu,name);
   return cpu;
 }
 static void mixed(PrintWriter out)throws Exception {
   String pkg="cn.dancingsnow.neoecoae.platform.ae2.crafting.nativecpu.";
   Class<?> rt=Class.forName(pkg+"NativeECOCpuRuntime");
   String[] name={"LabFixed"};
   Object runtime=java.lang.reflect.Proxy.newProxyInstance(rt.getClassLoader(),new Class<?>[]{rt},
     (p,m,a)->m.getName().equals("name")?name[0]:null);
   Object eco=Class.forName(pkg+"NativeECOCpu").getConstructor(rt).newInstance(runtime);
   Object nr=quantum("com.xyp.gtneverreset.common.crafting.quantum.ae2.QuantumCraftingCpuCluster","[P=20]NR");
   Object nl=quantum("com.science.gtnl.utils.ECraftingCPUCluster","[P=-10]NL");
   CPU plain=new CPU('X',"plain");
   Object grid=new CraftingGridCache(null);
   java.lang.reflect.Method hook=null;
   for(java.lang.reflect.Method m:CraftingGridCache.class.getDeclaredMethods())
     if(m.getName().contains("aepriority$execution"))hook=m;
   if(hook==null)throw new AssertionError("no injected method");
   hook.setAccessible(true);
   for(int k=0;k<3;k++){
     if(k==1)name[0]="[P=-50]ECO";
     if(k==2)nl.getClass().getMethod("setName",String.class).invoke(nl,"[P=300]NL");
     Object[] want=k==0?new Object[]{eco,nr,plain,nl}:k==1?new Object[]{nr,plain,nl,eco}:new Object[]{nl,nr,plain,eco};
     java.util.Iterator<?> it=(java.util.Iterator<?>)hook.invoke(grid,java.util.Arrays.asList(nl,eco,plain,nr).iterator());
     for(Object expected:want){
       Object actual=it.next();
       out.print(actual.getClass().getSimpleName()+"("+((CraftingCPUCluster)actual).getName()+") ");
       if(expected!=actual)throw new AssertionError("unexpected order");
     }
     if(it.hasNext())throw new AssertionError("extra CPU");
     out.println("OK");
   }
 }

 static StringBuilder trace=new StringBuilder();
 static class CPU extends CraftingCPUCluster {
   boolean physical;
   @Override public java.util.Iterator<appeng.api.networking.IGridHost> getTiles(){
     if(!physical)return super.getTiles();
     Class<?> host=appeng.me.helpers.IGridProxyable.class;
     appeng.api.networking.IGridHost h=(appeng.api.networking.IGridHost)java.lang.reflect.Proxy.newProxyInstance(host.getClassLoader(),new Class<?>[]{host},(p,m,v)->m.getName().equals("getLocation")?new appeng.api.util.DimensionalCoord(-30,44,55,180):null);
     return java.util.Collections.singleton(h).iterator();
   }
   String label; char id;
   CPU(char id,String name){super(new WorldCoord(0,0,0),new WorldCoord(0,0,0));this.id=id;label=name;}
   public String getName(){return label;}
   @Override public appeng.api.storage.data.IAEStack<?> injectItems(appeng.api.storage.data.IAEStack<?> input,appeng.api.config.Actionable mode,appeng.api.networking.security.BaseActionSource src){trace.append(id);return input;}
   public void tryExtractItems(){trace.append(id);}
   public void updateCraftingLogic(IGrid g,IEnergyGrid e,CraftingGridCache c){trace.append(Character.toLowerCase(id));}
 }
 static class Grid { CraftingGridCache grid=new CraftingGridCache(null); java.util.Set<CraftingCPUCluster> craftingCPUClusters;
   Grid() throws Exception {java.lang.reflect.Field f=CraftingGridCache.class.getDeclaredField("craftingCPUClusters"); f.setAccessible(true);craftingCPUClusters=(java.util.Set<CraftingCPUCluster>)f.get(grid);}
   void add(CPU c){craftingCPUClusters.add(c);}
   void remove(CPU c){craftingCPUClusters.remove(c);}
   void test(String expected,PrintWriter out){
     trace.setLength(0);grid.onUpdateTick();out.println(trace+" expected "+expected);
     if(!expected.equals(trace.toString()))throw new AssertionError(trace.toString());
     Class<?> stackType=appeng.api.storage.data.IAEStack.class;
     appeng.api.storage.data.IAEStack stack=(appeng.api.storage.data.IAEStack)java.lang.reflect.Proxy.newProxyInstance(stackType.getClassLoader(),new Class<?>[]{stackType},(p,m,v)->null);
     for(appeng.api.config.Actionable mode:appeng.api.config.Actionable.values()){
       trace.setLength(0);
       grid.injectItems(stack,mode,null);
       String order=expected.replaceAll("[a-z]","");
       if(!trace.toString().equals(order))throw new AssertionError("return "+mode+" "+trace+" expected "+order);
     }
     out.println("Return order (simulation + execution) OK");

   }
 }
 @Mod.EventHandler public void run(FMLPostInitializationEvent e)throws Exception{
   try(PrintWriter out=new PrintWriter("aepriority-test.txt","UTF-8")){
    try{
     for(String id:new String[]{"ae2priority","neoecoae","gtneverreset","sciencenotleisure","programmablehatches"})out.println(id+" "+cpw.mods.fml.common.Loader.isModLoaded(id));
     Grid g=new Grid();CPU a=new CPU('A',"[P=-1]A"),b=new CPU('B',null),c=new CPU('C',"[P=8]C");
     g.add(a);g.add(b);g.add(c);g.test("CcBbAa",out);
     a.label="[P=20]A";g.test("AaCcBb",out);g.test("AaCcBb",out);
     g.remove(c);g.test("AaBb",out);g.add(c);c.label="LabFixed";g.test("CcAaBb",out);
     mixed(out);gui(out,g,a);out.println("PASS");
    }catch(Throwable ex){ex.printStackTrace(out);}
   }
 }
}
