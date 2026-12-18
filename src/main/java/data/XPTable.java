package data;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public final class XPTable {
    private final Map<String, Integer> values = new HashMap<>();

    /** Reads the file's skill -> block -> xp layout into a flat map keyed like "excavation.dirt". */
    public static XPTable load(InputStream in) {
        Map<String, Map<String, Number>> yaml = new Yaml().load(in);
        XPTable table = new XPTable();
        if (yaml == null) return table;   // empty file
        for (String skill : yaml.keySet()) {
            for (Map.Entry<String, Number> e : yaml.get(skill).entrySet()) {
                table.values.put(skill + "." + e.getKey(), e.getValue().intValue());
            }
        }
        return table;
    }

    /** Base XP for this skill/block pair, or 0 if it has no entry. */
    public int get(String skill, String block) {
        return values.getOrDefault(skill + "." + block, 0);
    }
}