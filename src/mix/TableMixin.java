package local.aepriority.mix;
import appeng.client.gui.AEBaseGui;
import appeng.client.gui.widgets.GuiCraftingCPUTable;
import local.aepriority.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="appeng.client.gui.implementations.GuiCraftingStatus",remap=false)
public abstract class TableMixin implements HasPanel {
    @Shadow public abstract GuiCraftingCPUTable getCPUTable();
    @Unique private Panel aepriority$editor;
    public Panel aepriority$panel(){
        if(aepriority$editor==null)aepriority$editor=new Panel();
        return aepriority$editor;
    }
    @Inject(method="func_73863_a(IIF)V",at=@At("RETURN"),require=1,remap=false)
    private void aepriority$paint(int x,int y,float partial,CallbackInfo ci){
        AEBaseGui gui=(AEBaseGui)(Object)this;
        aepriority$panel().draw(getCPUTable().getContainer(),gui.getGuiLeft(),gui.getGuiTop(),gui.getXSize(),gui.getYSize(),x,y);
    }
    @Inject(method="func_73864_a(III)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
    private void aepriority$click(int x,int y,int button,CallbackInfo ci){
        AEBaseGui gui=(AEBaseGui)(Object)this;
        if(aepriority$panel().click(getCPUTable().getContainer(),x-gui.getGuiLeft(),y-gui.getGuiTop(),button))ci.cancel();
    }
}
