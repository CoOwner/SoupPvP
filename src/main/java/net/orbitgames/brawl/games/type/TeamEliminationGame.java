package net.orbitgames.brawl.games.type;

import com.google.common.collect.Lists;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.match.loadouts.MatchLoadout;
import net.orbitgames.brawl.match.loadouts.defaults.EliteLoadout;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.scoreboard.constants.TimerSidebarProvider;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.games.GameState;
import net.orbitgames.brawl.games.GameTeam;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.pivot.rank.Rank;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.util.TimeUtils;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class TeamEliminationGame extends Game {
	{
		this.setEliminateOnDeath(true);

		this.setTeamsEnabled(true);
		this.setPartners(true);
		this.setFriendlyFire(false);
		this.setLocation(this.getLocation("SpectatorLobby"));
		this.setRewards(Arrays.asList("500 coins"));
		this.setCoins(500);
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby", "ArenaLocation1", "ArenaLocation2"));
	}
	
	@Getter private GameTeam team1;
	@Getter private GameTeam team2;
	private MatchLoadout loadout;
	
	private int round;
	
	private List<GameTeam> alreadyPlayed;
	
	public TeamEliminationGame() {
		super("Team Elimination", "Team Elimination");
	}

	
	@Override
	public void start() {
		state = GameState.STARTING;
		round = 0;
		this.loadout = Brawl.getInstance().getMatchHandler().getLoadoutFromClass(EliteLoadout.class);
		this.alreadyPlayed = new ArrayList<>();
		this.setLocation(this.getLocation("SpectatorLobby"));
		createTeams();
		
		this.clearInventory(false);
		this.teleport(this.getLocation("Lobby"));
		
		Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
			
			startRound();
			
		}, 60L);
		
	}

	public void createTeams() {
		int teamId = 0;
		this.teams.clear();
		for(GameTeam t : Brawl.getInstance().getGameHandler().getTeams()) {
			if(this.teams.contains(t)) continue;
			this.teams.add(t);
		}
		List<List<UUID>> teams = Lists.partition(this.getPlayers().keySet().stream().filter(u -> this.getTeamByUUID(u) == null).collect(Collectors.toList()), 2);
		for(List<UUID> teams2 : teams) {
			teamId++;
			GameTeam team = GameTeam.registerTeam(teams2, "#" + teamId);
			this.teams.add(team);
		}
	}
	
	public void startRound() {
		state = GameState.STARTING;
		round++;
		
		GameTeam[] teams = createMatch();
		for(GameTeam team : teams) {
			team.sendMessage(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.YELLOW + "You're on the next matchup against " + ChatColor.GOLD + this.getOpposite(team).formatTeam(false) + ChatColor.YELLOW + ".");
			team.playSound(Sound.FIREWORK_TWINKLE, 1.0F, 1.0F);
		}
		this.setTimer(3);
		
		new BukkitRunnable() {
			public void run() {
				if (getTimer() <= 0) {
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
		}.runTaskTimer(Brawl.getInstance(), 20L, 20L).getTaskId();
		
		
		
	}
	
	public void startMatch() {
		this.state = GameState.STARTED;
		
		this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + this.getMatch()[0].formatTeam(false) + ChatColor.YELLOW + " vs " + ChatColor.GOLD + this.getMatch()[1].formatTeam(false));
		if(getMatch()[0] == null || team1.isEliminated()) {
			for(UUID uuid : team1.getPlayers().keySet()) {
				if(team1.getPlayers().get(uuid) == GamePlayerState.ALIVE) continue;
				this.eliminate(uuid);
			}
			return;
		}
		
		if(getMatch()[1] == null || team2.isEliminated()) {
			for(UUID uuid : team2.getPlayers().keySet()) {
				if(team2.getPlayers().get(uuid) == GamePlayerState.ALIVE) continue;
				this.eliminate(uuid);
			}
			return;
		}
		
		getMatch()[0].teleport(this.getLocation("ArenaLocation1"));
		getMatch()[1].teleport(this.getLocation("ArenaLocation2"));
		getMatch()[0].resetInventory(GameMode.SURVIVAL);
		getMatch()[1].resetInventory(GameMode.SURVIVAL);
		for(UUID uuid : this.getMatch()[0].getPlayers().keySet()) {
			if(this.getMatch()[0].getPlayers().get(uuid) == GamePlayerState.REMOVED) continue;
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				this.loadout.clone(player);
			}
		}
		this.playSound(Sound.NOTE_PIANO, 1L, 20L);

	}
	
	public GameTeam[] createMatch() {
		List<GameTeam> playing = this.getTeams().stream().filter(t -> t != null && !this.alreadyPlayed.contains(t) && !t.isEliminated()).collect(Collectors.toList());
		
		if(playing.isEmpty()) {
			this.alreadyPlayed.clear();
			playing = this.getTeams().stream().filter(t -> t != null && !t.isEliminated()).collect(Collectors.toList());
		}
		
		GameTeam team1 = playing.get(ThreadLocalRandom.current().nextInt(playing.size()));
		
		playing.remove(team1);
		
		if(playing.isEmpty()) {
			this.alreadyPlayed.clear();
			playing = this.getTeams().stream().filter(t -> t != null && t != team1 && !t.isEliminated()).collect(Collectors.toList());
		}
		
		GameTeam team2 = playing.get(ThreadLocalRandom.current().nextInt(playing.size()));
		
		this.team1 = team1;
		this.team2 = team2;
		return new GameTeam[] { team1, team2 };
		
	}
	
	public GameTeam[] getMatch() {
		return new GameTeam[] { team1, team2 };
	}
	
    public GameTeam getOpposite(GameTeam team) {
        if (team.equals(team1)) {
            return team2;
        }
        return team1;
    }
    
    public boolean contains(GameTeam team) {
        return team.equals(team1) || team.equals(team2);
    }
	
	@Override
	public void eliminate(UUID uuid) {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		GameTeam team = this.getTeamByUUID(uuid);
		
		if(team != null) {
			if(team.isEliminated()) return;
			
			if(team.getPlayers().get(uuid) == GamePlayerState.ALIVE) {
				team.getPlayers().put(uuid, GamePlayerState.DEAD);
				players.put(uuid, GamePlayerState.DEAD);
			}
			
			if(this.contains(team)) {
				if(team.isEliminated()) {
					this.state = GameState.ENDED;
					this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + team.formatTeam(false) + ChatColor.YELLOW + (team.getPlayers(GamePlayerState.ALIVE).size() + team.getPlayers(GamePlayerState.DEAD).size() >= 2 ? " have" : " has") + " been eliminated.");
					for(GameTeam gameTeam : this.getMatch()) {
						this.alreadyPlayed.add(gameTeam);
					}
					for(Entry<UUID, GamePlayerState> entry : team.getPlayers().entrySet()) {
						eliminated(entry.getKey());
					}
					team.teleport(this.getLocation("SpectatorLobby"));
					
					
				}
			} else {
				this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + team.formatTeam(false) + ChatColor.YELLOW + (team.getPlayers(GamePlayerState.ALIVE).size() + team.getPlayers(GamePlayerState.DEAD).size() >= 2 ? " have" : " has") + " been eliminated.");

				for(Entry<UUID, GamePlayerState> entry : team.getPlayers().entrySet()) {
					team.getPlayers().put(entry.getKey(), GamePlayerState.DEAD);
					players.put(uuid, GamePlayerState.DEAD);
					eliminated(entry.getKey());
				}
				team.teleport(this.getLocation("SpectatorLobby"));
			}
		}
		
		if(this.isWinner()) {
			GameTeam opp = this.getOpposite(team);
			for(UUID u : opp.getPlayers().keySet()) {
				if(!this.winners.contains(u)) {
					this.winners.add(u);
				}
			}
			for(UUID u : team.getPlayers().keySet()) {
				if(this.winners.contains(u)) {
					this.winners.remove(u);
				}
			}
			this.finish();
		} else {
			if(team.isEliminated()) {
				GameTeam opp = this.getOpposite(team);
				opp.teleport(this.getLocation("Lobby"));
				
				for(UUID u : opp.getPlayers().keySet()) {
					if(opp.getPlayers().get(u) == GamePlayerState.REMOVED) continue;
					opp.getPlayers().put(u, GamePlayerState.ALIVE);
					players.put(u, GamePlayerState.ALIVE);
				}
				this.startRound();
			}
			Player p = Bukkit.getPlayer(uuid);
			if(p != null) {
				p.teleport(this.getLocation("Lobby"));
			}
		}
	}

	@Override
	public List<String> getSidebar(Player player) {
		List<String> lines = new ArrayList<>();

		GameTeam friendly = this.team1;
		GameTeam opponent = this.team2;
		boolean playing = (this.getTeamByPlayer(player) != null ? this.contains(this.getTeamByPlayer(player)) : false);
		if(playing && this.team2 == (this.getTeamByPlayer(player))) {
			friendly = this.team2;
			opponent = this.team1;
		}

		if (this.state == GameState.STARTED){

			if(playing) {
				lines.add(ChatColor.GREEN + "Your Team");
			} else {
				lines.add(ChatColor.GREEN + "Team One");
			}

			for(Map.Entry<UUID, GamePlayerState> entry : friendly.getPlayers().entrySet()) {
				String displayName = (Bukkit.getPlayer(entry.getKey()) == null ? ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + SimpleOfflinePlayer.getByUuid(entry.getKey()).getName() : (friendly.getPlayers().get(entry.getValue()) == GamePlayerState.ALIVE ? "" : ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH) + Bukkit.getPlayer(entry.getKey()).getDisplayName());
				if(entry.getValue() == GamePlayerState.DEAD) {
					displayName = ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + ChatColor.stripColor(displayName);
				}
				lines.add("  " +
						displayName.substring(0 + displayName.length() / 2) + displayName.substring(displayName.length() / 2 + displayName.length()) + (entry.getValue() != GamePlayerState.ALIVE ? "" :
						ChatColor.YELLOW + " (") + (entry.getValue() != GamePlayerState.ALIVE ? "" : "" + ChatColor.GOLD + (Bukkit.getPlayer(entry.getKey()) == null ? "0" : Profile.getByUuid(entry.getKey()).getCps() +
						" CPS" + ChatColor.YELLOW + ")")));
			}
			lines.add(ChatColor.BLACK.toString() + " ");
			if(playing) {
				lines.add(ChatColor.RED + "Their Team");
			} else {
				lines.add(ChatColor.RED + "Team Two"); //Flawless
			}

			for(Map.Entry<UUID, GamePlayerState> entry : opponent.getPlayers().entrySet()) {
				String displayName = (Bukkit.getPlayer(entry.getKey()) == null ? ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + SimpleOfflinePlayer.getByUuid(entry.getKey()).getName() : (opponent.getPlayers().get(entry.getValue()) == GamePlayerState.ALIVE ? "" : ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH) + Bukkit.getPlayer(entry.getKey()).getDisplayName());
				if(entry.getValue() == GamePlayerState.DEAD) {
					displayName = ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + ChatColor.stripColor(displayName);
				}
				lines.add("  " + displayName.substring(0 + displayName.length() / 2) +
						displayName.substring(displayName.length() / 2 + displayName.length()) + (entry.getValue() != GamePlayerState.ALIVE ? "" :
						ChatColor.YELLOW + " (") + (entry.getValue() != GamePlayerState.ALIVE ? "" : "" + ChatColor.GOLD + (Bukkit.getPlayer(entry.getKey()) == null ? "0" :
						Profile.getByUuid(entry.getKey()).getCps() + " CPS" + ChatColor.YELLOW + ")")));
			}
		} else if (this.state == GameState.FINISHED && !this.winners.isEmpty()) {
			lines.add(ChatColor.GOLD + "Winner(s)");
			for(UUID uuid : this.winners) {
				Player winner = Bukkit.getPlayer(uuid);
				String displayName = (uuid == null ? "N/A" : (winner == null ? SimpleOfflinePlayer.getByUuid(uuid).getName() : winner.getName()));
				lines.add("  " + displayName.substring(0 + displayName.length() / 2) + displayName.substring(displayName.length() / 2 + displayName.length()) + "");
			}
		} else {
			//lines.add(ChatColor.GOLD + "Event: " + ChatColor.WHITE + getName());
			lines.add(ChatColor.GOLD + "Alive: " + ChatColor.WHITE + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getTotalPlayers());
			lines.add(ChatColor.GOLD + "Map: " + ChatColor.WHITE + this.getMap().getName());
			lines.add(ChatColor.GOLD + "Host: " + ChatColor.WHITE + Bukkit.getPlayer(this.getHost()).getName());

			lines.add(ChatColor.GOLD + "Round: " + ChatColor.WHITE + this.round + ChatColor.GRAY.toString() + (this.state == GameState.FINISHED ? "" : (getTimer() >= 0 ? " (" + getTimer() + "s)" : "")));
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(ChatColor.GOLD + "Waiting...");
		}
		return lines;
	}
	
	@EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
		if (event.getEntity() instanceof Player) {
    		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof TeamSumoGame) {
	            Player damaged = (Player) event.getEntity();
	            Player damager;
	
	            if (event.getDamager() instanceof Player) {
	                damager = (Player) event.getDamager();
	            }
	            else if (event.getDamager() instanceof Projectile) {
	                Projectile projectile = (Projectile) event.getDamager();
	
	                if (projectile.getShooter() instanceof Player) {
	                    damager = (Player) projectile.getShooter();
	                }
	                else {
	                    return;
	                }
	            }
	            else {
	                return;
	            }
	
	            if (damager == damaged) {
	                return;
	            }
	
	            GameTeam damagedTeam = this.getTeamByPlayer(damaged);
	            GameTeam damagerTeam = this.getTeamByPlayer(damager);
	          
	            if (damagedTeam == null || damagerTeam == null) {
	                return;
	            }
	            
	            if(damagedTeam.getPlayers().get(damaged.getUniqueId()) != GamePlayerState.ALIVE) {
	            	if(damagedTeam.getPlayers().get(damaged.getUniqueId()) == GamePlayerState.REMOVED) return;
	            	event.setCancelled(true);
	            	return;
	            }
	
	            if (damagedTeam == damagerTeam) {
	            	event.setCancelled(true);
	                return;
	            }

    		}
        }
    	if(event.getEntity() instanceof Player) {
    		Player player = (Player) event.getEntity();
    		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof TeamSumoGame) {
    			if(game.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(player.getUniqueId())) {
    				if(this.team1 == this.getTeamByPlayer(player) || this.team2 == this.getTeamByPlayer(player)) {
    					if(this.state == GameState.STARTING) {
    						event.setCancelled(true);
    						return;
    					}
    					event.setDamage(0);
    				} else {
    					event.setCancelled(true);
    				}
    			}
    		}
    	}
    }
	
	@Override
	public String getDescription() {
//		return "Partner up for a single elimination 2v2, brackets oriented";
		return "Fight through rounds and beat your opponents in 2v2 duels. The last player standing wins! (2v2 brackets oriented)";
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
		return 16;
	}

	@Override
	public Integer getMaxPlayers() {
		return 50;
	}

}