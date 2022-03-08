package net.orbitgames.brawl.profile;

import net.orbitgames.brawl.kit.Kit;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.killstreak.KillStreak;
import net.orbitgames.brawl.kit.stats.KitStatistics;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.match.PlayerRematchInvite;
import net.orbitgames.brawl.match.Rematch;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import net.orbitgames.brawl.profile.tasks.LoadPlayerTask;
import net.orbitgames.brawl.region.Region;
import net.orbitgames.brawl.region.Tag;
import net.orbitgames.brawl.timers.Timer;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.ItemBuilder;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.util.PlayerUtils;
import net.orbitgames.spartan.util.TimeUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class ProfileHandler {

	private Brawl plugin;
	@Getter private Map<Player, Long> cooldown;
	public ProfileHandler(Brawl plugin) {
		this.plugin = plugin;
		this.cooldown = new HashMap<>();
	}
	
//	public boolean inSpectator(Player player) {
//		if(plugin.getMatchHandler().getMatch(player) != null && plugin.getMatchHandler().getMatch(player).getSpectators().contains(player.getUniqueId())) {
//			return true;
//		} else if(plugin.getGameHandler().getSpectators().contains(player.getUniqueId())) {
//			return true;
//		}
//		return false;
//	}
//	
//	public void addEventSpectator(Player player) {
//		Profile profile = Profile.getByUuid(player.getUniqueId());
//		GameHandler gh = Brawl.getInstance().getGameHandler();
//		
//		if(gh.getUpcomingGame() != null) {
//			player.sendMessage(ChatColor.RED + "That event has not started yet!");
//			return;
//		}
//		PlayerUtils.resetInventory(player, GameMode.CREATIVE);
//		if(plugin.getMatchHandler().getMatch(player) != null && plugin.getMatchHandler().getMatch(player).getSpectators().contains(player.getUniqueId())) {
//			removeSpectator(player);
//		}
//		
//		profile.setSpawnProt(false);
//		profile.setDuelMode(false);
//		profile.setSelectedKit(null);
//		
//		gh.addSpectator(player.getUniqueId());
//		
//		if(gh.getActiveGame() != null) {
//			player.teleport(gh.getActiveGame().getLocation());
//		}
////		for(Player player2 : Bukkit.getOnlinePlayers()) {
////			if(player2 == null) continue;
////			if(Brawl.getInstance().getProfileHandler().inSpectator(player2)) {
////				player.hidePlayer(player2);
////			}
////		}. 
//		addSpectatorItems(player);
//		for(Player online : Bukkit.getOnlinePlayers()) {
//			if(online == null || player == null) continue;
//			if(Brawl.getInstance().getProfileHandler().inSpectator(online)) {
//				
//				if(profile.isSpectatorPlayersHidden()) {
//					player.hidePlayer(online);
//				} else {
//					player.showPlayer(online);
//				}
//			}
//			if(Brawl.getInstance().getProfileHandler().inSpectator(player)) {
//				Profile profileO = Profile.getByUuid(online.getUniqueId());
//				if(profileO.isSpectatorPlayersHidden()) {
//					online.hidePlayer(player);
//				} else {
//					online.showPlayer(player);
//				}
//			}
//		}
//		player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
//		player.updateInventory();
//	}
//	
//	public void addMatchSpectator(Player player, Match match, Player target) {
//		Profile profile = Profile.getByUuid(player.getUniqueId());
//		
//		
//		PlayerUtils.resetInventory(player, GameMode.CREATIVE);
//		if(plugin.getGameHandler().getSpectators().contains(player.getUniqueId())) {
//			plugin.getGameHandler().removeSpectator(player.getUniqueId());
//		}
//		MatchHandler mh = Brawl.getInstance().getMatchHandler();
//		boolean canSpec = true;
//		Player player4 = null;
//		for(Player player3 : match.getPlayers()) {
//			Profile profile3 = Profile.getByUuid(player3.getUniqueId());
//			if(!profile3.isAllowSpectators()) {
//				canSpec = false;
//				player4 = player3;
//				break;
//			}
//		}
//		if(!canSpec) {
//			if(player4 != null) {
//				player.sendMessage(ChatColor.RED + player4.getDisplayName() + ChatColor.RED + " has disabled spectating matches.");
//			} else {
//				player.sendMessage(ChatColor.RED + "You cannot spectate this match.");
//			}
//			return;
//		}
//		profile.setSpawnProt(false);
//		profile.setDuelMode(false);
//		profile.setSelectedKit(null);
//		
//		for(Match match2 : mh.getMatches()) {
//			if(match2 != null) {
//				if(match2.getSpectators().contains(player.getUniqueId())) {
//					for(Player player2 : match2.getPlayers()) {
//						player.hidePlayer(player2);
//						Profile profile2 = Profile.getByUuid(player2.getUniqueId());
//						if(profile2 == null) continue;
//						if(profile2.isSpectatorMessage() && !player.hasMetadata("hidden") || !player.hasPermission(PivotConstants.STAFF_PERMISSION)) {
//							if(match.getState() != MatchState.FINISHED) {
//								player2.sendMessage(ChatColor.GOLD + player.getName() + ChatColor.YELLOW + " is no longer spectating.");
//							}
//						}
//					}
//					match2.getSpectators().remove(player.getUniqueId());
//				}
//			}
//		}
//		for(Player player2 : match.getPlayers()) {
//			player.showPlayer(player2);
//		}
//
//		match.getSpectators().add(player.getUniqueId());
//		for(Player player2 : match.getPlayers()) {
//			player.showPlayer(player2);
//			Profile profile2 = Profile.getByUuid(player2.getUniqueId());
//	    		
//			if(profile2 == null) continue;
//			
//			if(profile2.isSpectatorMessage() && !player.hasMetadata("hidden") || !player.hasPermission(PivotConstants.STAFF_PERMISSION)) {
//				player2.sendMessage(ChatColor.GOLD + player.getName() + ChatColor.YELLOW + " is now spectating.");
//			}
//		}
//		//Location average = new Location(match.getArena().getFirstTeamLocation().getWorld(), ( (match.getArena().getFirstTeamLocation().getX() + match.getArena().getSecondTeamLocation().getX() ) / 2), ( (match.getArena().getFirstTeamLocation().getY() + match.getArena().getSecondTeamLocation().getY() ) / 2), ( (match.getArena().getFirstTeamLocation().getZ() + match.getArena().getSecondTeamLocation().getZ() ) / 2));
//		player.teleport(target);
//		player.sendMessage(ChatColor.YELLOW + "You are now spectating " + ChatColor.GOLD.toString() + match.getPlayers()[0].getName() + " vs " + match.getPlayers()[1].getName() + ChatColor.YELLOW + " match.");
//		addSpectatorItems(player);
//		player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
//	}
//	
//	public void removeSpectator(Player player) {
//		Profile profile = Profile.getByUuid(player.getUniqueId());
//		
//		
//
//		GameHandler gh = Brawl.getInstance().getGameHandler();
//		MatchHandler mh = Brawl.getInstance().getMatchHandler();
//		
//		if(gh.getSpectators().contains(player.getUniqueId())) {
//
//			profile.setSpawnProt(true);
//			profile.setDuelMode(false);
//			profile.setSelectedKit(null);
//
//			gh.removeSpectator(player.getUniqueId());
//			if(gh.getActiveGame() != null && gh.getActiveGame().getPlayers().containsKey(player)) {
//				gh.getActiveGame().getPlayers().put(player.getUniqueId(), GamePlayerState.REMOVED);
////				Game game = gh.getActiveGame();
////				if(game instanceof DuoSumo) {
////					DuoSumo fat = ((DuoSumo)game);
////					if(fat != null && fat.getByPlayer(player) != null) {
////						net.orbitgames.brawl.minigames.Team team = fat.getByPlayer(player);
////						team.getPlayers().put(player, GamePlayerState.REMOVED);
////					}
////				}
//				//TODO ADD 2V2 SUMO FUNCTION BACK
//			}
//			profile.setSpawnProt(true);
//			player.setFlying(false);
//			player.setAllowFlight(false);
//			player.teleport(this.getSpawnLocation());
//			profile.setSpawnProt(true);
//			profile.setDuelMode(false);
//			profile.setSelectedKit(null);
//			this.addSpawnItems(player);
//			player.sendMessage(ChatColor.YELLOW + "You are no longer spectating the event.");
//			for(Player online : Bukkit.getOnlinePlayers()) {
//				if(online == null || player == null) continue;
//				if(player.hasMetadata("hidden")) continue;
//				online.showPlayer(player);
//			}
//		} else if(mh.getMatch(player) != null && mh.getMatch(player).getSpectators().contains(player.getUniqueId())) {
//
//			Match match = mh.getMatch(player);
//			for(Player player2 : match.getPlayers()) {
//				if(match.getKitType().isSumo()) {
//					player.hidePlayer(player2);
//				}
//				Profile profile2 = Profile.getByUuid(player2.getUniqueId());
//				if(profile2 == null) continue;
//				if(profile2.isSpectatorMessage() && !player.hasMetadata("hidden") || !player.hasPermission("thecraft.staff")) {
//					if(match.getState() != MatchState.FINISHED) {
//						player2.sendMessage(ChatColor.GOLD + player.getName() + ChatColor.YELLOW + " is no longer spectating.");
//					}
//				}
//			}
//			
//			match.getSpectators().remove(player.getUniqueId());
//			profile.setSpawnProt(false);
//			profile.setDuelMode(true);
//			profile.setSelectedKit(null);
// 			player.teleport(chooseDuelSpawnLocation());
//			addArenaItems(player);
//			player.sendMessage(ChatColor.YELLOW + "You are no longer spectating " + ChatColor.GOLD.toString() + match.getPlayers()[0].getName() + " vs " + match.getPlayers()[1].getName() + ChatColor.YELLOW + " match.");
//		} else {
//			player.teleport(this.getSpawnLocation());
//			player.setFlying(false);
//			player.setAllowFlight(false);
//			player.teleport(this.getSpawnLocation());
//			this.addSpawnItems(player);
//		}
//	}
	
    public void disable() {

        for (Profile profile : Profile.getProfiles()) {
            profile.save();
        }

    }
    
    private void loadPlayerData(final Profile player) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, new LoadPlayerTask(plugin, player));
    }
    
    public void createPracticePlayer(Player player) {
        Profile profile = new Profile(player.getUniqueId());
        addSpawnItems(player);
        this.loadPlayerData(profile);
    }

    public Profile getPracticePlayer(Player player) {
        return Profile.getByUuid(player.getUniqueId());
    }

    public Profile getPracticePlayer(UUID uuid) {
        return Profile.getByUuid(uuid);
    }
    
    public int getGlobalElo(Profile player, boolean premium) {
        int i = 0;
        int count = 0;

        for(MatchLoadout kit : plugin.getMatchHandler().getMatchLoadouts()) {
        	if(kit.getName() == null) continue;
        	i += (player.getRegularElo().get(kit.getName()) == null ? 1000 : player.getRegularElo().get(kit.getName()));
        	count++;
        	
            
        }

        if(i == 0){
            i = 1;
        }
        if(count == 0){
            count = 1;
        }

        return Math.round(i / count);
    }
    
	public boolean kill(Player player, Player dead) {
		boolean ksEnded = false;

		Profile killerKitPvPProfile = Profile.getByPlayer(player);
		Profile pd = Profile.getByPlayer(dead);
		

		killerKitPvPProfile.getStats().inc(StatSlot.KILLS);
		killerKitPvPProfile.getStats().inc(StatSlot.CURRENT_STREAK);

        int coins = ThreadLocalRandom.current().nextInt(5, 10);
        int pro_coins = ThreadLocalRandom.current().nextInt(35, 50);

        Kit current = killerKitPvPProfile.getSelectedKit();

        if(current != null) {
            if (current.getName().equalsIgnoreCase("PRO") && player.hasPermission("kitpvp.donator")) {
                killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + coins);
                killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + pro_coins);

                player.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "PRO SKILL! " + ChatColor.YELLOW + "You have received " + ChatColor.UNDERLINE + pro_coins + ChatColor.YELLOW + " extra coins for using the PRO kit.");
            } else if (current.getName().equalsIgnoreCase("PRO")) {
                killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + coins);
                killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + 35);

                player.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "PRO SKILL! " + ChatColor.YELLOW + "You have received " + ChatColor.UNDERLINE + "35" + ChatColor.YELLOW + " extra coins for using the PRO kit.");
            }
        }

        if (player.hasPermission("kitpvp.donator")) {
            killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + getWorth(dead));
        }

        killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + coins);

        PlayerData playerData = PlayerData.getByUuid(player.getUniqueId());
        playerData.setCoins(playerData.getCoins() + 3);
//        player.sendMessage(CC_SOUP.translate("&a&lKILL! &7on " + playerData.getPrefix().getStyle() + dead.getDisplayName()));
//        player.sendMessage(CC_SOUP.translate("&a&lKILL! &6+" + coins + "g &b+3C earned for killing " + dead.getDisplayName() + CC.GRAY + '!'));
        player.sendMessage(CC_SOUP.translate("&7[&6" + coins + "g&7 " + PivotConstants.SPLITTER + " &b+3Coins&7] earned for slaying " + dead.getDisplayName() + CC.GRAY + '!'));


//        if (dead.getUniqueId().equals("43654ea3-05d3-4268-96bf-dc9374e6b803")) {
//            if (pd.getAchievementByType(ProfileAchievementType.KILL_HOWDYFAM) == null) {
//                addAchievement(player, profile, ProfileAchievementType.KILL_HOWDYFAM);
//            }
//        }


//        player.sendMessage(CC_SOUP.translate("&bYou have received &e" + coins + " gold &band &e3 coins &bfor killing " + dead.getDisplayName() + "&b."));


        if (pd.getStats().get(StatSlot.CURRENT_STREAK) >= 10) {

//			for(Player player2 : Bukkit.getOnlinePlayers()) {
				
//				player2.sendMessage(ChatColor.WHITE + player.getDisplayName() + ChatColor.YELLOW + " has ended " + ChatColor.GOLD + dead.getName() + ChatColor.YELLOW + " killstreak of " + ChatColor.GOLD + (int)pd.getStats().get(StatSlot.CURRENT_STREAK) + ChatColor.YELLOW + ".");
				
//			}
			 ksEnded = true;
		}

        if (pd.getStats().get(StatSlot.CURRENT_STREAK) > pd.getStats().get(StatSlot.MAX_STREAK)) {
            player.sendMessage(CC_SOUP.translate("&a&lNew record! &eYou died with a killstreak of &d" + (int)killerKitPvPProfile.getStats().get(StatSlot.MAX_STREAK) + "&e!"));
        }
		
		if (killerKitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK) > killerKitPvPProfile.getStats().get(StatSlot.MAX_STREAK)) {
            killerKitPvPProfile.getStats().set(StatSlot.MAX_STREAK, killerKitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK));
            player.sendMessage(CC_SOUP.translate("&a&lNew record! &eYou're on a killstreak of &d" + (int)killerKitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK) + "&e!"));
        }

        if (killerKitPvPProfile.getSelectedKit() != null) {
            KitStatistics ks = killerKitPvPProfile.getStats().getKitStats(killerKitPvPProfile.getSelectedKit());
            ks.setKills(ks.getKills() + 1);
        }

        KillStreak killStreak = Brawl.getInstance().getKillStreakManager().getKillStreak((int)killerKitPvPProfile.getStats().get(StatSlot.CURRENT_STREAK));

        if(killStreak != null) {
            killStreak.onActivate(player);

            String PREFIX = "&6&lSTREAK &7▏ &f" + player.getDisplayName() + " &f";

            player.sendMessage(CC_SOUP.translate("&eYou have received &7" + killStreak.getDisplayMessage() + " &efor a streak of " + killStreak.getStreak() + "!"));
            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d" + killStreak.getStreak() + " &eand received &7" + killStreak.getDisplayMessage() + "&e."));
        }
        
//        if ((pp.getStats().get(StatSlot.CURRENT_STREAK) > 15 && pp.getStats().get(StatSlot.CURRENT_STREAK) % 10 == 0) || (pp.getStats().get(StatSlot.CURRENT_STREAK) == 5 && pp.getStats().get(StatSlot.CURRENT_STREAK) <= 15)) {
//    
//        	for (Player player2 : Bukkit.getOnlinePlayers()) {
//        		player2.sendMessage(ChatColor.WHITE + player.getDisplayName() + ChatColor.YELLOW + " has a killstreak of " + ChatColor.GOLD + (int)pp.getStats().get(StatSlot.CURRENT_STREAK) + ChatColor.YELLOW + "!");
//        	}
//
//        }
        return ksEnded;
	}
	
	public void addSpectatorItems(Player player) {
		Profile profile = Profile.getByUuid(player.getUniqueId());
        ItemBuilder ib = new ItemBuilder();

        player.getInventory().setItem(0, ib.withMaterial(Material.CARPET).withDisplayName(" ").create());

        if(profile.isSpectatorPlayersHidden()) {
			player.getInventory().setItem(1, new ItemBuilder().withMaterial(Material.INK_SACK).withData((byte)8).withDisplayName(ChatColor.GOLD + "Toggle Visibility" + ChatColor.GRAY + " (Hidden)").create());
		} else {
			player.getInventory().setItem(1, new ItemBuilder().withMaterial(Material.INK_SACK).withData((byte)10).withDisplayName(ChatColor.GOLD + "Toggle Visibility" + ChatColor.GRAY + " (Visible)").create());
		}
		
		player.getInventory().setItem(8, new ItemBuilder().withMaterial(Material.FIRE).withDisplayName(ChatColor.RED + "Leave " + ChatColor.BOLD + "Spectator" + ChatColor.GRAY + " (Right Click)").create());
	    player.updateInventory();
	}
	
	public void addArenaItems(Player player) {
		Profile profile = Profile.getByUuid(player.getUniqueId());
		
		ItemBuilder ib = new ItemBuilder();
        PlayerUtils.resetInventory(player, GameMode.SURVIVAL);


        player.getInventory().setItem(0, ib.withMaterial(Material.INK_SACK).withData((byte) 10).withDisplayName(ChatColor.GOLD + "Quick Queue" + ChatColor.GRAY + " (Right Click)").enchant(Enchantment.DURABILITY, 0).create());
        ib.reset();
        player.getInventory().setItem(1, ib.withMaterial(Material.MAGMA_CREAM).withDisplayName(ChatColor.GOLD + "Ranked Queue" + ChatColor.GRAY + " (Right Click)").enchant(Enchantment.DURABILITY, 0).create());
        ib.reset();
        player.getInventory().setItem(2, ib.withMaterial(Material.SLIME_BALL).withDisplayName(ChatColor.GOLD + "Unranked Queue" + ChatColor.GRAY + " (Right Click)").enchant(Enchantment.DURABILITY, 0).create());
        ib.reset();
        
        for(PlayerRematchInvite pmi : Brawl.getInstance().getMatchHandler().getAllPlayerRematches(player.getUniqueId())) {
        	player.getInventory().setItem(3, Rematch.REQUEST_REMATCH_ITEM);
        }

        player.getInventory().setItem(8, ib.withMaterial(Material.INK_SACK).withData((byte)1).withDisplayName(ChatColor.RED + "Return to " + ChatColor.BOLD + "Spawn" + ChatColor.GRAY + " (Right Click)").create());
        ib.reset();
        
        player.getInventory().setItem(7, ib.withMaterial(Material.GOLD_AXE).withDisplayName(ChatColor.GOLD + "Duel Player" + ChatColor.GRAY + " (Right Click)").create());
        player.updateInventory();
    }
	
    public void respawn(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	
    	if(profile != null) {
    		profile.setCombatTaggedTil(-1);
    		profile.setCustomInv(false);
    		profile.getDamageReceived().clear();
            player.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
    		
    		if(profile.isDuelMode()) {
    			
    			player.teleport(chooseDuelSpawnLocation());
    			addArenaItems(player);
    			
    		} else {
    			
    			addSpawnItems(player);
    			profile.setSpawnProt(true);
                player.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
    			player.teleport(getSpawnLocation());
    			
    			
    		}
    		
    	}
      
    }

    public void reset(Player player) {
        Profile profile = Profile.getByUuid(player.getUniqueId());

        player.teleport(Bukkit.getWorld("world").getSpawnLocation());
        player.setHealth(20.0);
        player.setMaxHealth(20.0);
        player.setFoodLevel(20);
        player.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
        player.eject();

        profile.setSelectedKit(null);
        profile.setSpawnProt(true);
        Brawl.getInstance().getMatchHandler().cleanup(player.getUniqueId());

        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }

        Timer.removeAllTimers(player.getUniqueId());
        addSpawnItems(player);
    }

	public void addSpawnItems(Player player) {
        ItemBuilder ib = new ItemBuilder();
        PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
        Profile profile = Profile.getByPlayer(player);
        profile.setDuelMode(false);

        player.getInventory().setItem(0, ib.withMaterial(Material.ENCHANTED_BOOK).withDisplayName(ChatColor.YELLOW + "Kit Selector" + ChatColor.GRAY + " (Right Click)").create());
        if (profile.getLastKit() != null) {
            player.getInventory().setItem(1, ib.reset().withMaterial(Material.WATCH).withDisplayName(ChatColor.YELLOW + "Previous Kit" + ChatColor.GRAY + " (" + (profile.getLastKit() == null ? "None" : profile.getLastKit().getName()) + ")").create());
        }
        GameHandler gh = Brawl.getInstance().getGameHandler();
        if(gh.getActiveGame() != null) {
            player.getInventory().setItem(3, gh.getSpectatorItem());
        } else {
            player.getInventory().setItem(3, ib.reset().withMaterial(Material.NETHER_STAR).withDisplayName(ChatColor.AQUA + "Event Manager" + ChatColor.GRAY + " (Right Click)").create());
        }
        player.getInventory().setItem(4, ib.reset().withMaterial(Material.MAP).withDisplayName("%MAP%").create()); //if you left click, it allows you to spectate around the map :D
        player.getInventory().setItem(5, ib.reset().withMaterial(Material.EYE_OF_ENDER).withDisplayName(ChatColor.AQUA + "1v1" + ChatColor.GRAY + " (Right Click)").create());
        player.getInventory().setItem(7, ib.reset().withMaterial(Material.NAME_TAG).withDisplayName(ChatColor.GOLD + "Statistics" + ChatColor.GRAY + " (Right Click)").create());
        player.getInventory().setItem(8, ib.reset().withMaterial(Material.GOLD_INGOT).withDisplayName(ChatColor.GOLD + "Gold Shop" + ChatColor.GRAY + " (Right Click)").create());
        player.updateInventory();
    }
	
	public void addQueueItems(Player player) {
        ItemBuilder ib = new ItemBuilder();
        PlayerUtils.resetInventory(player, GameMode.SURVIVAL);

        ib.withMaterial(Material.INK_SACK).withData((byte)1).withDisplayName(ChatColor.RED + "Leave Queue" + ChatColor.GRAY + " (Right Click)");
        player.getInventory().setItem(0, ib.create());
        player.updateInventory();
    }
	
	public void warp(Player player, Location loc, int seconds, Runnable... onTp) {
		
		//Do some checks if they are able to instant teleport.
		
		Profile profile = Profile.getByPlayer(player);
		
		if(instantTeleport(player)) {
		
			player.teleport(loc);
			for (Runnable rb : onTp) {
				rb.run();
			}
			profile.setCombatTaggedTil(-1);
			return;
		}
		
		player.sendMessage(ChatColor.YELLOW + "Warping in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(seconds) + ChatColor.YELLOW + ".");

        if (profile.getTpTask()!= null) {
            profile.getTpTask().cancel();
        }

        profile.setTpTask(new BukkitRunnable() {
            @Override
            public void run() {
                if (player != null && player.isOnline()) {
                    player.teleport(loc);
        			profile.setCombatTaggedTil(-1);

                    if (onTp != null && onTp.length > 0) {
                        for (Runnable rb : onTp) {
                            rb.run();
                        }
                    }
                }
                cancel();
                profile.setTpTask(null);

            }
        });

        profile.getTpTask().runTaskLater(Brawl.getInstance(), seconds * 20L);
		
	}
	
	private boolean instantTeleport(Player player) {
		Profile profile = Profile.getByPlayer(player);
		if(player.getGameMode() == GameMode.CREATIVE) return true;
		if(profile.isSpawnProt()) return true;
		
		return false;
	}

	
	public double getWorth(Player player) {
		Profile profile = Profile.getByPlayer(player);
     
		if (profile.isDuelMode()) {
            double base = (ThreadLocalRandom.current().nextDouble() * 10D) + 35;
            double kdr = profile.getStats().get(StatSlot.KILLS) / (profile.getStats().get(StatSlot.DEATHS) == 0 ? 1 : profile.getStats().get(StatSlot.DEATHS));
            double kills = profile.getStats().get(StatSlot.KILLS);

            double mult = .75 + (kdr * Math.min(1, kills / 50));

            return base * mult;

        } else {

            double base = (ThreadLocalRandom.current().nextDouble() * 10D) + 30;

            base += profile.getSelectedKit() != null && !profile.getSelectedKit().isFree() ? 15 : 0;
            base += profile.getStats().get(StatSlot.CURRENT_STREAK);
            return base;
        }
    }
	
	public Location getSpawnLocation() {
		 return Bukkit.getWorld("world").getSpawnLocation().subtract(0.5, -0.7, 0.5);
	}
	
	public Location chooseDuelSpawnLocation() {
		Region duelSpawn = Tag.DUEL_SPAWN.getRegions().get(0);

		return duelSpawn.getLowerCorner();
	}
}
