package dev.picoeconomy.command;

import dev.picoeconomy.PicoEconomyPlugin;
import dev.picoeconomy.service.BalanceService;
import dev.picoeconomy.util.MessageBundle;
import dev.picoeconomy.util.Players;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Map;
import java.util.UUID;

public final class EcoCommand implements CommandExecutor {
    private final PicoEconomyPlugin plugin;
    private final BalanceService service;
    private final MessageBundle msg;

    public EcoCommand(PicoEconomyPlugin plugin, BalanceService service, MessageBundle msg) {
        this.plugin = plugin;
        this.service = service;
        this.msg = msg;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("picoeconomy.admin")) {
            sender.sendMessage(msg.prefixed("no_permission", Map.of()));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            plugin.messages().reload();
            plugin.txLogger().reload();
            sender.sendMessage(msg.prefixed("reloaded", Map.of()));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(usage());
            return true;
        }

        final String sub = args[0].toLowerCase();
        final String targetName = args[1];

        // /eco balance <player>
        if (sub.equals("balance")) {
            OfflinePlayer target = Players.findByName(targetName);
            if (target == null || target.getUniqueId() == null) {
                sender.sendMessage(msg.prefixed("player_not_found", Map.of()));
                return true;
            }
            long bal = service.getBalance(target.getUniqueId());
            sender.sendMessage(msg.prefixed("eco_show_balance",
                    Map.of("player", displayName(target), "amount", plugin.currency().amount(bal))));
            return true;
        }

        // All other subs require a valid player and possibly an amount
        OfflinePlayer target = Players.findByName(targetName);
        if (target == null || target.getUniqueId() == null) {
            sender.sendMessage(msg.prefixed("player_not_found", Map.of()));
            return true;
        }
        UUID id = target.getUniqueId();

        switch (sub) {
            case "reset": {
                long start = plugin.getConfig().getLong("starting_balance", 100L);
                long clamped = clampToMax(start);
                service.setBalance(id, clamped);
                sender.sendMessage(msg.prefixed("eco_reset",
                        Map.of("player", displayName(target), "amount", plugin.currency().amount(clamped))));
                return true;
            }

            case "set":
            case "give":
            case "take": {
                if (args.length != 3) {
                    sender.sendMessage(usage());
                    return true;
                }
                Long amount = parsePositiveLong(args[2]);
                if (amount == null) {
                    sender.sendMessage(msg.prefixed("invalid_amount", Map.of()));
                    return true;
                }

                if (sub.equals("set")) {
                    long clamped = clampToMax(amount);
                    service.setBalance(id, clamped);
                    sender.sendMessage(msg.prefixed("eco_set",
                            Map.of("player", displayName(target), "amount", plugin.currency().amount(clamped))));
                    return true;
                }

                if (sub.equals("give")) {
                    long before = service.getBalance(id);
                    long after = clampToMax(before + amount);
                    long delta = Math.max(0, after - before);
                    if (delta == 0) {
                        sender.sendMessage(msg.prefixed("eco_give_nochange",
                                Map.of("player", displayName(target))));
                        return true;
                    }
                    service.setBalance(id, after);
                    sender.sendMessage(msg.prefixed("eco_give",
                            Map.of("player", displayName(target),
                                   "amount", plugin.currency().amount(delta),
                                   "new_balance", plugin.currency().amount(after))));
                    return true;
                }

                // take
                long before = service.getBalance(id);
                long delta = Math.min(before, amount);
                long after = before - delta;
                service.setBalance(id, after);
                sender.sendMessage(msg.prefixed("eco_take",
                        Map.of("player", displayName(target),
                               "amount", plugin.currency().amount(delta),
                               "new_balance", plugin.currency().amount(after))));
                return true;
            }

            default:
                sender.sendMessage(usage());
                return true;
        }
    }

    private String usage() {
        // Lines come from messages.yml so you can localize/change formatting
        return String.join("\n",
                msg.prefixed("eco_usage_header", Map.of()),
                msg.get("eco_usage_balance"),
                msg.get("eco_usage_set"),
                msg.get("eco_usage_give"),
                msg.get("eco_usage_take"),
                msg.get("eco_usage_reset"),
                msg.get("eco_usage_reload")
        );
    }

    private static Long parsePositiveLong(String s) {
        try {
            long v = Long.parseLong(s);
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private long clampToMax(long value) {
        long max = plugin.getConfig().getLong("limits.max_balance", Long.MAX_VALUE / 2);
        if (value < 0) return 0;
        return (value > max) ? max : value;
    }

    private String displayName(OfflinePlayer p) {
        return (p.getName() != null) ? p.getName()
                : service.getLastKnownName(p.getUniqueId());
    }
}
