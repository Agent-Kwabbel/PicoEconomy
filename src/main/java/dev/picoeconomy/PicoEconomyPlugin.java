package dev.picoeconomy;

import dev.picoeconomy.bootstrap.StartupValidator;
import dev.picoeconomy.service.BalanceService;
import dev.picoeconomy.command.BalanceCommand;
import dev.picoeconomy.command.PayCommand;
import dev.picoeconomy.command.EcoCommand;
import dev.picoeconomy.command.PayConfirmCommand;
import dev.picoeconomy.command.BalTopCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.plugin.java.JavaPlugin;
import dev.picoeconomy.util.MessageBundle;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.Objects;

public final class PicoEconomyPlugin extends JavaPlugin implements Listener {

    private File balancesFile;
    private FileConfiguration balancesCfg;
    private BalanceService balances;
    private long startingBalance;
    private MessageBundle messages;
    private dev.picoeconomy.pay.PendingPayments pending;
    private dev.picoeconomy.service.BalTopService balTop;
    private dev.picoeconomy.logging.CsvLogger txLogger;
    public dev.picoeconomy.logging.CsvLogger txLogger() { return txLogger; }
    private dev.picoeconomy.util.CurrencyFormat currency;
    public dev.picoeconomy.util.CurrencyFormat currency() { return currency; }

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.messages = new MessageBundle(this, "messages.yml");

        // 1) Strict config validation
        try {
            StartupValidator.validate(getConfig());
        } catch (IllegalStateException ex) {
            getLogger().severe(ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // 2) Read essentials
        this.startingBalance = getConfig().getLong("starting_balance", 100L);

        // 3) Load YAML storage (for now)
        this.balancesFile = new File(getDataFolder(), getConfig().getString("storage.file", "balances.yml"));
        if (!balancesFile.exists()) {
            balancesFile.getParentFile().mkdirs();
        }
        this.balancesCfg = YamlConfiguration.loadConfiguration(balancesFile);
        this.balances = new BalanceService(balancesCfg, this::saveBalances);

        // 4) Join listener (autocreate + name cache)
        getServer().getPluginManager().registerEvents(this, this);

        this.pending = new dev.picoeconomy.pay.PendingPayments();
        this.balTop = new dev.picoeconomy.service.BalTopService(balancesCfg, balances);

        this.txLogger = new dev.picoeconomy.logging.CsvLogger(this);

        this.currency = new dev.picoeconomy.util.CurrencyFormat(getConfig());

        // 5) Commands
        Objects.requireNonNull(getCommand("balance")).setExecutor(new BalanceCommand(this, balances, messages));
        Objects.requireNonNull(getCommand("pay")).setExecutor(new PayCommand(balances, messages, this, pending));
        Objects.requireNonNull(getCommand("eco")).setExecutor(new EcoCommand(this, balances, messages));
        Objects.requireNonNull(getCommand("payconfirm")).setExecutor(new PayConfirmCommand(balances, messages, this, pending));
        Objects.requireNonNull(getCommand("baltop")).setExecutor(new BalTopCommand(this, balTop, messages));

        getLogger().info("PicoEconomy enabled (strict mode, integers only).");
    }

    @Override
    public void onDisable() {
        saveBalances();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        if (!balances.hasAccount(id)) {
            balances.setBalance(id, startingBalance);
        }
        balances.setLastKnownName(id, e.getPlayer().getName());
    }

    private void saveBalances() {
        try {
            balancesCfg.save(balancesFile);
        } catch (IOException ex) {
            getLogger().severe("Failed to save balances.yml: " + ex.getMessage());
        }
    }

    public MessageBundle messages() {
        return messages;
    }
}
