package rip.mine.brawl.games.type;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.games.GamePlayerState;
import rip.mine.brawl.games.GameState;
import rip.mine.brawl.match.loadouts.MatchLoadout;
import rip.mine.brawl.match.loadouts.defaults.EliteLoadout;
import rip.mine.brawl.match.loadouts.defaults.SpeedLoadout;
import rip.mine.brawl.profile.Profile;
import rip.mine.brawl.scoreboard.constants.TimerSidebarProvider;
import rip.mine.brawl.util.SimpleOfflinePlayer;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.rank.Rank;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class EliminationGame extends Game {
	{
		this.setEliminateOnDeath(true);
		this.setRewards(Arrays.asList("250 coins"));
		this.setCoins(250);
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby", "ArenaLocation1", "ArenaLocation2"));
	}
	
	private UUID player1;
	private UUID player2;
	private MatchLoadout loadout;
	
	private int round;
	
	private List<UUID> alreadyPlayed;
	
	public EliminationGame() {
		super("Elimination", "Elimination");
	}

	
	@Override
	public void start() {
		this.setLocation(this.getLocation("SpectatorLobby"));
		state = GameState.STARTING;
		round = 0;
		this.loadout = Brawl.getInstance().getMatchHandler().getLoadoutFromClass(SpeedLoadout.class);
		this.alreadyPlayed = new ArrayList<>();
		
		this.clearInventory(false);
		this.teleport(this.getLocation("Lobby"));
		
		Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
			
			startRound();
			
		}, 60L);
		
	}

	public void startRound() {
		state = GameState.STARTING;
		round++;
		
		Player[] players = createMatch();
		for(Player player : players) {
//			player.sendMessage(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.YELLOW + "You're on the next matchup against " + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(this.getOpposite(player.getUniqueId())).getName() + ChatColor.YELLOW + ".");
			this.broadcast(CC.B_YELLOW + "Next matchup:");
			this.broadcast(this.getMatch()[0].getDisplayName() + ChatColor.YELLOW + " vs " + ChatColor.YELLOW + this.getMatch()[1].getDisplayName() + CC.YELLOW + '!');
			player.playSound(player.getLocation(), Sound.FIREWORK_TWINKLE, 1.0F, 1.0F);
			player.sendMessage(CC.GOLD + "⚠" + CC.YELLOW + " They don't stand a chance! You're up next!");
		}
		this.setTimer(3);
		
		new BukkitRunnable() {
			public void run() {
				if (getTimer() == 0) {
					startMatch();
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
	
	public void startMatch() {
		this.state = GameState.STARTED;

//		this.broadcast(CC.B_YELLOW + "Next matchup:");
//		this.broadcast(this.getMatch()[0].getDisplayName() + ChatColor.YELLOW + " vs " + ChatColor.YELLOW + this.getMatch()[1].getDisplayName() + CC.YELLOW + '!');

		if(getMatch()[0] == null || this.getPlayers().get(player1) == GamePlayerState.REMOVED) {
			this.eliminate(player1);
			return;
		}
		
		if(getMatch()[1] == null || this.getPlayers().get(player2) == GamePlayerState.REMOVED) {
			this.eliminate(player2);
			return;
		}

		getMatch()[0].teleport(this.getLocation("ArenaLocation1"));
		getMatch()[1].teleport(this.getLocation("ArenaLocation2"));
		PlayerUtils.resetInventory(getMatch()[0], GameMode.SURVIVAL);
		PlayerUtils.resetInventory(getMatch()[1], GameMode.SURVIVAL);

		Player player_match1 = Bukkit.getPlayer(player1);
		Player player_match2 = Bukkit.getPlayer(player2);


		for(Player player : getMatch()) {
			if(player != null) {
				this.loadout.clone(player);

//				player_match1.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
//				player_match2.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
			}
		}
		this.playSound(Sound.NOTE_PIANO, 1L, 20L);
	}
	
	public Player[] createMatch() {
		List<UUID> playing = this.getPlayers(GamePlayerState.ALIVE).stream().filter(u -> !this.alreadyPlayed.contains(u) && Bukkit.getPlayer(u) != null).collect(Collectors.toList());
		
		if(playing.isEmpty() || playing.size() <= 1) {
			this.alreadyPlayed.clear();
			playing = this.getPlayers(GamePlayerState.ALIVE).stream().filter(u -> Bukkit.getPlayer(u) != null).collect(Collectors.toList());
		}
		
		UUID player1 = playing.get(ThreadLocalRandom.current().nextInt(playing.size()));
		
		playing.remove(player1);
		
		UUID player2 = playing.get(ThreadLocalRandom.current().nextInt(playing.size()));
		this.player1 = player1;
		this.player2 = player2;
		return new Player[] { Bukkit.getPlayer(player1), Bukkit.getPlayer(player2) };
		
	}
	
	public Player[] getMatch() {
		return new Player[] { Bukkit.getPlayer(player1), Bukkit.getPlayer(player2) };
	}
	
    public UUID getOpposite(UUID uuid) {
        if (uuid.equals(player1)) {
            return player2;
        }
        return player1;
    }
    
    public boolean contains(UUID uuid) {
        return uuid.equals(player1) || uuid.equals(player2);
    }
	

	@Override
	public void eliminate(UUID uuid) {

		Player player_match1 = Bukkit.getPlayer(player1);
		Player player_match2 = Bukkit.getPlayer(player2);

		player_match1.removePotionEffect(PotionEffectType.SPEED);
		player_match2.removePotionEffect(PotionEffectType.SPEED);

		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
				this.players.put(uuid, GamePlayerState.DEAD);
			
			if(this.contains(uuid)) {
				this.state = GameState.ENDED;
				this.broadcast(CC.D_RED + CC.D_RED + "✘ " + CC.RED + SimpleOfflinePlayer.getByUuid(uuid).getName() + " has been eliminated.");
//			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");
				for(Player player : this.getMatch()) {
					this.alreadyPlayed.add(player.getUniqueId());
				}
			} else {
				this.broadcast(CC.D_RED + CC.D_RED + "✘ " + CC.RED + SimpleOfflinePlayer.getByUuid(uuid).getName() + " has been eliminated.");
//			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");
				Player player = Bukkit.getPlayer(uuid);
				this.eliminated(uuid);
				if(player != null) {
					player.teleport(this.getLocation("SpectatorLobby"));
				}
				return;
			}
			
			if(this.isWinner()) {
				UUID opp = this.getOpposite(uuid);
				if(!this.winners.contains(opp)) {
					this.winners.add(opp);
				}
				if(this.winners.contains(uuid)) {
					this.winners.remove(uuid);
				}
				this.finish();
			} else {
				Player player = Bukkit.getPlayer(uuid);
				this.eliminated(uuid);
				if(player != null) {
					player.teleport(this.getLocation("SpectatorLobby"));
				}
				if(this.contains(uuid)) {
					Player opposite = Bukkit.getPlayer(this.getOpposite(uuid));
					opposite.teleport(this.getLocation("Lobby"));
					PlayerUtils.resetInventory(opposite, GameMode.SURVIVAL);
				}
				this.startRound();
			}
		}
	}

	@Override
	public List<String> getSidebar(Player player) {
		List<String> lines = new ArrayList<>();

		lines.add(ChatColor.GOLD + "Event: " + ChatColor.YELLOW + getLongName());
		lines.add(ChatColor.GOLD + "Alive: " + ChatColor.WHITE + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getTotalPlayers());
		lines.add(ChatColor.GOLD + "Map: " + ChatColor.WHITE + this.getMap().getName());
		lines.add(ChatColor.GOLD + "Host: " + ChatColor.WHITE + Bukkit.getPlayer(this.getHost()).getName());
//		lines.add(ChatColor.GOLD + "Prize: " + ChatColor.WHITE + this.getRewards() + CC.GRAY + "(" + this.getRewards().size() + ")");
//		lines.add(ChatColor.GOLD + "Round: " + ChatColor.YELLOW + this.round + ChatColor.GRAY + (this.state == GameState.FINISHED ? "" : (getTimer() >= 0 ? " (" + getTimer() + "s)" : "")));
		lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
		if(this.state == GameState.STARTED){
			Player player1 = Bukkit.getPlayer(this.player1);
			Player player2 = Bukkit.getPlayer(this.player2);
			lines.add(ChatColor.GOLD + (player1 == null ? SimpleOfflinePlayer.getByUuid(this.player1).getName() : player1.getName()) + ChatColor.YELLOW + " vs " + ChatColor.GOLD + (player2 == null ? SimpleOfflinePlayer.getByUuid(this.player2).getName() : player2.getName()));

			lines.add(CC.GOLD + "Ping: " + CC.RESET + (player1 == null ? "Unknown" : ((CraftPlayer)player1).getHandle().ping) + ChatColor.GRAY + ' ' + PivotConstants.SPLITTER + ' ' + ChatColor.RESET + (player2 == null ? "Unknown" : ((CraftPlayer)player2).getHandle().ping));
			lines.add(CC.GOLD + "CPS: " + CC.RESET +  (player1 == null ? "0" : Profile.getByUuid(player1.getUniqueId()).getCps()) + ChatColor.GRAY + ' ' + PivotConstants.SPLITTER + ' ' + ChatColor.RESET + (player2 == null ? "0" : Profile.getByUuid(player2.getUniqueId()).getCps()));
		} else if(this.state == GameState.FINISHED && !this.winners.isEmpty()) {
			Player winner = Bukkit.getPlayer(this.winners.get(0));
			lines.add(ChatColor.GOLD + "Winner: " + ChatColor.YELLOW + (this.winners.get(0) == null ? "None" : (winner == null ? SimpleOfflinePlayer.getByUuid(winners.get(0)).getName() : winner.getName())));
		} else {
			lines.add(ChatColor.GOLD + "Waiting...");
		}
		return lines;
	}
	
	@EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
    	if(event.getEntity() instanceof Player) {
    		Player player = (Player) event.getEntity();
    		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof EliminationGame) {
    			if(this.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(player.getUniqueId())) {
    				if(this.contains(player.getUniqueId())) {
    					if(this.state == GameState.STARTING) {
    						event.setCancelled(true);
    						return;
    					}
    				} else {
    					event.setCancelled(true);
    				}
    			}
    		}
    	}
    }
	
	@Override
	public String getDescription() {
		return "Fight through rounds and beat your opponent in 1v1 duels. The last player standing wins! (1v1 brackets oriented)";
	}

	@Override
	public Material getIcon() {
		return Material.IRON_SWORD;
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
