package local.aepriority;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.me.helpers.IGridProxyable;
import appeng.api.util.DimensionalCoord;
import java.util.*;
public final class Position {
    private static final Map<ICraftingCPU,String> cache=Collections.synchronizedMap(new WeakHashMap<>());
    private static Object call(Object target,String method)throws ReflectiveOperationException{
        return target==null?null:target.getClass().getMethod(method).invoke(target);
    }
    private static String machine(ICraftingCPU cpu){
        String type=cpu.getClass().getName();
        try{
            Object host=null;
            if(type.equals("com.xyp.gtneverreset.common.crafting.quantum.ae2.QuantumCraftingCpuCluster")||
               type.equals("com.science.gtnl.utils.ECraftingCPUCluster")){
                Object owner=call(cpu,"getVirtualCPUOwner");
                if(owner!=null&&owner.getClass().getField("virtualCPU").get(owner)==cpu)
                    host=call(owner,"getBaseMetaTileEntity");
            }else if(type.equals("cn.dancingsnow.neoecoae.platform.ae2.crafting.nativecpu.NativeECOCpu")){
                Object eco=call(call(cpu,"runtime"),"cpu");
                Object cluster=call(eco,"getCluster");
                if(cluster!=null&&call(cluster,"getFakeCPU")==eco)host=call(cluster,"getController");
            }
            if(host instanceof net.minecraft.tileentity.TileEntity){
                DimensionalCoord p=new DimensionalCoord((net.minecraft.tileentity.TileEntity)host);
                return "@AECPU:"+p.getDimension()+":"+p.x+":"+p.y+":"+p.z;
            }
        }catch(ReflectiveOperationException|RuntimeException ignored){}
        return "";
    }
    private static final Map<ICraftingCPU,String> temporary=Collections.synchronizedMap(new WeakHashMap<>());
    public static String key(ICraftingCPU cpu){
        if(!(cpu instanceof CraftingCPUCluster))return "";
        String result=cache.get(cpu);
        if(result!=null)return result;
        Iterator<?> it=((CraftingCPUCluster)cpu).getTiles();
        DimensionalCoord min=null;
        while(it!=null&&it.hasNext()){
            Object tile=it.next();
            if(!(tile instanceof IGridProxyable))continue;
            DimensionalCoord d=((IGridProxyable)tile).getLocation();
            if(d!=null&&(min==null||d.x<min.x||(d.x==min.x&&(d.y<min.y||(d.y==min.y&&d.z<min.z)))))min=d;
        }
        if(min==null){
            result=machine(cpu);
            if(result.isEmpty())return temporary.computeIfAbsent(cpu,c->"@TEMP:"+UUID.randomUUID());
            cache.put(cpu,result);return result;
        }
        result="@AECPU:"+min.getDimension()+":"+min.x+":"+min.y+":"+min.z;
        cache.put(cpu,result);return result;
    }
}
