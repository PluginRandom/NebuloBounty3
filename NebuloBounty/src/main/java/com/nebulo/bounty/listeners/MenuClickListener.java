package com.nebulo.bounty.listeners;

import com.nebulo.bounty.NebuloBounty;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class MenuClickListener implements Listener {

    private final NebuloBounty plugin;

    public MenuClickListener(NebuloBounty plugin) {
        this.plugin = plugin;
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Menu baslik kontrolu
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        String title = event.getView().getTitle();
        String menuTitle = plugin.getConfig().getString("gui.title", "&6&lBounty Tablosu")
                .replace("&", "\u00A7");

        if (title.equals(menuTitle)) {
            event.setCancelled(true);

            // Player head tiklamasi
            if (event.getCurrentItem() != null &&
                    event.getCurrentItem().getType().name().equals("PLAYER_HEAD")) {
                // Sadece bilgi gosterimi, islem yok (sadece goruntuleme)
                // Bounty koymak icin /bounty <oyuncu> <miktar> komutu kullanilir
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        String title = event.getView().getTitle();
        String menuTitle = plugin.getConfig().getString("gui.title", "&6&lBounty Tablosu")
                .replace("&", "\u00A7");

        if (title.equals(menuTitle)) {
            event.setCancelled(true);
        }
    }
}
