package dev.picoeconomy.bootstrap;

import org.bukkit.configuration.file.FileConfiguration;

public final class StartupValidator {

    public static void validate(FileConfiguration cfg) {
        var errors = new StringBuilder();

        // No decimals allowed
        if (cfg.getBoolean(ConfigKeys.CURR_DECIMALS, false)) {
            errors.append("- currency.decimals must be false.\n");
        }

        long start = cfg.getLong(ConfigKeys.STARTING_BAL, 100);
        if (start < 0) errors.append("- starting_balance must be >= 0.\n");

        long maxBal = cfg.getLong(ConfigKeys.LIMIT_MAX_BAL, Long.MAX_VALUE / 2);
        long minXfer = cfg.getLong(ConfigKeys.LIMIT_MIN_XFER, 1);
        long maxXfer = cfg.getLong(ConfigKeys.LIMIT_MAX_XFER, 1_000_000);
        int warnPct  = cfg.getInt(ConfigKeys.LIMIT_WARN_PCT, 50);

        if (maxBal <= 0) errors.append("- limits.max_balance must be positive.\n");
        if (minXfer <= 0) errors.append("- limits.min_transfer must be positive.\n");
        if (maxXfer < minXfer) errors.append("- limits.max_transfer must be >= limits.min_transfer.\n");
        if (warnPct < 0 || warnPct > 100) errors.append("- limits.warn_transfer_percent must be 0..100.\n");

        boolean feeEnabled = cfg.getBoolean(ConfigKeys.FEE_ENABLED, false);
        double feePct = cfg.getDouble(ConfigKeys.FEE_PERCENT, 0.0);
        if (feeEnabled && (feePct < 0.0 || feePct > 100.0)) {
            errors.append("- transfers.fee.percent must be 0.0..100.0.\n");
        }

        String storageType = cfg.getString(ConfigKeys.STORAGE_TYPE, "yaml");
        if (!"yaml".equalsIgnoreCase(storageType)) {
            errors.append("- storage.type must be 'yaml' for this build.\n");
        }

        int page = cfg.getInt(ConfigKeys.BALTOP_PAGE, 10);
        int cache = cfg.getInt(ConfigKeys.BALTOP_CACHE, 30);
        if (page <= 0) errors.append("- baltop.page_size must be > 0.\n");
        if (cache < 0) errors.append("- baltop.cache_seconds must be >= 0.\n");

        if (errors.length() > 0) {
            throw new IllegalStateException("Invalid configuration:\n" + errors);
        }
    }

    private StartupValidator() {}
}
