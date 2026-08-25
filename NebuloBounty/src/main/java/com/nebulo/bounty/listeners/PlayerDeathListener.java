package com.nebulo.bounty.listeners;

import com.nebulo.bounty.NebuloBounty;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {

    private final NebuloBounty plugin;

    public PlayerDeathListener(NebuloBounty plugin) {
        this.plugin = plugin;
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Ses efektleri, mesajlari
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        double bounty = plugin.getBountyManager().getBounty(victim.getUniqueId());
        if (bounty <= 0) return;

        // Bounty miktarini formatlanmis haliyle hazirla
        String formattedAmount = plugin.getEconomyManager().format(bounty);

        if (killer != null && !killer.getUniqueId().equals(victim.getUniqueId())) {
            // Baska bir oyuncu tarafindan olduruldu -> Katil odulu alir
            plugin.getEconomyManager().deposit(killer, bounty);

            // Kurbanin bounty degerini sifirla
            plugin.getBountyManager().setBounty(victim.getUniqueId(), 0.0);

            // Katil'e detayli bildirim + ses
            killer.sendMessage("");
            killer.sendMessage("§a§l[KillReward] §e" + victim.getName() + " §coyuncusunu §eledin!");
            killer.sendMessage("§a§l[KillReward] §eUzerindeki bounty: §a" + formattedAmount);
            killer.sendMessage("§a§l[KillReward] §eHesabina §a" + formattedAmount + " §eeklendi!");
            killer.sendMessage("");
            killer.playSound(killer.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);

        } else {
            // Intihar / Lav / Dusme / /kill -> Kendi hesabina iade
            plugin.getEconomyManager().deposit(victim, bounty);

            // Bounty'yi sifirla
            plugin.getBountyManager().setBounty(victim.getUniqueId(), 0.0);

            // Kurban'a bildirim
            victim.sendMessage("");
            victim.sendMessage("§a§l[Bounty] §eIntihar ettigin icin uzerindeki bounty kendi hesabina iade edildi!");
            victim.sendMessage("§a§l[Bounty] §eIade edilen: §a" + formattedAmount);
            victim.sendMessage("");
        }
    }
}
