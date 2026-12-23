package mms;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** In-memory records backed by a plain text file. */
public class MenteeStore {
    private final Path file;
    private final Map<String, Mentee> records = new LinkedHashMap<>();

    public MenteeStore(Path file) throws IOException {
        this.file = file;
        if (!Files.exists(file)) return;
        int number = 0;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            number++;
            if (line.isBlank()) continue;
            try {
                Mentee m = Mentee.fromLine(line);
                if (records.put(key(m.regNo()), m) != null)
                    throw new IllegalArgumentException("Duplicate register number.");
            } catch (IllegalArgumentException e) {
                // Stop rather than skip, so a later save cannot erase the bad line.
                throw new IOException(file + ", line " + number + ": " + e.getMessage(), e);
            }
        }
    }

    public List<Mentee> all() {
        return new ArrayList<>(records.values());
    }

    public void add(Mentee m) throws IOException {
        if (records.containsKey(key(m.regNo())))
            throw new IllegalArgumentException("Register number already exists.");
        Map<String, Mentee> next = new LinkedHashMap<>(records);
        next.put(key(m.regNo()), m);
        commit(next);
    }

    public void update(String oldRegNo, Mentee m) throws IOException {
        if (!key(oldRegNo).equals(key(m.regNo())) && records.containsKey(key(m.regNo())))
            throw new IllegalArgumentException("Register number already exists.");
        Map<String, Mentee> next = new LinkedHashMap<>();
        records.forEach((k, v) -> {
            Mentee item = k.equals(key(oldRegNo)) ? m : v;
            next.put(key(item.regNo()), item);
        });
        commit(next);
    }

    public void delete(String regNo) throws IOException {
        Map<String, Mentee> next = new LinkedHashMap<>(records);
        next.remove(key(regNo));
        commit(next);
    }

    /** Writes to a temp file first; memory changes only if the save succeeds. */
    private void commit(Map<String, Mentee> next) throws IOException {
        Path target = file.toAbsolutePath();
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), "mentees", ".tmp");
        Files.write(temp, next.values().stream().map(Mentee::toLine).toList(), StandardCharsets.UTF_8);
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        records.clear();
        records.putAll(next);
    }

    private static String key(String regNo) {
        return regNo.strip().toUpperCase(Locale.ROOT);
    }
}
