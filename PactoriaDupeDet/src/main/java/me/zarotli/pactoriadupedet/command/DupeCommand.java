package me.zarotli.pactoriadupedet.command;

import me.zarotli.pactoriadupedet.PactoriaDupeDet;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class DupeCommand implements CommandExecutor {

    private PactoriaDupeDet plugin;


    public DupeCommand(PactoriaDupeDet pl) {
        plugin = pl;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {

        if (cmd.getName().equalsIgnoreCase("Dupedet")){
            if (!sender.isOp()) return true;
            if (args.length == 0){
                sender.sendMessage("/dupedet reload");
                return true;
            }
            if (args.length == 1){
                sender.sendMessage("Config reloaded");
                plugin.reloadConfig();
                return true;
            }
        }
        return false;
    }
}
