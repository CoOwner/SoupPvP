package net.orbitgames.brawl.teams.type;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import net.orbitgames.brawl.profile.Profile;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import net.orbitgames.brawl.teams.Team;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;

@Getter
@Setter
public class PlayerTeam extends Team {

    private UUID leader;
    private Set<UUID> officers, members;
    private Map<UUID, UUID> invitedPlayers;

    public PlayerTeam(String name, UUID leader, UUID uuid) {
        super(name, uuid);

        this.leader = leader;

        officers = new HashSet<>();
        members = new HashSet<>();
        invitedPlayers = new HashMap<>();
    }

    public List<UUID> getAllPlayerUuids() {
        List<UUID> toReturn = new ArrayList<>();

        toReturn.add(leader);
        toReturn.addAll(officers);
        toReturn.addAll(members);

        return toReturn;
    }

    public void sendMessage(String message) {
        for (Player player : getOnlinePlayers()) {
            player.sendMessage(message);
        }
    }
    
	public void sendTeamInfo(Player sender) {
		sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 50));
		sender.sendMessage(ChatColor.GOLD + this.getName() + ChatColor.GRAY + " [" + this.getOnlinePlayers().size() + "/" + this.getAllPlayerUuids().size() + "]");
		
		SimpleOfflinePlayer leaderPlayer = SimpleOfflinePlayer.getByUuid(leader);
		sender.sendMessage(ChatColor.YELLOW + "Leader: " + ( (leaderPlayer == null || Bukkit.getPlayer(leader).hasMetadata("invisble")) ? ChatColor.GRAY : ChatColor.GREEN) + leaderPlayer.getName() + ChatColor.GRAY + "[" + leaderPlayer.getKills() + "]");
		
        boolean first = true;
        boolean first2 = true;
        
        StringBuilder members = new StringBuilder(ChatColor.YELLOW + "Members: ");
        StringBuilder captains = new StringBuilder(ChatColor.YELLOW + "Captains: ");
        
        int captainAmount = 0;
        int memberAmount = 0;
        
        for(UUID online : this.getAllPlayerUuids()) {
        	SimpleOfflinePlayer player = SimpleOfflinePlayer.getByUuid(online);
        	
        	Player player2 = Bukkit.getPlayer(online);
        	
        	if(player2 != null) {
	        	StringBuilder toAdd = members;
	        	
	        	if(this.leader.equals(online)) {
	        		continue;
	        	}
	        	
	        	if(this.officers.contains(online)) {
	        		toAdd = captains;
	        		if(!first2) {
	        			toAdd.append(ChatColor.GRAY + ", ");
	        		}
	        		captainAmount++;
	        		toAdd.append((player2.hasMetadata("invisible") ? ChatColor.GRAY : ChatColor.GREEN) + player2.getName() + ChatColor.GRAY + "[" + player.getKills() + "]");
	        		first2 = false;
	        	} else {
	        		if(!first2) {
	        			toAdd.append(ChatColor.GRAY + ", ");
	        		}
	        		memberAmount++;
	        		toAdd.append((player2.hasMetadata("invisible") ? ChatColor.GRAY : ChatColor.GREEN) + player2.getName() + ChatColor.GRAY + "[" + player.getKills() + "]");
	        		first2 = false;
	        	}
	        	
        	} else {
        		
        		StringBuilder toAdd = members;
	        	
	        	if(this.leader.equals(online)) {
	        		continue;
	        	}
	        	
	        	if(this.officers.contains(online)) {
	        		toAdd = captains;
	        		if(!first2) {
	        			toAdd.append(ChatColor.GRAY + ", ");
	        		}
	        		captainAmount++;
	        		toAdd.append(ChatColor.GRAY + player.getName() + ChatColor.GRAY + "[" + player.getKills() + "]");
	        		first2 = false;
	        	} else {
	        		if(!first2) {
	        			toAdd.append(ChatColor.GRAY + ", ");
	        		}
	        		memberAmount++;
	        		toAdd.append(ChatColor.GRAY + player.getName() + ChatColor.GRAY + "[" + player.getKills() + "]");
	        		first2 = false;
	        	}
	        	
        	}
        }
        if (captainAmount > 0) {
            sender.sendMessage(captains.toString());
        }
        if (memberAmount > 0) {
            sender.sendMessage(members.toString());
        }
        if(this.getAnnouncement() != null) {
        	sender.sendMessage(ChatColor.YELLOW + "Announcement: " + ChatColor.GOLD + this.getAnnouncement());
        }
		sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 50));
	}

    public Set<Player> getOnlinePlayers() {
        Set<Player> toReturn = new HashSet<>();
        for (UUID uuid : getAllPlayerUuids()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                toReturn.add(player);
            }
        }
        return toReturn;
    }

    public static PlayerTeam getByPlayer(Player player) {
        Profile profile = Profile.getByPlayer(player);
        return profile.getFaction();
    }

    public static PlayerTeam getByPlayerName(String name) {
        for (Team team : getFactions()) {
            if (team instanceof PlayerTeam) {
                PlayerTeam playerTeam = (PlayerTeam) team;

                for (UUID uuid : playerTeam.getAllPlayerUuids()) {
                    SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByUuid(uuid);

                    if (offlinePlayer != null) {
                        if (offlinePlayer.getName().equalsIgnoreCase(name)) {
                            return playerTeam;
                        }
                    }
                }
            }
        }

        return null;
    }

    public static Team getAnyByString(String factionName) {
        Team team = getByName(factionName);

        if (team == null) {
            team = PlayerTeam.getByPlayerName(factionName);

            if (team == null) {
                return null;
            }
        }

        return team;
    }

    public static Set<PlayerTeam> getPlayerFactions() {
        Set<PlayerTeam> toReturn = new HashSet<>();

        for (Team team : getFactions()) {
            if (team instanceof PlayerTeam) {
                toReturn.add((PlayerTeam) team);
            }
        }

        return toReturn;
    }


}
