package net.orbitgames.brawl.teams.events.player;

import net.orbitgames.brawl.teams.events.FactionEvent;
import net.orbitgames.brawl.teams.type.PlayerTeam;
import lombok.Getter;

import org.bukkit.entity.Player;

@Getter
public class PlayerLeaveFactionEvent extends FactionEvent {

    private PlayerTeam faction;
    private Player player;

    public PlayerLeaveFactionEvent(Player player, PlayerTeam faction) {
        this.player = player;
        this.faction = faction;
    }

}
