package events;

import master.NekoMMO;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

@Mixin(PlayerList.class)
public class OnPlayerLogout {
    @Inject(method = "playerLoggedOut", at = @At("HEAD"))
    private void nekommo$onLogout(PlayerServer player, CallbackInfo ci) {
        try {
            NekoMMO.playerData.logout(player.uuid);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}