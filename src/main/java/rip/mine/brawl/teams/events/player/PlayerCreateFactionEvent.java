package rip.mine.brawl.teams.events.player;

import rip.mine.brawl.teams.events.FactionEvent;
import rip.mine.brawl.teams.type.PlayerTeam;
import lombok.Getter;

import org.bukkit.entity.Player;

@Getter
public class PlayerCreateFactionEvent extends FactionEvent {

    private PlayerTeam faction;
    private Player player;

    public PlayerCreateFactionEvent(Player player, PlayerTeam faction) {
        this.player = player;
        this.faction = faction;
    }

}
