package dev.picoeconomy.command;

import dev.picoeconomy.PicoEconomyPlugin;
import dev.picoeconomy.pay.PendingPayments;
import dev.picoeconomy.service.BalanceService;
import dev.picoeconomy.util.MessageBundle;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.Map;

public final class PayConfirmCommand implements CommandExecutor {
    private final BalanceService service;
    private final MessageBundle msg;
    private final PicoEconomyPlugin plugin;
    private final PendingPayments pending;

    public PayConfirmCommand(BalanceService service, MessageBundle msg, PicoEconomyPlugin plugin, PendingPayments pending) {
        this.service = service; this.msg = msg; this.plugin = plugin; this.pending = pending;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(msg.prefixed("pay_confirm_expired", Map.of()));
            return true;
        }
        var pend = pending.get(p.getUniqueId());
        if (pend == null || pend.expired()) {
            pending.clear(p.getUniqueId());
            sender.sendMessage(msg.prefixed("pay_confirm_expired", Map.of()));
            return true;
        }

        // re-check receiver cap and sender funds right now
        long cap = plugin.getConfig().getLong("limits.max_balance", Long.MAX_VALUE / 2);
        long targetBal = service.getBalance(pend.to);
        if (targetBal + pend.amount > cap) {
            sender.sendMessage(msg.prefixed("pay_would_exceed_cap", Map.of()));
            pending.clear(p.getUniqueId());
            return true;
        }
        if (!service.pay(p.getUniqueId(), pend.to, pend.amount)) {
            sender.sendMessage(msg.prefixed("insufficient_funds", Map.of()));
            pending.clear(p.getUniqueId());
            return true;
        }

        OfflinePlayer target = plugin.getServer().getOfflinePlayer(pend.to);
        String tName = target.getName() != null ? target.getName() : service.getLastKnownName(pend.to);
        sender.sendMessage(msg.prefixed("pay_confirm_ok",
                Map.of("amount", plugin.currency().amount(pend.amount), "target", tName)));
        if (target.isOnline() && target.getPlayer() != null) {
            target.getPlayer().sendMessage(msg.prefixed("pay_received",
                    Map.of("amount", plugin.currency().amount(pend.amount), "source", p.getName())));
        }

        plugin.txLogger().log(
                "PAY",
                p.getUniqueId(),
                pend.to,
                pend.amount,
                0,
                "player-pay-confirm"
        );


        pending.clear(p.getUniqueId());
        return true;
    }
}
