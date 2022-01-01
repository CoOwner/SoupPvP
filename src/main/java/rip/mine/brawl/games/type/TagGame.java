package rip.mine.brawl.games.type;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.games.GamePlayerState;
import rip.mine.brawl.games.GameState;
import rip.mine.brawl.profile.Profile;
import rip.mine.brawl.scoreboard.constants.TimerSidebarProvider;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.SimpleOfflinePlayer;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.rank.Rank;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/*public class TagGame extends Game {
	{
		this.setRewards(Arrays.asList("250 coins", "1 TierI Key"));
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby"));
		this.setCoins(250);
	}
	
	private List<UUID> taggers;
	private int explodeTimer;
	private int defaultTime;
	private int round;

	public TagGame() {
		super("Hot Potato", "Hot Potato");
	}


	@Override
	public void start() {
		this.setLocation(this.getLocation("SpectatorLobby"));
		state = GameState.STARTING;
		round = 0;
		this.defaultTime =  60;
		this.taggers = new ArrayList<>();
		this.clearInventory(false);
		this.teleport(this.getLocation("Lobby"));
		Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
			
			startRound();
			
		}, 60L);
	}

	
	
	public void pickTaggers() {
		taggers.clear();
		List<String> playersFormat = new ArrayList<>();		
		List<UUID> playing = this.getPlayers(GamePlayerState.ALIVE).stream().filter(u -> Bukkit.getPlayer(u) != null).collect(Collectors.toList());
		int taggers = Math.round(playing.size()/2);


		for(int i = 0; i < taggers; i++) {
			UUID uuid = playing.stream().filter(u -> Bukkit.getPlayer(u) != null && !this.taggers.contains(u)).collect(Collectors.toList()).get(ThreadLocalRandom.current().nextInt(playing.size()));
			this.taggers.add(uuid);
			playersFormat.add(SimpleOfflinePlayer.getByUuid(uuid).getName());
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.getWorld().createExplosion(player.getLocation(), 0F, false);
				player.sendMessage(CC.D_RED + "⚠ " + CC.RED + "You have been chosen to be " + ChatColor.UNDERLINE + "IT" + CC.D_RED + " ⚠");
			}
			
		}
		for(UUID uuid : this.players.keySet()) {
			Player player = Bukkit.getPlayer(uuid);
			if(player != null && this.players.get(uuid) == GamePlayerState.ALIVE) {
				boolean sprinting = player.isSprinting();
				player.removePotionEffect(PotionEffectType.SPEED);


				if(sprinting) {
					player.setSprinting(true);
				}
				if(this.taggers.contains(player.getUniqueId())) {
						player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3));
					final PlayerInventory inventory = player.getInventory();
					ItemStack helmet;
					helmet = new ItemStack(Material.TNT);
					helmet.setAmount(1);
					inventory.setHelmet(helmet);
				} else {
					final PlayerInventory inventory = player.getInventory();
					ItemStack helmet;
					helmet = new ItemStack(Material.TNT);
					helmet.setAmount(1);
					inventory.setHelmet(null);
					player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
				}
			}
		}
		this.broadcast(CC.D_RED + "⚠ " + CC.B_RED + StringUtils.join(playersFormat, ", ") + CC.RED + " is chosen to be 'IT'!" + CC.D_RED + " ⚠");
		this.startTimer();
		state = GameState.STARTED;
	}
	
	public void startTimer() {
		new BukkitRunnable() {
			public void run() {
				if(state == GameState.FINISHED || state == GameState.ENDED) {
					this.cancel();
					return;
				}
				if(explodeTimer <= 0) {
					explode();

					this.cancel();
					return;
				}
				
				switch(explodeTimer) {
				case 60:
				case 45:
				case 30:
				case 20:
				case 15:
				case 10:
				case 5:
				case 4:
				case 3:
				case 2:
				case 1:
					playSound(Sound.NOTE_PIANO, 1L, 1L);
					if (explodeTimer >= 59) {
						broadcast(CC_SOUP.translate("&2&l" + TimeUtils.formatIntoDetailedString(explodeTimer) + " till next explosion."));
					} else if (explodeTimer >= 45) {
						broadcast(CC_SOUP.translate("&2&l" + TimeUtils.formatIntoDetailedString(explodeTimer) + " till next explosion."));
				} else if (explodeTimer >= 30) {
						broadcast(CC_SOUP.translate("&6&l" + TimeUtils.formatIntoDetailedString(explodeTimer) + " till next explosion."));

				} else if (explodeTimer >= 20) {
						broadcast(CC_SOUP.translate("&6&l" + TimeUtils.formatIntoDetailedString(explodeTimer) + " till next explosion."));

				} else if (explodeTimer >= 15) {
						broadcast(CC_SOUP.translate("&e&l" + TimeUtils.formatIntoDetailedString(explodeTimer) + " till next explosion."));

				} else if (explodeTimer >= 10) {
						broadcast(CC_SOUP.translate("&c&l" + TimeUtils.formatIntoDetailedString(explodeTimer) + " till next explosion."));

				} else if (explodeTimer >= 1) {
						broadcast(CC_SOUP.translate("&4&l" + TimeUtils.formatIntoDetailedString(explodeTimer) + " till next explosion."));
				}

				default:
					break;
				}
				explodeTimer--;
				
			}
		}.runTaskTimer(Brawl.getInstance(), 20L, 20L);
	}
	
	public void explode() {
		for(UUID tagged : taggers) {
			Player player = Bukkit.getPlayer(tagged);
			if(player != null) {
				player.getWorld().createExplosion(player.getLocation(), 1.0F, false);
				player.sendMessage(CC.B_RED + "Kamikaze!");
			}
			
			this.eliminate(tagged);
		}
		Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
			
			startRound();
			
		}, 60L);
		this.playSound(Sound.EXPLODE, 1.0F, 1.0F);
	}
	
	public void update() {
		if(this.explodeTimer > 6) {
			this.explodeTimer /= 2;
		}
		round++;
	}
	
	public void startRound() {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		state = GameState.STARTING;
		round++;
		this.explodeTimer = this.defaultTime/round;
		this.setTimer(3);
		
		new BukkitRunnable() {
			public void run() {
				if(state == GameState.FINISHED || state == GameState.ENDED) {
					this.cancel();
					return;
				}
				if (getTimer() <= 0) {
					pickTaggers();
					
					setTimer(-1);
					this.cancel();
					return;
				}
				switch (getTimer()) {
				case 3:
				case 2:
				case 1:
	
					playSound(Sound.NOTE_PIANO, 1L, 1L);
					broadcast(CC.GRAY + '[' + CC.BLUE + (round == 1 ? "First Round" : (getPlayers(GamePlayerState.ALIVE).size() < 2 ? "Final Round" : "Round #" + round)) + CC.GRAY + ']' + ChatColor.YELLOW + " Starting in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(getTimer()) + ChatColor.YELLOW + ".");		
					break;
				default:
					break;
				}

				setTimer(getTimer() - 1);
			}
		}.runTaskTimer(Brawl.getInstance(), 20L, 20L);
		
		
		
	}


	@Override
	public void eliminate(UUID uuid) {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
			this.players.put(uuid, GamePlayerState.DEAD);
			this.taggers.remove(uuid);
			this.broadcast(CC.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + CC.YELLOW + " has been eliminated.");
//			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");

			Player player = Bukkit.getPlayer(uuid);
			this.eliminated(uuid);
			if(player != null) {
				player.teleport(this.getLocation("SpectatorLobby"));
			}	
			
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
				this.state = GameState.ENDED;
				this.finish();
			} else {
				if(taggers.isEmpty()) {
					this.startRound();
				}
			}
		}
	}

	@Override
	public List<String> getSidebar(Player player) {
		List<String> lines = new ArrayList<>();

//		lines.add(ChatColor.GOLD + "Event: " + ChatColor.YELLOW + getLongName());
		lines.add(ChatColor.GOLD + "Alive: " + ChatColor.WHITE + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getTotalPlayers());
		lines.add(ChatColor.GOLD + "Map: " + ChatColor.WHITE + this.getMap().getName());
		lines.add(ChatColor.GOLD + "Host: " + ChatColor.WHITE + Bukkit.getPlayer(this.getHost()).getName());
		lines.add(ChatColor.GOLD + "Prize: " + ChatColor.WHITE + this.getRewards() + CC.GRAY + "(" + this.getRewards().size() + ")");
//		lines.add(ChatColor.GOLD + "Round: " + ChatColor.WHITE + this.round + ChatColor.GRAY.toString() + (this.state == GameState.FINISHED ? "" : (getTimer() >= 0 ? " (" + getTimer() + "s)" : "")));
		lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
		if(this.state == GameState.STARTED){
			if (this.taggers.contains(player.getUniqueId())) {
				lines.add(CC.B_RED + "YOU ARE IT!");
			}
			lines.add(ChatColor.GOLD + "Explosion in " + ChatColor.WHITE + this.explodeTimer + "s");
		} else if(this.state == GameState.FINISHED && !this.winners.isEmpty()) {
			Player winner = Bukkit.getPlayer(this.winners.get(0));
			lines.add(ChatColor.GOLD + "Winner: " + ChatColor.WHITE + (this.winners.get(0) == null ? "None" : (winner == null ? SimpleOfflinePlayer.getByUuid(winners.get(0)).getName() : winner.getName())));
		} else {
			lines.add(ChatColor.GOLD + "Waiting...");
		}
		return lines;
	}

	@EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
    	if(event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
    		Player player = (Player) event.getEntity();
    		Player damager = (Player) event.getDamager();
    		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof TagGame) {
    			if(this.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(player.getUniqueId()) && this.getPlayers(GamePlayerState.ALIVE).contains(damager.getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(damager.getUniqueId())) {
    				if(this.state == GameState.STARTING) {
    					event.setCancelled(true);
    					return;
    				}
    				event.setDamage(0);
    				if(taggers.contains(damager.getUniqueId())) {
    					
    					taggers.remove(damager.getUniqueId());
    					taggers.add(player.getUniqueId());
    					boolean sprinting = player.isSprinting();
    					boolean sprinting2 = damager.isSprinting();
    					player.removePotionEffect(PotionEffectType.SPEED);
    					damager.removePotionEffect(PotionEffectType.SPEED);

						final PlayerInventory inventory = player.getInventory();
						ItemStack helmet;
						helmet = new ItemStack(Material.TNT);
						helmet.setAmount(1);
						inventory.setHelmet(helmet);

    					if(sprinting) {
    						player.setSprinting(true);
    					}
    					if(sprinting2) {
    						damager.setSprinting(true);
    					}

						final PlayerInventory inventorya = damager.getInventory();
						ItemStack helmeta;
						helmeta = new ItemStack(Material.TNT);
						helmeta.setAmount(1);
						inventorya.setHelmet(null);

    					damager.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
    					player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3));
    					this.broadcast(CC.GREEN + damager.getDisplayName() + CC.D_AQUA + " tagged " + CC.RED + player.getDisplayName());
    				}
    			}
    		}
    	}
    }

	@Override
	public String getDescription() {
//		return "Tag with a twist, don't get burnt!";
		return "Pass the TNT to other players. You got a few seconds before it blows up!";
	}

	@Override
	public Material getIcon() {
		return Material.BAKED_POTATO;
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
		return 1;
	}

	@Override
	public Integer getMaxPlayers() {
		return 30;
	}

}*/