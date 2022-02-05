package rip.mine.brawl.games.type;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.games.GamePlayerState;
import rip.mine.brawl.games.GameState;
import rip.mine.brawl.match.loadouts.MatchLoadout;
import rip.mine.brawl.match.loadouts.defaults.RefillLoadout;
import rip.mine.brawl.scoreboard.constants.TimerSidebarProvider;
import rip.mine.brawl.timers.Timer;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.SimpleOfflinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.rank.Rank;
import rip.mine.pivot.util.CC;
import rip.mine.pivot.util.TimeUtil;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class OMAGame extends Game {
	{
		this.setEliminateOnDeath(true);
		this.setRewards(Arrays.asList("100 coins"));
		this.setCoins(100);
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby"));
	}

	private MatchLoadout loadout;

	public OMAGame() {
		super("OMA", "One Man Army");
	}

	@Override
	public void start() {
		this.setLocation(this.getLocation("SpectatorLobby"));
		state = GameState.STARTING;
		
		this.clearInventory(false);
		this.loadout = Brawl.getInstance().getMatchHandler().getLoadoutFromClass(RefillLoadout.class);
		for(UUID uuid : this.players.keySet()) {
			Player player = Bukkit.getPlayer(uuid);
			if(player != null && this.players.get(uuid) == GamePlayerState.ALIVE) {
				loadout.clone(player);
				player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 20 * 7, 0));
				player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20 * 5, 0));
//				rip.mine.brawl.timers.Timer.addTimer(player, "Invincibility", TimeUnit.SECONDS.toMillis(7L), false); //todo: check this
			}
		}

		this.teleport(this.getLocation("Lobby"));
		this.setTimer(5);
		startTimer();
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
//					broadcast(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + getName() + ChatColor.YELLOW + " will start in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(getTimer()) + ChatColor.YELLOW + ".");
					break;
				default:
					break;
				}

				setTimer(getTimer() - 1);
			}
		}.runTaskTimerAsynchronously(Brawl.getInstance(), 20L, 20L);
		
		
		
	}
	
	@EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
    	if(event.getEntity() instanceof Player) {
    		Player player = (Player) event.getEntity();
			Player damaged = (Player) event.getEntity();
    		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof OMAGame) {
    			if(this.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(player.getUniqueId())) {
    				if(this.state != GameState.STARTED ) {
    					event.setCancelled(true);
    				} else if(rip.mine.brawl.timers.Timer.hasTimer(damaged, "Invincibility")) {
						event.setCancelled(true);
					}
    			}
    		}
    	}
    }
	
	public void setup() {
		state = GameState.STARTED;
		
		playSound(Sound.NOTE_PIANO, 1L, 20L);
		broadcast(CC.YELLOW + "The event " + CC.BLUE + getLongName() + CC.YELLOW + " has started. " + CC.GOLD + '(' + getPlayers().size() + '/' + getMaxPlayers() + ')');
//		broadcast(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + getName() + ChatColor.YELLOW + " has now started.");

	}

	@Override
	public void eliminate(UUID uuid) {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
			this.players.put(uuid, GamePlayerState.DEAD);
			this.broadcast(CC.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + CC.YELLOW + " has been eliminated.");
//			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");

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
//				this.broadcast(CC_SOUP.translate("&9You have played on the map &2" + this.getMap().getName()));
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
		lines.add(ChatColor.GOLD + "Prize: " + ChatColor.WHITE + this.getRewards() + CC.GRAY + " (" + this.getRewards().size() + ")");
		if(Timer.hasTimer(player, "Invincibility")) {
			lines.add(ChatColor.GOLD + "Grace Period: " + ChatColor.WHITE + TimeUtil.niceTime(rip.mine.brawl.timers.Timer.getRemaining(player.getUniqueId(), "Invincibility"), true));
		}
		if(this.state == GameState.STARTING) {
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(ChatColor.GOLD + "Starting in " + ChatColor.WHITE + getTimer() + "s");
		} else if(this.state == GameState.FINISHED && !this.winners.isEmpty()) {
			Player winner = Bukkit.getPlayer(this.winners.get(0));
			lines.add(ChatColor.GRAY + ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + TimerSidebarProvider.STRAIGHT_LINE + TimerSidebarProvider.STRAIGHT_LINE);
			lines.add(ChatColor.GOLD + "Winner: " + ChatColor.WHITE + (this.winners.get(0) == null ? "None" : (winner == null ? SimpleOfflinePlayer.getByUuid(winners.get(0)).getName() : winner.getName())));
		}
		return lines;
	}

	@Override
	public String getDescription() {
		return "Be the last man standing in the event warp.";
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
		return 5;
	}

	@Override
	public Integer getMaxPlayers() {
		return 30;
	}

}
