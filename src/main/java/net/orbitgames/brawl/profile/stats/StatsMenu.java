package net.orbitgames.brawl.profile.stats;

import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.rank.Rank;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;
import net.orbitgames.spartan.util.ItemBuilder;
import net.orbitgames.spartan.util.UUIDUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Chris
 * Date: 29/03/2020
 * Time: 23:33
 */
@AllArgsConstructor
public class StatsMenu extends Menu {

    private final Profile profileStats;

    @Override
    public String getTitle(Player player) {
        return profileStats.getName() + "'s Stats";
    }

    @Override
    public int size(Map<Integer, Button> buttons) {
        return 9;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        Rank r = PlayerData.getByUuid(player.getUniqueId()).getDisplayRank();

        int kills = (int) profileStats.getStats().get(StatSlot.KILLS);
        int deaths = (int) profileStats.getStats().get(StatSlot.DEATHS);
        int killStreak = (int) profileStats.getStats().get(StatSlot.CURRENT_STREAK);
        int highestKillStreak = (int) profileStats.getStats().get(StatSlot.MAX_STREAK);

        buttons.put(4, Button.fromItem(ItemBuilder.of(Material.SKULL_ITEM).data((short) 3).name(CC_SOUP.translate(r.getColor() + UUIDUtils.name(profileStats.getUuid()) + "'s &7Stats")).addToLore(
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &6Rank: &f" + r.getColor() + r.getName(),
                "",
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &aKills: &f" + kills,
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &cDeaths: &f" + deaths,
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &6Kill Streak: &f" + killStreak,
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + "  &6&lTop Killstreak: &f" + highestKillStreak).build()));

        return buttons;
    }
}
