package local.aepriority.mix;
import local.aepriority.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="appeng.client.gui.implementations.GuiCraftingCPU",remap=false)
public abstract class KeyMixin {
    @Inject(method="func_73869_a(CI)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
    private void aepriority$type(char c,int code,CallbackInfo ci){
        if(this instanceof HasPanel&&((HasPanel)this).aepriority$panel().keypress(c,code))ci.cancel();
    }
}
