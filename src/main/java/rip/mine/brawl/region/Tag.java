package rip.mine.brawl.region;

import org.bukkit.Location;

import rip.mine.brawl.Brawl;

import java.util.List;
import java.util.stream.Collectors;

public enum Tag {
    SPAWN,

    ARENA,
    ARENA_SPAWNPOINTS,

    EVENT_LOBBY,
    EVENT,
    EVENT_SPAWNS,
    
    KOTH,
    
    DUEL_SPAWN,
    DUEL_LOBBY;
    

    public List<Region> getRegions() {
        return Brawl.getInstance().getRegionHandler().getRegions().stream().filter(
                r -> r.getType() == this
        ).collect(Collectors.toList());
    }

    public boolean isTagged(Location location) {
        return getRegions().stream().anyMatch(d -> d.contains(location));
    }

}
