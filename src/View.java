package local.aepriority;
import appeng.container.implementations.CraftingCPUStatus;
import java.util.*;
import java.nio.file.*;
import java.io.*;
public final class View {
    public static final String[] MODES={"右侧数字","名称前徽章","仅悬停"};
    public static final String[] ORDERS={"原有排序","高到低","低到高"};
    private static final Path settings=Paths.get("config","ae2priority-view.properties");
    public static int mode,sort;
    static{
        if(Files.isRegularFile(settings))try(Reader reader=Files.newBufferedReader(settings)){
            Properties props=new Properties();props.load(reader);
            mode=Math.floorMod(Integer.parseInt(props.getProperty("display","0")),3);
            sort=Math.floorMod(Integer.parseInt(props.getProperty("sort","0")),3);
        }catch(IOException|IllegalArgumentException ignored){}
    }
    public static void save(int display,int direction){
        if(mode==display&&sort==direction)return;
        mode=display;sort=direction;
        try(Writer writer=Files.newBufferedWriter(settings)){
            writer.write("display="+mode+"\nsort="+sort+"\n");
        }catch(IOException e){System.err.println("[AE2Priority] "+e);}
    }
    public static int rank(CraftingCPUStatus row){return Panel.value(Panel.key(row),row.getName());}
    private Map<Integer,Integer> frozen;
    public void freeze(List<CraftingCPUStatus> rows){
        if(frozen!=null)return;
        frozen=new HashMap<>();
        for(int i=0;i<rows.size();i++)frozen.put(rows.get(i).getSerial(),i);
    }
    public void order(List<CraftingCPUStatus> rows,boolean shift){
        if(!shift)frozen=null;
        if(frozen!=null){
            rows.sort(Comparator.comparingInt(r->frozen.getOrDefault(r.getSerial(),Integer.MAX_VALUE)));
        }else if(sort!=0){
            IdentityHashMap<CraftingCPUStatus,Integer> values=new IdentityHashMap<>();
            for(CraftingCPUStatus row:rows)values.put(row,rank(row));
            Comparator<CraftingCPUStatus> cmp=Comparator.comparingInt(values::get);
            rows.sort(sort==1?cmp.reversed():cmp);
        }
    }
    public static boolean adjust(CraftingCPUStatus row,int wheel,boolean ctrl){
        String id=Panel.key(row);
        if(wheel==0||id.isEmpty())return false;
        return WorldRules.set(id,Order.clamp((long)rank(row)+Integer.signum(wheel)*(ctrl?10:1)));
    }
}
