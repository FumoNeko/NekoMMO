package events;

import master.NekoMMO;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.tool.ItemToolShovel;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.server.world.ServerPlayerController;
import net.minecraft.server.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import skills.BlockBreakInfo;
import skills.Skill;
import util.ItemLookup;

import java.util.Map;

@Mixin(ServerPlayerController.class)
public abstract class OnBlockBreak {
    // @Shadow lets the mixin use the target class's own fields.
    @Shadow private WorldServer thisWorld;
    @Shadow public Player player;

    @Unique private String nekommo$blockKey;
    @Unique private boolean nekommo$usingShovel;

    // Runs before the break, while the block still exists: record what it is and what's in hand.
    @Inject(method = "mineBlock", at = @At("HEAD"))
    private void nekommo$before(int x, int y, int z, Side side, CallbackInfoReturnable<Boolean> cir) {
        int id = thisWorld.getBlockId(x, y, z);
        Block<?> block = Blocks.getBlock(id);
        String key = (block == null) ? null : block.getKey();
        if (key != null && key.startsWith("tile.")) {
            key = key.substring("tile.".length());
        }
        nekommo$blockKey = key;

        ItemStack held = player.getHeldItem();
        nekommo$usingShovel = held != null && held.getItem() instanceof ItemToolShovel;
    }

    // Runs after the break: if it succeeded, tell the player's skills about it.
    @Inject(method = "mineBlock", at = @At("RETURN"))
    private void nekommo$after(int x, int y, int z, Side side, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || nekommo$blockKey == null) return;   // break failed, or air

        //debug
//        System.out.println("[nekoMMO] " + player.username + " broke " + nekommo$blockKey
//                + " shovel=" + nekommo$usingShovel);

        Map<String, Skill> skills = NekoMMO.playerData.getSkills(player.uuid);
        if (skills == null) return;

        BlockBreakInfo info = new BlockBreakInfo(nekommo$blockKey, nekommo$usingShovel,
                (itemName, amount) -> nekommo$dropItem(itemName, amount, x, y, z),
                message -> player.sendMessage(message));

        for (Skill s : skills.values()) {
            s.onBlockBreak(info);
        }
    }

    // Spawns a treasure in the world at the broken block's position.
    @Unique
    private void nekommo$dropItem(String itemName, int amount, int x, int y, int z) {
        ItemStack stack = nekommo$makeStack(itemName, amount);
        if (stack == null) {
            System.out.println("[nekoMMO] Unknown treasure item: " + itemName);
            return;
        }

        TilePos pos = new TilePos(x, y, z);
        if (EntityItem.enableItemClumping) {
            thisWorld.dropItem(pos, stack);
        } else {
            for (int i = 0; i < stack.stackSize; i++) {
                ItemStack single = stack.copy();
                single.stackSize = 1;
                thisWorld.dropItem(pos, single);
            }
        }
    }

    // Turns a name from treasures.yml (like "stick") into a stack. Returns null if there's no such item.
    @Unique
    private ItemStack nekommo$makeStack(String itemName, int amount) {
        return ItemLookup.make(itemName, amount);
    }
}