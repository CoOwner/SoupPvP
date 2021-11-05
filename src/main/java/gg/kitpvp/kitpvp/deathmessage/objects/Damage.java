package gg.kitpvp.kitpvp.deathmessage.objects;

import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import gg.kitpvp.kitpvp.profile.Profile;
import lombok.Getter;
import org.bukkit.ChatColor;
import gg.kitpvp.kitpvp.KitsPlugin;
import rip.mine.spartan.util.UUIDUtils;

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