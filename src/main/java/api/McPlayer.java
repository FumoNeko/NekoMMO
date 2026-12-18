package api;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;   // confirm this import with Alt+Enter
import net.minecraft.core.world.pos.TilePos;
import util.ItemLookup;

import java.util.UUID;

public final class McPlayer {
    private final Player handle;   // the real BTA player

    public McPlayer(Player handle) {
        this.handle = handle;
    }

    public UUID uuid()   { return handle.uuid; }
    public String name() { return handle.username; }

    public void sendMessage(String text) {
        // TODO: the real chat call (see below)
    }

    /** Drops an item by name (like "stick") at a block position in this player's world. */
    public void dropItem(String itemName, int amount, int x, int y, int z) {
        ItemStack stack = ItemLookup.make(itemName, amount);
        if (stack == null) {
            System.out.println("[nekoMMO] Unknown treasure item: " + itemName);
            return;
        }
        World world = handle.world;   // TODO: confirm the field name on Entity
        world.dropItem(new TilePos(x, y, z), stack);   // the same call the game's own drop loop uses
    }
}