package rip.mine.brawl.games.type;


import com.sk89q.worldedit.*;
import com.sk89q.worldedit.blocks.BaseBlock;
import com.sk89q.worldedit.bukkit.BukkitUtil;
import com.sk89q.worldedit.bukkit.selections.CuboidSelection;
import com.sk89q.worldedit.patterns.BlockChance;
import com.sk89q.worldedit.patterns.RandomFillPattern;
import com.sk89q.worldedit.regions.Region;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.games.GamePlayerState;
import rip.mine.brawl.games.GameState;
import rip.mine.brawl.profile.Profile;
import rip.mine.brawl.scoreboard.constants.TimerSidebarProvider;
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

/*public class BedWarsGame extends Game {
	{
		this.setRewards(Arrays.asList("500 coins"));
		this.setLocationsNeeded(Arrays.asList("SpectatorLobby", "Lobby", "Jump", "Platform1", "Platform2", "Selection1", "Selection2"));
	}
	
	private int round;
	private int rate;
	private List<UUID> alreadyPlayed;
	
	public BedWarsGame() {
		super("Bed Wars", "Bed Wars");
	}

	@Override
	public void start() {
		this.setLocation(this.getLocation("SpectatorLobby"));
		state = GameState.STARTING;
		round = 0;
		this.rate = 100;
		this.alreadyPlayed = new ArrayList<>();
		this.clearInventory(true);
		this.teleport(this.getLocation("Lobby"));
		this.resetWater();
		Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
			
			startRound();
			
		}, 60L);
		
	}
    
	public void resetWater() {
		World world = this.getLocation("Selection1").getWorld();
		CuboidSelection selection = new CuboidSelection(world, this.getLocation("Selection1"), this.getLocation("Selection2"));
		Region region = null;
		try {
			region = selection.getRegionSelector().getRegion();
		} catch (IncompleteRegionException e) {
			e.printStackTrace();
		}
	    	
		LocalWorld lw = BukkitUtil.getLocalWorld(world); //The world that the region is in
		EditSession editSession = WorldEdit.getInstance().getEditSessionFactory().getEditSession(lw, -1);
		List<BlockChance> blocks = new ArrayList<BlockChance>();
		BaseBlock bb = new BaseBlock(9);
	    	
		blocks.add(new BlockChance(bb, rate));
		bb = new BaseBlock(7);
		blocks.add(new BlockChance(bb, 100-rate));
		RandomFillPattern pattern = new RandomFillPattern(blocks);
		try {
			editSession.setBlocks(region, pattern);
		} catch (MaxChangedBlocksException e) {
			e.printStackTrace();
		}
	}
	
	public void resetPlatform() {
//		World world = this.getLocation("Platform1").getWorld();
//		CuboidSelection selection = new CuboidSelection(world, this.getLocation("Platform1"), this.getLocation("Platform2"));
//		Region region = null;
//		try {
//			region = selection.getRegionSelector().getRegion();
//		} catch (IncompleteRegionException e) {
//			e.printStackTrace();
//		}
//	    	
//		LocalWorld lw = BukkitUtil.getLocalWorld(world); //The world that the region is in
//		EditSession editSession = WorldEdit.getInstance().getEditSessionFactory().getEditSession(lw, -1);
//		SingleBlockPattern pattern = new SingleBlockPattern(new BaseBlock(0));
//		try {
//			editSession.setBlocks(region, pattern);
//		} catch (MaxChangedBlocksException e) {
//			e.printStackTrace();
//		}
//		System.out.print("HI THIS CRASHES");
//		Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
//			if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
//			try {
//			editSession.undo(editSession);
//			} catch(Exception ex) {
//				ex.printStackTrace();
//			}
//		}, 40L);
	}

    public void checkRounds() {
		List<UUID> playing = this.getPlayers(GamePlayerState.ALIVE).stream().filter(u -> !this.alreadyPlayed.contains(u) && Bukkit.getPlayer(u) != null).collect(Collectors.toList());
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED || this.state == GameState.STARTING) return;
		if(playing.isEmpty() || playing.size() <= 1) {
			this.alreadyPlayed.clear();
			state = GameState.STARTING;
			Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
				if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
				this.startRound();
			}, 30L);
		}
    }
	
	public void startRound() {
		state = GameState.STARTING;
		round++;
		rate -= 10;
		this.setTimer(3);
		this.alreadyPlayed.clear();
		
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
					broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + "Round #" + round + ChatColor.YELLOW + " will start in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(getTimer()) + ChatColor.YELLOW + ".");
					break;
				default:
					break;
				}

				setTimer(getTimer() - 1);
			}
		}.runTaskTimerAsynchronously(Brawl.getInstance(), 20L, 20L);
		
		
		
	}
	
	
	
	public void startMatch() {
		this.state = GameState.STARTED;
		broadcast(CC.GRAY + '[' + CC.BLUE + "Round #" + round + CC.GRAY + ']' +  ChatColor.YELLOW + " has started.");
		teleport(this.getLocation("Jump"), GamePlayerState.ALIVE);
		clearInventory(false);
		this.playSound(Sound.NOTE_PIANO, 1L, 20L);
		
		Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
			resetPlatform();
		}, 100L);
		this.resetWater();
	}
	

	@Override
	public void eliminate(UUID uuid) {
		if(this.state == GameState.ENDED || this.state == GameState.FINISHED) return;
		
		if(this.getPlayers(GamePlayerState.ALIVE).contains(uuid)) {
			this.players.put(uuid, GamePlayerState.DEAD);
			this.alreadyPlayed.add(uuid);
			this.broadcast(CC.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + CC.YELLOW + " has been eliminated.");
//			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + SimpleOfflinePlayer.getByUuid(uuid).getName() + ChatColor.YELLOW + " has been eliminated.");
			Player player = Bukkit.getPlayer(uuid);
			this.eliminated(uuid);
			if(player != null) {
				player.teleport(this.getLocation("SpectatorLobby"));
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
		lines.add(ChatColor.GOLD + "Prize: " + ChatColor.WHITE + this.getRewards() + CC.GRAY + "(" + this.getRewards().size() + ")");
		lines.add(ChatColor.GOLD + "Round: " + ChatColor.WHITE + this.round + ChatColor.GRAY.toString() + (this.state == GameState.FINISHED ? "" : (getTimer() >= 0 ? " (" + getTimer() + "s)" : "")));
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
	
	@EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
    	if(event.getEntity() instanceof Player && !(event.getDamager() instanceof Snowball)) {
    		Player player = (Player) event.getEntity();
    		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
    		if (game instanceof BedWarsGame) {
    			if(this.getPlayers(GamePlayerState.ALIVE).contains(player.getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(player.getUniqueId())) {
    				event.setCancelled(true);
    			}
    		}
    	}
    }
	
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
		Game game = Brawl.getInstance().getGameHandler().getActiveGame();
		if (game instanceof BedWarsGame) {
			if(this.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer().getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(event.getPlayer().getUniqueId())) {
				if(this.state != GameState.STARTED) return;
				
				if(event.getTo().getBlockY() <= 0) {
					event.getPlayer().teleport(this.getLocation("Jump"));
					return;
				}

				if(!this.alreadyPlayed.contains(event.getPlayer().getUniqueId())) {
					
					Block block = event.getTo().getBlock();
		            if((block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER)) {
		             	event.getPlayer().teleport(this.getLocation("Lobby"));
		             	event.getPlayer().setFallDistance(0);
		            	this.alreadyPlayed.add(event.getPlayer().getUniqueId());
		            	this.checkRounds();
		            	block.setType(Material.WOOL);
		            	block.setData((byte) ThreadLocalRandom.current().nextInt(14));
		            	block.getWorld().spawn(block.getLocation(), Firework.class);
		   
		            }
				}
			}
		}
    }
    
    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        Game game = Brawl.getInstance().getGameHandler().getActiveGame();
        if (game instanceof BedWarsGame) {
        	if(this.getPlayers(GamePlayerState.ALIVE).contains(((Player)event.getEntity()).getUniqueId()) || game.getPlayers(GamePlayerState.DEAD).contains(((Player)event.getEntity()).getUniqueId())) {
				if(this.state != GameState.STARTED) return;
				if(!this.alreadyPlayed.contains(((Player)entity).getUniqueId()) && entity instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
					this.eliminate(((Player)entity).getUniqueId());
					
				}
        	}
        }
    }
	
	@Override
	public void addRewards() {
		double coins = 500/winners.size();
		for(UUID uuid : winners) {
			Profile profile = Profile.getByUuid(uuid);
			Player player = Bukkit.getPlayer(uuid);
			if(player != null) {
				player.sendMessage(ChatColor.YELLOW + "You have been rewarded " + ChatColor.GOLD + coins + " coin(s)" + ChatColor.YELLOW + " for winning the event.");
			}
			profile.setCoins(profile.getCoins() + coins);
		}
	}
	
	@Override
	public String getDescription() {
		return "skywars with beds.";
	}

	@Override
	public Material getIcon() {
		return Material.BED;
	}

	@Override
	public Rank getRank() {
		return Rank.MVP;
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
