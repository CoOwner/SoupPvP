package gg.kitpvp.kitpvp.warps;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.Kit;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import rip.mine.pivot.util.LocationUtil;

import java.util.HashMap;
import java.util.Map;

public class WarpHandler {
	
	private KitsPlugin plugin;
    @Getter private Map<String, Warp> warps;
    private FileConfiguration config;
    
    public WarpHandler(KitsPlugin plugin) {
    	
    	this.plugin = plugin;
        this.warps = new HashMap<String, Warp>();
        this.config = plugin.getConfig();
        this.load();
        
    }
    
    public void disable() {
        this.save();
    }
    
    public Warp getWarp(String warpName) {
        return this.warps.get(warpName.toLowerCase());
    }
    
    public Warp createWarp(String warpName, Location location) {
        Warp warp = new Warp(warpName.toLowerCase(), location, null);
        this.warps.put(warpName.toLowerCase(), warp);
        return warp;
    }
    
    public void removeWarp(String warpName) {
        this.warps.remove(warpName.toLowerCase());
    }
    
    public void load() {
    	ConfigurationSection section = config.getConfigurationSection("warps");
        if (section == null) return;
        
        for(String warpName :section.getKeys(false)) {
        	Location location = LocationUtil.deserializeLocation(section.getString(warpName.toLowerCase() + ".location"));
        	
        	Kit kit = (section.getString(warpName.toLowerCase() + ".kit") == null ? null : plugin.getKitHandler().getKitByName(section.getString(warpName.toLowerCase() + ".kit")));
        	
        	Warp warp = new Warp(warpName.toLowerCase(), location, kit);
        	this.warps.put(warpName.toLowerCase(), warp);
        }
    }
    
    public void save() {
        config.set("warps", null);
        for (Map.Entry<String, Warp> entry : this.warps.entrySet()) {
            String warpName = entry.getKey();
            Warp warp = entry.getValue();
            config.set("warps." + warpName.toLowerCase() + ".location", LocationUtil.serializeLocation(warp.getLocation()));
            if(warp.getKit() != null) {
            	config.set("warps." + warpName.toLowerCase() + ".kit", warp.getKit().getName());
            }
        }
        plugin.saveConfig();
    }
}
