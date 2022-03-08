package net.orbitgames.brawl.command;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.nethandler.shared.LCPacketWaypointAdd;
//import com.lunarclient.bukkitapi.object.LCWaypoint;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.koth.Koth;
import net.orbitgames.brawl.region.Region;
import net.orbitgames.brawl.util.CC_SOUP;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;

import java.util.concurrent.TimeUnit;

public class KothCommands {

	@Command(names = {"KOTH Activate", "KOTH Active", "events activate"}, permission = "op")
	public static void start(Player sender, @Param(name = "name") String name, @Param(name = "time (in seconds)", defaultValue = "180", wildcard = true) int time) {
		Koth koth = Brawl.getInstance().getActiveKoth();
		Region region = Brawl.getInstance().getRegionHandler().getRegion("koth_" + name.toLowerCase());

		if (region == null) {
			sender.sendMessage(ChatColor.DARK_RED + "Error: " + ChatColor.RED + "that KoTH doesn't exist. Are you sure it's set up properly?");
			return;
		}
		if(koth != null) {
			sender.sendMessage(ChatColor.RED + koth.getKothName() + " is currently active.");
			return;
		}


		if((name.equalsIgnoreCase("war") || name.toLowerCase().contains("boat")) && !sender.isOp()) {
			sender.sendMessage(ChatColor.RED + "Only ops can use the activate command for weekend events.");
			return;
		}

		Brawl.getInstance().setActiveKoth(new Koth(Brawl.getInstance(), TimeUnit.SECONDS.toMillis(time), name));

		Bukkit.broadcastMessage(CC_SOUP.translate("&7███████"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7█&9█&7███&9█&7█"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7█&9█&7██&9█&7██ &6[Capture Point]"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7█&9███&7███ &e" + name + " KOTH"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7█&9█&7██&9█&7██ &6can be contested now."));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7█&9█&7███&9█&7█"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7█&9█&7███&9█&7█ &6Location: &7(" + (int) region.getCenter().getX() + ", " + (int) region.getCenter().getY() + ", " + (int) region.getCenter().getZ() + ")"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7███████"));

		sender.sendMessage(ChatColor.GRAY + "Activated " + name + ".");

		for (Player player : Bukkit.getOnlinePlayers()) {
//			System.out.println(player.getPlayer() + name + region.getCenter().getX() + region.getCenter().getY() + region.getCenter().getZ());
//			LunarClientAPI.getInstance().sendWaypoint(player.getPlayer(), new LCWaypoint(name, (int) region.getCenter().getX(), (int) region.getCenter().getY(), (int) region.getCenter().getZ(), "world", 12345, true, true));
		}
	}
}
