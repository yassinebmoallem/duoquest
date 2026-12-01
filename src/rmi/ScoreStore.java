package rmi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


final class ScoreStore {

    private static final int MAX_KEPT = 100;
    private static final int MAX_TEAM_LENGTH = 40;
    private static final int MAX_RANK_LENGTH = 10;
    private static final String SEPARATOR = ";";

    private static final class Entry {
        final int score;
        final long time;
        final String rank;
        final String team;

        Entry(int score, long time, String rank, String team) {
            this.score = score;
            this.time = time;
            this.rank = rank;
            this.team = team;
        }
    }
    private static final Comparator<Entry> ORDER =
            Comparator.comparingInt((Entry e) -> e.score).reversed().thenComparingLong(e -> e.time);

    private final Path file;
    private final List<Entry> entries = new ArrayList<>();

    ScoreStore(Path file) {
        this.file = file;
        load();
    }

    synchronized void add(String team, int score, String rank) {
        entries.add(new Entry(score, System.currentTimeMillis(),
                clean(rank, MAX_RANK_LENGTH), clean(team, MAX_TEAM_LENGTH)));
        entries.sort(ORDER);
        while (entries.size() > MAX_KEPT) {
            entries.remove(entries.size() - 1);
        }
        save();
    }

    synchronized String[] top(int limit) {
        int n = Math.max(0, Math.min(limit, entries.size()));
        String[] lines = new String[n];
        for (int i = 0; i < n; i++) {
            Entry e = entries.get(i);
            lines[i] = (i + 1) + ". " + e.team + " - " + e.score + " (" + e.rank + ")";
        }
        return lines;
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split(SEPARATOR, 4);
                if (p.length < 4) {
                    continue;
                }
                try {
                    entries.add(new Entry(Integer.parseInt(p[0]), Long.parseLong(p[1]), p[2], p[3]));
                } catch (NumberFormatException ignored) {
                }
            }
            entries.sort(ORDER);
        } catch (IOException e) {
            System.err.println("[RMI-SERVICE] Could not read " + file + ": " + e.getMessage());
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Entry e : entries) {
            lines.add(e.score + SEPARATOR + e.time + SEPARATOR + e.rank + SEPARATOR + e.team);
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[RMI-SERVICE] Could not save " + file + ": " + e.getMessage());
        }
    }

    private static String clean(String text, int max) {
        String c = (text == null ? "" : text).replace(SEPARATOR, " ").replaceAll("\\p{Cntrl}", "").trim();
        if (c.isEmpty()) {
            c = "?";
        }
        return c.length() > max ? c.substring(0, max) : c;
    }
}