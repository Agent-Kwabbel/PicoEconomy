package dev.picoeconomy.bootstrap;

public final class ConfigKeys {
    private ConfigKeys() {}
    public static final String CURR_DECIMALS = "currency.decimals";
    public static final String STARTING_BAL = "starting_balance";
    public static final String LIMIT_MAX_BAL = "limits.max_balance";
    public static final String LIMIT_MIN_XFER = "limits.min_transfer";
    public static final String LIMIT_MAX_XFER = "limits.max_transfer";
    public static final String LIMIT_WARN_PCT = "limits.warn_transfer_percent";
    public static final String XFER_ALLOW_OFFLINE = "transfers.allow_offline";
    public static final String FEE_ENABLED = "transfers.fee.enabled";
    public static final String FEE_PERCENT = "transfers.fee.percent";
    public static final String BALTOP_PAGE = "baltop.page_size";
    public static final String BALTOP_CACHE = "baltop.cache_seconds";
    public static final String STORAGE_TYPE = "storage.type";
    public static final String STORAGE_FILE = "storage.file";
}
