package net.orbitgames.brawl.match;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;

import java.util.UUID;

@AllArgsConstructor(access=AccessLevel.PRIVATE)
public class PlayerRematchInvite {

    @Getter private UUID player1;
    @Getter private UUID player2;
    @Getter private MatchLoadout kitType;
    @Getter private long sent;
    
    public static PlayerRematchInvite createRematchInvite(UUID sender, UUID target, MatchLoadout detailedKitType) {
    	
        if (detailedKitType == null) {
            detailedKitType = Brawl.getInstance().getMatchHandler().getMatchLoadouts().get(0);
        }

        return new PlayerRematchInvite(sender, target, detailedKitType, System.currentTimeMillis());
    }

    public int getLifetime() {
        return ((int) (System.currentTimeMillis() - sent) / 1000);
    }

    public boolean isValid() {
        return (getLifetime() <= MatchHandler.REMATCH_TIMEOUT);
    }

}