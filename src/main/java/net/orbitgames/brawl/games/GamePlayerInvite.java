package net.orbitgames.brawl.games;

import net.orbitgames.brawl.match.MatchHandler;

import java.util.UUID;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access=AccessLevel.PRIVATE)
public class GamePlayerInvite {

    @Getter private UUID sender;
    @Getter private UUID target;
    @Getter private long sent;
    
    public static GamePlayerInvite createInvite(UUID sender, UUID target) {


        return new GamePlayerInvite(sender, target, System.currentTimeMillis());
    }

    public int getLifetime() {
        return ((int) (System.currentTimeMillis() - sent) / 1000);
    }

    public boolean isValid() {
        return (getLifetime() <= MatchHandler.REMATCH_TIMEOUT);
    }

}