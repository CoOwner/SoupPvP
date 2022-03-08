package net.orbitgames.brawl.arena;

import lombok.Getter;
import lombok.Setter;

import org.bukkit.Location;

@Getter @Setter
public class Arena {
	
    private boolean enabled;
    private boolean sumo;
    private boolean event;
    private String name;
    private Location firstTeamLocation;
    private Location secondTeamLocation;
    
    public Arena(String name, Location firstTeamLocation, Location secondTeamLocation) {
        this.enabled = false;
        this.sumo = false;
        this.event = false;
        this.name = name;
        this.firstTeamLocation = firstTeamLocation;
        this.secondTeamLocation = secondTeamLocation;
    }
}
