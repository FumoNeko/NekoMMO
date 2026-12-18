package data;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.*;

public final class TreasureTable {
    // block key -> treasures that can drop from it
    private final Map<String, List<Treasure>> bySource = new HashMap<>();

    @SuppressWarnings("unchecked")
    public static TreasureTable load(InputStream in, String skill) {
        TreasureTable table = new TreasureTable();
        Map<String, Object> root = new Yaml().load(in);
        if (root == null) return table;
        Map<String, Map<String, Object>> entries = (Map<String, Map<String, Object>>) root.get(skill);
        if (entries == null) return table;

        for (Map.Entry<String, Map<String, Object>> e : entries.entrySet()) {
            Map<String, Object> v = e.getValue();
            Treasure t = new Treasure(
                    e.getKey(),
                    ((Number) v.getOrDefault("amount", 1)).intValue(),
                    ((Number) v.getOrDefault("chance", 0)).doubleValue(),
                    ((Number) v.getOrDefault("min_level", 0)).intValue());
            List<String> from = (List<String>) v.get("from");
            if (from == null) continue;
            for (String block : from) {
                table.bySource.computeIfAbsent(block, k -> new ArrayList<>()).add(t);
            }
        }
        return table;
    }

    /** Each treasure this block can drop and this level has unlocked gets its own independent roll. */
    public List<Treasure> roll(String blockKey, int level, Random rng) {
        List<Treasure> won = new ArrayList<>();
        for (Treasure t : bySource.getOrDefault(blockKey, Collections.emptyList())) {
            if (level >= t.minLevel && rng.nextDouble() * 100 < t.chance) {
                won.add(t);
            }
        }
        return won;
    }
}