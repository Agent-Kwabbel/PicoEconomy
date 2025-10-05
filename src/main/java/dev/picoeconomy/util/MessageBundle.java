package dev.picoeconomy.util;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class MessageBundle {
    private final JavaPlugin plugin;
    private final File file;
    private FileConfiguration cfg;
    private final Map<String, String> cache = new HashMap<>();

    public MessageBundle(JavaPlugin plugin, String fileName) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), fileName);
        reload();
    }

    /** Reloads from disk (creates if missing). */
    public void reload() {
        if (!file.exists()) {
            plugin.saveResource(file.getName(), false);
        }
        cfg = YamlConfiguration.loadConfiguration(file);
        cache.clear();
        for (String key : cfg.getKeys(true)) {
            if (!cfg.isConfigurationSection(key)) {
                cache.put(key, ChatColor.translateAlternateColorCodes('&', cfg.getString(key, "")));
            }
        }
    }

    /** Gets a message or fallback. */
    public String get(String key) {
        return cache.getOrDefault(key, ChatColor.RED + "{" + key + "}");
    }

    /** Formats placeholders like {amount}, {player}, etc. */
    public String format(String key, Map<String, Object> vars) {
        String msg = get(key);
        for (var e : vars.entrySet()) {
            msg = msg.replace("{" + e.getKey() + "}", String.valueOf(e.getValue()));
        }
        return msg;
    }

    /** Shortcut to prefix + message */
    public String prefixed(String key, Map<String, Object> vars) {
        String prefix = get("prefix");
        return prefix + format(key, vars);
    }
}
