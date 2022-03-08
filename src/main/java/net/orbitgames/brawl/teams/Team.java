package net.orbitgames.brawl.teams;

import com.mongodb.Block;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.teams.type.PlayerTeam;
import net.orbitgames.brawl.util.ListUtils;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import lombok.Getter;
import lombok.Setter;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

import static com.mongodb.client.model.Filters.eq;

@Getter
public class Team {

    private static Set<Team> teams = new HashSet<>();
    private static Brawl plugin = Brawl.getInstance();
    
    @Setter private String name, home, announcement;
    private UUID uuid;

    public Team(String name, UUID uuid) {
        this.name = name;
        this.uuid = uuid;

        if (uuid == null) {
            this.uuid = UUID.randomUUID();
        }

        teams.add(this);
    }


    public static Team getByName(String name) {
        for (Team team : getFactions()) {
            if (team.getName().replace(" ", "").equalsIgnoreCase(name.replace(" ", ""))) {
                return team;
            }
        }

        return null;
    }

    public static Team getByUuid(UUID uuid) {
        for (Team team : getFactions()) {
            if (team.getUuid().equals(uuid)) {
                return team;
            }
        }

        return null;
    }


    public static Set<Team> getAllByString(String string) {
        Set<Team> toReturn = new HashSet<>();

        for (Team team : teams) {
            if (!(toReturn.contains(team))) {
                if (team.getName().replace(" ", "").equalsIgnoreCase(string)) {
                    toReturn.add(team);
                }

                if (team instanceof PlayerTeam) {
                    PlayerTeam playerTeam = (PlayerTeam) team;

                    for (UUID uuid : playerTeam.getAllPlayerUuids()) {
                        SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByUuid(uuid);

                        if (offlinePlayer != null && offlinePlayer.getName().equalsIgnoreCase(string)) {
                            toReturn.add(team);
                        }
                    }
                }

            }
        }

        return toReturn;
    }


    public static void load() {
        MongoCollection pCollection = plugin.getKitsDatabase().getDatabase().getCollection("playerFactions");

 
        pCollection.find().forEach(new Block() {
           @Override
           public void apply(Object obj) {
               Document dbo = (Document) obj;

               UUID uuid = UUID.fromString(dbo.getString("uuid"));
               UUID leader = UUID.fromString(dbo.getString("leader"));
               String name = dbo.getString("name");

               String announcement = null;

               Set<UUID> officers = new HashSet<>();
               Set<UUID> members = new HashSet<>();
               Map<UUID, UUID> invitedPlayers = new HashMap<>();


               if (dbo.containsKey("announcement")) {
                   announcement = dbo.getString("announcement");
               }

               Document invitedPlayerMap = (Document) dbo.get("invitedPlayers");

               for (String key : invitedPlayerMap.keySet()) {
                   UUID invitedPlayer = UUID.fromString(key);
                   UUID invitedBy = (UUID) invitedPlayerMap.get(key);
                   invitedPlayers.put(invitedPlayer, invitedBy);
               }

               List<String> membersList = (List<String>) dbo.get("members");

               for (String member : membersList) {
                   if (member.length() == uuid.toString().length()) {
                       members.add(UUID.fromString(member));
                   }
               }

               List<String> officerList = (List<String>) dbo.get("officers");

               for (String officer : officerList) {
                   if (officer.length() == uuid.toString().length()) {
                       officers.add(UUID.fromString(officer));
                   }
               }

               final PlayerTeam playerTeam = new PlayerTeam(name, leader, uuid);
               playerTeam.setOfficers(officers);
               playerTeam.setMembers(members);
               playerTeam.setInvitedPlayers(invitedPlayers);
               playerTeam.setAnnouncement(announcement);

             
           }
        });

        for (Player player : Bukkit.getOnlinePlayers()) {
            Profile profile = Profile.getByPlayer(player);

            PlayerTeam playerTeam = PlayerTeam.getByPlayerName(player.getName());

            if (profile.getFaction() == null && playerTeam != null) {
                profile.setFaction(playerTeam);
            }
        }
    }

    public static void save() {
        if (!(getFactions().isEmpty())) {
            System.out.println("Preparing to save " + getFactions().size() + " teams.");
            MongoCollection pCollection = plugin.getKitsDatabase().getDatabase().getCollection("playerFactions");

            for (Team team : getFactions()) {
                if (team instanceof PlayerTeam) {
                    PlayerTeam playerTeam = (PlayerTeam) team;

                    Document dbo = new Document();
                    dbo.put("uuid", playerTeam.getUuid().toString());
                    dbo.put("leader", playerTeam.getLeader().toString());
                    dbo.put("name", playerTeam.getName());
                    dbo.put("name_lower", playerTeam.getName().toLowerCase());
                   
                    if (playerTeam.getAnnouncement() != null) {
                        dbo.put("announcement", playerTeam.getAnnouncement());
                    }

                    Document invitedPlayers = new Document();

                    List<String> officers = new ArrayList<>(ListUtils.getConvertedUuidSet(playerTeam.getOfficers()));
                    List<String> members = new ArrayList<>(ListUtils.getConvertedUuidSet(playerTeam.getMembers()));

                    for (UUID invitedPlayer : playerTeam.getInvitedPlayers().keySet()) {
                        invitedPlayers.put(invitedPlayer.toString(), playerTeam.getInvitedPlayers().get(invitedPlayer));
                    }

                    dbo.put("officers", officers);
                    dbo.put("members", members);
                    dbo.put("invitedPlayers", invitedPlayers);

                    pCollection.replaceOne(eq("uuid", playerTeam.getUuid().toString()), dbo, new UpdateOptions().upsert(true));
                }
            }
        }
    }

    public static Set<Team> getFactions() {
        return teams;
    }

}