package gg.kitpvp.kitpvp.games.commands;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.maps.GameMap;
import gg.kitpvp.kitpvp.games.maps.GameMapHandler;
import rip.mine.spartan.command.Command;

import gg.kitpvp.kitpvp.util.BukkitUtils;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class GameMapCommands {

    @Command(names = { "game map", "event map" }, permission = "op")
    public static void help(Player sender) {
    	
    	sender.sendMessage(" ");
    	sender.sendMessage(ChatColor.GOLD + "Game Map Commands");
    	sender.sendMessage(ChatColor.YELLOW + "  /game map create <gameName> <mapName>" + ChatColor.GRAY + " (Create a map)");
    	sender.sendMessage(ChatColor.YELLOW + "  /game map remove <gameName> <mapName>" + ChatColor.GRAY + " (Remove a map)");
    	sender.sendMessage(ChatColor.YELLOW + "  /game map setlocation <gameName> <mapName> <locationName>" + ChatColor.GRAY + " (Add a location)");
    	sender.sendMessage(ChatColor.YELLOW + "  /game map removelocation <gameName> <mapName> <locationName>" + ChatColor.GRAY + " (Remove a location)");
    	sender.sendMessage(ChatColor.YELLOW + "  /game map listlocations <gameName> <mapName>" + ChatColor.GRAY + " (List locations of a map)");
    	sender.sendMessage(ChatColor.YELLOW + "  /game map teleport <gameName> <mapName> <locationName>" + ChatColor.GRAY + " (Teleort to a location)");
    	sender.sendMessage(ChatColor.YELLOW + "  /game map requiredlocations <gameName>" + ChatColor.GRAY + " (All locations needed for game)");
    	sender.sendMessage(" ");
    }
    
    @Command(names = { "game map create", "event map create" }, permission = "op")
    public static void create(Player sender, @Param(name = "gameName")Game game, @Param(name = "mapName")String mapName) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();

    	if(mh.getMapByName(game, mapName) != null) {
    		sender.sendMessage(ChatColor.RED + "Map '" + mapName + "' already exists for event " + game.getName() + ".");
    		return;
    	}
    	
    	GameMap map = mh.createMap(game, mapName);
    	sender.sendMessage(ChatColor.YELLOW + "You have created game map " + ChatColor.GOLD + map.getName() + ChatColor.YELLOW + " for " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + ".");
    	if(!mh.locationsLeft(game, map).isEmpty()) {
    		sender.sendMessage(ChatColor.GRAY + "Locations Left (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), false));
    	}
    }
    
    @Command(names = { "game map remove", "event map remove" }, permission = "op")
    public static void remove(Player sender, @Param(name = "gameName")Game game, @Param(name = "mapName")String mapName) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();

    	if(mh.getMapByName(game, mapName) == null) {
    		sender.sendMessage(ChatColor.RED + "Map '" + mapName + "' does not exist for event " + game.getName() + ".");
    		return;
    	}
    	
    	mh.removeMap(game, mh.getMapByName(game, mapName));

    	sender.sendMessage(ChatColor.YELLOW + "You have removed the map " + ChatColor.GOLD + mapName + ChatColor.YELLOW + " for event " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + ".");
    }
    
    @Command(names = { "game map setlocation", "event map setlocation" }, permission = "op")
    public static void addLocation(Player sender, @Param(name = "gameName")Game game, @Param(name = "mapName")String mapName, @Param(name = "locationName")String locationName) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();
    	GameMap map = mh.getMapByName(game, mapName);

    	if(map == null) {
    		sender.sendMessage(ChatColor.RED + "Map '" + mapName + "' does not exist for event " + game.getName() + ".");
    		return;
    	}
    	if(!game.isRandomLocations() && !game.getLocationsNeeded().contains(locationName)) {
    		sender.sendMessage(ChatColor.RED + "Location '" + locationName + "' is not a valid location for this event.");
        	if(!mh.locationsLeft(game, map).isEmpty()) {
        		sender.sendMessage(ChatColor.GRAY + "Locations Left (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), true));
        	}
    		return;
    		
    	}
    	map.getLocations().put(locationName, sender.getLocation());

    	sender.sendMessage(ChatColor.YELLOW + "Set location " + ChatColor.GOLD + locationName + ChatColor.YELLOW + " for map " + ChatColor.GOLD + map.getName() + ChatColor.YELLOW + " for event " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + ".");
    	if(!mh.locationsLeft(game, map).isEmpty()) {
    		sender.sendMessage(ChatColor.GRAY + "Locations Left (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), false));
    	}
    }
    
    @Command(names = { "game map removelocation", "event map removelocation" }, permission = "op")
    public static void removeLocation(Player sender, @Param(name = "gameName")Game game, @Param(name = "mapName")String mapName, @Param(name = "locationName")String locationName) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();
    	GameMap map = mh.getMapByName(game, mapName);

    	if(map == null) {
    		sender.sendMessage(ChatColor.RED + "Map '" + mapName + "' does not exist for event " + game.getName() + ".");
    		return;
    	}
    	
    	if(!map.getLocations().containsKey(locationName)) {
    		sender.sendMessage(ChatColor.RED + "Location '" + locationName + "' does not exist on this map!.");
        	if(!mh.locationsLeft(game, map).isEmpty()) {
        		sender.sendMessage(ChatColor.GRAY + "Locations Left (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), false));
        	}
    		return;
    		
    	}
    	map.getLocations().remove(locationName, sender.getLocation());

    	sender.sendMessage(ChatColor.YELLOW + "Removed location " + ChatColor.GOLD + locationName + ChatColor.YELLOW + " for map " + ChatColor.GOLD + map.getName() + ChatColor.YELLOW + " for event " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + ".");
    	if(!mh.locationsLeft(game, map).isEmpty()) {
    		sender.sendMessage(ChatColor.GRAY + "Locations Left (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), false));
    	}
    }
    
    @Command(names = { "game map teleport", "event map teleport" }, permission = "op")
    public static void teleport(Player sender, @Param(name = "gameName")Game game, @Param(name = "mapName")String mapName, @Param(name = "locationName")String locationName) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();
    	GameMap map = mh.getMapByName(game, mapName);
    	
    	if(map == null) {
    		sender.sendMessage(ChatColor.RED + "Map '" + mapName + "' does not exist for event " + game.getName() + ".");
    		return;
    	}
    	
    	if(!map.getLocations().containsKey(locationName)) {
    		sender.sendMessage(ChatColor.RED + "Location '" + locationName + "' does not exist on this map!.");
        	if(!mh.locationsLeft(game, map).isEmpty()) {
        		sender.sendMessage(ChatColor.GRAY + "Locations (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), false));
        	}
    		return;
    		
    	}
    	
    	
    	sender.sendMessage(ChatColor.YELLOW + "Teleporting to location " + ChatColor.GOLD + locationName + ChatColor.YELLOW + " for map " + ChatColor.GOLD + map.getName() + ChatColor.YELLOW + " for event " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + ".");
    	if(!mh.locationsLeft(game, map).isEmpty()) {
    		sender.sendMessage(ChatColor.GRAY + "Locations Left (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), false));
    	}
    	sender.teleport(map.getLocations().get(locationName));
    	
    }
    
    @Command(names = { "game map listlocations", "event map listlocations" }, permission = "op")
    public static void listLocation(Player sender, @Param(name = "gameName")Game game, @Param(name = "mapName")String mapName) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();
    	GameMap map = mh.getMapByName(game, mapName);

    	if(map == null) {
    		sender.sendMessage(ChatColor.RED + "Map '" + mapName + "' does not exist for event " + game.getName() + ".");
    		return;
    	}
    	
    	if(!mh.locationsLeft(game, map).isEmpty()) {
    		sender.sendMessage(ChatColor.YELLOW + "Location of " + ChatColor.GOLD + map.getName() + ChatColor.YELLOW + " (" + mh.locationsLeft(game, map).size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(mh.locationsLeft(game, map), false));
    	} else {
    		sender.sendMessage(ChatColor.RED + "This map has no locations set.");
    	}
    }
    
    @Command(names = { "game map list", "event map list" }, permission = "op")
    public static void listMaps(Player sender, @Param(name = "gameName")Game game) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();
    	for(GameMap map : mh.getMap(game)) {
    		sender.sendMessage(map.getName());
    	}
    }
    
    
    @Command(names = { "game map save", "event map save" }, permission = "op")
    public static void save(Player sender) {
    	GameMapHandler mh = KitsPlugin.getInstance().getMapHandler();
    	mh.save();
    	sender.sendMessage("Map saved");
    }
    
    @Command(names = { "game map requiredlocations", "event map requiredlocations" }, permission = "op")
    public static void requiredLocation(Player sender, @Param(name = "gameName")Game game) {
    	if(!game.getLocationsNeeded().isEmpty()) {
    		sender.sendMessage(ChatColor.YELLOW + "Requirement locations of " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + " event (" + game.getLocationsNeeded().size() + "): " + ChatColor.WHITE + BukkitUtils.andJoin(game.getLocationsNeeded(), false));
    	} else {
    		sender.sendMessage(ChatColor.RED + "This map does not need any locations set.");
    	}
    }
    
}
