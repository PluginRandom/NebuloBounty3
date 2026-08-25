package com.nebulo.bounty.managers;

import com.nebulo.bounty.NebuloBounty;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BountyManager {

    private final NebuloBounty plugin;

    // UUID -> Bounty Miktarı
    private final ConcurrentHashMap<UUID, Double> bounties = new ConcurrentHashMap<>();

    public BountyManager(NebuloBounty plugin) {
        this.plugin = plugin;
        loadBounties();
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Bounty miktar limitleri
    private static final double MIN_BOUNTY = 1.0;
    private static final double MAX_BOUNTY = Double.MAX_VALUE;

    public boolean addBounty(UUID targetUUID, double amount) {
        if (amount < MIN_BOUNTY || amount > MAX_BOUNTY) return false;

        double current = bounties.getOrDefault(targetUUID, 0.0);
        bounties.put(targetUUID, current + amount);
        saveBounties();
        return true;
    }

    public double getBounty(UUID uuid) {
        return bounties.getOrDefault(uuid, 0.0);
    }

    public boolean hasBounty(UUID uuid) {
        return bounties.containsKey(uuid) && bounties.getOrDefault(uuid, 0.0) > 0;
    }

    public double removeBounty(UUID uuid) {
        double amount = bounties.getOrDefault(uuid, 0.0);
        bounties.remove(uuid);
        saveBounties();
        return amount;
    }

    public void setBounty(UUID uuid, double amount) {
        if (amount <= 0) {
            bounties.remove(uuid);
        } else {
            bounties.put(uuid, amount);
        }
        saveBounties();
    }

    public Map<UUID, Double> getAllBounties() {
        return Collections.unmodifiableMap(bounties);
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Top listesi kac kisi
    public List<Map.Entry<UUID, Double>> getTopBounties(int limit) {
        return bounties.entrySet().stream()
                .sorted(Map.Entry.<UUID, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Dosya kayit islemleri
    public void loadBounties() {
        FileConfiguration config = plugin.getBountiesConfig();
        bounties.clear();

        if (config.contains("bounties")) {
            for (String key : config.getConfigurationSection("bounties").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    double amount = config.getDouble("bounties." + key, 0.0);
                    if (amount > 0) {
                        bounties.put(uuid, amount);
                    }
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Gecersiz UUID bounties.yml'de: " + key);
                }
            }
        }
        plugin.getLogger().info("Bounty'ler yuklendi. " + bounties.size() + " aktif bounty.");
    }

    public void saveBounties() {
        FileConfiguration config = plugin.getBountiesConfig();
        config.set("bounties", null);

        for (var entry : bounties.entrySet()) {
            if (entry.getValue() > 0) {
                config.set("bounties." + entry.getKey().toString(), entry.getValue());
            }
        }
        plugin.saveBountiesConfig();
    }
}
