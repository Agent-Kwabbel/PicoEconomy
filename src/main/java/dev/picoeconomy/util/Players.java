package dev.picoeconomy.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

public final class Players {
    private Players() {}

    public static OfflinePlayer findByName(String name) {
        var exact = Bukkit.getPlayerExact(name);
        if (exact != null) return exact;
        for (OfflinePlayer p : Bukkit.getOfflinePlayers()) {
            if (p.getName() != null && p.getName().equalsIgnoreCase(name)) return p;
        }
        return null;
    }
}
