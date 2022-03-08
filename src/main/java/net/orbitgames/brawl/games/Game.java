package net.orbitgames.brawl.games;

import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.maps.GameMap;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.profile.Profile;

import net.orbitgames.brawl.util.BukkitUtils;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.*;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import net.orbitgames.pivot.rank.Rank;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.util.PlayerUtils;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Data
public abstract class Game implements Listener {

    @NonNull
    private String name;

    @NonNull
    private String longName;

	protected Map<UUID, GamePlayerState> players = new HashMap<UUID, GamePlayerState>();
	protected List<GameTeam> teams = new ArrayList<>();
    protected List<UUID> winners = new ArrayList<>();

    protected long startedAt = -1;
    private long endedAt = -1;
    private int totalPlayers;

    protected GameState state;

    private boolean disabled = false;
    private boolean placeBlocks = false;
    private boolean breakBlocks = false;
    private List<Material> blocks = new ArrayList<>();
    private boolean logBlocks = false;
    private Map<Location, BlockState> blockData = new HashMap<>();
    private boolean pickupDrops = false;
    private boolean eliminateOnDeath;
    private boolean eliminateOnWater;

    private boolean teamsEnabled = false;
    private boolean friendlyFire = false;
    private boolean partners = false;
    private double coins = 1;
    private Location location;
    private boolean randomLocations = false;
    private boolean nofalldamage = false;
    private List<String> locationsNeeded;
    private List<String> rewards;
    protected GameMap map;


    private UUID host;
    private int timer; //Used in most events mainly for 3 2 1

    @SuppressWarnings("deprecation")
	public void restoreBlocks() {
    	for(Entry<Location, BlockState> state : this.blockData.entrySet()) {
			Location location = state.getKey();
			BlockState block = state.getValue();

			location.getBlock().setType(block.getType());
	        location.getBlock().setData(block.getData().getData());
		}
    }

    public abstract void start();

    public WorldEditPlugin getWorldEdit() {
        Plugin plugin = Bukkit.getServer().getPluginManager().getPlugin("WorldEdit");
        if (plugin instanceof WorldEditPlugin) {
        	return (WorldEditPlugin) plugin;
        }

        return null;
    }

	public void finish() {


		if(this.state != GameState.FINISHED) {
			this.state = GameState.FINISHED;
			this.broadcastWinners();
			this.restoreBlocks();
			setTimer(3);
			new BukkitRunnable() {
				public void run() {
					if (getTimer() == 0) {
						for(UUID uuid : Brawl.getInstance().getGameHandler().getSpectators()) {
							Brawl.getInstance().getSpectatorHandler().removeEvent(uuid, true);
						}
						for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
							if(entry.getValue() == GamePlayerState.REMOVED) continue;

							Player player = Bukkit.getPlayer(entry.getKey());

							if(player != null) {
								Brawl.getInstance().getProfileHandler().respawn(player);
							}
						}
						for(UUID uuid : winners) {
							if(players.get(uuid) != null && players.get(uuid) != GamePlayerState.REMOVED) {
								Player winner = Bukkit.getPlayer(uuid);
								if(winner != null) {
									winner.getWorld().spawn(winner.getLocation(), Firework.class);
								}
								Profile profile = Profile.getByUuid(uuid);
								if(profile != null) {
									profile.addEventWins(getName(), 1);
									profile.getStats().inc(StatSlot.EVENT_WINS);
								}
							}
						}
						addRewards();
						players.clear();
						blockData.clear();
						Brawl.getInstance().getGameHandler().getCooldown().put(Brawl.getInstance().getGameHandler().getActiveGame(), System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(			600L));

						Brawl.getInstance().getGameHandler().destroy();
						setTimer(-1);
						this.cancel();
						return;
					}
					switch (getTimer()) {
					case 3:
					case 2:
					case 1:
//						for(UUID uuid : winners) {
//							if(players.get(uuid) != null && players.get(uuid) != GamePlayerState.REMOVED) {
//								Player winner = Bukkit.getPlayer(uuid);
//								if(winner != null) {
//									winner.getWorld().spawn(winner.getLocation(), Firework.class);
//								}
//							}
//						}
						break;
					default:
						break;
					}

					setTimer(getTimer() - 1);
				}
			}.runTaskTimer(Brawl.getInstance(), 20L, 20L);

		}
	}

	public void addRewards() {
		if(Brawl.getInstance().getGameHandler().getPlayers().size() <= Brawl.getInstance().getGameHandler().getActiveGame().getMinPlayers()) {
			for(UUID uuid : winners) {
				Player player = Bukkit.getPlayer(uuid);
				player.sendMessage(ChatColor.YELLOW + "Your stats were updated but you have not received any rewards.");
			}
			return;
		}

		if(winners.isEmpty())
			return;
		for(UUID uuid : winners) {
			double coin = this.coins/winners.size();
			Profile profile = Profile.getByUuid(uuid);
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.sendMessage(ChatColor.GREEN + "You have been awarded " + ChatColor.GOLD + coin + " coins " + ChatColor.GREEN + "for winning the event.");
			}
			profile.setCoins(profile.getCoins() + coin);
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
			System.out.println("EMILY I NEED TO PUT CRATE REWARD :(((((((((");
		}
	}

    public abstract void eliminate(UUID uuid);

    public abstract List<String> getSidebar(Player player);

    public abstract String getDescription();
    public abstract Material getIcon();
    public abstract Rank getRank();

    public ItemStack getLeaveItem() {
    	return Brawl.getInstance().getGameHandler().getLeaveItem();
    }


	public abstract void addSpectator(UUID uuid);

    public abstract Integer getMinPlayers();
    public abstract Integer getMaxPlayers();


    public Location getLocation(String locName) {
    	if(map != null) {
    		return map.getLocations().get(locName);
    	}
    	return null;
    }


	public LinkedHashMap<UUID, Integer> sortByValues(HashMap<UUID, Integer> map) {
		LinkedList<Map.Entry<UUID, Integer>> list = new LinkedList<Map.Entry<UUID, Integer>>(map.entrySet());
		Collections.sort(list, new Comparator<Map.Entry<UUID, Integer>>() {
			@Override
			public int compare(Map.Entry<UUID, Integer> o1, Map.Entry<UUID, Integer> o2) {
				return o2.getValue().compareTo(o1.getValue());
			}
		});
		LinkedHashMap<UUID, Integer> sortedHashMap = new LinkedHashMap<UUID, Integer>();
		for (Map.Entry<UUID, Integer> entry : list) {
			sortedHashMap.put(entry.getKey(), entry.getValue());
		}
		return sortedHashMap;
	}

    public void broadcastWinners() {
    	if(!this.winners.isEmpty()) {
    		List<String> winners2 = new ArrayList<>();
    		for(UUID winner : winners) {
    			winners2.add((Bukkit.getPlayer(winner) == null ? SimpleOfflinePlayer.getByUuid(winner).getName() : Bukkit.getPlayer(winner).getDisplayName()) + ChatColor.YELLOW);
    		}

			Bukkit.broadcastMessage(CC_SOUP.translate(""));
			Bukkit.broadcastMessage(CC_SOUP.translate("&7███████"));
			Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6███&7██"));
			Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6█&7████ &6[" + getName() + " Event Winner]"));
			Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6███&7██ &9" + BukkitUtils.andJoin(winners2, false, ChatColor.GRAY + ", ") + (winners.size() <= 1 ? " &7has " : " &7have ") + "&7won the event!"));
			Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6█&7████ " + CC.GRAY + "Opponents defeated: " + this.getTotalPlayers() / 2));
			Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6███&7██ " + CC.GRAY + "Event Type: " + '(' + (this.getName().contains("Team") ? "2v2" : "1v1")) + ')');
			Bukkit.broadcastMessage(CC_SOUP.translate("&7███████"));
//			Bukkit.broadcastMessage(CC_SOUP.translate("&3Prize of this: &b" + BukkitUtils.andJoin(getRewards(), false)));
			Bukkit.broadcastMessage(CC_SOUP.translate(""));
    	}
    }
    
	
	public GameTeam getTeamByPlayer(Player player) {
		for(GameTeam team : teams) {
			if(team.getPlayers().containsKey(player.getUniqueId())) {
				return team;
			}
		}
		return null;
	}
	
	public GameTeam getTeamByUUID(UUID uuid) {
		for(GameTeam team : this.teams) {
			if(team.getPlayers().containsKey(uuid)) {
				return team;
			}
		}
		return null;
	}

    public List<UUID> getPlayers(GamePlayerState state) {
    	List<UUID> players2 = new ArrayList<>();
    	for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
    		if(entry.getValue() == state) {
    			players2.add(entry.getKey());
    		}
    	}
    	return players2;
    }
    
    public List<GameTeam> getTeams(GamePlayerState state) {
    	List<GameTeam> teams2 = new ArrayList<>();
    	for(GameTeam team : teams) {
    		if(!team.getPlayers(state).isEmpty()) {
    			teams2.add(team);
    		}
    	}
    	return teams2;
    }
    
    public void quit(UUID uuid) {
    	this.eliminate(uuid);
    	this.players.put(uuid, GamePlayerState.REMOVED);
    	if(this.getTeamByUUID(uuid) != null) {
    		this.getTeamByUUID(uuid).getPlayers().put(uuid, GamePlayerState.REMOVED);
    	}
    	Player player = Bukkit.getPlayer(uuid);
    	if(player != null) {
	        PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
	        player.teleport(Brawl.getInstance().getProfileHandler().getSpawnLocation());
	        Brawl.getInstance().getProfileHandler().respawn(player);
    	}
    }
    
	public boolean isWinner() {
		int players = (this.isTeamsEnabled() ? getTeams(GamePlayerState.ALIVE).size() : getPlayers(GamePlayerState.ALIVE).size());
		if(players <= 1) {
			return true;
		}
		return false;
	}
    
    public void broadcast(String message) {
    	List<UUID> already = new ArrayList<>();
    	for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
    		if(already.contains(entry.getKey())) return;
    		already.add(entry.getKey());
    		Player player = Bukkit.getPlayer(entry.getKey());
    		if(player != null) {
	    		if(entry.getValue() == GamePlayerState.REMOVED) continue;
	    		player.sendMessage(message);
    		}
    	}
    	for(UUID uuid : Brawl.getInstance().getGameHandler().getPlayers()) {
    		if(already.contains(uuid)) return;
    		already.add(uuid);
    		Player player = Bukkit.getPlayer(uuid);
    		if(player != null) {
    			player.sendMessage(message);
    		}
    	}
    	for(UUID uuid : Brawl.getInstance().getGameHandler().getSpectators()) {
    		if(already.contains(uuid)) return;
    		already.add(uuid);
    		Player player = Bukkit.getPlayer(uuid);
    		if(player != null) {
    			player.sendMessage(message);
    		}
    	}
    	already.clear();
    	
    }
    
    public void playSound(Sound sound, float float1, float float2) {
    	for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
    		Player player = Bukkit.getPlayer(entry.getKey());
    		if(player != null) {
	    		if(entry.getValue() == GamePlayerState.REMOVED) continue;
	    		player.playSound(player.getLocation(), sound, float1, float2);
    		}
    	}
    	for(UUID uuid : Brawl.getInstance().getGameHandler().getPlayers()) {
    		Player player = Bukkit.getPlayer(uuid);
    		if(player != null) {
    			player.playSound(player.getLocation(), sound, float1, float2);
    		}
    	}
    	
    	for(UUID uuid : Brawl.getInstance().getGameHandler().getSpectators()) {
    		Player player = Bukkit.getPlayer(uuid);
    		if(player != null) {
    			player.playSound(player.getLocation(), sound, float1, float2);
    		}
    	}
    }
    
    public void teleport(Location loc) {
    	for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
    		Player player = Bukkit.getPlayer(entry.getKey());
    		if(player != null) {
	    		if(entry.getValue() == GamePlayerState.REMOVED) continue;
	    		player.teleport(loc);
    		}
    	}
    	for(UUID uuid : Brawl.getInstance().getGameHandler().getPlayers()) {
    		Player player = Bukkit.getPlayer(uuid);
    		if(player != null) {
    			player.teleport(loc);
    		}
    	}
    }
    
    public void teleport(Location loc, GamePlayerState state) {
    	for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
    		Player player = Bukkit.getPlayer(entry.getKey());
    		if(player != null) {
	    		if(entry.getValue() != state) continue;
	    		player.teleport(loc);
    		}
    	}
    }
    
    public void clearInventory(boolean leaveItem) {
    	for(Entry<UUID, GamePlayerState> entry : players.entrySet()) {
    		Player player = Bukkit.getPlayer(entry.getKey());
    		if(player != null) {
	    		if(entry.getValue() != GamePlayerState.ALIVE) continue;
	    		PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
	    		if(leaveItem) {
	    			player.getInventory().setItem(8, this.getLeaveItem());
	    		}
    		}
    	}
    }
    

    
    public void eliminated(UUID uuid) {
    	Player player = Bukkit.getPlayer(uuid);
    	if(player != null) {
	        Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
	            if(player != null && Brawl.getInstance().getGameHandler().getActiveGame() != null && Brawl.getInstance().getGameHandler().getActiveGame().getPlayers().containsKey(uuid)) {
	             	player.setHealth(20.0D);
	             	player.teleport(player.getLocation().add(0, 3, 0));
	                Brawl.getInstance().getSpectatorHandler().spectateEvent(uuid);
	                
	                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
	                Brawl.getInstance().getProfileHandler().addSpectatorItems(player);
	                player.updateInventory();
	            }
	        }, 4L);
    	}
    	if(player != null) {
    		player.updateInventory();
    	}
    }
}
