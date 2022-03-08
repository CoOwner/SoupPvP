package net.orbitgames.brawl.games.type;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.LCCooldown;
import lombok.Getter;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.scoreboard.constants.TimerSidebarProvider;
import net.orbitgames.brawl.timers.Timer;
import org.bukkit.event.entity.EntityDamageEvent;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.games.GameState;

import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import net.minecraft.server.v1_8_R3.EntityLightning;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityWeather;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import net.orbitgames.brawl.util.XPBarTimer;
import net.orbitgames.pivot.rank.Rank;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.pivot.util.TimeUtil;
import net.orbitgames.spartan.util.ItemBuilder;
import net.orbitgames.spartan.util.PlayerUtils;
import net.orbitgames.spartan.util.TimeUtils;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class OITCGame extends Game {
	{
		this.setRandomLocations(true);
		this.setNofalldamage(true);
		this.setRewards(Arrays.asList("250 coins"));
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby"));
		this.setCoins(250);
	}

	@Getter
	private final HashMap<UUID, Integer> deathCount = new HashMap<>();

	private HashMap<UUID, Integer> killsMap;
	
	public OITCGame() {
		super("OITC", "One In The Chamber");
	}

	@Override
	public void start() {
		this.setLocation(this.getLocation("SpectatorLobby"));
		state = GameState.STARTING;
		this.killsMap = new HashMap<>();
		this.clearInventory(false);

		for(UUID uuid : this.players.keySet()) {
			Player player = Bukkit.getPlayer(uuid);
			if(player != null && this.players.get(uuid) == GamePlayerState.ALIVE) {
				player.teleport(getLocation());
				player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 20 * 6, 200));
				player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20 * 5, 0));
				player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 20 * 6, 200));

				deathCount.remove(player.getUniqueId());
				deathCount.put(player.getUniqueId(), 1);
			}
		}
		this.setTimer(5);
		this.broadcast(CC.GOLD + "⚠" + ChatColor.YELLOW + " This event supports " + ChatColor.GOLD + "Thrust Jump" + ChatColor.YELLOW + ", you can use this ability by Jumping and Shifting. " + CC.GOLD + "⚠");
		startTimer();
	}
	
	
	public void respawn(UUID uuid, boolean teleport) {
		if(this.state == GameState.STARTED) {
			if(this.players.get(uuid) == GamePlayerState.ALIVE) {
				Player player = Bukkit.getPlayer(uuid);
				if(player != null) {
					if(teleport) {
						player.teleport(this.getLocation());
					}
					net.orbitgames.brawl.timers.Timer.addTimer(player, "Invincibility", TimeUnit.SECONDS.toMillis(3L), false);
					Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
						player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 64, 0));
						player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 64, 1));
						((CraftPlayer) player).getHandle().getDataWatcher().watch(9, (byte) 0);
					}, 4L);
					Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
						this.apply(player);
					}, 60L);
				}
			}
		}
	}
	
	public void apply(Player player) {
		PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
		ItemStack item = new ItemStack(Material.IRON_SPADE);
		ItemMeta meta = item.getItemMeta();

		meta.spigot().setUnbreakable(true);
		item.setItemMeta(meta);
		player.getInventory().addItem(item);

		item = new ItemStack(Material.BOW);
		meta = item.getItemMeta();
		meta.spigot().setUnbreakable(true);
		item.setItemMeta(meta);
		player.getInventory().addItem(item);
		((CraftPlayer) player).getHandle().getDataWatcher().watch(9, (byte) 0);
		player.getInventory().setItem(8, ItemBuilder.of(Material.ARROW).build());
		player.updateInventory();
	}
	
	public void startTimer() {
		state = GameState.STARTING;
		
		
		new BukkitRunnable() {
			public void run() {
				if (getTimer() == 0) {
					setup();
					setTimer(-1);
					this.cancel();
					return;
				}
				switch (getTimer()) {
				case 5:
				case 4:
				case 3:
				case 2:
				case 1:
	
					playSound(Sound.NOTE_PIANO, 1L, 1L);
					broadcast(CC.YELLOW + "Starting the " + CC.BLUE + getLongName() + CC.YELLOW + " event in " + CC.GOLD + TimeUtils.formatIntoDetailedString(getTimer()) + CC.YELLOW + '.');
					break;
				default:
					break;
				}

				setTimer(getTimer() - 1);
			}
		}.runTaskTimer(Brawl.getInstance(), 20L, 20L);
		
		
		
	}
	
	public void setup() {
		state = GameState.STARTED;
		playSound(Sound.NOTE_PIANO, 1L, 20L);
		for(UUID uuid : this.players.keySet()) {
			if(this.players.get(uuid) == GamePlayerState.ALIVE) {
				Player player = Bukkit.getPlayer(uuid);
				if(player != null) {
					killsMap.put(uuid, 0);
					this.apply(player);
				}
			}
		}
		broadcast(CC.YELLOW + "The event " + CC.BLUE + getLongName() + CC.YELLOW + " has started. " + CC.GOLD + '(' + getPlayers().size() + '/' + getMaxPlayers() + ')');
//		broadcast(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + getName() + ChatColor.YELLOW + " has now started.");				
		
	}

	public boolean isWinner() {
		int players = (this.isTeamsEnabled() ? getTeams(GamePlayerState.ALIVE).size() : getPlayers(GamePlayerState.ALIVE).size());
		if(players <= 1) {
			this.winners.clear();
			UUID opp = this.players.keySet().stream().filter(u -> this.players.get(u) == GamePlayerState.ALIVE).findAny().orElse(null);
			if(opp != null) {
				if(!this.winners.contains(opp)) {
					this.winners.add(opp);
				}
				
			}
			finish();
			return true;
		}
		for(Entry<UUID, Integer> entry : this.killsMap.entrySet()) {
			
			UUID entryPlayer = entry.getKey();
			Integer entryKills = entry.getValue();
			
			if(entryKills >= 20) {
				if(!this.winners.contains(entryPlayer)) {
					this.winners.add(entryPlayer);
				}
				finish();
				return true;
			}
			
		}
		return false;
	}
	
	@Override
	public void eliminate(UUID uuid) {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
				this.players.put(uuid, GamePlayerState.DEAD);
			
			
			if(this.isWinner()) {
				UUID opp = this.players.keySet().stream().filter(u -> this.players.get(u) == GamePlayerState.ALIVE).findAny().orElse(null);
				if(opp != null) {
					if(!this.winners.contains(opp)) {
						this.winners.add(opp);
					}
					if(this.winners.contains(uuid)) {
						this.winners.remove(uuid);
					}
				}
				this.finish();
			} else {
				Player player = Bukkit.getPlayer(uuid);
				this.eliminated(uuid);
				if(player != null) {
					player.teleport(this.getLocation("SpectatorLobby"));
				}
			}
		}
	}

	@Override
	public List<String> getSidebar(Player player) {
		List<String> lines = new ArrayList<>();

		//lines.add(ChatColor.GOLD + "Event: " + ChatColor.WHITE + getName());
		lines.add(ChatColor.GOLD + "Alive: " + ChatColor.WHITE + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getTotalPlayers());
		lines.add(ChatColor.GOLD + "Map: " + ChatColor.WHITE + this.getMap().getName());
		lines.add(ChatColor.GOLD + "Host: " + ChatColor.WHITE + Bukkit.getPlayer(this.getHost()).getName());

		if(this.state == GameState.STARTED) {

			LinkedHashMap<UUID, Integer> sortedPlayerCount = sortByValues(killsMap);
			int index = 0;
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(CC.GOLD + "Leaderboard" + CC.GRAY + ':');
			for (Map.Entry<UUID, Integer> entry : sortedPlayerCount.entrySet()) {
				index++;
				if (index > 5) {
					break;
				}
				Player playerE = Bukkit.getPlayer(entry.getKey());
				String text = (playerE.getName());
				int textLength = text.length();
				lines.add(ChatColor.GOLD.toString() + index + ". " + ChatColor.WHITE + text + CC.GRAY + " - " + ChatColor.RESET + entry.getValue());
			}
			if(net.orbitgames.brawl.timers.Timer.hasTimer(player, "Thrust Jump") || net.orbitgames.brawl.timers.Timer.hasTimer(player, "Invincibility")) {
				lines.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
				if(net.orbitgames.brawl.timers.Timer.hasTimer(player, "Thrust Jump")) {
					lines.add(ChatColor.GOLD + "Thrust Jump: " + ChatColor.WHITE + TimeUtil.niceTime(net.orbitgames.brawl.timers.Timer.getRemaining(player.getUniqueId(), "Thrust Jump"), true));
				}
				if(net.orbitgames.brawl.timers.Timer.hasTimer(player, "Invincibility")) {
					lines.add(ChatColor.GOLD + "Grace Period: " + ChatColor.WHITE + TimeUtil.niceTime(Timer.getRemaining(player.getUniqueId(), "Invincibility"), true));
				}
//				lines.add(CC.GOLD + "Winning Score: " + CC.WHITE + "15");
			}
		} else if(this.state == GameState.STARTING) {
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(ChatColor.GOLD + "Starting in " + ChatColor.WHITE + getTimer() + "s");
		} else if(this.state == GameState.FINISHED && !this.winners.isEmpty()) {
			Player winner = Bukkit.getPlayer(this.winners.get(0));
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(ChatColor.GOLD + "Winner: " + ChatColor.WHITE + (this.winners.get(0) == null ? "None" : (winner == null ? SimpleOfflinePlayer.getByUuid(winners.get(0)).getName() : winner.getName())));
			lines.add(ChatColor.GOLD + "Prize: " + ChatColor.WHITE + this.getRewards() + CC.GRAY + "(" + this.getRewards().size() + ")");
		}
		return lines;
	}

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
        	Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game != null && game instanceof OITCGame) {
	            Player damaged = (Player) event.getEntity();
	            Player damager;
	
	            if (event.getDamager() instanceof Player) {
	                damager = (Player) event.getDamager();
	            } else if (event.getDamager() instanceof Projectile) {
	                Projectile projectile = (Projectile) event.getDamager();
	
	                if (projectile.getShooter() instanceof Player) {
	                    damager = (Player) projectile.getShooter();
	                } else {
	                    return;
	                }
	            } else {
	                return;
	            }

	            if(this.players.containsKey(damager.getUniqueId()) && this.players.containsKey(damaged.getUniqueId())) {
	            	if (damager == damaged) {
	            		event.setCancelled(true);
	            		return;
	            	}

	            	if(this.state != GameState.STARTED) {
	            		event.setCancelled(true);
	            	} else if(event.getCause() == EntityDamageEvent.DamageCause.FALL) {
						event.setCancelled(true);
	            	} else if(net.orbitgames.brawl.timers.Timer.hasTimer(damaged, "Invincibility")) {
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		System.out.println("invicibility");
	            		event.setCancelled(true);
	            		damager.sendMessage(ChatColor.RED + damaged.getName() + " still has invincibility!");
	            	} else if(net.orbitgames.brawl.timers.Timer.hasTimer(damager, "Invincibility")) {
//	            		System.out.println("DAMAGE YOURSELF XDDDDDDDDDDDDDDDDDDDDD");
	            		damager.sendMessage(ChatColor.RED + "You still have your invincibility timer!");
	            		event.setCancelled(true);
	            	} else if (event.getDamager() instanceof Projectile) {
	            		event.setDamage(100);
	            	}

	            }
    		}
        }
    }
	
    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
    	Player player = event.getPlayer();
    	Game game = Brawl.getInstance().getGameHandler().getActiveGame();
		if (game != null && game instanceof OITCGame) {
	    	if(event.isSneaking() && this.players.containsKey(player.getUniqueId()) && this.players.get(player.getUniqueId()) == GamePlayerState.ALIVE) {
	    		if (!player.isOnGround()) {
	    			if(Timer.hasTimer(player, "Thrust Jump")) {
	                	player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + TimeUtil.niceTime(Timer.getRemaining(player.getUniqueId(), "Thrust Jump"), true) + ChatColor.RED + " before using this again!");
	                	return;
		        	}
					net.orbitgames.brawl.timers.Timer.addTimer(player.getUniqueId(), "Thrust Jump", TimeUnit.SECONDS.toMillis(5), true);
					XPBarTimer.runXpBar(player, 5);
//					LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Thrust Jump", 5L, TimeUnit.SECONDS, Material.FEATHER));
					player.setVelocity(event.getPlayer().getEyeLocation().getDirection().multiply(1.9));
//            player.playSound(player.getLocation(), Sound.FIREWORK_LARGE_BLAST2, 5F, 1F);
					player.playSound(player.getLocation(), Sound.BAT_TAKEOFF, 1F, 1F);
	    		}
	    	}
		}
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
    	Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    	Player player = event.getEntity();

//		PlayerUtils.animateDeath(player, event.getEntity().getKiller()); //todo: DO NOT USE THIS! IT DROPS FUCKING ITEMS.
		if (game != null && game instanceof OITCGame) {
			if(this.players.containsKey(event.getEntity().getUniqueId()) && this.players.get(event.getEntity().getUniqueId()) == GamePlayerState.ALIVE) {

				event.setDroppedExp(0);
				event.getDrops().clear();
				player.setExp(0.0F);
				player.setLevel(0);
				XPBarTimer.remove(player.getPlayer());

				if(event.getEntity().getKiller() != null) {
					this.addKill(event.getEntity().getKiller().getUniqueId());
					event.getEntity().getKiller().getInventory().setItem(8, ItemBuilder.of(Material.ARROW).build());
    				event.getEntity().getKiller().updateInventory();
    				event.getEntity().getKiller().sendMessage(CC.D_GREEN + "✔ " + CC.GREEN + "You have slain " + event.getEntity().getDisplayName() + CC.GREEN + " and received " + CC.B_GREEN + "+1 score " + CC.GREEN + "and and extra " + CC.B_GREEN + "arrow" + CC.GREEN + "!");
    				event.getEntity().sendMessage(CC.D_RED + "✘ " + CC.RED + "You were killed by " + event.getEntity().getKiller().getDisplayName() + CC.RED + '!');
    				event.getEntity().sendMessage(CC.RED + "You have died " + CC.GOLD + deathCount.get(player.getUniqueId()) + CC.RED + " times!");

					if (event.getEntity() instanceof CraftPlayer) {
    		            PacketPlayOutSpawnEntityWeather entityWeather = new PacketPlayOutSpawnEntityWeather(new EntityLightning(((CraftPlayer)event.getEntity()).getHandle().getWorld(), event.getEntity().getLocation().getX(), event.getEntity().getLocation().getY(), event.getEntity().getLocation().getZ(), true));
    		      
    		            Brawl.getInstance().getServer().getOnlinePlayers().stream().filter(p -> this.getPlayers().containsKey(p.getUniqueId()) && !this.getPlayers(GamePlayerState.REMOVED).contains(p.getUniqueId())).forEach(p -> {
    		
    		                if(p instanceof CraftPlayer) {
    		                    CraftPlayer otherCraftPlayer = (CraftPlayer) p;
    		                    otherCraftPlayer.getHandle().playerConnection.sendPacket(entityWeather);
    		
    		                }
    		            });
    		    	}
					event.getEntity().getKiller().addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 5, 2));
//				then change to "has shot"	this.broadcast(CC.BLUE + '[' + this.getName() + ']' + ChatColor.GRAY + " [" + CC.WHITE + getKills(event.getEntity().getKiller().getUniqueId()) + ChatColor.GRAY + "] " + event.getEntity().getKiller().getDisplayName() + ChatColor.YELLOW + " has spooned " + ChatColor.WHITE + ChatColor.GRAY + " [" + CC.WHITE + getKills(event.getEntity().getUniqueId()) + ChatColor.GRAY + "] " + event.getEntity().getDisplayName() + ChatColor.YELLOW + ".");
				}
				int remainingUses = deathCount.get(player.getUniqueId()) + 1;
				deathCount.replace(player.getUniqueId(), remainingUses);
				this.respawn(event.getEntity().getUniqueId(), false);
			}
		}
    }
	
    @EventHandler
	public void onWater(PlayerMoveEvent event) {
		GameHandler gh = Brawl.getInstance().getGameHandler();
		
		if(gh.getActiveGame() != null && gh.getActiveGame() instanceof OITCGame) {
			
			if(this.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId())) {
				if(this.state == GameState.STARTED) {
						
					if(event.getTo().getBlock().isLiquid()) {	
						if(!Timer.hasTimer(event.getPlayer(), "Invincibility")) {
							event.getPlayer().sendMessage(CC.D_RED + "✘ " + CC.RED + "You have fallen in the water so you lost a kill.");
							PlayerUtils.resetInventory(event.getPlayer());
							this.removeKill(event.getPlayer().getUniqueId());
							this.respawn(event.getPlayer().getUniqueId(), true);
						}
					}
						
				}
					
			}
		}
			
    }
    
    public void addKill(UUID uuid) {
    	this.killsMap.put(uuid, (this.killsMap.get(uuid) != null ? this.killsMap.get(uuid) : 0) + 1);
    	if(this.killsMap.get(uuid) == 20) {
    		this.isWinner();
    	}
    	if(this.killsMap.get(uuid) == 19) {
//    		this.broadcast(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " needs " + ChatColor.GOLD + "1" + ChatColor.YELLOW + " more kill to win!");
    		this.broadcast(CC.BD_RED + "Match Point! - " + CC.YELLOW + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " needs " + ChatColor.GOLD + "1" + ChatColor.YELLOW + " more kill to win!");
    		this.playSound(Sound.FIREWORK_TWINKLE, 1.0F, 1.0F);
    	}
    	
    }
    
    public void removeKill(UUID uuid) {
    	this.killsMap.put(uuid, (this.killsMap.get(uuid) > 0 ? this.killsMap.get(uuid) - 1 : 0));
    }
    
    public int getKills(UUID uuid) {
    	return (this.killsMap.get(uuid) != null ? this.killsMap.get(uuid): 0);
    }
    
	public Location getLocation() {
        return (map == null ? this.getLocation("Lobby") : new ArrayList<>(this.map.getLocations().values()).get(ThreadLocalRandom.current().nextInt(this.map.getLocations().size())));
	}
	
	@Override
	public String getDescription() {
		return "Shoot enemies with your bow or slay them with your sword to reach a score of 20. Bringing back the COD BOIII vibes.";
	}

	@Override
	public Material getIcon() {
		return Material.BOW;
	}

	@Override
	public Rank getRank() {
		return Rank.VIP;
	}

	@Override
	public void addSpectator(UUID uuid) {
		Player player = Bukkit.getPlayer(uuid);
		if(player != null) {
			player.teleport(this.getLocation("SpectatorLobby"));
		}
	}

	@Override
	public Integer getMinPlayers() {
		return 8;
	}

	@Override
	public Integer getMaxPlayers() {
		return 50;
	}

}