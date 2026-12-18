package local.aepriority;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
public final class WorldRules {
    private static Path file;
    private static volatile Properties current=new Properties();
    static Properties snapshot(){return current;}
    public static synchronized void open(Path root){
        file=null; current=new Properties();
        if(root==null)return;
        Path target=root.resolve("ae2priority-ui.properties");
        Properties next=new Properties();
        try{
            if(Files.exists(target))try(Reader reader=Files.newBufferedReader(target)){next.load(reader);}
            for(String key:next.stringPropertyNames())Integer.parseInt(next.getProperty(key));
            current=next; file=target;
        }catch(IOException|IllegalArgumentException e){System.err.println("[AE2Priority] GUI disabled: "+e);}
    }
    public static synchronized boolean enabled(){return file!=null;}
    public static synchronized boolean edit(String name,int button,boolean fast){
        if(file==null||name==null||name.trim().isEmpty()||button<0||button>2)return false;
        Properties next=(Properties)current.clone();
        if(button==2) next.remove(name);
        else {
            long value=(long)Factory.display(name)+(button==0?1:-1)*(fast?10:1);
            next.setProperty(name,Integer.toString(Order.clamp(value)));
        }
        return commit(next);
    }
    public static synchronized boolean set(String key,Integer value){
        if(file==null||key==null||key.isEmpty())return false;
        Properties next=(Properties)current.clone();
        if(value==null)next.remove(key);else next.setProperty(key,Integer.toString(Order.clamp(value)));
        return commit(next);
    }
    private static boolean commit(Properties next){
        Properties disk=(Properties)next.clone();
        disk.keySet().removeIf(k->k.toString().startsWith("@TEMP:"));
        Path temp=null;
        try{
            temp=Files.createTempFile(file.getParent(),"ae2priority-", ".tmp");
            try(Writer writer=Files.newBufferedWriter(temp)){disk.store(writer,"AE2 CPU priority overrides");}
            try{Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ex){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}
            current=next;return true;
        }catch(IOException e){
            System.err.println("[AE2Priority] Save failed: "+e);return false;
        }finally{if(temp!=null)try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
}
