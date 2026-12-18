package skills;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class BlockBreakInfo {
    public final String blockKey;
    public final boolean usingShovel;
    public final BiConsumer<String, Integer> dropItem;
    public final Consumer<String> sendMessage;

    public BlockBreakInfo(String blockKey, boolean usingShovel,
                          BiConsumer<String, Integer> dropItem, Consumer<String> sendMessage) {
        this.blockKey = blockKey;
        this.usingShovel = usingShovel;
        this.dropItem = dropItem;
        this.sendMessage = sendMessage;
    }
}