package net.orbitgames.brawl.listener;


import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.leaderboards.Stats;
import net.orbitgames.brawl.match.*;
import net.orbitgames.brawl.spectator.SpectatorHandler;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.games.commands.GameLeaveCommand;
import net.orbitgames.brawl.games.commands.GameSpectateCommand;
import net.orbitgames.brawl.games.menu.GameMenu;
import net.orbitgames.brawl.kit.randomizer.KitRandomizerMenu;
import net.orbitgames.brawl.match.*;
import net.orbitgames.brawl.match.events.EloSearchExpireEvent;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import net.orbitgames.brawl.match.loadouts.gui.menu.RankedLoadoutSelectionMenu;
import net.orbitgames.brawl.match.loadouts.gui.menu.UnrankedLoadoutSelectionMenu;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.region.Region;
import net.orbitgames.brawl.timers.Timer;
import net.orbitgames.brawl.util.ItemBuilder;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import net.orbitgames.pivot.cosmetics.CosmeticMenu;
import net.orbitgames.pivot.util.CC;

import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class PlayerInteractListener implements Listener {
	
	public boolean hasCooldown(Player player, PlayerInteractEvent event) {
		Long compare = (System.currentTimeMillis() - (Brawl.getInstance().getProfileHandler().getCooldown().get(player) == null ? 0L : Brawl.getInstance().getProfileHandler().getCooldown().get(player).longValue()));
		
//		if(compare <= 0L) {
//
//			player.sendMessage(ChatColor.RED + "You must wait before using this again.");
//			return true;
//
//		}
		Profile profile = Profile.getByUuid(player.getUniqueId());
		if(profile.isInMatch()) return true;
		Brawl.getInstance().getProfileHandler().getCooldown().put(player, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(1));
		event.setCancelled(true);
		return false;
	}
	
	@EventHandler
	public void onElo(EloSearchExpireEvent e) {
		Player player = e.getPlayer();
		if(player != null) {
			if(Brawl.getInstance().getMatchHandler().inRankedQueue(player.getUniqueId())) {
				player.sendMessage(ChatColor.RED + "There's no one online with your elo range.");
			}
		}
		MatchHandler mh = Brawl.getInstance().getMatchHandler();
		if(mh.inQuickQueue(player.getUniqueId())) {
			player.sendMessage(ChatColor.YELLOW + "You have left the " + ChatColor.GOLD + "Quick Queue" + ChatColor.YELLOW + " queue.");
		} else if(mh.inRankedQueue(player.getUniqueId())) {
			for(Entry<MatchLoadout, List<UUID>> loadout : mh.getMatchRankedQueue().entrySet()) {
				if(loadout.getValue().contains(player.getUniqueId())) {
					player.sendMessage(ChatColor.YELLOW + "You have left the " + ChatColor.GOLD + "Ranked " + loadout.getKey().getName() + ChatColor.YELLOW + " queue.");
				}
			}
		} else if(mh.inUnrankedQueue(player.getUniqueId())) {
			for(Entry<MatchLoadout, UUID> loadout : mh.getMatchUnrankedQueue().entrySet()) {
				if(loadout.getValue() == player.getUniqueId()) {
					player.sendMessage(ChatColor.YELLOW + "You have left the " + ChatColor.GOLD + "Unranked " + loadout.getKey().getName() + ChatColor.YELLOW + " queue.");
				}
			}
		}
	}
	

	@EventHandler
	public void onInteractClick(InventoryClickEvent event) {
		Player player = (Player)event.getWhoClicked();

		if (player.hasMetadata("build")) {
			return;
		}

		Profile profile = Profile.getByUuid(player.getUniqueId());

		if(profile.isDuelMode() && !profile.isInMatch()) {
			event.setCancelled(true);
		}


	}
	
	@EventHandler
	public void onInteractDrag(InventoryDragEvent event) {
		Player player = (Player)event.getWhoClicked();

		if (player.hasMetadata("build")) {
			return;
		}

		Profile profile = Profile.getByUuid(player.getUniqueId());
		
		if(profile.isSpawnProt() || profile.isDuelMode() && !profile.isInMatch()) {
			event.setCancelled(true);
		}
	}
	
	
	public boolean isType(ItemStack item, Material type, String displayName) {
		ItemMeta meta = item.getItemMeta();
		
//		if(meta.getDisplayName().equals(displayName) && item.getType() == type) {
//			retj
//		}
		
		return false;
	}
	
	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		Player player = event.getPlayer();
		 Profile profile = Profile.getByUuid(player.getUniqueId());
		 if(event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
			if(event.getItem() == null) return;
			if(event.getItem().getType() == Material.AIR) return;
			
			ItemMeta meta = event.getItem().getItemMeta();
			if(meta == null) return;
			if(meta.getDisplayName() == null) return;
			if(meta.getDisplayName().equals(ChatColor.YELLOW + "Kit Selector" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.ENCHANTED_BOOK) {
				
				if(this.hasCooldown(player, event)) return;
				new KitRandomizerMenu(player).openMenu(player);
				
			} else if(meta.getDisplayName().equals(ChatColor.AQUA + "Event Manager" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.NETHER_STAR) {
				
				if(this.hasCooldown(player, event)) return;
				new GameMenu().openMenu(player);
				
				//TODO: ADD BACK GAME MENU HERE
			} else if(meta.getDisplayName().equals(ChatColor.GOLD + "Statistics" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.NAME_TAG) {

				player.performCommand("stats " + player.getName() + " -a");

			} else if(meta.getDisplayName().equals(ChatColor.GOLD + "Gold Shop" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.GOLD_INGOT) {

				new CosmeticMenu(player).openInventory();
				player.sendMessage(CC.RED + "The shop is temporarily disabled.");
				player.sendMessage(CC.GRAY + "We've opened the cosmetics GUI for you.");
//				player.sendMessage(CC.GRAY + "We've opened the " + CC.YELLOW + "coin" + CC.GRAY + " shop for you until then.");

			} else if(meta.getDisplayName().equals(ChatColor.AQUA + "1v1" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.EYE_OF_ENDER) {

				if(this.hasCooldown(player, event)) return;
				Region one_versus_one = Brawl.getInstance().getRegionHandler().getRegion("DUEL_SPAWN");

				if (one_versus_one == null) {
					player.sendMessage(ChatColor.RED + "The 1v1 arena is disabled.");
					return;
				}
				player.teleport(Brawl.getInstance().getProfileHandler().chooseDuelSpawnLocation());
				Brawl.getInstance().getProfileHandler().addArenaItems(player);
				profile.setDuelMode(true);
				profile.setSelectedKit(null);
				profile.setSpawnProt(false);
		        for (Match match : Brawl.getInstance().getMatchHandler().getMatches()) {
		        	if(match == null) continue;
		        	if(match.getKitType() == null)
		        		continue;
		        	for (Player other : Bukkit.getOnlinePlayers()) {
		        		for (Player member : match.getPlayers()) {
		        			if (!match.contains(other) && !match.getSpectators().contains(other.getUniqueId())) {
		        				member.hidePlayer(other);
		        				if(match.getKitType().isSumo()) {
		        					other.hidePlayer(member);
		        				}
		        			}
		        		}
		        	}
		        }

			} else if(meta.getDisplayName().startsWith(ChatColor.YELLOW + "Previous Kit") && event.getItem().getType() == Material.WATCH) {
				
				if(this.hasCooldown(player, event))
					return;
				if (profile.getLastKit() != null) {
					Kit last = profile.getLastKit();
					last.applyKit(player);
				} else {
					Brawl.getInstance().getKitHandler().getDefault().applyKit(player);
				}
			} else if(meta.getDisplayName().equals(ChatColor.RED + "Leave Queue" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.INK_SACK) {
				
				if(this.hasCooldown(player, event)) return;

				MatchHandler mh = Brawl.getInstance().getMatchHandler();
				if(mh.inQuickQueue(player.getUniqueId())) {
					player.sendMessage(ChatColor.YELLOW + "You have left the " + ChatColor.GOLD + "Quick Queue" + ChatColor.YELLOW + " queue.");
				} else if(mh.inRankedQueue(player.getUniqueId())) {
					for(Entry<MatchLoadout, List<UUID>> loadout : mh.getMatchRankedQueue().entrySet()) {
						if(loadout.getValue().contains(player.getUniqueId())) {
							player.sendMessage(ChatColor.YELLOW + "You have left the " + ChatColor.GOLD + "Ranked " + loadout.getKey().getName() + ChatColor.YELLOW + " queue.");
						}
					}
				} else if(mh.inUnrankedQueue(player.getUniqueId())) {
					for(Entry<MatchLoadout, UUID> loadout : mh.getMatchUnrankedQueue().entrySet()) {
						if(loadout.getValue() == player.getUniqueId()) {
							player.sendMessage(ChatColor.YELLOW + "You have left the " + ChatColor.GOLD + "Unranked " + loadout.getKey().getName() + ChatColor.YELLOW + " queue.");
						}
					}
				} else {
					player.sendMessage(ChatColor.YELLOW + "You have left the queue.");
				}
				mh.cleanup(player.getUniqueId());
				Brawl.getInstance().getProfileHandler().addArenaItems(player);
				player.updateInventory();
	
			} else if(meta.getDisplayName().equals(ChatColor.GOLD + "Unranked Queue" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.SLIME_BALL) {
				
				if(this.hasCooldown(player, event)) return;
				new UnrankedLoadoutSelectionMenu().openMenu(player);
			} else if(meta.getDisplayName().equals(ChatColor.GOLD + "Ranked Queue" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.MAGMA_CREAM) {
				if(this.hasCooldown(player, event)) return;
				new RankedLoadoutSelectionMenu(null, true).openMenu(player);
			} else if(meta.getDisplayName().equals(ChatColor.GOLD + "Quick Queue" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.INK_SACK) {
				
				if(this.hasCooldown(player, event)) return;
				Brawl.getInstance().getMatchHandler().quickMatchQueue(player);
			} else if(meta.getDisplayName().equals(Rematch.REQUEST_REMATCH_ITEM.getItemMeta().getDisplayName()) && event.getItem().getType() == Rematch.REQUEST_REMATCH_ITEM.getType()) {
				
				if(this.hasCooldown(player, event)) return;
				PlayerRematchInvite pri = null;
				UUID target = null;
				UUID sender = null;
				for(PlayerRematchInvite pri2 : Brawl.getInstance().getMatchHandler().getAllPlayerRematches(player.getUniqueId())) {
					if(!pri2.isValid()) return;
					pri = pri2;
					target = (pri2.getPlayer1() == player.getUniqueId() ? pri2.getPlayer2() : pri2.getPlayer1());
					sender = (pri2.getPlayer1() != player.getUniqueId() ? pri2.getPlayer2() : pri2.getPlayer1());
					
				}
				if(!profile.isDuelMode()) {
					player.sendMessage(ChatColor.RED + "You must be in the duel arena to accept duel requests.");
					return;
				  }
				  if (!Profile.getByUuid(target).isDuelMode() || Brawl.getInstance().getMatchHandler().isInMatch(Bukkit.getPlayer(target))) {
					  player.sendMessage(ChatColor.RED + "That player is not in the duel arena.");
					  return;
				  }
				  
				  if(!Profile.getByUuid(target).isToggleDuels()) {
					  
					  Player target2 = Bukkit.getPlayer(target);
					  player.sendMessage((target2 != null ? target2.getDisplayName() : SimpleOfflinePlayer.getByUuid(target).getName()) + ChatColor.RED + " has disabled duel requests.");
					  return;
				  }

				if(pri != null) {
					
					if(Brawl.getInstance().getMatchHandler().hasPlayerInvite(sender, target, pri.getKitType())) {
					      player.sendMessage(ChatColor.YELLOW + "You have already requested " + ChatColor.GOLD + Bukkit.getPlayer(target).getName() + ChatColor.YELLOW + " to a " + ChatColor.GOLD + pri.getKitType().getName() + ChatColor.YELLOW + " rematch.");
						return;
					}
					Brawl.getInstance().getMatchHandler().registerInvitation(PlayerMatchInvite.createMatchInvite(player.getUniqueId(), target, pri.getKitType(), true));
					return;
				}
			} else if(meta.getDisplayName().equals(ChatColor.RED + "Leave " + ChatColor.BOLD + "Spectator" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.INK_SACK) {
				
				if(this.hasCooldown(player, event)) return;
	
				GameLeaveCommand.leave(player);
				
			} else if(meta.getDisplayName().equals(ChatColor.RED + "Leave " + ChatColor.BOLD + "Event" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.INK_SACK) {
				
				if(this.hasCooldown(player, event)) return;
				GameLeaveCommand.leave(player);
				
			} else if(meta.getDisplayName().equals(ChatColor.RED + "Return to " + ChatColor.BOLD + "Spawn" + ChatColor.GRAY + " (Right Click)") && event.getItem().getType() == Material.INK_SACK) {
				
				if(this.hasCooldown(player, event)) return;
	
				this.cleanup(player, profile);
				tp(player);
			} else if(meta.getDisplayName().startsWith(ChatColor.GOLD + "Toggle Visibility") && event.getItem().getType() == Material.INK_SACK) {
			
				if(this.hasCooldown(player, event)) return;
				if(Timer.has(player, "Spectator Visibility")) return;
				Timer.addTimer(player, "Spectator Visibility", TimeUnit.SECONDS.toMillis(5L));
				profile.setSpectatorPlayersHidden(!profile.isSpectatorPlayersHidden());
				if(profile.isSpectatorPlayersHidden()) {
					player.getInventory().setItem(1, new ItemBuilder().withMaterial(Material.INK_SACK).withData((byte)8).withDisplayName(ChatColor.GOLD + "Toggle Visibility" + ChatColor.GRAY + " (Hidden)").create());
				} else {
					player.getInventory().setItem(1, new ItemBuilder().withMaterial(Material.INK_SACK).withData((byte)10).withDisplayName(ChatColor.GOLD + "Toggle Visibility" + ChatColor.GRAY + " (Visible)").create());
				}
				player.updateInventory();
				for(Player online : Bukkit.getOnlinePlayers()) {
					if(online == null || player == null) continue;
					if(Brawl.getInstance().getSpectatorHandler().inSpectator(online.getUniqueId())) {
						
						if(profile.isSpectatorPlayersHidden()) {
							player.hidePlayer(online);
						} else {
							player.showPlayer(online);
						}
					}
				}
			} else if(meta.getDisplayName().equals(Brawl.getInstance().getGameHandler().getSpectatorItem().getItemMeta().getDisplayName()) && event.getItem().getType() == Brawl.getInstance().getGameHandler().getSpectatorItem().getType()) {
				
				if(this.hasCooldown(player, event)) return;

				GameSpectateCommand.spectator(player);
			}
			ItemStack item = event.getItem();
			
		}
		
	}

	public void cleanup(Player player, Profile profile) {
        
        
		GameHandler gh = Brawl.getInstance().getGameHandler();
   	    if(gh.getPlayers().contains(player.getUniqueId())) {
   	    	gh.leave(player.getUniqueId());
   	    }
   	    
   	    Game game = gh.getActiveGame();
   	    SpectatorHandler sh = Brawl.getInstance().getSpectatorHandler();
   	    if(sh.inSpectator(player.getUniqueId())) {
   	    	if(sh.spectatingEvent(player.getUniqueId())) {
   	    		sh.removeEvent(player.getUniqueId(), true);
   	    		return;
   	    	}
   	    	if(sh.spectatingMatch(player.getUniqueId()) != null) {
   	    		sh.removeMatch(player.getUniqueId(), true);
   	    		return;
   	    	}
   	    } else if(game != null) {
   	    	if(game.getPlayers().containsKey(player.getUniqueId())) {
   	    		if(game.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId())) {
	    			game.eliminate(player.getUniqueId());
	    		}
   	    		game.getPlayers().put(player.getUniqueId(), GamePlayerState.REMOVED);
   	    	}
   	    } else  if((game = gh.getUpcomingGame()) != null) {
	    	if(game.getPlayers().containsKey(player.getUniqueId())) {
	    		if(game.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId())) {
	    			game.eliminate(player.getUniqueId());
	    		}
	    		game.getPlayers().put(player.getUniqueId(), GamePlayerState.REMOVED);
	    	}
	    }
   	    
   	    Brawl.getInstance().getMatchHandler().cleanup(player.getUniqueId());
 
	}

	public void tp(Player player) {
 	    player.teleport(Brawl.getInstance().getProfileHandler().getSpawnLocation());
   	    Brawl.getInstance().getProfileHandler().addSpawnItems(player);
	}

	private static void sendStats(CommandSender sender, Stats stats, String name) {


		for (TextComponent tc : stats.createTooltipStatArray(false)) {
			String legacy = tc.toLegacyText();

			if (sender instanceof Player) {
				((Player) sender).spigot().sendMessage(tc);
			} else {
				sender.sendMessage(legacy);
			}
		}

	}
}
