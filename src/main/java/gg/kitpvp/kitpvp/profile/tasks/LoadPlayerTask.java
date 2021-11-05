package gg.kitpvp.kitpvp.profile.tasks;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.profile.Profile;

public class LoadPlayerTask implements Runnable {

    private Profile profile;

    private KitsPlugin plugin;


    public LoadPlayerTask(final KitsPlugin plugin, Profile profile) {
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
        			profile.getRegularElo().put(match.getName(), 1000);
        		}
        	}
        	
        	
        }
        

    }
}
