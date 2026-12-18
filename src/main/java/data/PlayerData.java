package data;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import skills.Skill;
import skills.Excavation;

import java.util.*;
import java.nio.file.*;
import java.io.*;


public class PlayerData {
    private final Path file;

    // global map of online players by UUID holding their skill objects
    private final Map<UUID, Map<String, Skill>> online = new HashMap<>();

    // constructor that spawns with a path to the file
    public PlayerData(Path file) throws IOException {
        this.file = file;
        // if PlayerData.yml doesn't exist, create it
        if (!Files.exists(file)) {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.createFile(file);
        }
    }

    // Skills a player starts with, initialize their record in the file
    private static Map<String, Skill> newSkillSet() {
        Map<String,Skill> set = new LinkedHashMap<>(); // why Linked HashMap?
        set.put("excavation", new Excavation());
        return set;
    }

    // ---- what the hooks call ----

    /** null if the player isn't online / hasn't been through login() */
    public synchronized Map<String, Skill> getSkills(UUID id) {
        return online.get(id);
    }

    // synchronized is like mutex lock, prevents race conditions
    public synchronized void login(UUID id, String name) throws IOException {
        Map<String, Map<String, Object>> raw = readFile();
        Map<String, Skill> skills = newSkillSet();
        Map<String, Object> record = raw.get(id.toString());

        if (record == null) {
            // never seen: create their entry in the file
            record = new LinkedHashMap<>();
            record.put("name", name);
            raw.put(id.toString(), record);
            mergeInto(raw, id, skills);
            writeFile(raw);
        } else {
            // seen before: load their saved values into fresh skill objects
            @SuppressWarnings("unchecked")
            Map<String, Map<String, Number>> saved = (Map<String, Map<String, Number>>) record.get("skills");
            if (saved != null) {
                for (Map.Entry<String, Map<String, Number>> e : saved.entrySet()) {
                    Skill skill = skills.get(e.getKey());
                    if (skill == null) continue; // skill that no longer exists
                    skill.setLevel(e.getValue().getOrDefault("level", 0).intValue());
                    skill.setXP(e.getValue().getOrDefault("xp", 0).intValue());
                }
            }
            if (!name.equals(record.get("name"))) { // username changed since last time
                record.put("name", name);
                writeFile(raw);
            }
        }
        online.put(id, skills);
    }

    public synchronized void logout(UUID id) throws IOException {
        Map<String, Skill> skills = online.get(id);
        if (skills == null) return;
        Map<String, Map<String, Object>> raw = readFile();
        mergeInto(raw, id, skills);
        writeFile(raw);
        online.remove(id); // only removed once the write succeeded
    }

    /** the timer and the server shutdown call this: one read, one write, all online players */
    public synchronized void saveAll() throws IOException {
        if (online.isEmpty()) return;
        Map<String, Map<String, Object>> raw = readFile();
        for (Map.Entry<UUID, Map<String, Skill>> e : online.entrySet()) {
            mergeInto(raw, e.getKey(), e.getValue());
        }
        writeFile(raw);
    }

    // ---- file handling ----

    private Map<String, Map<String, Object>> readFile() throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            Map<String, Map<String, Object>> raw = new Yaml().load(in);
            return raw == null ? new LinkedHashMap<>() : raw;   // empty file loads as null
        }
    }

    private void writeFile(Map<String, Map<String, Object>> raw) throws IOException {
        DumperOptions opts = new DumperOptions();
        opts.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);

        // write to a temp file, then swap, so a crash mid-write can't corrupt the real file
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try (Writer w = Files.newBufferedWriter(tmp)) {
            new Yaml(opts).dump(raw, w);
        }
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    // copies one player's current values into the raw map
    @SuppressWarnings("unchecked")
    private static void mergeInto(Map<String, Map<String, Object>> raw, UUID id, Map<String, Skill> skills) {
        Map<String, Object> record = raw.computeIfAbsent(id.toString(), k -> new LinkedHashMap<>());
        Map<String, Object> fileSkills =
                (Map<String, Object>) record.computeIfAbsent("skills", k -> new LinkedHashMap<String, Object>());
        for (Map.Entry<String, Skill> s : skills.entrySet()) {
            Skill skill = s.getValue();
            Map<String, Integer> values = new LinkedHashMap<>();
            synchronized (skill) {                       // take the skill's lock
                values.put("level", skill.getLevel());   // both reads happen together
                values.put("xp", skill.getXP());
            }
            fileSkills.put(s.getKey(), values);
        }
    }
}