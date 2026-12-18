package local.aepriority;
import cpw.mods.fml.common.Mod;
@Mod(modid="ae2priority",name="AE2 CPU Priority Plus",version="0.5.0-alpha",acceptedMinecraftVersions="[1.7.10]",dependencies="required-after:appliedenergistics2")
public final class PriorityMod {
    @Mod.EventHandler public void start(cpw.mods.fml.common.event.FMLServerStartedEvent e){
        java.io.File root=net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory();
        WorldRules.open(root==null?null:root.toPath());
    }
    @Mod.EventHandler public void stop(cpw.mods.fml.common.event.FMLServerStoppedEvent e){WorldRules.open(null);}
}
