package local.aepriority;
import com.gtnewhorizon.gtnhmixins.*;
import java.util.*;
@LateMixin
public final class LateLoader implements ILateMixinLoader {
    public String getMixinConfig(){return "mixins.ae2priority.json";}
    public List<String> getMixins(Set<String> mods){
        if(cpw.mods.fml.relauncher.FMLLaunchHandler.side().isClient())return Arrays.asList("GridMixin","StatusMixin","TableMixin","KeyMixin","RowMixin");
        return Arrays.asList("GridMixin","StatusMixin");
    }
}
