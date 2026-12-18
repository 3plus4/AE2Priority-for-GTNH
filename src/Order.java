package local.aepriority;
import java.util.*;
import java.util.function.Function;
import java.util.regex.*;
public final class Order<T> {
    private static final Pattern PREFIX = Pattern.compile("^\\[P=([+-]?[0-9]{1,10})\\]");
    private final Function<T,String> names;
    private final Properties rules;
    private final Function<T,String> key;
    private Properties overrides=WorldRules.snapshot();
    private final ArrayList<T> original = new ArrayList<>();
    private final IdentityHashMap<T,Integer> ranks = new IdentityHashMap<>();
    private List<T> ordered = Collections.emptyList();
    private String[] previousNames = new String[8];
    public Order(Function<T,String> names, Properties rules) {
        this(names,rules,t->"");
    }
    public Order(Function<T,String> names,Properties rules,Function<T,String> key){
        this.names=names;this.rules=rules;this.key=key;
    }
    public static int clamp(long v){return (int)Math.max(-999,Math.min(999,v));}
    public Iterator<T> cached(Iterator<T> input){
        if(overrides!=WorldRules.snapshot())return apply(input);
        return ordered.iterator();
    }
    public int rank(String name) {
        if (name==null || name.isEmpty()) return 0;
        String saved=overrides.getProperty(name);
        if(saved!=null)return clamp(Integer.parseInt(saved));
        return base(name);
    }
    int base(String name){
        Matcher m=PREFIX.matcher(name);
        String value=m.find()?m.group(1):rules.getProperty(name);
        if (value==null) return 0;
        try {return clamp(Integer.parseInt(value.trim()));}
        catch(NumberFormatException ignored){return 0;}
    }
    public Iterator<T> apply(Iterator<T> input) {
        Properties latest=WorldRules.snapshot();
        boolean changed=latest!=overrides;
        overrides=latest;
        int index=0;
        while(input.hasNext()){
            T cpu=input.next();
            String name=names.apply(cpu);
            if(index==previousNames.length) previousNames=Arrays.copyOf(previousNames,index*2);
            if(index==original.size()){
                original.add(cpu); changed=true;
            }else if(original.get(index)!=cpu){
                original.set(index,cpu); changed=true;
            }
            if(!Objects.equals(previousNames[index],name)){
                previousNames[index]=name; changed=true;
            }
            index++;
        }
        if(index<original.size()){
            Arrays.fill(previousNames,index,original.size(),null);
            original.subList(index,original.size()).clear(); changed=true;
        }
        if(changed){
            ranks.clear();
            for(int i=0;i<index;i++){
                T cpu=original.get(i);
                String value=overrides.getProperty(key.apply(cpu));
                ranks.put(cpu,value==null?rank(previousNames[i]):clamp(Integer.parseInt(value)));
            }
            List<T> next=new ArrayList<>(original);
            next.sort((a,b)->Integer.compare(ranks.get(b),ranks.get(a)));
            ordered=next;
        }
        return ordered.iterator();
    }
}
