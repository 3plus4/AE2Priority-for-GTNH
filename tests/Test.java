package local.aepriority;
import java.util.*;
public class Test {
    static class CPU {String name; CPU(String n){name=n;}}
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        Properties config=new Properties();config.setProperty("ECO","12");
        Order<CPU> order=new Order<>(c->c.name,config);
        CPU a=new CPU(null),b=new CPU("[P=-15]B"),c=new CPU("[P=12]C"),d=new CPU("ECO");
        List<CPU> list=new ArrayList<>(Arrays.asList(a,b,c,d));
        Random r=new Random(1095);
        for(int k=0;k<5000;k++){
            if(k%3==0) Collections.shuffle(list,r);
            if(k%5==0) a.name="[P="+(r.nextInt(101)-50)+"]A";
            if(k%7==0) {if(list.contains(b))list.remove(b);else list.add(b);}
            List<CPU> actual=new ArrayList<>();
            order.apply(list.iterator()).forEachRemaining(actual::add);
            List<CPU> expected=new ArrayList<>(list);
            expected.sort(Comparator.comparingInt((CPU t)->t==b?-15:t==a?(a.name==null?0:Integer.parseInt(a.name.substring(3,a.name.indexOf(']')))):12).reversed());
            check(actual.equals(expected));
        }
        check(!order.apply(Collections.emptyIterator()).hasNext());
        check(order.rank("[P=9999999999]")==0 && order.rank("")==0 && order.rank("[P=+7]")==7);
        check(order.rank("[P=-2147483648]")==-999);
                java.nio.file.Path first=java.nio.file.Files.createTempDirectory("priority-a");
        java.nio.file.Path second=java.nio.file.Files.createTempDirectory("priority-b");
        String name="[P=-2]量子 CPU";
        WorldRules.open(first);
        check(!WorldRules.edit("",0,false));
        check(WorldRules.edit(name,0,true)&&Factory.display(name)==8);
        check(WorldRules.edit(name,1,false)&&Factory.display(name)==7);
        WorldRules.open(second);check(Factory.display(name)==-2);
        WorldRules.open(first);check(Factory.display(name)==7);
        check(WorldRules.edit(name,2,false)&&Factory.display(name)==-2);
        check(WorldRules.edit("[P=2147483647]MAX",0,true));
        check(Factory.display("[P=2147483647]MAX")==999);
        WorldRules.open(null);check(!WorldRules.edit(name,0,true));
        System.out.println("PASS: world isolation, Chinese names, delta, reset, reopen, bounds, disabled state");
        System.out.println("PASS: 5000 order checks + empty, invalid and boundary cases");
    }
}
