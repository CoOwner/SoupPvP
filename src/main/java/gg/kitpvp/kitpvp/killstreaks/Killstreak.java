package gg.kitpvp.kitpvp.killstreaks;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

public abstract class Killstreak implements Listener, Comparable {
	
	public abstract void onKill(Player player);
	
	public abstract void onActivate(Player player);
	
	public abstract String getName();
	
	public abstract Material getIcon();

	public abstract String getDisplayName();
	
	public abstract Integer getAmount();
	
    public abstract String getDescription();
    
    public abstract int getId();
    
    
    public boolean isInteractable() {
    	return true;
    }
    
    public byte getIconData() {
        return (byte) 0;
    }

    @Override
    public final int compareTo(Object killstreak) {
        if (killstreak instanceof Killstreak) {
            return Integer.valueOf(getId()).compareTo(((Killstreak) killstreak).getId());
        }
        return -1;
    }
}
