package net.orbitgames.brawl.listener;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.TitleType;
import net.orbitgames.brawl.kit.Kit;
import org.bukkit.GameMode;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.match.Match;
import net.orbitgames.brawl.match.MatchState;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.region.RegionUtil;
import net.orbitgames.brawl.region.Tag;
import net.orbitgames.brawl.timers.PlayerTimer;
import net.orbitgames.brawl.util.CC_SOUP;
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
                player.removeMetadata("requireLand", Brawl.getInstance());
            }
        }

        Location to = event.getTo();
        Location from = event.getFrom();


        if (to.getX() != from.getX() || to.getZ() != from.getZ() || to.getY() != from.getY()) {

            Match match = Brawl.getInstance().getMatchHandler().getMatch(event.getPlayer());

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
                player.sendMessage(ChatColor.YELLOW + "Your safety has been removed");
//                LunarClientAPI.getInstance().sendTitle(player, TitleType.TITLE, CC_SOUP.translate("&a&lPVP Zone"), Duration.ofMillis(2000));
//                LunarClientAPI.getInstance().sendTitle(player, TitleType.SUBTITLE, CC_SOUP.translate("&7&oYou have left the safezone"), Duration.ofMillis(1200));

                ps.setSpawnProt(false);
                event.getPlayer().closeInventory();

                if (player.getGameMode() == GameMode.SURVIVAL) { //jump down & get kit if on survival
                    if (ps.getSelectedKit() == null && !ps.isCustomInv()) {
                        if (ps.isDuelMode()) {
                            return;
                        }

                        Kit defKit = Brawl.getInstance().getKitHandler().getDefault();

                        if (ps.getLastKit() != null && ps.ownsKit(ps.getLastKit())) {
                            defKit = ps.getLastKit();
                        }

                        defKit.applyKit(event.getPlayer());
                    }
                }

            }
            if (!ps.isSpawnProt() && Tag.SPAWN.isTagged(event.getTo())) {
                if (PlayerTimer.isOnCooldown("pvpTag", player)) {
                    player.teleport(event.getFrom());
                    player.sendMessage(CC_SOUP.translate("&cYou cannot enter spawn while pvp-tagged."));
                    return;
                }


                ps.setSpawnProt(true);

//                player.sendMessage((ChatColor.YELLOW + "Leaving:" + ChatColor.DARK_RED + " The Warzone" + ChatColor.YELLOW + ',' + ChatColor.YELLOW + " Entering: " + ChatColor.DARK_GREEN + "Safezone"));
                player.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
//            }
            }
        }
    }
}
