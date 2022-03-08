package net.orbitgames.brawl.leaderboards.menu;

import com.mongodb.BasicDBObject;
import net.orbitgames.brawl.leaderboards.LeaderboardType;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.profile.stats.StatsMenu;
import net.orbitgames.brawl.util.CC_SOUP;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.WordUtils;
import org.bson.Document;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.rank.Rank;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.pagination.PaginatedMenu;
import net.orbitgames.spartan.util.UUIDUtils;

import java.util.*;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:06
 */
@AllArgsConstructor
public class LeaderboardMenu extends PaginatedMenu {

    private final String objectName;

    @Override
    public String getPrePaginatedTitle(Player player) {
        switch (objectName) {
            case "kills":
                return "Most Kills";
            case "deaths":
                return "Most Deaths";
            case "highestKillStreak":
                return "Highest KillStreak";
            default:
                return "Top " + objectName + "'s";
        }
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        List<Document> documents = Profile.getCollection()
                .find()
                .limit(buttons.size())
                .sort(new BasicDBObject(objectName, -1))
                .into(new ArrayList<>());
        
        int i = 0;
        for (Document document : documents) {
            i++;
            UUID uuid = UUID.fromString(document.getString("uuid"));
            int objectNumber = document.getInteger(objectName);
            int finalI = i;
            String niceName = LeaderboardType.getByName(objectName).getNiceName();

            if (finalI >= 10) {
                break;
            }

            buttons.put(buttons.size(), new Button() {
                
                @Override
                public String getName(Player player) {
                    Rank r = PlayerData.getByUuid(player.getUniqueId()).getDisplayRank();

                    if (r == null) {
                        return ChatColor.GRAY + UUIDUtils.name(uuid);
                    }

                    return r.getColor() + UUIDUtils.name(uuid); // untested
                }

                
                @Override
                public Material getMaterial(Player player) {
                    return Material.SKULL_ITEM;
                }

                
                @Override
                public List<String> getDescription(Player player) {
                    return Arrays.asList(
                            " ",
                            CC_SOUP.translate("&7" + WordUtils.capitalize(niceName) + ": &6" + objectNumber),
                            CC_SOUP.translate("&7Position: &6#" + finalI),
                            " ",
                            CC_SOUP.translate("&7&oClick to view")
                    );
                }

                @Override
                public void clicked(Player player, int slot, ClickType clickType) {
                    Profile kitPvPProfile = Profile.getByUuid(uuid);
                    new StatsMenu(kitPvPProfile).openMenu(player);
                }
            });
        }

        return buttons;
    }
}
