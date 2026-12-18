package local.aepriority.mix;
import local.aepriority.*;
import appeng.client.gui.AEBaseGui;
import appeng.container.implementations.ContainerCPUTable;
import org.lwjgl.input.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.List;
import appeng.container.implementations.CraftingCPUStatus;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
@Mixin(targets="appeng.client.gui.widgets.GuiCraftingCPUTable",remap=false)
public abstract class RowMixin {
    @Unique private CraftingCPUStatus aepriority$row;
    @ModifyExpressionValue(method="drawFG(IIIIII)V",at=@At(value="INVOKE",target="Ljava/util/List;get(I)Ljava/lang/Object;",ordinal=0),require=1,remap=false)
    private Object aepriority$remember(Object row){
        aepriority$row=row instanceof CraftingCPUStatus?(CraftingCPUStatus)row:null;
        return row;
    }
    @ModifyArg(method="drawFG(IIIIII)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/FontRenderer;func_78276_b(Ljava/lang/String;III)I",ordinal=0),index=0,require=1,remap=false)
    private String aepriority$label(String text){return Badge.draw(aepriority$row,text);}

    @Shadow @Final private AEBaseGui parent;
    @Shadow public abstract CraftingCPUStatus hitCpu(int x,int y);
    @Shadow public abstract ContainerCPUTable getContainer();
    @Shadow private List<CraftingCPUStatus> getSortedCPUs(){throw new AssertionError();}
    @Unique private final View aepriority$view=new View();
    @Unique private CraftingCPUStatus aepriority$hover;
    @Unique private boolean aepriority$shift(){return Keyboard.isKeyDown(42)||Keyboard.isKeyDown(54);}
    @Inject(method="getSortedCPUs",at=@At("RETURN"),require=1,remap=false)
    private void aepriority$sort(CallbackInfoReturnable<List<CraftingCPUStatus>> ci){
        if(WorldRules.enabled())aepriority$view.order(ci.getReturnValue(),aepriority$shift());
    }
    @Inject(method="cycleSortMode",at=@At("HEAD"),remap=false)
    private void aepriority$original(boolean backwards,CallbackInfo ci){
        if(WorldRules.enabled()&&View.sort!=0)View.save(View.mode,0);
    }
    @Inject(method="cycleSortDirection",at=@At("HEAD"),cancellable=true,remap=false)
    private void aepriority$direction(boolean backwards,CallbackInfo ci){
        if(WorldRules.enabled()&&View.sort!=0){View.save(View.mode,3-View.sort);ci.cancel();}
    }
    @ModifyExpressionValue(method="drawFG(IIIIII)V",at=@At(value="INVOKE",target="Lappeng/client/gui/widgets/GuiCraftingCPUTable;hitCpu(II)Lappeng/container/implementations/CraftingCPUStatus;"),require=1,remap=false)
    private CraftingCPUStatus aepriority$capture(CraftingCPUStatus row){aepriority$hover=row;return row;}
    @ModifyArg(method="drawFG(IIIIII)V",at=@At(value="INVOKE",target="Lappeng/client/gui/AEBaseGui;drawTooltip(IILjava/lang/String;)V"),index=2,require=1,remap=false)
    private String aepriority$tip(String text){
        if(aepriority$hover==null||!WorldRules.enabled())return text;
        int v=View.rank(aepriority$hover);
        return text+"\n§f执行优先级 "+(v>0?"§6+":v<0?"§b":"§7")+v+"\n§7Shift + 滚轮调整，按住 Ctrl 每次 10";
    }
    @Inject(method="handleMouseInput(II)Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
    private void aepriority$wheel(int left,int top,CallbackInfoReturnable<Boolean> ci){
        if(!WorldRules.enabled()||Mouse.getEventDWheel()==0)return;
        if(parent instanceof HasPanel&&((HasPanel)parent).aepriority$panel().open){ci.setReturnValue(true);return;}
        if(!aepriority$shift())return;
        net.minecraft.client.Minecraft mc=net.minecraft.client.Minecraft.func_71410_x();
        int x=Mouse.getEventX()*parent.field_146294_l/mc.field_71443_c-left;
        int y=parent.field_146295_m-Mouse.getEventY()*parent.field_146295_m/mc.field_71440_d-1-top;
        CraftingCPUStatus row=hitCpu(x,y);
        if(row==null||!Panel.unique(getContainer(),Panel.key(row)))return;
        aepriority$view.freeze(getSortedCPUs());
        View.adjust(row,Mouse.getEventDWheel(),AEBaseGui.isCtrlKeyDown());
        ci.setReturnValue(true);
    }
}
