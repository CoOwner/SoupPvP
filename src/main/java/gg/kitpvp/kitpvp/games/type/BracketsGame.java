package gg.kitpvp.kitpvp.games.type;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GamePlayerState;
import gg.kitpvp.kitpvp.games.GameState;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.match.loadouts.defaults.EliteLoadout;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.scoreboard.constants.TimerSidebarProvider;
import gg.kitpvp.kitpvp.util.SimpleOfflinePlayer;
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

public class BracketsGame extends Game {
	{
		this.setEliminateOnDeath(true);
		this.setEliminateOnWater(true);
		this.setRewards(Arrays.asList("500 coins"));
		this.setCoins(500);
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby", "ArenaLocation1", "ArenaLocation2"));
	}
	
	private UUID player1;
	private UUID player2;
	private MatchLoadout loadout;
	
	private int round;
	
	private List<UUID> alreadyPlayed;
	
	public BracketsGame() {
		super("Brackets", "Brackets");
	}

	
	@Override
	public void start() {
		this.setLocation(this.getLocation("SpectatorLobby"));
		state = GameState.STARTING;
		round = 0;
		this.loadout = KitsPlugin.getInstance().getMatchHandler().getLoadoutFromClass(EliteLoadout.class);
		this.alreadyPlayed = new ArrayList<>();
		
		this.clearInventory(false);
		this.teleport(this.getLocation("Lobby"));
		
		Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> {
			
			startRound();
			
		}, 60L);
		
	}

	public void startRound() {
		state = GameState.STARTING;
		round++;
		
		Player[] players = createMatch();
		for(Player player : players) {
			player.sendMessage(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.YELLOW + "Your opponent is " + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(this.getOpposite(player.getUniqueId())).getName() + ChatColor.YELLOW + ".");
			player.playSound(player.getLocation(), Sound.FIREWORK_TWINKLE, 1.0F, 1.0F);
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
					broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + (round == 1 ? "First Round" : (getPlayers(GamePlayerState.ALIVE).size() < 2 ? "Final Round" : "Round #" + round)) + ChatColor.YELLOW + " will start in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(getTimer()) + ChatColor.YELLOW + ".");
					break;
				default:
					break;
				}

				setTimer(getTimer() - 1);
			}
		}.runTaskTimerAsynchronously(KitsPlugin.getInstance(), 20L, 20L);
		
		
		
	}
	
	public void startMatch() {
		this.state = GameState.STARTED;
		
		this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + this.getMatch()[0].getName() + ChatColor.YELLOW + " vs " + ChatColor.GOLD + this.getMatch()[1].getName());
		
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
		for(Player player : getMatch()) {
			if(player != null) {
				this.loadout.clone(player);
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
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
				this.players.put(uuid, GamePlayerState.DEAD);
			
			if(this.contains(uuid)) {
				this.state = GameState.ENDED;
				this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");
				for(Player player : this.getMatch()) {
					this.alreadyPlayed.add(player.getUniqueId());
				}
			} else {
				this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");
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

		lines.add(ChatColor.GOLD + "Event: " + ChatColor.WHITE + getName());
		lines.add(ChatColor.GOLD + "Players: " + ChatColor.WHITE + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getTotalPlayers());
		lines.add(ChatColor.GOLD + "Round: " + ChatColor.WHITE + this.round + ChatColor.GRAY.toString() + (this.state == GameState.FINISHED ? "" : (getTimer() >= 0 ? " (" + getTimer() + "s)" : "")));
		lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
		if(this.state == GameState.STARTED){
			Player player1 = Bukkit.getPlayer(this.player1);
			Player player2 = Bukkit.getPlayer(this.player2);
			lines.add(ChatColor.GOLD + (player1 == null ? SimpleOfflinePlayer.getByUuid(this.player1).getName() : player1.getName()) + ChatColor.WHITE + " vs " + ChatColor.GOLD + (player2 == null ? SimpleOfflinePlayer.getByUuid(this.player2).getName() : player2.getName()));
			lines.add(ChatColor.WHITE + "(" + ChatColor.GOLD + (player1 == null ? "???" : ((CraftPlayer)player1).getHandle().ping) + "ms" + ChatColor.WHITE + ") vs (" + ChatColor.GOLD + (player2 == null ? "???" : ((CraftPlayer)player2).getHandle().ping) + "ms" + ChatColor.WHITE.toString() + ")");
			lines.add(ChatColor.WHITE + "(" + ChatColor.GOLD + (player1 == null ? "0" : Profile.getByUuid(player1.getUniqueId()).getCps()) + "CPS" + ChatColor.WHITE + ") vs (" + ChatColor.GOLD + (player2 == null ? "0CPS" : Profile.getByUuid(player2.getUniqueId()).getCps() + "CPS" + ChatColor.WHITE.toString() + ")"));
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
    	if(event.getEntity() instanceof Player) {
    		Player player = (Player) event.getEntity();
    		Game game = KitsPlugin.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof BracketsGame) {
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
		return "Fight in a 1v1 tournament style. Last man standing wins.";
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
		return 1;
	}

	@Override
	public Integer getMaxPlayers() {
		return 50;
	}

}
