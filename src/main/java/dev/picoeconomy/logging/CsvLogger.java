package dev.picoeconomy.logging;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class CsvLogger {
    private final JavaPlugin plugin;
    private volatile boolean enabled;
    private volatile boolean rotateDaily;
    private final Path dir;

    public CsvLogger(JavaPlugin plugin) {
        this.plugin = plugin;
        var cfg = plugin.getConfig();
        this.enabled = cfg.getBoolean("logging.transactions_csv", true);
        this.rotateDaily = cfg.getBoolean("logging.csv_rotate_daily", true);
        this.dir = plugin.getDataFolder().toPath().resolve("logs");
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
    }

    public void log(String type, UUID src, UUID dst, long amount, long fee, String reason) {
        if (!enabled) return;
        String fileName = rotateDaily
                ? "transactions-" + LocalDate.now().format(DateTimeFormatter.ISO_DATE) + ".csv"
                : "transactions.csv";
        Path file = dir.resolve(fileName);
        boolean headerNeeded = !Files.exists(file);
        try (var fw = new FileWriter(file.toFile(), true);
             var pw = new PrintWriter(fw)) {
            if (headerNeeded) {
                pw.println("ts,type,src_uuid,dst_uuid,amount,fee,reason");
            }
            String ts = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            pw.printf("%s,%s,%s,%s,%d,%d,%s%n", ts, type,
                    src != null ? src : "",
                    dst != null ? dst : "",
                    amount, fee, reason == null ? "" : reason.replace(',', ';'));
        } catch (IOException e) {
            plugin.getLogger().warning("CSV log write failed: " + e.getMessage());
        }
    }

    public void reload() {
        var cfg = plugin.getConfig();
        this.enabled     = cfg.getBoolean("logging.transactions_csv", true);
        this.rotateDaily = cfg.getBoolean("logging.csv_rotate_daily", true);
    }
}
