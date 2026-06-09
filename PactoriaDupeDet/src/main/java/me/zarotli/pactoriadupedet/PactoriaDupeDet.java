package me.zarotli.pactoriadupedet;

import me.zarotli.pactoriadupedet.command.DupeCommand;
import me.zarotli.pactoriadupedet.events.Detect;
import me.zarotli.pactoriadupedet.utils.DiscordWebhook;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class PactoriaDupeDet extends JavaPlugin {

    public static DiscordWebhook webhookMain;

    @Override
    public void onEnable() {
        // Plugin startup logic
        Bukkit.getServer().getPluginManager().registerEvents(new Detect(this), this);
        getCommand("Dupedet").setExecutor(new DupeCommand(this));

        getConfig().options().copyDefaults(true);
        saveConfig();
    }


    @Override
    public void onDisable() {
            // Plugin shutdown logic
        }
}
