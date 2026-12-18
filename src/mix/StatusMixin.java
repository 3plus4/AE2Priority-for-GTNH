package local.aepriority.mix;
import appeng.api.networking.crafting.ICraftingCPU;
import local.aepriority.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.nbt.NBTTagCompound;
@Mixin(targets="appeng.container.implementations.CraftingCPUStatus",remap=false)
public abstract class StatusMixin implements Located {
    @Unique private String aepriority$id="";
    public String aepriority$key(){return aepriority$id;}
    @Inject(method="<init>(Lappeng/api/networking/crafting/ICraftingCPU;I)V",at=@At("RETURN"),remap=false)
    private void aepriority$identity(ICraftingCPU cpu,int serial,CallbackInfo ci){aepriority$id=Position.key(cpu);}
    @Inject(method="writeToNBT",at=@At("RETURN"),remap=false)
    private void aepriority$write(NBTTagCompound tag,CallbackInfo ci){if(aepriority$id!=null&&!aepriority$id.isEmpty())tag.func_74778_a("aepriority_pos",aepriority$id);}
    @Inject(method="<init>(Lnet/minecraft/nbt/NBTTagCompound;)V",at=@At("RETURN"),remap=false)
    private void aepriority$read(NBTTagCompound tag,CallbackInfo ci){aepriority$id=tag.func_74779_i("aepriority_pos");}
}
