package dev.picoeconomy.service;

import dev.picoeconomy.service.BalanceService;
import org.bukkit.configuration.file.FileConfiguration;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public final class BalTopService {
    public static final class Entry {
        public final String name; public final long balance;
        public Entry(String name, long balance) { this.name = name; this.balance = balance; }
    }

    private final FileConfiguration cfg;
    private final BalanceService service;
    private List<Entry> cache = List.of();
    private Instant nextBuild = Instant.EPOCH;

    public BalTopService(FileConfiguration yamlBalances, BalanceService service) {
        this.cfg = yamlBalances;
        this.service = service;
    }

    public synchronized List<Entry> top(int limit, int cacheSeconds) {
        Instant now = Instant.now();
        if (now.isAfter(nextBuild)) {
            // rebuild from YAML: top-level keys are UUIDs
            List<Entry> all = new ArrayList<>();
            for (String key : cfg.getKeys(false)) {
                String balPath = key + ".balance";
                if (!cfg.contains(balPath)) continue;
                long bal = cfg.getLong(balPath, 0L);
                String name = cfg.getString(key + ".name", key);
                all.add(new Entry(name, bal));
            }
            all.sort(Comparator.comparingLong((Entry e) -> e.balance).reversed());
            cache = all;
            nextBuild = now.plusSeconds(Math.max(0, cacheSeconds));
        }
        return cache.stream().limit(limit).collect(Collectors.toList());
    }

    public int total() {
        return cache.size();
    }
}
