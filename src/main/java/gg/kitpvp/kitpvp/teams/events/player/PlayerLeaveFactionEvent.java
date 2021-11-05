package gg.kitpvp.kitpvp.teams.events.player;

import gg.kitpvp.kitpvp.teams.events.FactionEvent;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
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
