package net.orbitgames.brawl.match.events;

import lombok.Getter;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class EloSearchExpireEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    @Getter private Player player;
   

    public EloSearchExpireEvent(Player player) {
    	this.player = player;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }
}
