package rip.mine.brawl.games.type;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.games.GamePlayerState;
import rip.mine.brawl.games.GameState;
import rip.mine.brawl.games.maps.GameMap;

import rip.mine.brawl.scoreboard.constants.TimerSidebarProvider;
import rip.mine.brawl.util.BukkitUtils;
import rip.mine.brawl.util.SimpleOfflinePlayer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.rank.Rank;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.util.TimeUtils;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/*public class DropperGame extends Game {
	{
		this.setRewards(Arrays.asList("250 coins"));
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby", "Jump"));
		this.setCoins(250);
	}

	private List<GameMap> levels;
	private HashMap<UUID, Integer> checkpoints = new HashMap<>();
	
	public DropperGame() 	{
		super("Dropper", "Dropper");
	}

	@Override
	public void start() {
		this.setLocation(this.getLocation("SpectatorLobby"));
		this.levels = new ArrayList<>();
		this.checkpoints = new HashMap<>();
		for(int i = 0; i <= 5;i ++) {
			this.levels.add(Brawl.getInstance().getMapHandler().getMap(this).get(ThreadLocalRandom.current().nextInt(Brawl.getInstance().getMapHandler().getMap(this).size())));
		}
		Collections.shuffle(levels);
		this.setMap(levels.get(0));
		for(UUID uuid : this.players.keySet()) {
			Player player = Bukkit.getPlayer(uuid);
			if(player != null && this.players.get(uuid) == GamePlayerState.ALIVE) {
				this.checkpoints.put(uuid, 0);
			}
		}
		this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.YELLOW + "Checkpoints: " + ChatColor.WHITE + BukkitUtils.andJoin(getCheckpoints(), false));
		this.clearInventory(false);
		this.teleport(this.getLocation("Lobby"));
		
		startTimer();
		
	}

	public void startTimer() {
		state = GameState.STARTING;
		this.setTimer(5);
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
//					broadcast(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + getName() + ChatColor.YELLOW + " will start in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(getTimer()) + ChatColor.YELLOW + ".");				
					break;
				default:
					break;
				}

				setTimer(getTimer() - 1);
			}
		}.runTaskTimerAsynchronously(Brawl.getInstance(), 20L, 20L);
		
		
		
	}
	
	public List<String> getCheckpoints() {
		List<String> checkpoints = new ArrayList<>();
		for(GameMap map : this.levels) {
			checkpoints.add(map.getName());
		}
		return checkpoints;
	}
	
	

    public void checkRounds() {
    	UUID opp = this.players.keySet().stream().filter(u -> this.checkpoints.get(u) == 6).findAny().orElse(null);
    	if(opp != null) {
    		this.winners.clear();
    		if(!this.winners.contains(opp)) {
    			this.winners.add(opp);
    		}
    		this.state = GameState.ENDED;
    		this.finish();
    	}
		
    }
	
	public void setup() {
		this.state = GameState.STARTED;
		broadcast(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + getName() + ChatColor.YELLOW + " has started.");
		teleport(this.getLocation("Jump"), GamePlayerState.ALIVE);
		clearInventory(false);
		for(UUID uuid : this.players.keySet()) {
			Player player = Bukkit.getPlayer(uuid);
			if(player != null && this.players.get(uuid) == GamePlayerState.ALIVE) {
				player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0), false);
			}
		}
		this.playSound(Sound.NOTE_PIANO, 1L, 20L);
	}
	
	public int getCheckpointByUUID(UUID uuid) {
		if(this.checkpoints.containsKey(uuid)) {
			return this.checkpoints.get(uuid);
		}
		return 0;
	}
	
	@Override
	public void eliminate(UUID uuid) {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
			this.players.put(uuid, GamePlayerState.DEAD);
			this.broadcast(CC.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + CC.YELLOW + " has been eliminated.");
//			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");
			Player player = Bukkit.getPlayer(uuid);
			this.eliminated(uuid);
			if(player != null) {
				player.teleport(this.getLocation(this.getCheckpointByUUID(uuid), "SpectatorLobby"));
			}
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
			Player player = Bukkit.getPlayer(uuid);
			this.eliminated(uuid);
			if(player != null) {
				player.teleport(this.getLocation("SpectatorLobby"));
			}
			this.checkRounds();
		}
	}

	@Override
	public List<String> getSidebar(Player player) {
		List<String> lines = new ArrayList<>();

		//lines.add(ChatColor.GOLD + "Event: " + ChatColor.WHITE + getName());
		lines.add(ChatColor.GOLD + "Alive: " + ChatColor.WHITE + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getTotalPlayers());
		lines.add(ChatColor.GOLD + "Map: " + ChatColor.WHITE + this.getMap().getName());
		lines.add(ChatColor.GOLD + "Host: " + ChatColor.WHITE + Bukkit.getPlayer(this.getHost()).getName());
//		lines.add(ChatColor.GOLD + "Prize: " + ChatColor.WHITE + this.getRewards() + CC.GRAY + "(" + this.getRewards().size() + ")");
		lines.add(ChatColor.GOLD + "Checkpoint: " + ChatColor.WHITE + (this.checkpoints != null ? (this.checkpoints.containsKey(player.getUniqueId()) ? this.levels.get(this.checkpoints.get(player.getUniqueId())).getName() + ChatColor.GRAY + " (" + (this.checkpoints.get(player.getUniqueId())+1) + "/" + this.levels.size() + ")" : "None") : "None"));
		lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
		if(this.state == GameState.STARTED) {
			LinkedHashMap<UUID, Integer> sortedPlayerCount = sortByValues(this.checkpoints);
			int index = 0;
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			for (Map.Entry<UUID, Integer> entry : sortedPlayerCount.entrySet()) {
				index++;
				if (index > 3) {
					break;
				}
				Player playerE = Bukkit.getPlayer(entry.getKey());
				String text = (playerE == null ? SimpleOfflinePlayer.getByUuid(entry.getKey()).getName() : playerE.getName());
				int textLength = text.length();
				String firsthalf = text.substring(0 + textLength / 3);
				String secondhalf = text.substring(textLength / 3 + text.length() / 3 * 2);
				String thirdhalf = text.substring(text.length() / 3 * 2);
				lines.add(ChatColor.GOLD.toString() + index + ". " + ChatColor.WHITE + firsthalf + secondhalf + thirdhalf + " " + ChatColor.GRAY + "(" + (entry.getValue()+1) + "/" + this.levels.size() + ")");
			}
		} else if(this.state == GameState.STARTING) {
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(ChatColor.GOLD + "Starting in " + ChatColor.WHITE + getTimer() + "s");
		} else if(this.state == GameState.FINISHED && !this.winners.isEmpty()) {
			Player winner = Bukkit.getPlayer(this.winners.get(0));
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(ChatColor.GOLD + "Winner: " + ChatColor.WHITE + (this.winners.get(0) == null ? "None" : (winner == null ? SimpleOfflinePlayer.getByUuid(winners.get(0)).getName() : winner.getName())));
		}
		return lines;
	}
	
	@EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
    	if(event.getEntity() instanceof Player && !(event.getDamager() instanceof Snowball)) {
    		Player player = (Player) event.getEntity();
    		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof DropperGame) {
    			if(this.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(player.getUniqueId())) {
    				event.setCancelled(true);
    			}
    		}
    	}
    }

	public GameMap getMapByCheckpoint(int checkpoint) {
		return this.levels.get(this.checkpoints.get(checkpoint));
	}

    public Location getLocation(int checkpoint, String locName) {
    	if(this.levels.get(checkpoint) != null) {
    		return this.levels.get(checkpoint).getLocations().get(locName);
    	} else if(map != null) {
    		return map.getLocations().get(locName);
    	}
    	return null;
    }
	
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
		if (game instanceof DropperGame) {
			if(this.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(event.getPlayer().getUniqueId())) {
				if(this.state != GameState.STARTED) return;
				
				if(event.getTo().getBlockY() <= 0) {
					
					event.getPlayer().teleport(this.getLocation(this.getCheckpointByUUID(event.getPlayer().getUniqueId()), "Jump"));
					return;
				}
				Block block = event.getTo().getBlock();
				if((block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER)) {
					event.getPlayer().setFallDistance(0);
					this.checkpoints.put(event.getPlayer().getUniqueId(), this.checkpoints.get(event.getPlayer().getUniqueId()) + 1);
					this.checkRounds();
					
					block.getWorld().spawn(block.getLocation(), Firework.class);
					event.getPlayer().teleport(this.getLocation(this.getCheckpointByUUID(event.getPlayer().getUniqueId()), "Jump"));
				}
			}
		}
    }
    
    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        Game game = Brawl.getInstance().getGameHandler().getActiveGame();
        if (game instanceof DropperGame) {
        	if(this.getPlayers(GamePlayerState.ALIVE).contains(((Player)event.getEntity()).getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(((Player)event.getEntity()).getUniqueId())) {
				if(this.state != GameState.STARTED) return;
				if(entity instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
					entity.teleport(this.getLocation(this.getCheckpointByUUID(((Player)entity).getUniqueId()), "Jump"));
				}
        	}
        }
    }
	
	@Override
	public String getDescription() {
		return "Jump in the water and avoid obstacles. Last man standing wins.";
	}

	@Override
	public Material getIcon() {
		return Material.WATER_BUCKET;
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

}*/