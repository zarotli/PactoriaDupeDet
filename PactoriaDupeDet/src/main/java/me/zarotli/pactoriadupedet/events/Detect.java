package me.zarotli.pactoriadupedet.events;

import me.zarotli.pactoriadupedet.PactoriaDupeDet;
import me.zarotli.pactoriadupedet.utils.DiscordWebhook;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import javax.sql.rowset.spi.SyncFactoryException;
import java.awt.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import static javax.sql.rowset.spi.SyncFactory.getLogger;

public class Detect implements Listener {

    private String webhookURL = "https://discord.com/api/webhooks/1324907374850343013/oIA3D8Yqn6vH6wy0GV9_fGvKqIVmu_dzwBWj-prOF_MbYPRb__zG2SpliUsU8Iy4GI3e";

    private PactoriaDupeDet plugin;


    public Detect(PactoriaDupeDet pl) {
        plugin = pl;
    }

    @EventHandler
    public void onContainerOpen(InventoryOpenEvent e) throws SyncFactoryException {
        Player p = (Player) e.getPlayer();

        // Load thresholds from the config
        ConfigurationSection itemsSection = plugin.getConfig().getConfigurationSection("items");
        if (itemsSection == null) return;

        Map<Material, Integer> thresholds = new HashMap<>();
        for (String key : itemsSection.getKeys(false)) {
            try {
                Material material = Material.valueOf(key.toUpperCase());
                int limit = itemsSection.getInt(key);
                thresholds.put(material, limit);
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Invalid material in config: " + key);
            }
        }

        // Count items in the player's inventory and the container
        Map<Material, Integer> itemCounts = new HashMap<>();

        Consumer<ItemStack[]> countItems = (contents) -> {
            for (ItemStack i : contents) {
                if (i == null || !thresholds.containsKey(i.getType())) continue;
                itemCounts.put(i.getType(), itemCounts.getOrDefault(i.getType(), 0) + i.getAmount());
            }
        };

        countItems.accept(p.getInventory().getContents());
        countItems.accept(e.getInventory().getContents());

        // Check for items exceeding thresholds
        for (Map.Entry<Material, Integer> entry : thresholds.entrySet()) {
            Material material = entry.getKey();
            int threshold = entry.getValue();
            int count = itemCounts.getOrDefault(material, 0);

            if (count > threshold) {

                new BukkitRunnable() {
                    public void run() {
                        DiscordWebhook webhook = new DiscordWebhook(webhookURL);
                        webhook = new DiscordWebhook(webhookURL);

                        webhook.addEmbed(new DiscordWebhook.EmbedObject().

                                setDescription("Player is trying to Dupe " + material.name() + " he has " + count + " In Location X:"
                                        + e.getPlayer().getLocation().getBlockX() + " Y:" + e.getPlayer().getLocation().getBlockY() + " Z:" + e.getPlayer().getLocation().getBlockZ() + " World: " + e.getPlayer().getLocation().getWorld().getName()
                                        + " Container: " + e.getInventory().getType()).

                                setTitle(p.getName()).

                                setColor(Color.RED));
                        try {
                            webhook.execute();
                        } catch (
                                IOException ex) {
                            try {
                                getLogger().severe(ex.getStackTrace().toString());
                            } catch (SyncFactoryException exc) {
                                throw new RuntimeException(exc);
                            }
                        }
                    }
                }.runTaskAsynchronously(plugin);
            }
        }
    }


}

