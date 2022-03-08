package net.orbitgames.brawl.games;

import lombok.Getter;
import lombok.Setter;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.region.Region;
import net.orbitgames.brawl.region.Tag;
import net.orbitgames.brawl.util.BukkitUtils;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.brawl.util.ItemBuilder;
import lombok.Data;
import mkremins.fanciful.FancyMessage;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.spartan.util.ClassUtils;
import net.orbitgames.spartan.util.PlayerUtils;
import net.orbitgames.spartan.util.TimeUtils;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Data @Getter @Setter
public class GameHandler {

	private Game activeGame;
	private Game upcomingGame;
	
	private List<Game> games;

	private CopyOnWriteArrayList<UUID> players;
	private CopyOnWriteArrayList<UUID> spectators;
	
	private int startTime;
	
	@Getter @Setter private HashMap<Game, Long> cooldown;
	
	private CopyOnWriteArrayList<GameTeam> teams;
    private Set<GamePlayerInvite> invites = new HashSet<>();
    

    private ItemStack spectatorItem;
    private ItemStack leaveItem;
    
    public GameHandler() {
    	this.games = new ArrayList<>();
    	this.players = new CopyOnWriteArrayList<>();
    	this.spectators = new CopyOnWriteArrayList<>();
    	this.cooldown = new HashMap<>();
    	this.teams = new CopyOnWriteArrayList<>();
    	this.invites = new HashSet<>();
    	this.spectatorItem = new ItemBuilder().withMaterial(Material.NETHER_STAR).withDisplayName(ChatColor.LIGHT_PURPLE + "Spectate Event" + ChatColor.GRAY + " (Right Click)").create();
    	this.leaveItem = new ItemBuilder().withMaterial(Material.INK_SACK).withData((byte)1).withDisplayName(ChatColor.RED + "Leave " + ChatColor.BOLD + "Event" + ChatColor.GRAY + " (Right Click)").create();
    	this.load();
    }

	public void startGame(Game game, Integer startTime, UUID uuid) {
		this.upcomingGame = game;
		this.upcomingGame.setHost(uuid);
		this.startTimer(startTime);
		this.startTime = startTime;
		players.clear();
		this.teams.clear();
		this.invites.clear();

//		Bukkit.broadcastMessage(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + (uuid == null ? "Someone" : Bukkit.getPlayer(uuid).getDisplayName()) + ChatColor.YELLOW + " is hosting the " + ChatColor.GOLD + game.getName() + ChatColor.YELLOW + " event for a prize of " + ChatColor.GOLD + BukkitUtils.andJoin(game.getRewards(), false) + ChatColor.YELLOW + ".");

		for(Player player : Bukkit.getOnlinePlayers()) {
			new FancyMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "[Event] " + ChatColor.WHITE + upcomingGame.getLongName() + ChatColor.YELLOW + " will be starting in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(startTime) + ChatColor.YELLOW + "." + ChatColor.GRAY + " (Click to join)").tooltip(Arrays.asList(ChatColor.YELLOW + "Click to join " + ChatColor.GOLD + upcomingGame.getName() + ChatColor.YELLOW + ".")).command("/join").send(player);
		}
		Bukkit.broadcastMessage(CC_SOUP.translate("&7███████"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6███&7██"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6█&7████ &e&l[" + game.getLongName() + " Event]"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6███&7██ " + (uuid == null ? "Someone" : Bukkit.getPlayer(uuid).getDisplayName()) + " &eis hosting an event"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6█&7████ " + CC.GRAY + "(for a prize of " + BukkitUtils.andJoin(game.getRewards(), false) + ')'));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7██&6███&7██"));
		Bukkit.broadcastMessage(CC_SOUP.translate("&7███████"));
	}
	
//	public void addSpectator(UUID uuid) {
//		if(!spectators.contains(uuid)) {
//			spectators.add(uuid);
//		}
//		
//		if(this.activeGame != null) {
//			this.activeGame.addSpectator(uuid);
//		} else {
//			Player player = Bukkit.getPlayer(uuid);
//			if(player != null) {
//				player.teleport(this.getLobbyLocation());	
//			}
//		}
//		
//	}
	
	
	public void join(UUID uuid) {
		if(players.contains(uuid)) return;
		players.add(uuid);
		Player player = Bukkit.getPlayer(uuid);
		Brawl.getInstance().getMatchHandler().cleanup(uuid);
		if(player != null) {
			player.teleport(this.getLobbyLocation());
			this.broadcast(CC.B_GOLD + "Event " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.GOLD + player.getDisplayName() + ChatColor.YELLOW + " has joined the game." + ChatColor.YELLOW + " (" + Brawl.getInstance().getGameHandler().getPlayers().size() + "/" + this.upcomingGame.getMaxPlayers() + ")");
		    Profile profile = Profile.getByUuid(player.getUniqueId());
		    profile.setDuelMode(false);
		    profile.setSpawnProt(false);
			PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
		    player.getInventory().setItem(8, this.leaveItem);
		}

	}
	
	
	public void leave(UUID uuid) {
		if(!this.getPlayers().contains(uuid))
			return;
		this.players.remove(uuid);

		Player player = Bukkit.getPlayer(uuid);
		if(this.getByUUID(uuid) != null) {
			GameTeam team = this.getByUUID(uuid);
			team.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "Your team was disbanded as " + (player == null ? "someone" : player.getDisplayName()) + ChatColor.RED + " left.");
			this.teams.remove(team);
		}
		if(player != null) {
		
			Brawl.getInstance().getProfileHandler().respawn(player);
			player.teleport(Brawl.getInstance().getProfileHandler().getSpawnLocation());
		}
	}
	
	public void setup() {
		this.activeGame = this.upcomingGame;
		this.upcomingGame = null;
		
		this.activeGame.setMap(Brawl.getInstance().getMapHandler().getRandom(this.activeGame));
		//this.activeGame.setTeams(teams);
		if(this.activeGame.getMap() == null) {
			for(UUID uuid : this.players) {
				this.leave(uuid);
			}
			this.players.clear();
//			Bukkit.broadcastMessage(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + activeGame.getLongName() + ChatColor.YELLOW + " was unable to load a map.");
			System.out.println(CC.BD_RED + activeGame.getLongName() + ChatColor.YELLOW + " was unable to load a map.");
			this.destroy();
			return;
		}

		if(this.players.size() <= 1) {
			for(UUID uuid : this.players) {
				this.leave(uuid);
			}
			this.players.clear();
			Bukkit.broadcastMessage(ChatColor.RED + ChatColor.BOLD.toString() + activeGame.getLongName() + ChatColor.RED + " event did not reach its minimum amount and was forcefully ended.");
			this.destroy();

			return;
		}

		if(this.players.size() <= activeGame.getMinPlayers()) {
			if (Brawl.getInstance().getGameHandler().getActiveGame().getName().contains("Team")) {
				for(UUID uuid : this.players) {
					this.leave(uuid);
				}
				this.players.clear();
				Bukkit.broadcastMessage(ChatColor.RED + ChatColor.BOLD.toString() + activeGame.getLongName() + ChatColor.RED + " event did not reach its minimum amount and was forcefully ended.");
				this.destroy();
				return;
			}
			Bukkit.broadcastMessage(CC_SOUP.translate("&6⚠ &eThe event hasn't reached the minimum player requirement, rewards are disabled but you'll still get the win..."));
		}

		if(this.players.size() == activeGame.getMinPlayers()) {
			GameHandler gh = Brawl.getInstance().getGameHandler();

			Bukkit.broadcastMessage(CC.B_GOLD + "Event has filled up! " + CC.YELLOW + "You are getting teleported.");
			gh.setStartTime(0);
		}
		
		Bukkit.broadcastMessage(CC.PINK + activeGame.getLongName() + ' ' + ChatColor.YELLOW + "Event has started with " + CC.RESET + getPlayers().size() + CC.YELLOW + " participants. Good luck to all participants!");
		if(activeGame != null) {
			for(Player g : Bukkit.getOnlinePlayers()) {
				Profile profile = Profile.getByUuid(g.getUniqueId());
				if(profile.isSpawnProt() && profile.getSelectedKit() == null) {
					g.getInventory().setItem(7, getSpectatorItem());
					g.updateInventory();
				}
			}
		}
		HashMap<UUID, GamePlayerState> players2 = new HashMap<>();
		for(UUID uuid : this.players) {
			players2.put(uuid, GamePlayerState.ALIVE);
		}
		this.players.clear();
		this.activeGame.getWinners().clear();
		this.activeGame.setPlayers(players2);
		
		this.activeGame.clearInventory(false);

		for(UUID spec : spectators) {
			Player player = Bukkit.getPlayer(spec);
			if(player != null) {
				player.teleport(activeGame.getLocation());
			}
		}
		this.activeGame.setTotalPlayers(players2.size());
		activeGame.start();
	}
	
	public void destroy() { /* Bye cunt */
		this.players.clear();
		this.teams.clear();
		this.invites.clear();
		if(this.upcomingGame != null) {
			this.upcomingGame.getWinners().clear();
			this.upcomingGame = null;
			for(Player g : Bukkit.getOnlinePlayers()) {
				 if(g.getInventory().contains(this.getSpectatorItem())) {	
					 g.getInventory().remove(this.getSpectatorItem());
					 g.getInventory().setItem(3, new ItemBuilder().reset().withMaterial(Material.NETHER_STAR).withDisplayName(ChatColor.AQUA + "Event Manager" + ChatColor.GRAY + " (Right Click)").create());
				 }
			}
		}
		if(this.activeGame != null) {
			this.cooldown.put(this.activeGame, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(300L));
			this.activeGame.getWinners().clear();
			this.activeGame = null; 
			this.upcomingGame = null;
			for(Player g : Bukkit.getOnlinePlayers()) {
				 if(g.getInventory().contains(this.getSpectatorItem())) {	
					 g.getInventory().setItem(3, new ItemBuilder().reset().withMaterial(Material.NETHER_STAR).withDisplayName(ChatColor.AQUA + "Event Manager" + ChatColor.GRAY + " (Right Click)").create());
				 }
			}
			
		}
		for(UUID uuid : this.spectators) {
			Brawl.getInstance().getSpectatorHandler().removeEvent(uuid, true);
		}
		this.spectators.clear();
	}
	
	public void startTimer(int seconds) {
		this.startTime = seconds;
		new BukkitRunnable() {
			public void run() {
				if(upcomingGame == null) {
					this.cancel();
					return;
				}
				if (startTime == 0) {
					setup();
					this.cancel();
				}
				switch (startTime) {
				case 5 * 60:
				case 4 * 60:
				case 3 * 60:
				case 2 * 60:
				case 60:
				case 30:
				case 20:
				case 15:
				case 10:
				case 5:
				case 4:
				case 3:
				case 2:
				case 1:
					for(Player player : Bukkit.getOnlinePlayers()) {
						new FancyMessage(CC.B_GOLD + "EVENT " + CC.D_GRAY + PivotConstants.SPLITTER + ' ' + ChatColor.WHITE + upcomingGame.getLongName() + ChatColor.YELLOW + " will begin in " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString(startTime) + ChatColor.YELLOW + "." + ChatColor.GRAY + " (Click to join)").tooltip(Arrays.asList(ChatColor.YELLOW + "Click to join " + ChatColor.GOLD + upcomingGame.getName() + ChatColor.YELLOW + ".")).command("/join").send(player);
					}
					break;
				default:
					break;
				}

				startTime--;
			}

		}.runTaskTimer(Brawl.getInstance(), 20L, 20L);
	}
	
	public void broadcast(String message) {
		
		if(this.getPlayers() != null) {
			
			for(UUID uuid : players) {
				Player player = Bukkit.getPlayer(uuid);
				if(player != null) {
					player.sendMessage(message);
				}
			}
			
			
		}
		
		if(this.activeGame != null) {
			for(UUID uuid : activeGame.getPlayers().keySet()) {
				Player player = Bukkit.getPlayer(uuid);
				if(player != null) {
					if(!this.getPlayers().contains(player)) {
						player.sendMessage(message);
					}
				}
			
				
			}
		}
		
	}
	public Location getLobbyLocation() {
		Region eventSpawn = Tag.EVENT_LOBBY.getRegions().get(0);

		double x = eventSpawn.getX1() + (eventSpawn.getX2() - eventSpawn.getX1()) * ThreadLocalRandom.current().nextDouble();
		double y = eventSpawn.getY1() + (eventSpawn.getY2() - eventSpawn.getY1()) * ThreadLocalRandom.current().nextDouble();
        double z = eventSpawn.getZ1() + (eventSpawn.getZ2() - eventSpawn.getZ1()) * ThreadLocalRandom.current().nextDouble();
        
        return new Location(eventSpawn.getWorld(), x, y, z);
	}
	
    public boolean hasPlayerInvite(UUID sender, UUID target) {
        return (getPlayerInvite(sender, target) != null);
    }
    
    public void acceptInvitation(GamePlayerInvite acceptedInvite) {
        Iterator<GamePlayerInvite> inviteIterator = invites.iterator();

        while (inviteIterator.hasNext()) {
            GamePlayerInvite invite = inviteIterator.next();

            if (invite.getSender().equals(acceptedInvite.getSender()) && invite.getTarget().equals(acceptedInvite.getTarget())) {
            	Bukkit.getPlayer(acceptedInvite.getSender()).sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "You have already requested to partner to this player.");
            	return;
            }
        }
        Player senderPlayer = Bukkit.getPlayer(acceptedInvite.getSender());
        Player targetPlayer = Bukkit.getPlayer(acceptedInvite.getTarget());
		GameTeam team = getByPlayer(senderPlayer);
		
		if(team != null) {
			senderPlayer.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "[Event] " + ChatColor.RED + "You are already in a team!");
			return;
		}
		
		GameTeam team2 = getByPlayer(targetPlayer);
		

		if(team2 != null) {
			senderPlayer.sendMessage(ChatColor.RED + "That player is already in a team!");
			return;
		}
        senderPlayer.sendMessage(ChatColor.GREEN.toString() + ChatColor.BOLD + "[Event] " + ChatColor.WHITE + targetPlayer.getDisplayName() + ChatColor.GREEN + " has accepted your partner request.");
        targetPlayer.sendMessage(ChatColor.GREEN.toString() + ChatColor.BOLD + "[Event] " + ChatColor.GREEN + "You have accepted " + ChatColor.WHITE + senderPlayer.getDisplayName() + ChatColor.GREEN + (senderPlayer.getDisplayName().endsWith("s") ? "'" : "'s") + " partner request.");
        
        this.teams.add(GameTeam.registerTeam(Arrays.asList(acceptedInvite.getSender(), acceptedInvite.getTarget()), "$team"));
        
    }
    
	public GameTeam getByPlayer(Player player) {
		for(GameTeam team : teams) {
			if(team.getPlayers().containsKey(player.getUniqueId())) {
				return team;
			}
		}
		return null;
	}
	
	public GameTeam getByUUID(UUID uuid) {
		for(GameTeam team : teams) {
			if(team.getPlayers().containsKey(uuid)) {
				return team;
			}
		}
		return null;
	}

    public void registerInvitation(GamePlayerInvite newInvite) {
        Iterator<GamePlayerInvite> inviteIterator = invites.iterator();

        while (inviteIterator.hasNext()) {
            GamePlayerInvite invite = inviteIterator.next();

            if (invite.getSender().equals(newInvite.getSender()) && invite.getTarget().equals(newInvite.getTarget())) {
                inviteIterator.remove();
            }
        }

        inviteIterator = invites.iterator();

        while (inviteIterator.hasNext()) {
            GamePlayerInvite invite = inviteIterator.next();

            if (invite.getSender().equals(newInvite.getTarget()) && invite.getTarget().equals(newInvite.getSender())) {
                inviteIterator.remove();
                acceptInvitation(invite);
                return;
            }
        }

        Player senderPlayer = Bukkit.getPlayer(newInvite.getSender());
        Player targetPlayer = Bukkit.getPlayer(newInvite.getTarget());


        senderPlayer.sendMessage(ChatColor.GREEN.toString() + ChatColor.BOLD + "[Event] " + ChatColor.GREEN + "You have sent a partner request to " + ChatColor.WHITE + targetPlayer.getDisplayName() + ChatColor.GREEN + ".");
      
        new FancyMessage(ChatColor.GREEN.toString() + ChatColor.BOLD + "[Event] " + ChatColor.WHITE + senderPlayer.getDisplayName() + ChatColor.GREEN + " has sent you a partner request. " + ChatColor.GRAY + "(Click Here to accept)")
        .tooltip(ChatColor.GREEN + "Click to accept request.").command("/partner " + senderPlayer.getName()).send(targetPlayer);
        
        invites.add(newInvite);
    }
    
    public GamePlayerInvite getPlayerInvite(UUID sender, UUID target) {
        for (GamePlayerInvite invite : invites) {
            if ((sender == null || invite.getSender().equals(sender)) && invite.getTarget().equals(target) && invite.isValid()) {
                return (invite);
            }
        }

        return (null);
    }
    
    public Game getByName(String name) {
    	for (Game game : games) {
            if (name.replace(" ", "").equalsIgnoreCase(game.getName().replace(" ", ""))) {
                return game;
            }
        }
    	return null;
    }
    
    
    public Game getGameByName(String string) {
        return games.stream().filter(k -> k.getName().replace(" ", "").equalsIgnoreCase(string.replace(" ", ""))).findAny().orElse(null);
    }

    public Game getGameByClass(Class<? extends Game> clazz) {
        return games.stream().filter(kit -> clazz.isAssignableFrom(kit.getClass())).findAny().orElse(null);
    }
    
    public void load() {
    	
    	 try {
             for (@SuppressWarnings("rawtypes") Class gameClass : ClassUtils.getClassesInPackage(Brawl.getInstance(), "net.orbitgames.brawl.games.type")) {
                 if (Game.class.isAssignableFrom(gameClass)) {
                     Game game = (Game) gameClass.newInstance();
                     games.add(game);
                     Bukkit.getPluginManager().registerEvents(game, Brawl.getInstance());
                 }
             }
         } catch (Exception ex) {
             ex.printStackTrace();
         }
 
    	
    }

}
