package com.nebulo.bounty.managers;

import com.nebulo.bounty.NebuloBounty;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EconomyManager {

    private final NebuloBounty plugin;
    private Economy vaultEconomy = null;
    private boolean useVault = false;

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Varsayilan bakiye
    private static final double STARTING_BALANCE = 0.0;
    private static final double MIN_BALANCE = 0.0;

    private final ConcurrentHashMap<UUID, Double> internalBalances = new ConcurrentHashMap<>();

    public EconomyManager(NebuloBounty plugin) {
        this.plugin = plugin;
        setupVault();
        if (!useVault) {
            loadInternalBalances();
        }
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Vault baglanti ayarlari
    private void setupVault() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().info("Vault bulunamadi! Dahili ekonomi kullanilacak.");
            return;
        }

        RegisteredServiceProvider<Economy> rsp =
                Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().info("Vault Economy bulunamadi! Dahili ekonomi kullanilacak.");
            return;
        }

        vaultEconomy = rsp.getProvider();
        if (vaultEconomy != null) {
            useVault = true;
            plugin.getLogger().info("Vault Economy basariyla baglandi!");
        }
    }

    public boolean has(Player player, double amount) {
        if (useVault) {
            return vaultEconomy.has(player, amount);
        }
        return getInternalBalance(player.getUniqueId()) >= amount;
    }

    public double getBalance(Player player) {
        if (useVault) {
            return vaultEconomy.getBalance(player);
        }
        return getInternalBalance(player.getUniqueId());
    }

    public boolean withdraw(Player player, double amount) {
        if (amount <= 0) return false;

        if (useVault) {
            if (!vaultEconomy.has(player, amount)) return false;
            vaultEconomy.withdrawPlayer(player, amount);
            return true;
        }

        UUID uuid = player.getUniqueId();
        double current = getInternalBalance(uuid);
        if (current < amount) return false;
        internalBalances.put(uuid, current - amount);
        saveEconomy();
        return true;
    }

    public void deposit(Player player, double amount) {
        if (amount <= 0) return;

        if (useVault) {
            vaultEconomy.depositPlayer(player, amount);
            return;
        }

        UUID uuid = player.getUniqueId();
        double current = getInternalBalance(uuid);
        internalBalances.put(uuid, current + amount);
        saveEconomy();
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Dahili ekonomi islemleri
    private double getInternalBalance(UUID uuid) {
        return internalBalances.getOrDefault(uuid, STARTING_BALANCE);
    }

    private void loadInternalBalances() {
        FileConfiguration config = plugin.getEconomyConfig();
        if (config.contains("balances")) {
            for (String key : config.getConfigurationSection("balances").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    double balance = config.getDouble("balances." + key, STARTING_BALANCE);
                    internalBalances.put(uuid, balance);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Gecersiz UUID economy.yml'de: " + key);
                }
            }
        }
        plugin.getLogger().info("Dahili bakiyeler yuklendi. " + internalBalances.size() + " oyuncu.");
    }

    public void saveEconomy() {
        if (useVault) return;

        FileConfiguration config = plugin.getEconomyConfig();
        config.set("balances", null);
        for (var entry : internalBalances.entrySet()) {
            config.set("balances." + entry.getKey().toString(), entry.getValue());
        }
        plugin.saveEconomyConfig();
    }

    public String format(double amount) {
        if (useVault) {
            return vaultEconomy.format(amount);
        }
        return String.format("$%,.2f", amount);
    }

    public boolean isUsingVault() {
        return useVault;
    }
}
