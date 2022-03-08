package net.orbitgames.brawl.games.maps;

import java.util.HashMap;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import org.bukkit.Location;

@Getter
@RequiredArgsConstructor
public class GameMap {
	
	@NonNull
	private String name;
	
    
	@NonNull
	private HashMap<String, Location> locations;

}
