package com.nebulo.bounty.menu;

import com.nebulo.bounty.NebuloBounty;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BountyMenu {

    private final NebuloBounty plugin;

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Envanter boyutu, cam renkleri
    private static final int SIZE = 54;

    public BountyMenu(NebuloBounty plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("gui.title", "&6&lBounty Tablosu"));
        Inventory inv = Bukkit.createInventory(null, SIZE, title);

        // Cam border ekle
        Material borderMat = Material.valueOf(
                plugin.getConfig().getString("gui.border-color", "ORANGE_STAINED_GLASS_PANE"));
        ItemStack border = createGlassPane(borderMat);
        for (int i = 0; i < SIZE; i++) {
            if (isBorder(i)) {
                inv.setItem(i, border);
            }
        }

        // Sunucudaki online oyunculari ekle
        List<Player> onlinePlayers = new ArrayList<>(Bukkit.getOnlinePlayers());
        int slotIndex = 0;
        int[] contentSlots = getContentSlots();

        for (Player target : onlinePlayers) {
            if (slotIndex >= contentSlots.length) break;

            ItemStack head = createPlayerHead(target);
            inv.setItem(contentSlots[slotIndex], head);
            slotIndex++;
        }

        // Boss bar info item (slot 49 - orta alt)
        ItemStack infoItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta infoMeta = infoItem.getItemMeta();
        if (infoMeta != null) {
            infoMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&',
                    "&e&lBounty Sistemi"));
            List<String> infoLore = new ArrayList<>();
            infoLore.add("");
            infoLore.add(ChatColor.translateAlternateColorCodes('&',
                    "&7Oyuncu basina tiklayarak"));
            infoLore.add(ChatColor.translateAlternateColorCodes('&',
                    "&7bounty bilgilerini gorebilirsiniz."));
            infoLore.add("");
            infoLore.add(ChatColor.translateAlternateColorCodes('&',
                    "&e/bounty <oyuncu> <miktar> &7ile"));
            infoLore.add(ChatColor.translateAlternateColorCodes('&',
                    "&7odul koyabilirsiniz."));
            infoMeta.setLore(infoLore);
            infoItem.setItemMeta(infoMeta);
        }
        inv.setItem(49, infoItem);

        player.openInventory(inv);
    }

    public ItemStack createPlayerHead(Player target) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta == null) return head;

        meta.setOwningPlayer(target);
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&',
                "&e&l" + target.getName()));

        double bounty = plugin.getBountyManager().getBounty(target.getUniqueId());
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(ChatColor.translateAlternateColorCodes('&',
                "&7Oyuncu: &f" + target.getName()));
        lore.add(ChatColor.translateAlternateColorCodes('&',
                "&7UUID: &f" + target.getUniqueId().toString().substring(0, 8) + "..."));
        lore.add("");
        lore.add(ChatColor.translateAlternateColorCodes('&',
                "&7Guncel Bounty: &a" + plugin.getEconomyManager().format(bounty)));
        lore.add("");

        if (bounty > 0) {
            lore.add(ChatColor.translateAlternateColorCodes('&',
                    "&c&lDikkat! &eBu oyuncu uzerinde &a" +
                            plugin.getEconomyManager().format(bounty) + " &ebounty bulunmaktadir."));
        } else {
            lore.add(ChatColor.translateAlternateColorCodes('&',
                    "&7Uzerinde hic bounty bulunmuyor."));
        }

        lore.add("");
        lore.add(ChatColor.translateAlternateColorCodes('&',
                "&e/bounty " + target.getName() + " <miktar>"));
        meta.setLore(lore);
        head.setItemMeta(meta);
        return head;
    }

    private int[] getContentSlots() {
        return new int[]{
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };
    }

    private boolean isBorder(int slot) {
        if (slot < 9 || slot > 44) return true;
        if (slot % 9 == 0 || slot % 9 == 8) return true;
        return false;
    }

    private ItemStack createGlassPane(Material material) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            item.setItemMeta(meta);
        }
        return item;
    }
}
