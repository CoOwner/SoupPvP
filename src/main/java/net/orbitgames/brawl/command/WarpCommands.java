package net.orbitgames.brawl.command;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.warps.Warp;
import net.orbitgames.brawl.warps.WarpHandler;
import net.orbitgames.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import com.google.common.base.Strings;
import net.orbitgames.spartan.command.Param;

public class WarpCommands {

	
	@Command(names = {"warps help", "warp help", "helpwarp", "warphelp"}, permission = "soup.command.warp")
	public static void warpHelp(Player sender) {
		sender.sendMessage("");
		sender.sendMessage(ChatColor.GOLD.toString() + "Warp Commands");
		sender.sendMessage(ChatColor.YELLOW + "  /warp <warpName>" + ChatColor.GRAY + " (Teleport to a warp)");
		sender.sendMessage(ChatColor.YELLOW + "  /warp create <warpName>" + ChatColor.GRAY + " (Create a warp)");
		sender.sendMessage(ChatColor.YELLOW + "  /warp remove <warpName>" + ChatColor.GRAY + " (Remove a warp)");
		sender.sendMessage(ChatColor.YELLOW + "  /warp setlocation <warpName>" + ChatColor.GRAY + " (Update location of a warp)");
		sender.sendMessage(ChatColor.YELLOW + "  /warp kit [kit]" + ChatColor.GRAY + " (Restrict a warp to a kit)");
//		sender.sendMessage(ChatColor.YELLOW + "  /warp save" + ChatColor.GRAY + " (Save warps)");
		sender.sendMessage(" ");
	}
	
	@Command(names = {"warps", "warp list"}, permission = "op")
	public static void warp(Player sender) {
		WarpHandler warpHandler = Brawl.getInstance().getWarpHandler();
		sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 51));
		sender.sendMessage(ChatColor.GOLD.toString() + "Warp List");
		for(Warp warp : warpHandler.getWarps().values()) {
			sender.sendMessage(ChatColor.YELLOW + "- " + ChatColor.LIGHT_PURPLE + warp.getName() + ((warp.getKit() != null) ? ChatColor.GREEN + " [" + (warp.getKit()).getName() + "]" : ""));
		}
		sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 51));
	}
	
	@Command(names = {"warp"}, permission = "")
	public static void warp(Player sender, @Param(name = "warpName") Warp warp) {
		if(!sender.hasPermission("kitpvp.warp." + warp.getName())) {
			sender.sendMessage(ChatColor.RED + "You do not have permission to this warp.");
			return;
		}
		
		Profile profile = Profile.getByUuid(sender.getUniqueId());
		if(!profile.isSpawnProt()) {
			sender.sendMessage(ChatColor.RED + "You must have spawn protection to teleport to warps.");
			return;
		}
		
		if(warp.getKit() != null) {
			warp.getKit().applyKit(sender);
			if (sender.hasMetadata("CopyCat") && !profile.getSelectedKit().getName().equalsIgnoreCase("CopyCat")) {
				sender.removeMetadata("CopyCat", Brawl.getInstance());
			}
		}
		sender.sendMessage(ChatColor.YELLOW + "Warped to " + ChatColor.GOLD + warp.getName() + ChatColor.YELLOW + ".");
		sender.teleport(warp.getLocation());
	}
	
    @Command(names = {"warp create", "warps create", "warp set", "setwarp", "createwarp", "warpcreate"}, permission = "op")
    public static void create(Player sender, @Param(name = "warpName") String name) {
    	
    	WarpHandler warpHandler = Brawl.getInstance().getWarpHandler();
    	if(warpHandler.getWarp(name) != null) {
    		sender.sendMessage(ChatColor.RED + "Warp '" + name + "' is already created!");
    		return;
    	}
    	
    	warpHandler.createWarp(name, sender.getLocation());
    	sender.sendMessage(ChatColor.YELLOW + "You have created the warp " + ChatColor.GOLD + name + ChatColor.YELLOW + ".");

		Brawl.getInstance().getWarpHandler().save();
    }
    
    @Command(names = {"warp remove", "warps remove", "warp delete", "warpdelete", "deletewarp", "removewarp", "warpremove"}, permission = "op")
    public static void remove(Player sender, @Param(name = "warpName") Warp warp) {
    	
    	sender.sendMessage(ChatColor.YELLOW + "You have removed the warp " + ChatColor.GOLD + warp.getName() + ChatColor.YELLOW + ".");
    	Brawl.getInstance().getWarpHandler().removeWarp(warp.getName());

		Brawl.getInstance().getWarpHandler().save();
	}
    
    @Command(names = {"warp setlocation", "warps setlocation", "warp updatelocation", "warpupdatelocation", "warp setl", "warp sl"}, permission = "op")
    public static void setLocation(Player sender, @Param(name = "warpName") Warp warp) {
    	warp.setLocation(sender.getLocation());
    	sender.sendMessage(ChatColor.YELLOW + "You have updated the location for the warp " + ChatColor.GOLD + warp.getName() + ChatColor.YELLOW + ".");

		Brawl.getInstance().getWarpHandler().save();
    }
    
    
    @Command(names = {"warp kit", "warps kit", "warp setkit", "warps setkit"}, permission = "op")
    public static void setKit(Player sender, @Param(name = "warpName") Warp warp, @Param(name = "kitName", defaultValue = "none") Kit kit) {
    	warp.setKit(kit);
    	sender.sendMessage(ChatColor.YELLOW + "You have set the warp kit restriction to " + ChatColor.GOLD + (kit == null ? "None" : kit.getName()) + ChatColor.YELLOW + ".");

		Brawl.getInstance().getWarpHandler().save();
    }
    
    
//    @Command(names = {"warp save", "warps save"}, permission = "op")
//    public static void save(Player sender) {
//
//    	Brawl.getInstance().getWarpHandler().save();
//    	sender.sendMessage(ChatColor.YELLOW + "Saved warp(s).");
//    }

}
