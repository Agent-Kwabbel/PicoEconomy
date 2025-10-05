package dev.picoeconomy.command;

import dev.picoeconomy.PicoEconomyPlugin;
import dev.picoeconomy.service.BalanceService;
import dev.picoeconomy.util.MessageBundle;
import dev.picoeconomy.util.Players;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.Map;

public final class BalanceCommand implements CommandExecutor {
    private final PicoEconomyPlugin plugin;
    private final BalanceService service;
    private final MessageBundle msg;

    public BalanceCommand(PicoEconomyPlugin plugin, BalanceService service, MessageBundle msg) {
        this.plugin = plugin;
        this.service = service;
        this.msg = msg;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // --- Self balance ---
        if (args.length == 0) {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(msg.prefixed("invalid_amount", Map.of())); // fallback for console
                return true;
            }
            long bal = service.getBalance(p.getUniqueId());
            sender.sendMessage(msg.prefixed("balance_self",
                    Map.of("amount", plugin.currency().amount(bal))));
            return true;
        }

        // --- Check privacy mode before showing others' balances ---
        boolean privateMode = plugin.getConfig().getBoolean("privacy.balances_private", false);
        if (privateMode
                && !sender.hasPermission("picoeconomy.see.others")
                && !sender.hasPermission("picoeconomy.admin")) {
            sender.sendMessage(msg.prefixed("balances_private_others", Map.of()));
            return true;
        }

        // --- Find target player ---
        OfflinePlayer target = Players.findByName(args[0]);
        if (target == null || target.getUniqueId() == null) {
            sender.sendMessage(msg.prefixed("player_not_found", Map.of()));
            return true;
        }

        // --- Send balance of target ---
        long bal = service.getBalance(target.getUniqueId());
        String name = target.getName() != null
                ? target.getName()
                : service.getLastKnownName(target.getUniqueId());

        sender.sendMessage(msg.prefixed("balance_other",
                Map.of("player", name, "amount", plugin.currency().amount(bal))));
        return true;
    }
}
