package events;

import master.NekoMMO;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class OnServerStop {
    @Inject(method = "stopServer", at = @At("HEAD"))
    private void nekommo$onStop(CallbackInfo ci) {
        try {
            if (NekoMMO.autoSave != null) {
                NekoMMO.autoSave.stop();   // stops the timer, then does one final saveAll()
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}