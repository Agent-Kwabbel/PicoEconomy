package dev.picoeconomy.util;

import org.bukkit.configuration.file.FileConfiguration;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyFormat {
    private final String nameSingular;
    private final String namePlural;
    private final String symbol;
    private final boolean grouping;
    private final boolean symbolSpace;
    private final NumberFormat nf;

    public CurrencyFormat(FileConfiguration cfg) {
        this.nameSingular = cfg.getString("currency.name_singular", "Coin");
        this.namePlural   = cfg.getString("currency.name_plural",   "Coins");
        this.symbol       = cfg.getString("currency.symbol",        "⛁");
        this.grouping     = cfg.getBoolean("format.grouping", true);
        this.symbolSpace  = cfg.getBoolean("format.symbol_space", false);

        nf = NumberFormat.getIntegerInstance(Locale.US); // integers only (no decimals)
        nf.setGroupingUsed(grouping);
        // ensure no decimals regardless of JVM default
        nf.setMaximumFractionDigits(0);
        nf.setMinimumFractionDigits(0);
    }

    /** e.g. ⛁12,345 (or ⛁ 12,345 if symbolSpace=true) */
    public String amount(long value) {
        String base = nf.format(value);
        return symbol + (symbolSpace ? " " : "") + base;
    }

    /** "Coin" vs "Coins" for plain text contexts (not used in messages with symbol). */
    public String unitName(long value) {
        return Math.abs(value) == 1 ? nameSingular : namePlural;
    }

    public String symbol() { return symbol; }
}
