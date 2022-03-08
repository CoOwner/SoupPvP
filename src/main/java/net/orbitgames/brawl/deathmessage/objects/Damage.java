package net.orbitgames.brawl.deathmessage.objects;

import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;
import lombok.Getter;
import org.bukkit.ChatColor;
import net.orbitgames.spartan.util.UUIDUtils;

public abstract class Damage {

    @Getter
    private final String damaged;
    @Getter
    private final double damage;
    @Getter
    private final long time;

    public Damage(String damaged, double damage) {
        this.damaged = damaged;
        this.damage = damage;
        this.time = System.currentTimeMillis();
    }

    public abstract String getDeathMessage();

    public String wrapName(String player) {
        int kills = (int) Profile.getByUuid(UUIDUtils.uuid(player)).getStats().get(StatSlot.KILLS);

        return (player + ChatColor.GRAY + "[" + ChatColor.RESET + kills + ChatColor.GRAY + "]" + ChatColor.YELLOW);
    }

    public long getTimeDifference() {
        return System.currentTimeMillis() - time;
    }

}