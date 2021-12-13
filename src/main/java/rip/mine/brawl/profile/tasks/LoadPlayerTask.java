package rip.mine.brawl.profile.tasks;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.leaderboards.StatSlot;
import rip.mine.brawl.match.loadouts.MatchLoadout;
import rip.mine.brawl.profile.Profile;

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
