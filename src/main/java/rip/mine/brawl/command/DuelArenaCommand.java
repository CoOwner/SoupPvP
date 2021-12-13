package rip.mine.brawl.command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.profile.Profile;
import rip.mine.brawl.profile.ProfileHandler;
import rip.mine.brawl.region.Region;
import rip.mine.spartan.command.Command;

public class DuelArenaCommand {

    @Command(names = {"1v1"}, permission = "")
    public static void duel(Player sender) {
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	
        if (!profile.isSpawnProt()) {
            sender.sendMessage(ChatColor.RED + "You need to be in spawn to warp to this location.");
            return;
        }

        ProfileHandler ph = Brawl.getInstance().getProfileHandler();

        Region one_versus_one = Brawl.getInstance().getRegionHandler().getRegion("DUEL_SPAWN");

        if (one_versus_one == null) {
            sender.sendMessage(ChatColor.RED + "The 1v1 arena is disabled.");
            return;
        }
        
        ph.warp(sender, ph.chooseDuelSpawnLocation(), 0, () -> {
                    ph.addArenaItems(sender);
                    profile.setDuelMode(true);
                    profile.setSelectedKit(null);
                }
        );
    }
}
