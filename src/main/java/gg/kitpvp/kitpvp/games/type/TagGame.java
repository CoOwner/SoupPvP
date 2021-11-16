package gg.kitpvp.kitpvp.games.type;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GamePlayerState;
import gg.kitpvp.kitpvp.games.GameState;
import gg.kitpvp.kitpvp.scoreboard.constants.TimerSidebarProvider;
import gg.kitpvp.kitpvp.util.SimpleOfflinePlayer;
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

public class TagGame extends Game {
	{
		this.setRewards(Arrays.asList("250 coins"));
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby"));
		this.setDisabled(false);
		this.setCoins(250);
	}
	
	private List<UUID> taggers;
	private int explodeTimer;
	private int defaultTime;
	private int round;
	
	public TagGame() {
		super("TNT Tag", "TNT Tag");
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
		Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> {
			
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
				player.sendMessage(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.YELLOW + "You have started as IT.");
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
				} else {
					
					player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
				}
			}
		}
		this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.YELLOW + "Taggers: " + ChatColor.WHITE + StringUtils.join(playersFormat, ", "));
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
					broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + "Taggers" + ChatColor.YELLOW + " will explode in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(explodeTimer) + ChatColor.YELLOW + ".");				
					
				default:
					break;
				}
				explodeTimer--;
				
			}
		}.runTaskTimer(KitsPlugin.getInstance(), 20L, 20L);
	}
	
	public void explode() {
		for(UUID tagged : taggers) {
			Player player = Bukkit.getPlayer(tagged);
			if(player != null) {
				player.getWorld().createExplosion(player.getLocation(), 1.0F, false);
				player.sendMessage(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.YELLOW + "You have exploded.");
			}
			
			this.eliminate(tagged);
		}
		Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> {
			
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
					broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + "Round #" + round + ChatColor.YELLOW + " will start in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(getTimer()) + ChatColor.YELLOW + ".");				
					break;
				default:
					break;
				}

				setTimer(getTimer() - 1);
			}
		}.runTaskTimer(KitsPlugin.getInstance(), 20L, 20L);
		
		
		
	}


	@Override
	public void eliminate(UUID uuid) {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
			this.players.put(uuid, GamePlayerState.DEAD);
			this.taggers.remove(uuid);
			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");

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

		lines.add(ChatColor.GOLD + "Event: " + ChatColor.WHITE + getName());
		lines.add(ChatColor.GOLD + "Players: " + ChatColor.WHITE + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getTotalPlayers());
		lines.add(ChatColor.GOLD + "Round: " + ChatColor.WHITE + this.round + ChatColor.GRAY.toString() + (this.state == GameState.FINISHED ? "" : (getTimer() >= 0 ? " (" + getTimer() + "s)" : "")));
		lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
		if(this.state == GameState.STARTED){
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
    		Game game = KitsPlugin.getInstance().getGameHandler().getActiveGame();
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
    					if(sprinting) {
    						player.setSprinting(true);
    					}
    					if(sprinting2) {
    						damager.setSprinting(true);
    					}
    					damager.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
    					player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3));
    					this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + player.getDisplayName() + ChatColor.YELLOW + " is now IT!"); 
    				}
    			}
    		}
    	}
    }
	
	@Override
	public String getDescription() {
		return "Tag with a twist, don't blow up! Last man standing wins!";
	}

	@Override
	public Material getIcon() {
		return Material.TNT;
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
		return 50;
	}

}
