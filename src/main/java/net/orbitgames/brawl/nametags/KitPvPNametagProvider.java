package net.orbitgames.brawl.nametags;

import net.orbitgames.brawl.profile.Profile;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.rank.Rank;
import net.orbitgames.spartan.nametag.NametagInfo;
import net.orbitgames.spartan.nametag.NametagProvider;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/20/2020.
 */
public class KitPvPNametagProvider extends NametagProvider {

    public KitPvPNametagProvider() {
        super("KitPvP Provider", 5);
    }

    @Override
    public NametagInfo fetchNametag(Player toRefresh, Player refreshFor) {
        Rank r = PlayerData.getByUuid(toRefresh.getUniqueId()).getDisplayRank();

        return createNametag(toRefresh, r.getColor(), "");

        //Clan viewerTeam = Clans.instance.getClanHandler().getByPlayer(refreshFor.getUniqueId());
        /*
        KitPvPProfile viewerProfile = KitPvPProfile.getByUuid(refreshFor.getUniqueId());
        Profile profile = BukkitAPI.getProfile(toRefresh.getPlayer());
        NametagInfo nametagInfo = null;

        if (viewerProfile.getFocusedUUID() != null && viewerProfile.getFocusedUUID().equals(toRefresh.getUniqueId())) {
            nametagInfo = createNametag(toRefresh, ChatColor.LIGHT_PURPLE.toString(), "");
        } /*else if (viewerProfile.isClanNameTags()) {
            if (viewerTeam != null) {
                if (viewerTeam.getMembers().containsKey(toRefresh.getUniqueId())) {
                    nametagInfo = createNametag(toRefresh, ChatColor.DARK_GREEN.toString(), "");
                }
            }

            // You always see yourself as green.*/
        /*if (refreshFor == toRefresh) {
            nametagInfo = createNametag(toRefresh, ChatColor.DARK_GREEN.toString(), "");
        }/*else {
            // rank color
            nametagInfo = createNametag(toRefresh, CC.translate(profile.getColor()), "");
        }*/

        // If nothing custom was set, fall back on yellow.
        //return (nametagInfo == null ? createNametag(toRefresh, ChatColor.RED.toString(), "") : nametagInfo);
    }

    private NametagInfo createNametag(Player toRefresh, String prefix, String suffix) {
        Profile profile = Profile.getByPlayer(toRefresh);

        return createNametag(profile.getLeaderboardPrefix("", " ") + prefix, suffix);
    }   
}