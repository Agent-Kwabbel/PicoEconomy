package dev.picoeconomy.command;

import dev.picoeconomy.PicoEconomyPlugin;
import dev.picoeconomy.pay.PendingPayments;
import dev.picoeconomy.service.BalanceService;
import dev.picoeconomy.util.MessageBundle;
import dev.picoeconomy.util.Players;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.util.Map;

public final class PayCommand implements CommandExecutor {
    private final BalanceService service;
    private final MessageBundle msg;
    private final PicoEconomyPlugin plugin;
    private final PendingPayments pending;

    public PayCommand(BalanceService service, MessageBundle msg, PicoEconomyPlugin plugin, PendingPayments pending) {
        this.service = service;
        this.msg = msg;
        this.plugin = plugin;
        this.pending = pending;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(msg.prefixed("pay_usage", Map.of()));
            return true;
        }
        if (args.length != 2) {
            sender.sendMessage(msg.prefixed("pay_usage", Map.of()));
            return true;
        }

        var cfg = plugin.getConfig();
        boolean allowOffline = cfg.getBoolean("transfers.allow_offline", true);
        long min = cfg.getLong("limits.min_transfer", 1L);
        long max = cfg.getLong("limits.max_transfer", Long.MAX_VALUE / 2);
        int warnPct = cfg.getInt("limits.warn_transfer_percent", 50);
        long cap = cfg.getLong("limits.max_balance", Long.MAX_VALUE / 2);

        OfflinePlayer target = Players.findByName(args[0]);
        if (target == null || target.getUniqueId() == null) {
            sender.sendMessage(msg.prefixed("player_not_found", Map.of()));
            return true;
        }
        if (!allowOffline && (!target.isOnline() || target.getPlayer() == null)) {
            sender.sendMessage(msg.prefixed("pay_offline_disallowed", Map.of()));
            return true;
        }
        if (target.getUniqueId().equals(p.getUniqueId())) {
            sender.sendMessage(msg.prefixed("no_self_pay", Map.of()));
            return true;
        }

        long amount;
        try {
            amount = Long.parseLong(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(msg.prefixed("invalid_amount", Map.of()));
            return true;
        }
        if (amount < min) {
            sender.sendMessage(msg.prefixed("pay_below_min", Map.of("min", plugin.currency().amount(min))));
            return true;
        }
        if (amount > max) {
            sender.sendMessage(msg.prefixed("pay_above_max", Map.of("max", plugin.currency().amount(max))));
            return true;
        }

        // Check receiver cap before doing anything heavy
        long targetBal = service.getBalance(target.getUniqueId());
        if (targetBal + amount > cap) {
            sender.sendMessage(msg.prefixed("pay_would_exceed_cap", Map.of()));
            return true;
        }

        // Warn flow if amount >= warn% of sender balance
        long senderBal = service.getBalance(p.getUniqueId());
        if (warnPct > 0 && senderBal > 0) {
            long threshold = (senderBal * warnPct) / 100;
            if (amount >= threshold) {
                // record pending payment and ask for confirmation
                var existing = pending.get(p.getUniqueId());
                if (existing != null) {
                    pending.clear(p.getUniqueId());
                    sender.sendMessage(msg.prefixed("pay_pending_replaced", Map.of()));
                }
                int windowSec = 15;
                pending.put(new PendingPayments.Pending(
                        p.getUniqueId(), target.getUniqueId(), amount, Instant.now().plusSeconds(windowSec)
                ));
                sender.sendMessage(msg.prefixed("pay_warn_confirm",
                        Map.of("pct", warnPct,
                                "amount", plugin.currency().amount(amount),
                                "balance", plugin.currency().amount(senderBal),
                                "seconds", windowSec)));

                return true;
            }
        }

        // Normal immediate payment (no warning needed)
        if (!service.pay(p.getUniqueId(), target.getUniqueId(), amount)) {
            sender.sendMessage(msg.prefixed("insufficient_funds", Map.of()));
            return true;
        }
        String tName = target.getName() != null ? target.getName() : service.getLastKnownName(target.getUniqueId());
        sender.sendMessage(msg.prefixed("pay_sent",
                Map.of("amount", plugin.currency().amount(amount), "target", tName)));
        if (target.isOnline() && target.getPlayer() != null) {
            target.getPlayer().sendMessage(msg.prefixed("pay_received",
                    Map.of("amount", plugin.currency().amount(amount), "source", p.getName())));
        }

        plugin.txLogger().log(
                "PAY",
                p.getUniqueId(),                 // src
                target.getUniqueId(),            // dst
                amount,
                0,                          // fee (add later if you implement fees)
                "player-pay"
        );

        return true;
    }
}
