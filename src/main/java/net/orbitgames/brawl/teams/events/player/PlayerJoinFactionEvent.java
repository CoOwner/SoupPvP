package net.orbitgames.brawl.teams.events.player;

import net.orbitgames.brawl.teams.type.PlayerTeam;
import net.orbitgames.brawl.teams.events.FactionEvent;
import lombok.Getter;

import org.bukkit.entity.Player;

@Getter
public class PlayerJoinFactionEvent extends FactionEvent {

    private PlayerTeam faction;
    private Player player;

    public PlayerJoinFactionEvent(Player player, PlayerTeam faction) {
        this.player = player;
        this.faction = faction;
    }

}
