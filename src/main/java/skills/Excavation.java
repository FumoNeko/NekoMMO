package skills;

import data.Treasure;
import master.NekoMMO;

import java.util.Random;

public class Excavation extends Skill {
    private static final Random RNG = new Random();

    @Override
    public void onBlockBreak(BlockBreakInfo info) {
        if (!info.usingShovel) return;

        int xp = NekoMMO.xpTable.get("excavation", info.blockKey);
        if (xp <= 0) return;

        if (addXP(xp) > 0) {
            info.sendMessage.accept(getName() + " leveled up to " + getLevel() + "!");
        }

        // read the level after the XP, so a level-up on this block counts right away
        for (Treasure t : NekoMMO.treasures.roll(info.blockKey, getLevel(), RNG)) {
            info.dropItem.accept(t.item, t.amount);
        }
    }

    @Override
    public String getName() { return "Excavation"; }
}