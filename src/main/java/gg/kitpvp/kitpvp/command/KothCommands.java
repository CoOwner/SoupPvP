package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.koth.Koth;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;

import java.util.concurrent.TimeUnit;

public class KothCommands {

	@Command(names = "koth start", permission = "op")
	public static void start(Player sender, @Param(name = "name") String name, @Param(name = "time (in seconds)", wildcard = true) int time) {
		Koth koth = KitsPlugin.getInstance().getActiveKoth();
		if(koth != null) {
			sender.sendMessage(ChatColor.RED + "There is already an ongoing koth!");
	        	return;
		}
		KitsPlugin.getInstance().setActiveKoth(new Koth(KitsPlugin.getInstance(), TimeUnit.SECONDS.toMillis(time), name));
		
	}
}
