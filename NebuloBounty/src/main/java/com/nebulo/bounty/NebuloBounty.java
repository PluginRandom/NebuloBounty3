package com.nebulo.bounty;

import com.nebulo.bounty.commands.BountyCommand;
import com.nebulo.bounty.listeners.MenuClickListener;
import com.nebulo.bounty.listeners.PlayerDeathListener;
import com.nebulo.bounty.managers.BountyManager;
import com.nebulo.bounty.managers.EconomyManager;
import com.nebulo.bounty.menu.BountyMenu;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class NebuloBounty extends JavaPlugin {

    private static NebuloBounty instance;
    private BountyManager bountyManager;
    private EconomyManager economyManager;
    private BountyMenu bountyMenu;

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Config dosyasi yollari
    private File economyFile;
    private FileConfiguration economyConfig;
    private File bountiesFile;
    private FileConfiguration bountiesConfig;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        saveResourceIfNotExists("economy.yml");
        saveResourceIfNotExists("bounties.yml");

        loadEconomyConfig();
        loadBountiesConfig();

        economyManager = new EconomyManager(this);
        bountyManager = new BountyManager(this);
        bountyMenu = new BountyMenu(this);

        BountyCommand bountyCommand = new BountyCommand(this);
        getCommand("bounty").setExecutor(bountyCommand);
        getCommand("bounty").setTabCompleter(bountyCommand);

        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new MenuClickListener(this), this);

        getLogger().info("NebuloBounty basariyla etkinlestirildi!");
    }

    @Override
    public void onDisable() {
        if (bountyManager != null) {
            bountyManager.saveBounties();
        }
        if (economyManager != null) {
            economyManager.saveEconomy();
        }
        getLogger().info("NebuloBounty devre disi birakildi!");
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Resource kopyalama
    private void saveResourceIfNotExists(String resource) {
        File file = new File(getDataFolder(), resource);
        if (!file.exists()) {
            saveResource(resource, false);
        }
    }

    private void loadEconomyConfig() {
        economyFile = new File(getDataFolder(), "economy.yml");
        economyConfig = YamlConfiguration.loadConfiguration(economyFile);
        InputStream defStream = getResource("economy.yml");
        if (defStream != null) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defStream, StandardCharsets.UTF_8));
            economyConfig.setDefaults(defConfig);
        }
    }

    private void loadBountiesConfig() {
        bountiesFile = new File(getDataFolder(), "bounties.yml");
        bountiesConfig = YamlConfiguration.loadConfiguration(bountiesFile);
        InputStream defStream = getResource("bounties.yml");
        if (defStream != null) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defStream, StandardCharsets.UTF_8));
            bountiesConfig.setDefaults(defConfig);
        }
    }

    public void saveEconomyConfig() {
        try {
            economyConfig.save(economyFile);
        } catch (IOException e) {
            getLogger().severe("economy.yml kaydedilemedi!");
            e.printStackTrace();
        }
    }

    public void saveBountiesConfig() {
        try {
            bountiesConfig.save(bountiesFile);
        } catch (IOException e) {
            getLogger().severe("bounties.yml kaydedilemedi!");
            e.printStackTrace();
        }
    }

    // BURAYI KENDI SUNUCUNUZA GORE AYARLAYABILIRSINIZ: Mesajlari config'den cekme
    public String getMessage(String key, String... replacements) {
        FileConfiguration config = getConfig();
        String msg = config.getString("messages." + key, "&cMesaj bulunamadi: " + key);
        msg = msg.replace("&", "\u00A7");
        for (int i = 0; i < replacements.length - 1; i += 2) {
            msg = msg.replace(replacements[i], replacements[i + 1]);
        }
        return msg;
    }

    public static NebuloBounty getInstance() { return instance; }
    public BountyManager getBountyManager() { return bountyManager; }
    public EconomyManager getEconomyManager() { return economyManager; }
    public BountyMenu getBountyMenu() { return bountyMenu; }
    public FileConfiguration getEconomyConfig() { return economyConfig; }
    public FileConfiguration getBountiesConfig() { return bountiesConfig; }
}
