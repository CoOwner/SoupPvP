package gg.kitpvp.kitpvp.listener;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.Kit;
import gg.kitpvp.kitpvp.match.Match;
import gg.kitpvp.kitpvp.match.MatchState;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.region.RegionUtil;
import gg.kitpvp.kitpvp.region.Tag;
import gg.kitpvp.kitpvp.timers.PlayerTimer;
import gg.kitpvp.kitpvp.util.CC_SOUP;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.metadata.FixedMetadataValue;

public class MoveListener implements Listener {


    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Profile ps = Profile.getByPlayer(player);

        if(!RegionUtil.inSpawn(event.getTo())) {
            // Patch for kits that exploit Spawn - C0an
            Block block = player.getLocation().getBlock();
            if(player.hasMetadata("requireLand") && block != null && block.getRelative(BlockFace.DOWN) != null && block.getRelative(BlockFace.DOWN).getType() != Material.AIR) {
                player.removeMetadata("requireLand", KitsPlugin.getInstance());
            }
        }

        Location to = event.getTo();
        Location from = event.getFrom();

        
        if (to.getX() != from.getX() || to.getZ() != from.getZ() || to.getY() != from.getY()) {

            Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(event.getPlayer());

            if (match != null && !match.getSpectators().contains(event.getPlayer().getUniqueId()) && match.getState() == MatchState.GRACE_PERIOD) {
            	Location newTo = from.clone();
            	newTo.setPitch(to.getPitch());
            	newTo.setYaw(to.getYaw());
	                
            	event.setTo(newTo);
            	return;
            }
            

            if (ps.isWarping()) {
                if (from.distance(to) > 0.1) {
                    ps.cancelWarp();
                }
            }

            if (ps.isDuelMode()) {
                ps.setSpawnProt(false);
                return;
            }

            if (ps.isSpawnProt() && !Tag.SPAWN.isTagged(event.getTo())) {
                player.sendMessage(ChatColor.YELLOW + "Leaving:" + ChatColor.DARK_GREEN + " Safezone" + ChatColor.YELLOW + ',' + ChatColor.YELLOW + " Entering: " + ChatColor.DARK_RED + "The Warzone");

                ps.setSpawnProt(false);
                event.getPlayer().closeInventory();

                if (ps.getSelectedKit() == null && !ps.isCustomInv()) {
                    Kit defKit = KitsPlugin.getInstance().getKitHandler().getDefault();

                    if (ps.getLastKit() != null && ps.ownsKit(ps.getLastKit())) {
                        defKit = ps.getLastKit();
                    }

                    defKit.applyKit(event.getPlayer());
                }

            }
            if(!ps.isSpawnProt() && Tag.SPAWN.isTagged(event.getTo())) {
                if (PlayerTimer.isOnCooldown("pvpTag", player)) {
                    player.teleport(event.getFrom());
                    player.sendMessage(CC_SOUP.translate("&cYou cannot enter spawn while pvp-tagged."));
                    return;
                }

            	ps.setSpawnProt(true);

                player.sendMessage((ChatColor.YELLOW + "Leaving:" + ChatColor.DARK_RED + " The Warzone" + ChatColor.YELLOW + ',' + ChatColor.YELLOW + " Entering: " + ChatColor.DARK_GREEN + "Safezone"));
                player.setMetadata("JumpDamage", new FixedMetadataValue(KitsPlugin.getInstance(), null));
            }
        }
    }
}
