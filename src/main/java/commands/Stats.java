package commands;

import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import master.NekoMMO;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.command.CommandSource;
import skills.Skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Stats {
    private Stats() {}

    /** The "stats" node, to be attached under /nekommo. */
    public static ArgumentBuilderLiteral<CommandSource> node() {
        return ArgumentBuilderLiteral.<CommandSource>literal("stats")
                .executes(c -> run(c.getSource()));
    }

    private static int run(CommandSource source) {
        Player sender = source.getSender();
        if (sender == null) {
            source.sendMessage("Only players have stats!");
            return 0;
        }

        Map<String, Skill> skills = NekoMMO.playerData.getSkills(sender.uuid);
        if (skills == null) {
            source.sendMessage("Your stats aren't loaded!");
            return 0;
        }

        List<String> lines = build(skills);
        if (source.messageMayBeMultiline()) {
            for (String line : lines) source.sendMessage(line);
        } else {
            source.sendMessage(String.join(" | ", lines));
        }
        return 1;
    }

    /** Turns a player's skills into lines of text. */
    static List<String> build(Map<String, Skill> skills) {
        List<String> lines = new ArrayList<>();
        lines.add("--- nekoMMO stats ---");
        for (Map.Entry<String, Skill> e : skills.entrySet()) {
            Skill s = e.getValue();
            int level, xp;
            synchronized (s) {   // read both numbers together
                level = s.getLevel();
                xp = s.getXP();
            }
            String name = e.getKey().substring(0, 1).toUpperCase() + e.getKey().substring(1);
            if (level >= Skill.MAX_LEVEL) {
                lines.add(name + ": level " + level + " (MAX)");
            } else {
                lines.add(name + ": level " + level + " (" + xp + "/" + Skill.linearCurve(level) + " XP)");
            }
        }
        return lines;
    }
}