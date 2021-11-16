package gg.kitpvp.kitpvp.match;

import com.google.common.base.Strings;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.arena.Arena;
import gg.kitpvp.kitpvp.kit.Kit;
import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import gg.kitpvp.kitpvp.leaderboards.Stats;
import gg.kitpvp.kitpvp.match.data.PostMatchData;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.util.FaceUtil;
import gg.kitpvp.kitpvp.util.UtilElo;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.util.PlayerUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import mkremins.fanciful.FancyMessage;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.server.v1_8_R3.EntityLightning;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityWeather;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.scheduler.BukkitTask;

@RequiredArgsConstructor
@Data
public class Match {
    public static final int GRACE_PERIOD = 3;

    @NonNull
    private String id;
    @NonNull
    private UUID player1;
    
    @NonNull
    private UUID player2;
    @NonNull
    private MatchLoadout kitType;
    @NonNull
    private boolean ranked;
    @NonNull
    private boolean premium;

    
    private boolean arcade = false;
    private Kit arcadeKit;
    private Arena arena;

    private MatchState state;
    private long startedAt = -1;
    private long endedAt = -1;

    private boolean quitEnded = false;

    private BukkitTask task;
    
    private int matchAmount = 1;
    private Map<UUID, Integer> wins = new HashMap<>();
    private Map<UUID, PostMatchData> inventories = new HashMap<>();
    private Map<UUID, Integer> totalHits = new HashMap<>();
    private Map<UUID, Integer> longestCombo = new HashMap<>();
    private CopyOnWriteArrayList<UUID> spectators = new CopyOnWriteArrayList<>();
    
    private String winnerName;

    public void setup() {
        state = MatchState.GRACE_PERIOD;
        
        if(arena == null) {
        	this.broadcast(ChatColor.RED + "No arenas found!");
        	finished(null);
        	return;
        }
        
        
    	for (Player player : getPlayers()) {
			if(player == null) continue;
			Player t = Bukkit.getPlayer(getOpposite(player.getUniqueId()));
			if(t == null) continue;
			player.showPlayer(t);
		}
        
        if(this.task != null) {
        	this.task.cancel();
        	this.task = null;
        }
        
        this.task = new MatchStartLoadingBar(this).runTaskTimer(KitsPlugin.getInstance(), 20L, 20L);
       
        for (Player other : Bukkit.getOnlinePlayers()) {
            for (Player member : getPlayers()) {
                if (!contains(other)) {
                    if(other == null) continue;
                	member.hidePlayer(other);
                    if(kitType.isSumo() && !this.getSpectators().contains(other.getUniqueId())) {
                    	
                    	other.hidePlayer(member);
                    }
                }
            }
        }
    	for (Player player : getPlayers()) {
    		if (player == null) {
                finished(null);
                return;
            }
    	}
        Location[] corners = getSpawnPoints();
        for (int i = 0; i < 2; i++) {
            final int index = i;
            Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(),
                    ()
            	-> getPlayers()[index].teleport(corners[index]), 5 * i);
        }
        if(kitType.getIcon() == Material.RAW_FISH) {
        	for(Player player : getPlayers()) {
        		if(player != null) {
        			player.setMaximumNoDamageTicks(10);
        		}
        	}
        }
        Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> {
            for(UUID spectator : this.spectators) {
            	Player spec = Bukkit.getPlayer(spectator);
            	if(spec != null) {
            		for (Player player : getPlayers()) {
            			if(player == null) continue;
            			spec.showPlayer(player);
            		}

            	}
            }
        	for (Player player : getPlayers()) {
        		if (player == null) {
                    finished(null);
                    return;
                }
        		
        		if(arcade && this.arcadeKit != null) {
        			arcadeKit.applyDuel(player);
        		} else {
        			this.kitType.apply(player);
        		}
            }
        	
            Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> start(), GRACE_PERIOD * 20L);
        },
        10L);

    }
    
    public void broadcast(String message) {
    	messageAll(message);
    }
    
    public void playSound(boolean victory) {
        for(UUID spectator : this.spectators) {
        	Player spec = Bukkit.getPlayer(spectator);
        	if(spec != null) {
        		if(victory) {
        			spec.playSound(spec.getLocation(), Sound.NOTE_PIANO, 1L, 20L);
        		} else {
        			spec.playSound(spec.getLocation(), Sound.NOTE_PIANO, 1L, 1L);
        		}
        	}
        }
    	for(Player player : getPlayers()) {
    		if(player == null) continue;
    		if(victory) {
    			player.playSound(player.getLocation(), Sound.NOTE_PIANO, 1L, 20L);
    		} else {
    			player.playSound(player.getLocation(), Sound.NOTE_PIANO, 1L, 1L);
    		}
    	}
    }

    public Location[] getSpawnPoints() {
        Location[] loc = new Location[2];
        Location c1 = arena.getFirstTeamLocation();
        Location c2 = arena.getSecondTeamLocation();


        BlockFace bf1 = FaceUtil.getDirection(c1, c2, true);
        c1.setDirection(FaceUtil.faceToVector(bf1));


        BlockFace bf2 = FaceUtil.getDirection(c2, c1, true);
        c2.setDirection(FaceUtil.faceToVector(bf2));


        loc[0] = c1;
        loc[1] = c2;

        return loc;
    }

    public void start() {
        if (state == MatchState.FINISHED) return;
        
        state = MatchState.FIGHTING;
        startedAt = System.currentTimeMillis();
    }

    public void finished(Player winner) {
    	if(this.state == MatchState.FINISHED) return;
        state = MatchState.FINISHED;
        endedAt = System.currentTimeMillis();
     
        this.winnerName = winner == null ? "No one" : winner.getDisplayName();
        String name = winner == null ? "No one" : winner.getDisplayName();
        final AtomicBoolean again = new AtomicBoolean(false);

        if (winner != null) {
            wins.put(winner.getUniqueId(), wins.getOrDefault(winner.getUniqueId(), 0) + 1);


            if (!quitEnded && wins.get(winner.getUniqueId()) < matchAmount) {
                again.set(true);
            }
        }

        if(again.get()) {
        	messageAll(ChatColor.GOLD + name + ChatColor.YELLOW + " has " + ChatColor.GREEN + "won" + ChatColor.YELLOW + " the round, they need " + ChatColor.WHITE + (this.getMatchAmount() - wins.get(winner.getUniqueId())) + ChatColor.YELLOW + " more to win.");
        } else {
        	messageAll(ChatColor.GOLD + name + ChatColor.YELLOW + " has " + ChatColor.GREEN + "won" + ChatColor.YELLOW + " the match.");
        }

        boolean newMatch = again.get();

        if (!newMatch) {
            endMatch(winner);
        }

        if(newMatch) {
        	Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> reset(newMatch), 2L);
        } else {
        	Bukkit.getScheduler().runTaskLater(KitsPlugin.getInstance(), () -> reset(newMatch), 80L);
        }
    }

    public void endMatch(Player winner) {
    	 if(kitType.getIcon() == Material.RAW_FISH) {
         	for(Player player : getPlayers()) {
         		if(player != null) {
         			player.setMaximumNoDamageTicks(20);
         		}
         	}
         }
        if (winner != null) {
            Player loser = Bukkit.getPlayer(getOpposite(winner.getUniqueId()));

            Profile winnerData = Profile.getByPlayer(winner);
            Profile loserData = Profile.getByPlayer(loser);
            Stats ws = winnerData.getStats();
            Stats ls = loserData.getStats();

            ws.inc(StatSlot.DUEL_WINS);
            ws.inc(StatSlot.WINSTREAK);

            if (ws.get(StatSlot.WINSTREAK) > ws.get(StatSlot.WINSTREAK_MAX)) {
                ws.set(StatSlot.WINSTREAK_MAX, ws.get(StatSlot.WINSTREAK));
            }

            ls.inc(StatSlot.DUEL_LOSSES);
            ls.set(StatSlot.WINSTREAK, 0);
            String updatedElo = null;
            
            
            if(this.isRanked()) {
	            int currentWinnerElo = winnerData.getRegularElo().get(getKitType().getName());
	            int currentLoserElo = loserData.getRegularElo().get(this.getKitType().getName());
	            int[] newElos = UtilElo.getNewRankings(currentWinnerElo, currentLoserElo, true);
	            String winnerElo = ChatColor.GREEN + winner.getName() + " " + newElos[0] + " (+" + (newElos[0] - currentWinnerElo) + ")";
	            String loserElo = ChatColor.RED + loser.getName() + " " + newElos[1] + " (-" + (currentLoserElo - newElos[1]) + ")";
	            updatedElo = ChatColor.YELLOW + "Elo Changes: " + winnerElo + " " + loserElo;
	            
	            
	            winnerData.addRegularElo(getKitType().getName(), newElos[0]);
                loserData.addRegularElo(getKitType().getName(), newElos[1]);
            }
            
            winnerData.save();
            loserData.save();
            
            if(!kitType.isSumo()) {
//                messageAll(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 53));
//                messageAll("");
	            FancyMessage msg = new FancyMessage(ChatColor.GOLD + "Post-Match Summary ");
//                messageAll("");
	            msg.then(ChatColor.GREEN + winnerName + ChatColor.YELLOW + ", ").tooltip(ChatColor.YELLOW + "Click to view " + ChatColor.GOLD + winnerName + ChatColor.YELLOW + " inventory").command("/viewmatchinv " + winnerName);
//                messageAll("");
	            msg.then(ChatColor.RED + loser.getName()).tooltip(ChatColor.YELLOW + "Click to view " + ChatColor.GOLD + loser.getName() + ChatColor.YELLOW + " inventory").command("/viewmatchinv " + loser.getName());
	
	            for(Player player : getPlayers()) {
	            	msg.send(player);
	            }
	            for(UUID spectator : this.spectators) {
	            	Player spec = Bukkit.getPlayer(spectator);
	            	if(spec != null) {
	            		msg.send(spec);
	            	}
	            }
            }
            
            if(updatedElo != null) {
            	messageAll(updatedElo);
            }
            List<String> players = new ArrayList<>();
            for(UUID spectator : this.spectators) {
            	Player spec = Bukkit.getPlayer(spectator);
            	if(spec != null) {
            		players.add(spec.getName());
            	}
            }
            if(this.spectators.size() > 0) {
            	messageAll(ChatColor.AQUA + "Spectators (" + this.spectators.size() + "): " + ChatColor.WHITE + players.toString().replace("[", "").replace("]", "").replace(", ", ChatColor.WHITE + ", "));
            }
            if (isArcade()) {
                messageAll(CC.GOLD + "Kit: " + CC.DARK_PURPLE + arcadeKit.getName());
            }
            messageAll(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 53));
            PostMatchData data = PostMatchData.fromPlayer(winner);
            data.setTotalHits(getTotalHits().get(winner.getUniqueId()) != null ? getTotalHits().get(winner.getUniqueId()) : 0);
        	data.setOpponent(loser.getUniqueId());
        	data.setSoup(this.kitType.isSoup() && !this.kitType.isSumo());
            this.inventories.put(winner.getUniqueId(), data);
            for(UUID uuid : this.inventories.keySet()) {
            	KitsPlugin.getInstance().getMatchHandler().addInventory(uuid, this.inventories.get(uuid));
            }
            KitsPlugin.getInstance().getMatchHandler().registerRematch(PlayerRematchInvite.createRematchInvite(player1, player2, kitType));
        }
        
    }

    public void spectator(Player player) {
    	getSpectators().add(player.getUniqueId());
    	player.setHealth(20.0D);
    	PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
    }
    
    public void reset(boolean again) {

    	if(!again) {
//    		Iterator<UUID> specs = getSpectators().iterator();
//    		while(specs.hasNext()) {
//    			Player player = Bukkit.getPlayer(specs.);
//    			if(player == null) continue;
//    		}
    		for(UUID uuid : getSpectators()) {
    			Player player = Bukkit.getPlayer(uuid);
    			if(player == null) continue;
                
    			player.closeInventory();
    			KitsPlugin.getInstance().getSpectatorHandler().removeMatch(uuid, true);
                
    		}
    	}
    	for (Player player : getPlayers()) {
			if(player == null) continue;
			Player t = Bukkit.getPlayer(getOpposite(player.getUniqueId()));
			if(t == null) continue;
			player.showPlayer(t);
		}
        for (Player player : getPlayers()) {

            if (player != null) {
            	 Profile profile = Profile.getByPlayer(player);

                player.setAllowFlight(false);
                player.setFlying(false);

                if (!again) {
                    if (player.getOpenInventory().getTopInventory() instanceof CraftingInventory) {
                        player.getOpenInventory().getTopInventory().clear();
                    }
                    player.closeInventory();
                    if(this.kitType.isSumo()) {
                    
                    	KitsPlugin.getInstance().getProfileHandler().respawn(player);
                    } else {
                    	if(profile.isDuelMode()) {
                    		KitsPlugin.getInstance().getProfileHandler().addArenaItems(player);
                    	} else {
                    		KitsPlugin.getInstance().getProfileHandler().addSpawnItems(player);
                    	}
                    }
                } else {
                    setup();
                }
            }
        }

        if (!again) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                Match match = KitsPlugin.getInstance().getMatchHandler().getMatch(other);

                if (match == null) {

                    for (Player member : getPlayers()) {
                        if (member != null) {

                            other.showPlayer(member);
                            if (!other.hasMetadata("invisible")) {
                                
                            	member.showPlayer(other);
                            }
                        }
                    }

                }
            }

            KitsPlugin.getInstance().getMatchHandler().dispose(this);
        }
    }

    @Override
    public int hashCode() {
        return player1.hashCode() ^ player2.hashCode();
    }

    public void quit(Player player) {
        if(!this.contains(player)) return;
    	quitEnded = true;

        finished(Bukkit.getPlayer(getOpposite(player.getUniqueId())));

        PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
        player.teleport(KitsPlugin.getInstance().getProfileHandler().chooseDuelSpawnLocation());
    }

    public void eliminated(Player player) {
    	if(!this.kitType.isSumo()) {
	    	Player t = Bukkit.getPlayer(getOpposite(player.getUniqueId()));
	    	if(t != null || player != null) {
		    	if(!this.isQuitEnded()) {
	    		t.hidePlayer(player);
		    	}
		    	if (player instanceof CraftPlayer) {
		            PacketPlayOutSpawnEntityWeather entityWeather = new PacketPlayOutSpawnEntityWeather(new EntityLightning(((CraftPlayer)player).getHandle().getWorld(), player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), true));
		      
		            KitsPlugin.getInstance().getServer().getOnlinePlayers().stream().filter(p -> this.getSpectators().contains(p.getUniqueId()) || this.contains(p)).forEach(p -> {
		
		                if(p instanceof CraftPlayer) {
		                    CraftPlayer otherCraftPlayer = (CraftPlayer) p;
		                    otherCraftPlayer.getHandle().playerConnection.sendPacket(entityWeather);
		
		                }
		            });
		    	}
	    	}
    	}
    	Player winner = Bukkit.getPlayer(getOpposite(player.getUniqueId()));
    	PostMatchData data = PostMatchData.fromPlayer(player);
    	data.setHealth(0);
    	data.setTotalHits(getTotalHits().get(player.getUniqueId()) != null ? getTotalHits().get(player.getUniqueId()) : 0);
    	data.setOpponent(winner.getUniqueId());
    	data.setSoup(this.kitType.isSoup() && !this.kitType.isSumo());
    	this.inventories.put(player.getUniqueId(), data);
    	finished(winner);
        
    }

    public UUID getOpposite(UUID uuid) {
        if (uuid.equals(player1)) {
            return player2;
        }
        return player1;
    }

    public boolean contains(Player player) {
    	return player.getUniqueId().equals(player1) || player.getUniqueId().equals(player2);
    }

    public Player[] getPlayers() {
        return new Player[]{Bukkit.getPlayer(player1), Bukkit.getPlayer(player2)};
    }

    public void messageAll(String message) {
        for (Player player : getPlayers()) {
        	if(player != null) {
        		player.sendMessage(message);
        	}
        }
        for(UUID uuid : getSpectators()) {
        	Player spec = Bukkit.getPlayer(uuid);
        	if(spec != null) {
        		spec.sendMessage(message);
        	} 
        }
    }

    public void messageAll(BaseComponent... component) {
        for (Player player : getPlayers()) {
            player.spigot().sendMessage(component);
        }
        for(UUID uuid : getSpectators()) {
        	Player spec = Bukkit.getPlayer(uuid);
        	if(spec != null) {
        		spec.spigot().sendMessage(component);
        	} 
        }
    }
}
