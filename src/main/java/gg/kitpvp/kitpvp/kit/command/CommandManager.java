package gg.kitpvp.kitpvp.kit.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.SimplePluginManager;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.Kit;

import java.lang.reflect.Field;

public class CommandManager implements CommandExecutor {
    private CommandMap commandMap;

    public CommandManager() {
        if (Bukkit.getPluginManager() instanceof SimplePluginManager) {
            SimplePluginManager pluginManager = (SimplePluginManager)Bukkit.getPluginManager();
            try {
                Field field = SimplePluginManager.class.getDeclaredField("commandMap");
                field.setAccessible(true);
                this.commandMap = (CommandMap)field.get(pluginManager);
            }
            catch (IllegalAccessException | IllegalArgumentException | NoSuchFieldException | SecurityException e) {
                e.printStackTrace();
            }
        }
    }

    public void register() {
        for (Kit kit : KitsPlugin.getInstance().getKitHandler().getKits()) {
            BukkitCommand command = new BukkitCommand(kit.getName(), this, KitsPlugin.getInstance());
            this.commandMap.register(kit.getName(), command);
        }
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Kit kit = KitsPlugin.getInstance().getKitHandler().getKitByName(command.getName());
        ((Player) sender).chat("/kit " + kit.getName());

        return false;
    }

    public CommandMap getCommandMap() {
        return this.commandMap;
    }
}

