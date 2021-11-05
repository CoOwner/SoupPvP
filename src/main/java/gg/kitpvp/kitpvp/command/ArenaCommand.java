package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.arena.Arena;
import gg.kitpvp.kitpvp.arena.ArenaHandler;
import rip.mine.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class ArenaCommand {

	
	@Command(names = { "arena", "arena help", "arena ?"}, permission = "op")
	public static void arenaHelp(Player sender) {
		sender.sendMessage("");
		sender.sendMessage(ChatColor.GOLD.toString() + "Arena Commands");
		sender.sendMessage(ChatColor.YELLOW + "  /arena create <arenaName>" + ChatColor.GRAY + " (Create an arena)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena remove <arenaName>" + ChatColor.GRAY + " (Remove an arena)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena setfirstlocation <arenaName>" + ChatColor.GRAY + " (Set first location for an arena)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena setsecondlocation <arenaName>" + ChatColor.GRAY + " (Set second location for an arena)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena tpfirstlocation <arenaName>" + ChatColor.GRAY + " (Teleport an arena's first location)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena tpsecondlocation <arenaName>" + ChatColor.GRAY + " (Teleport an arena's second location)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena save" + ChatColor.GRAY + " (Save an arena)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena toggle <arenaName>" + ChatColor.GRAY + " (Enable/disable an arena)");
		sender.sendMessage(ChatColor.YELLOW + "  /arena sumo <arenaName>" + ChatColor.GRAY + " (Toggle sumo arena)");
		sender.sendMessage(" ");
	}
	
    @Command(names = {"arena create"}, permission = "op")
    public static void create(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) != null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' is already created!");
    		return;
    	}
    	
    	arenaHandler.createArena(name);
    	sender.sendMessage(ChatColor.YELLOW + "You have created arena " + ChatColor.GOLD + name + ChatColor.YELLOW + ".");
    }
    
    @Command(names = {"arena remove"}, permission = "op")
    public static void remove(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	
    	arenaHandler.destroyArena(name);
    	sender.sendMessage(ChatColor.RED + "You have removed arena " + ChatColor.GOLD + name + ChatColor.RED + ".");
    }
    
    @Command(names = {"arena setfirstlocation"}, permission = "op")
    public static void setFirstLocation(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	
    	arenaHandler.getArena(name).setFirstTeamLocation(sender.getLocation());
    	sender.sendMessage(ChatColor.YELLOW + "You have set the first location for arena " + ChatColor.GOLD + name + ChatColor.YELLOW + ".");
    }
    
    @Command(names = {"arena setsecondlocation"}, permission = "op")
    public static void setSecondLocation(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	
    	arenaHandler.getArena(name).setSecondTeamLocation(sender.getLocation());
    	sender.sendMessage(ChatColor.YELLOW + "You have set the second location for arena " + ChatColor.GOLD + name + ChatColor.YELLOW + ".");
    }
    
    @Command(names = {"arena tpsecondlocation"}, permission = "op")
    public static void tpSecondLocation(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	
    	sender.teleport(arenaHandler.getArena(name).getSecondTeamLocation());
    	sender.sendMessage(ChatColor.YELLOW + "Teleported to " + ChatColor.GOLD + name + ChatColor.YELLOW + " arena's second location.");
    }
    
    @Command(names = {"arena tpfirstlocation"}, permission = "op")
    public static void tpFirstLocation(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	
    	sender.teleport(arenaHandler.getArena(name).getFirstTeamLocation());
    	sender.sendMessage(ChatColor.YELLOW + "Teleported to " + ChatColor.GOLD + name + ChatColor.YELLOW + " arena's first location.");
    }
    
    @Command(names = {"arena save"}, permission = "op")
    public static void save(Player sender) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	arenaHandler.saveArenas();
    	sender.sendMessage(ChatColor.YELLOW + "Saved " + ChatColor.GOLD + arenaHandler.getArenaMap().size() + ChatColor.YELLOW + " arena(s).");
    }
    
    @Command(names = {"arena toggle"}, permission = "op")
    public static void toggle(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	Arena arena = arenaHandler.getArena(name);
    	arena.setEnabled(!arena.isEnabled());
    	sender.sendMessage(ChatColor.YELLOW + "Set enable type for " + ChatColor.GOLD + arena.getName() + ChatColor.YELLOW + " arena to " + (arena.isEnabled() ? "enabled" : "disabled") + ".");
    }
    
    @Command(names = {"arena sumo"}, permission = "op")
    public static void sumo(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	Arena arena = arenaHandler.getArena(name);
    	arena.setSumo(!arena.isSumo());
    	sender.sendMessage(ChatColor.YELLOW + "Set sumo type for " + ChatColor.GOLD + arena.getName() + ChatColor.YELLOW + " arena to " + (arena.isSumo() ? "enabled" : "disabled") + ".");
    }

    @Command(names = {"arena event"}, permission = "op")
    public static void event(Player sender, @Param(name = "arenaName") String name) {
    	
    	ArenaHandler arenaHandler = KitsPlugin.getInstance().getArenaHandler();
    	if(arenaHandler.getArena(name) == null) {
    		sender.sendMessage(ChatColor.RED + "Arena '" + name + "' not found!");
    		return;
    	}
    	Arena arena = arenaHandler.getArena(name);
    	arena.setEvent(!arena.isEvent());
    	sender.sendMessage(ChatColor.YELLOW + "Set event type for " + ChatColor.GOLD + arena.getName() + ChatColor.YELLOW + " arena to " + (arena.isEvent() ? "enabled" : "disabled") + ".");
    }
    
    
    
}
