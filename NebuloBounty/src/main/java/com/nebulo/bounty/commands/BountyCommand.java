package com.nebulo.bounty.commands;

import com.nebulo.bounty.NebuloBounty;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BountyCommand implements CommandExecutor, TabCompleter {

    private final NebuloBounty plugin;

    public BountyCommand(NebuloBounty plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cBu komut sadece oyuncular tarafindan kullanilabilir.");
            return true;
        }

        Player player = (Player) sender;

        // /bounty - GUI menusunu ac
        if (args.length == 0) {
            plugin.getBountyMenu().open(player);
            return true;
        }

        // /bounty list - Aktif bounty listesi
        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            handleList(player);
            return true;
        }

        // /bounty top - Top 10 siralamasi
        if (args.length == 1 && args[0].equalsIgnoreCase("top")) {
            handleTop(player);
            return true;
        }

        // /bounty <oyuncu> <miktar> - Bounty koy
        if (args.length == 2) {
            return handlePlaceBounty(player, args[0], args[1]);
        }

        player.sendMessage(plugin.getMessage("usage"));
        return true;
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: List mesajlari
    private void handleList(Player player) {
        var allBounties = plugin.getBountyManager().getAllBounties();

        if (allBounties.isEmpty()) {
            player.sendMessage(plugin.getMessage("bounty-list-empty"));
            return;
        }

        player.sendMessage(plugin.getMessage("bounty-list-title"));
        for (var entry : allBounties.entrySet()) {
            String name = Bukkit.getOfflinePlayer(entry.getKey()).getName();
            if (name == null) name = "Bilinmeyen";
            player.sendMessage(plugin.getMessage("bounty-list-entry",
                    "{player}", name,
                    "{amount}", plugin.getEconomyManager().format(entry.getValue())));
        }
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Top listesi limiti
    private void handleTop(Player player) {
        var topBounties = plugin.getBountyManager().getTopBounties(10);

        if (topBounties.isEmpty()) {
            player.sendMessage(plugin.getMessage("bounty-top-empty"));
            return;
        }

        player.sendMessage(plugin.getMessage("bounty-top-title"));
        int rank = 1;
        for (var entry : topBounties) {
            String name = Bukkit.getOfflinePlayer(entry.getKey()).getName();
            if (name == null) name = "Bilinmeyen";
            player.sendMessage(plugin.getMessage("bounty-top-entry",
                    "{rank}", String.valueOf(rank),
                    "{player}", name,
                    "{amount}", plugin.getEconomyManager().format(entry.getValue())));
            rank++;
        }
    }

    private boolean handlePlaceBounty(Player player, String targetName, String amountStr) {
        if (!player.hasPermission("nebulo.bounty.place")) {
            player.sendMessage("§cBu komutu kullanma yetkiniz yok!");
            return true;
        }

        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            player.sendMessage(plugin.getMessage("player-not-found"));
            return true;
        }

        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(plugin.getMessage("self-target"));
            return true;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            player.sendMessage(plugin.getMessage("invalid-amount"));
            return true;
        }

        if (amount <= 0) {
            player.sendMessage(plugin.getMessage("invalid-amount"));
            return true;
        }

        if (!plugin.getEconomyManager().has(player, amount)) {
            player.sendMessage(plugin.getMessage("no-money",
                    "{amount}", plugin.getEconomyManager().format(amount)));
            return true;
        }

        // Para dus
        plugin.getEconomyManager().withdraw(player, amount);

        // Bounty ekle
        plugin.getBountyManager().addBounty(target.getUniqueId(), amount);

        // Sadece koyan oyuncuya mesaj
        player.sendMessage(plugin.getMessage("bounty-placed",
                "{player}", target.getName(),
                "{amount}", plugin.getEconomyManager().format(amount)));

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            String input = args[0].toLowerCase();
            // Oyuncu isimleri + alt komutlar
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(input)) {
                    completions.add(p.getName());
                }
            }
            for (String sub : List.of("list", "top")) {
                if (sub.startsWith(input)) {
                    completions.add(sub);
                }
            }
            return completions;
        }

        if (args.length == 2) {
            String input = args[1].toLowerCase();
            for (String suggestion : List.of("100", "500", "1000", "5000", "10000")) {
                if (suggestion.startsWith(input)) {
                    completions.add(suggestion);
                }
            }
            return completions;
        }

        return completions;
    }
}
