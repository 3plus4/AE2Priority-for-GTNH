package local.aepriority;
import java.util.*;
import java.nio.file.*;
import java.io.*;
import appeng.api.networking.crafting.ICraftingCPU;
public final class Factory {
    private static final Properties RULES=load();
    private static Properties load(){
        Properties result=new Properties();
        Path path=Paths.get("config","ae2priority.properties");
        if(Files.isRegularFile(path)){
            try(Reader reader=Files.newBufferedReader(path)){result.load(reader);}
            catch(IOException | IllegalArgumentException ex){
                result.clear();
                System.err.println("[AE2Priority] Ignoring invalid config: "+ex);
            }
        }
        System.out.println("[AE2Priority] CPU execution ordering active. Name rules: "+result.size());
        return result;
    }
    static Properties defaults(){return RULES;}
    public static int display(String name){return new Order<String>(s->s,RULES).rank(name);}
    public static Order<ICraftingCPU> create(){
        return new Order<>(ICraftingCPU::getName,RULES,Position::key);
    }
}
