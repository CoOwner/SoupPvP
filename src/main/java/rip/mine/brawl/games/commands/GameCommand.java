package rip.mine.brawl.games.commands;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.games.maps.GameMap;
import rip.mine.brawl.games.maps.GameMapHandler;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.util.BukkitUtils;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class GameCommand {

    @Command(names = {"event toggle", "game toggle"}, permission = "op")
    public static void gameDisable(Player sender, @Param(name = "game") String gameName) {
        Game game = Brawl.getInstance().getGameHandler().getGameByName(gameName);

        if (game == null) {
            sender.sendMessage(ChatColor.RED + "No kit by this name.");
            return;
        }

        game.setDisabled(!game.isDisabled());
        sender.sendMessage(ChatColor.YELLOW + "The kit " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + " toggled now equals " + ChatColor.GOLD + game.isDisabled() + ChatColor.YELLOW + ".");
    }


    @Command(names = { "game map", "game", "event help", "game help", "event map" }, permission = "op")
    public static void help(Player sender) {

        sender.sendMessage(CC.D_AQUA + "*** General Commands ***");
        sender.sendMessage(CC.GRAY + "/game join - " + CC.RESET + "Join an event");
        sender.sendMessage(CC.GRAY + "/game leave - " + CC.RESET + "Leave an event");
        sender.sendMessage(CC.GRAY + "/game help - " + CC.RESET + "Display this help menu");
        sender.sendMessage(CC.GRAY + "/game spec - " + CC.RESET + "Spectate the active event");
        sender.sendMessage(CC.GRAY + "/game host <gameName> - " + CC.RESET + "Host a game");
        sender.sendMessage(CC.GRAY + "/game partner <gameName> - " + CC.RESET + "Send a partner request");


        if (sender.hasPermission("game.admin")) {
            sender.sendMessage("");
            sender.sendMessage(CC.D_AQUA + "*** Admin Commands ***");

            sender.sendMessage(CC.GRAY + "/game forcestart - " + CC.RESET + "Force-start an event");
            sender.sendMessage(CC.GRAY + "/game forceend - " + CC.RESET + "Force-end an event");
            sender.sendMessage(CC.GRAY + "/game disqualify - " + CC.RESET + "Disqualify someone from the event");

        }

        if (sender.isOp()) {
            sender.sendMessage("");
            sender.sendMessage(CC.D_AQUA + "*** Setup Commands ***");

            sender.sendMessage(CC.GRAY + "/game map create <gameName> <mapName> - " + CC.RESET + "Create a map");
            sender.sendMessage(CC.GRAY + "/game map remove <gameName> <mapName> - " + CC.RESET + "Remove a map");
            sender.sendMessage(CC.GRAY + "/game map setlocation <gameName> <mapName> <locationName> - " + CC.RESET + "Add a location");
            sender.sendMessage(CC.GRAY + "/game map removelocation <gameName> <mapName> <locationName> - " + CC.RESET + "Remove a location");
            sender.sendMessage(CC.GRAY + "/game map listlocations <gameName> <mapName> - " + CC.RESET + "List locations of a map");
            sender.sendMessage(CC.GRAY + "/game map teleport <gameName> <mapName> <locationName> - " + CC.RESET + "Teleport to a location");
            sender.sendMessage(CC.GRAY + "/game map requiredlocations <gameName> - " + CC.RESET + "All locations needed for game");
       }
        sender.sendMessage("");
    }

    @Command(names = { "game map create", "event map create" }, permission = "op")
    public static void create(Player sender, @Param(name = "gameName") Game game, @Param(name = "mapName")String mapName) {
        GameMapHandler mh = Brawl.getInstance().getMapHandler();

        if(mh.getMapByName(game, mapName) != null) {
            sender.sendMessage(ChatColor.RED + "Map '" + CC.GRAY + mapName + CC.RED + "' already exists for event " + game.getName() + ".");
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
        GameMapHandler mh = Brawl.getInstance().getMapHandler();

        if(mh.getMapByName(game, mapName) == null) {
            sender.sendMessage(ChatColor.RED + "Map '" + CC.GRAY +  mapName + CC.RED + "' does not exist for event " + game.getName() + ".");
            return;
        }

        mh.removeMap(game, mh.getMapByName(game, mapName));

        sender.sendMessage(ChatColor.YELLOW + "You have removed the map " + ChatColor.GOLD + mapName + ChatColor.YELLOW + " for event " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + ".");
    }

    @Command(names = { "game map setlocation", "event map setlocation" }, permission = "op")
    public static void addLocation(Player sender, @Param(name = "gameName")Game game, @Param(name = "mapName")String mapName, @Param(name = "locationName")String locationName) {
        GameMapHandler mh = Brawl.getInstance().getMapHandler();
        GameMap map = mh.getMapByName(game, mapName);

        if(map == null) {
            sender.sendMessage(ChatColor.RED + "Map '" + CC.GRAY + mapName + CC.RED + "' does not exist for event " + game.getName() + ".");
            return;
        }
        if(!game.isRandomLocations() && !game.getLocationsNeeded().contains(locationName)) {
            sender.sendMessage(ChatColor.RED + "Location '" + CC.GRAY + locationName + CC.RED + "' is not a valid location for this event.");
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
        GameMapHandler mh = Brawl.getInstance().getMapHandler();
        GameMap map = mh.getMapByName(game, mapName);

        if(map == null) {
            sender.sendMessage(ChatColor.RED + "Map '" + CC.GRAY + mapName + CC.RED + "' does not exist for event " + game.getName() + ".");
            return;
        }

        if(!map.getLocations().containsKey(locationName)) {
            sender.sendMessage(ChatColor.RED + "Location '" + CC.GRAY + locationName + CC.RED + "' does not exist on this map!.");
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
        GameMapHandler mh = Brawl.getInstance().getMapHandler();
        GameMap map = mh.getMapByName(game, mapName);

        if(map == null) {
            sender.sendMessage(ChatColor.RED + "Map '" + CC.GRAY + mapName + CC.RED + "' does not exist for event " + game.getName() + ".");
            return;
        }

        if(!map.getLocations().containsKey(locationName)) {
            sender.sendMessage(ChatColor.RED + "Location '" + CC.GRAY + locationName + CC.RED + "' does not exist on this map!.");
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
        GameMapHandler mh = Brawl.getInstance().getMapHandler();
        GameMap map = mh.getMapByName(game, mapName);

        if(map == null) {
            sender.sendMessage(ChatColor.RED + "Map '" + CC.GRAY + mapName + CC.RED + "' does not exist for event " + game.getName() + ".");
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
        GameMapHandler mh = Brawl.getInstance().getMapHandler();
        for(GameMap map : mh.getMap(game)) {
            sender.sendMessage(map.getName());
        }
    }


    @Command(names = { "game map save", "event map save" }, permission = "op")
    public static void save(Player sender) {
        GameMapHandler mh = Brawl.getInstance().getMapHandler();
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
