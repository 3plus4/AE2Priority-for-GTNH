package local.aepriority.mix;
import java.util.Iterator;
import appeng.api.networking.crafting.ICraftingCPU;
import local.aepriority.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(targets="appeng.me.cache.CraftingGridCache",remap=false)
public abstract class GridMixin {
    @Unique private Order<ICraftingCPU> aepriority$order;

    @ModifyExpressionValue(method="onUpdateTick()V",remap=false,require=1,allow=1,
        slice=@Slice(from=@At(value="FIELD",target="Lappeng/me/cache/CraftingGridCache;craftingCPUClusters:Ljava/util/Set;"),
                     to=@At(value="INVOKE",target="Lappeng/me/cluster/implementations/CraftingCPUCluster;tryExtractItems()V")),
        at=@At(value="INVOKE",target="Ljava/util/Set;iterator()Ljava/util/Iterator;"))
    private Iterator<ICraftingCPU> aepriority$execution(Iterator<ICraftingCPU> cpus) {
        if(aepriority$order==null) aepriority$order=Factory.create();
        Iterator<ICraftingCPU> result=aepriority$order.apply(cpus);
        aepriority$ready=true;
        return result;
    }

    @Unique private boolean aepriority$ready;
    @Inject(method="updateCPUClusters()V",at=@At("HEAD"),remap=false,require=1)
    private void aepriority$invalidate(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        aepriority$ready=false;
    }
    @ModifyExpressionValue(method="injectItems(Lappeng/api/storage/data/IAEStack;Lappeng/api/config/Actionable;Lappeng/api/networking/security/BaseActionSource;)Lappeng/api/storage/data/IAEStack;",at=@At(value="INVOKE",target="Ljava/util/Set;iterator()Ljava/util/Iterator;"),require=1,allow=1,remap=false)
    private Iterator<ICraftingCPU> aepriority$returned(Iterator<ICraftingCPU> cpus){
        if(!aepriority$ready)return aepriority$execution(cpus);
        return aepriority$order.cached(cpus);
    }
}
