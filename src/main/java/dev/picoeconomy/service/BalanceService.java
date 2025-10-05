package dev.picoeconomy.service;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.UUID;

public final class BalanceService {
    private final FileConfiguration cfg;
    private final Runnable save;

    public BalanceService(FileConfiguration cfg, Runnable save) {
        this.cfg = cfg;
        this.save = save;
    }

    public synchronized boolean hasAccount(UUID id) {
        return cfg.contains(path(id, "balance"));
    }

    public synchronized long getBalance(UUID id) {
        return cfg.getLong(path(id, "balance"), 0L);
    }

    public synchronized void setBalance(UUID id, long amount) {
        cfg.set(path(id, "balance"), clampNonNegative(amount));
        save.run();
    }

    public synchronized boolean withdraw(UUID id, long amount) {
        if (amount <= 0) return false;
        long cur = getBalance(id);
        if (cur < amount) return false;
        cfg.set(path(id, "balance"), cur - amount);
        save.run();
        return true;
    }

    public synchronized void deposit(UUID id, long amount) {
        if (amount <= 0) return;
        long cur = getBalance(id);
        cfg.set(path(id, "balance"), safeAdd(cur, amount));
        save.run();
    }

    public synchronized boolean pay(UUID from, UUID to, long amount) {
        if (from.equals(to) || amount <= 0) return false;
        if (!withdraw(from, amount)) return false;
        deposit(to, amount);
        return true;
    }

    public synchronized void setLastKnownName(UUID id, String name) {
        cfg.set(path(id, "name"), name);
        save.run();
    }

    public synchronized String getLastKnownName(UUID id) {
        return cfg.getString(path(id, "name"), id.toString());
    }

    private static String path(UUID id, String key) {
        return id.toString() + "." + key;
    }

    private static long safeAdd(long a, long b) {
        long r = a + b;
        if (((a ^ r) & (b ^ r)) < 0) { // overflow check
            return Long.MAX_VALUE;
        }
        return r < 0 ? 0 : r;
    }

    private static long clampNonNegative(long v) {
        return v < 0 ? 0 : v;
    }
}
