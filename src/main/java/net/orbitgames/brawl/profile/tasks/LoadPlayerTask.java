package net.orbitgames.brawl.profile.tasks;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;

public class LoadPlayerTask implements Runnable {

    private Profile profile;

    private Brawl plugin;


    public LoadPlayerTask(final Brawl plugin, Profile profile) {
        this.plugin = plugin;
        this.profile = profile;
    }
    
    @Override
    public void run() {

        if (profile == null) {
            return;
        }
        int totalwins = 0;
        for(Game game : plugin.getGameHandler().getGames()) {
        	if(!profile.getEventWins().containsKey(game.getName())) {
        		profile.setEventWins(game.getName(), 0);
        	}
        	totalwins += profile.getEventWins().get(game.getName());
        	
        }
        profile.getStats().set(StatSlot.EVENT_WINS, totalwins);
        
        
        for(MatchLoadout match : plugin.getMatchHandler().getMatchLoadouts()) {
       
        	if(match.isRanked()) {
        		if(!profile.getRegularElo().containsKey(match.getName())) {
        			profile.getRegularElo().put(match.getName(), 1500);
        		}
        	}
        	
        	
        }
        

    }
}
