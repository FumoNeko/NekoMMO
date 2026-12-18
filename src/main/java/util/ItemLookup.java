package util;

import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public final class ItemLookup {
    private ItemLookup() {}

    private static Map<String, Item> byName;   // "stick" -> Item, "cobweb" -> Item

    /** A stack of `amount` items for a name like "stick", or null if no item has that name. */
    public static synchronized ItemStack make(String name, int amount) {
        if (byName == null) byName = build();   // built on first use, once the game's items are registered
        Item item = byName.get(name.toLowerCase(Locale.ROOT));
        if (item == null) return null;
        return new ItemStack(item, amount);
    }

    private static Map<String, Item> build() {
        Map<String, Item> map = new HashMap<>();
        List<String> allIds = new ArrayList<>();
        for (Item item : Item.itemsList) {
            if (item == null) continue;
            String id = item.namespaceID.toString().toLowerCase(Locale.ROOT);
            allIds.add(id);
            // "minecraft:item/stick" -> "stick", "minecraft:block/cobweb" -> "cobweb"
            String shortName = id.substring(id.lastIndexOf('/') + 1);
            boolean isItem = id.contains(":item/");
            // when an item and a block share a short name, the item wins
            if (isItem || !map.containsKey(shortName)) map.put(shortName, item);
        }
        // the "I don't know what I'm doing so write every fucking item" method
        try {
            Collections.sort(allIds);
            Files.write(Paths.get("config", "item_names.txt"), allIds);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return map;
    }
}