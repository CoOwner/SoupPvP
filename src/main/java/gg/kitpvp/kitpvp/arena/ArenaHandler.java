package gg.kitpvp.kitpvp.arena;

import gg.kitpvp.kitpvp.KitsPlugin;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import rip.mine.pivot.util.LocationUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class ArenaHandler {
	
	private KitsPlugin plugin;
    @Getter private Map<String, Arena> arenaMap;
    private FileConfiguration config;
    
    public ArenaHandler(KitsPlugin plugin) {
    	
    	this.plugin = plugin;
        this.arenaMap = new HashMap<String, Arena>();
        this.config = plugin.getConfig();
        this.loadArenas();
        
    }
    
    public void disable() {
        this.saveArenas();
    }
    
    public Arena getArena(String arenaName) {
        return this.getArenaMap().get(arenaName);
    }
    
    public Arena createArena(String arenaName) {
        Arena arena = new Arena(arenaName, null, null);
        this.arenaMap.put(arenaName, arena);
        return arena;
    }
    
    public void destroyArena(String arenaName) {
        this.arenaMap.remove(arenaName);
    }
    
    public void loadArenas() {
    	ConfigurationSection arenaSection = config.getConfigurationSection("arenas");
        if (arenaSection == null) {
            return;
        }
        for (String arenaName : arenaSection.getKeys(false)) {
            String serializedFirstTeamLocation = arenaSection.getString(arenaName + ".firstTeamLocation");
            String serializedSecondTeamLocation = arenaSection.getString(arenaName + ".secondTeamLocation");
            boolean enabled = arenaSection.getBoolean(arenaName + ".enabled");
            boolean sumo = arenaSection.getBoolean(arenaName + ".sumo");
            boolean event = arenaSection.getBoolean(arenaName + ".event");
            Location firstTeamLocation = LocationUtil.deserializeLocation(serializedFirstTeamLocation);
            Location secondTeamLocation = LocationUtil.deserializeLocation(serializedSecondTeamLocation);
            Arena arena = new Arena(arenaName, firstTeamLocation, secondTeamLocation);
            arena.setEnabled(enabled);
            arena.setSumo(sumo);
            arena.setEvent(event);
            this.arenaMap.put(arenaName, arena);
        }
    }
    
    public void saveArenas() {
        config.set("arenas", null);
        for (Map.Entry<String, Arena> arenaEntry : this.arenaMap.entrySet()) {
            String arenaName = arenaEntry.getKey();
            Arena arena = arenaEntry.getValue();
            if (arena.getFirstTeamLocation() != null) {
                if (arena.getSecondTeamLocation() == null) {
                    continue;
                }
                boolean enabled = arena.isEnabled();
                boolean sumo = arena.isSumo();
                boolean event = arena.isEvent();
                String serializedFirstTeamLocation = LocationUtil.serializeLocation(arena.getFirstTeamLocation());
                String serializedSecondTeamLocation = LocationUtil.serializeLocation(arena.getSecondTeamLocation());
                config.set("arenas." + arenaName + ".firstTeamLocation", serializedFirstTeamLocation);
                config.set("arenas." + arenaName + ".secondTeamLocation", serializedSecondTeamLocation);
                config.set("arenas." + arenaName + ".enabled", enabled);
                config.set("arenas." + arenaName + ".sumo", sumo);
                config.set("arenas." + arenaName + ".event", event);
            }
        }
        plugin.saveConfig();
    }
    
    public Arena getRandomSumoArena() {
    	List<Arena> arenas = this.arenaMap.values().stream().filter(Arena::isEnabled).filter(Arena::isSumo).collect(Collectors.toList());
        return arenas.get(ThreadLocalRandom.current().nextInt(arenas.size()));
    }
    
    public Arena getRandomArena() {
    	List<Arena> arenas = this.arenaMap.values().stream().filter(Arena::isEnabled).filter(a -> !a.isSumo()).collect(Collectors.toList());
        return arenas.get(ThreadLocalRandom.current().nextInt(arenas.size()));
    }
}
