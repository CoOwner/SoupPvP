package gg.kitpvp.kitpvp.warps;

import gg.kitpvp.kitpvp.kit.Kit;
import lombok.Getter;
import lombok.Setter;

import org.bukkit.Location;

@Getter @Setter
public class Warp {
	
	private String name;
    private Location location;
    private Kit kit;
    
    
    public Warp(String name, Location location, Kit kit) {
        this.name = name;
    	this.location = location;
        this.kit = kit;
    }
}
