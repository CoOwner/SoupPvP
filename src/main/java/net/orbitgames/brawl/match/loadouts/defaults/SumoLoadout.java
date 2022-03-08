package net.orbitgames.brawl.match.loadouts.defaults;

import net.orbitgames.brawl.match.loadouts.MatchLoadout;

import java.util.HashMap;

import org.bukkit.Material;

public class SumoLoadout extends MatchLoadout {
	

    public SumoLoadout() {
        super("Sumo",
        		Material.STICK,
                null, null, null,
                0, false, true, true, false, -1L, 1, 3, new HashMap<>(), true);
    }

    @Override
    public int getWeight() {
        return 1;
    }
}
