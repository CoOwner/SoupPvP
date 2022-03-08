package net.orbitgames.brawl.region;

import lombok.Getter;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RegionHandler {
    @Getter private List<Region> regions = new ArrayList<>();
    public void addRegion(Region region) {
        regions.add(region);
    }

    public void deleteRegion(String name) {
        regions.removeIf(rg -> rg.getName().equalsIgnoreCase(name));
    }

    public Region getRegion(Location loc) {
        for (Region reg : regions) {
            if (reg.contains(loc)) {
                return reg;
            }
        }
        return null;
    }

    public Region getRegion(String name) {
        for (Region reg : regions) {
            if (reg.getName().equalsIgnoreCase(name)) {
                return reg;
            }
        }
        return null;
    }
    
    public List<Region> getRegionsByName(String name) {
        List<Region> list = new ArrayList<>();
        
    	for (Region reg : regions) {
            if (reg.getName().contains(name)) {
            	list.add(reg);
            }
        }
        return list;
    }
    
    public List<Region> getRegionsByNameAndTag(String name, Tag tag) {
        List<Region> list = new ArrayList<>();
        
    	for (Region reg : regions) {
    		if(reg.getType() == tag) {
	            if (reg.getName().startsWith(name)) {
	            	list.add(reg);
	            }
    		}
        }
        return list;
    }
    
    public Region getRandomRegionByNameAndTag(String name, Tag tag) {
        List<Region> list = new ArrayList<>();
        
    	for (Region reg : regions) {
    		if(reg.getType() == tag) {
	            if (reg.getName().contains(name)) {
	            	list.add(reg);
	            }
    		}
        }
    	Region region = list.get(ThreadLocalRandom.current().nextInt(list.size()));
        return region;
    }
}
