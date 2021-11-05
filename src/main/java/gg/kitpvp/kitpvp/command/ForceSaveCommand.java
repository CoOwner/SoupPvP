package gg.kitpvp.kitpvp.command;

import org.bukkit.entity.Player;

import gg.kitpvp.kitpvp.KitsPlugin;
import rip.mine.spartan.command.Command;

public class ForceSaveCommand {

    @Command(names = {"forcesave"}, permission = "kitpvp.save")
    public static void forcesave(Player sender) {
    	KitsPlugin.saveData();
    }
}
