package dev.picoeconomy.command;

import dev.picoeconomy.PicoEconomyPlugin;
import dev.picoeconomy.service.BalTopService;
import dev.picoeconomy.util.MessageBundle;
import org.bukkit.command.*;

import java.util.List;
import java.util.Map;

public final class BalTopCommand implements CommandExecutor {
    private final PicoEconomyPlugin plugin;
    private final BalTopService service;
    private final MessageBundle msg;

    public BalTopCommand(PicoEconomyPlugin plugin, BalTopService service, MessageBundle msg) {
        this.plugin = plugin;
        this.service = service;
        this.msg = msg;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // --- Privacy enforcement ---
        boolean privateMode = plugin.getConfig().getBoolean("privacy.balances_private", false);
        boolean allowWhenPrivate = plugin.getConfig().getBoolean("privacy.allow_baltop_when_private", false);
        if (privateMode && !allowWhenPrivate
                && !sender.hasPermission("picoeconomy.see.others")
                && !sender.hasPermission("picoeconomy.admin")) {
            sender.sendMessage(msg.prefixed("baltop_disabled", Map.of()));
            return true;
        }

        // --- Check if baltop is enabled ---
        if (!plugin.getConfig().getBoolean("baltop.enabled", true)) {
            sender.sendMessage(msg.prefixed("baltop_disabled", Map.of()));
            return true;
        }

        int pageSize = plugin.getConfig().getInt("baltop.page_size", 10);
        int cacheSec = plugin.getConfig().getInt("baltop.cache_seconds", 30);
        int page = 1;
        if (args.length >= 1) {
            try {
                page = Math.max(1, Integer.parseInt(args[0]));
            } catch (NumberFormatException ignored) {}
        }

        // --- Fetch data ---
        List<BalTopService.Entry> top = service.top(page * pageSize, cacheSec);
        if (top.isEmpty()) {
            sender.sendMessage(msg.prefixed("baltop_empty", Map.of()));
            return true;
        }

        // --- Build list with formatting ---
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, top.size());
        sender.sendMessage(msg.prefixed("baltop_header", Map.of("page", page)));

        for (int i = start; i < end; i++) {
            var e = top.get(i);
            int rank = i + 1;
            sender.sendMessage(
                    msg.get("baltop_line")
                            .replace("{rank}", String.valueOf(rank))
                            .replace("{player}", e.name)
                            .replace("{amount}", plugin.currency().amount(e.balance))
            );
        }

        // --- Optional footer with summary ---
        int totalPages = (int) Math.ceil(top.size() / (double) pageSize);
        if (totalPages > 1) {
            sender.sendMessage("§7Page §e" + page + "§7 / §e" + totalPages);
        }

        return true;
    }
}
