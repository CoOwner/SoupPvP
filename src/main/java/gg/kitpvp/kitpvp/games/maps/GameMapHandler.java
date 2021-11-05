package gg.kitpvp.kitpvp.games.maps;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import rip.mine.pivot.util.LocationUtil;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;

public class GameMapHandler {
	
	private KitsPlugin plugin;
	
    @Getter private Map<String, List<GameMap>> gameMap;
    
    private FileConfiguration config;
    
    public GameMapHandler(KitsPlugin plugin) {
    	
    	this.plugin = plugin;
        this.gameMap = new HashMap<String, List<GameMap>>();
        this.config = plugin.getConfig();
        this.load();
        
    }
    
    public List<GameMap> getMap(Game game) {	
    	return this.gameMap.get(game.getName().replace(" ", ""));
    }
    
    public GameMap getMapByName(String gameName, String mapName) {	
    	
    	for(Entry<String, List<GameMap>> entry : this.gameMap.entrySet()) {
    		String gameNameKey = entry.getKey();
    		List<GameMap> mapValue = entry.getValue();
    		
    		if(gameNameKey.equalsIgnoreCase(gameName)) {
    			for(GameMap map : mapValue) {
    				if(map.getName().equals(mapName)) {
    					return map;
    				}
    			}
    		}
    	}
    	return null;
    }
    
    public GameMap getMapByName(Game game, String mapName) {	
    	for(Entry<String, List<GameMap>> entry : this.gameMap.entrySet()) {
    		String gameNameKey = entry.getKey();
    		List<GameMap> mapValue = entry.getValue();
    		
    		if(gameNameKey.equalsIgnoreCase(game.getName().replace(" ", ""))) {
    			for(GameMap map : mapValue) {
    				if(map.getName().equals(mapName)) {
    					return map;
    				}
    			}
    		}
    	}
    	return null;
    }
    
    public GameMap createMap(String gameName, String name) {
    	GameMap map = new GameMap(name, new HashMap<>());
    	if(this.gameMap.get(gameName) == null) {
			this.gameMap.put(gameName, Arrays.asList(map));
    	} else {
    		List<GameMap> maps = new ArrayList<>(this.gameMap.get(gameName));
    		maps.add(map);
    		this.gameMap.put(gameName, maps);
    	}
    	return map;
    }
    
    public GameMap createMap(Game game, String name) {
    	GameMap map = new GameMap(name, new HashMap<>());
    	if(this.gameMap.get(game.getName().replace(" ", "")) == null) {
			this.gameMap.put(game.getName().replace(" ", ""), Arrays.asList(map));
    	} else {
    		List<GameMap> maps = new ArrayList<>(this.gameMap.get(game.getName().replace(" ", "")));
    		maps.add(map);
    		this.gameMap.put(game.getName().replace(" ", ""), maps);
    	}
    	return map;
    }
    
    public void removeMap(Game game, GameMap map) {
    	if(this.gameMap.get(game.getName().replace(" ", "")) == null) return;
    	List<GameMap> maps = new ArrayList<>(this.gameMap.get(game.getName().replace(" ", "")));
		maps.remove(map);
		this.gameMap.put(game.getName().replace(" ", ""), maps);
    }
    
    public void save() {
    	config.set("games", null);
    	for(Entry<String, List<GameMap>> entry : this.gameMap.entrySet()) {
    		String gameName = entry.getKey();
    		List<GameMap> maps = entry.getValue();
    		for(GameMap map : maps) {
	    		for(Entry<String, Location> entry2 : map.getLocations().entrySet()) {
	    			String name = entry2.getKey();
	    			Location location = entry2.getValue();
	    			if(location != null) {
	    				config.set("games." + gameName.replace(" ", "") + "." + map.getName() + ".locations." + name, LocationUtil.serializeLocation(location));
	    			}
	    		}
    		}
    		
    	}
    	plugin.saveConfig();
    }
    
    public List<String> locationsLeft(Game game, GameMap map) {
    	List<String> locations = new ArrayList<>();
    	
    	for(String locName : game.getLocationsNeeded()) {
    		if(!map.getLocations().containsKey(locName)) {
    			locations.add(locName);
    		}
    	}
    	
    	return locations;
    }
    
    public void load() {
    	

    	ConfigurationSection section = config.getConfigurationSection("games");
    	if(section == null) return;
    	
    	
    	for(String gameName : section.getKeys(false)) {
    		Game game = KitsPlugin.getInstance().getGameHandler().getGameByName(gameName);
    		if(game != null) {
    			ConfigurationSection section2 = config.getConfigurationSection("games." + gameName.replace(" ", ""));
    			if(section2 != null) {
    				for(String mapName : section2.getKeys(false)) {
    					ConfigurationSection section3 = config.getConfigurationSection("games." + gameName.replace(" ", "") + "." + mapName + ".locations");
    	    			HashMap<String, Location> locations = new HashMap<>();
    	    			if(section3 != null) {
    	    				for(String locationName : section3.getKeys(false)) {
    	    					Location location = LocationUtil.deserializeLocation(section3.getString(locationName));
    	    					if(location != null) {
    	    						locations.put(locationName, location);
    	    					}
    	    				}
    	    			}	
    	    			GameMap map = new GameMap(mapName, locations);
    	    			if(this.gameMap.get(gameName) == null) {
    	    				this.gameMap.put(gameName, Arrays.asList(map));
    	    			} else {
    	    				List<GameMap> maps3 = new ArrayList<>(this.gameMap.get(gameName));
    	    				maps3.add(map);
    	    				this.gameMap.put(gameName, maps3);
    	    			}
    				}
    			}
    		}
    	}
    }
    
    public GameMap getRandom(Game game) {
    	return this.getMap(game).get(ThreadLocalRandom.current().nextInt(this.getMap(game).size()));
    }

    
}
