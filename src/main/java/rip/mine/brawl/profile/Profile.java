package rip.mine.brawl.profile;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.TitleType;
import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import org.github.paperspigot.Title;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.games.Game;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.stats.KitStatistics;
import rip.mine.brawl.leaderboards.StatSlot;
import rip.mine.brawl.leaderboards.Stats;
import rip.mine.brawl.leaderboards.npc.NPCHandler;
import rip.mine.brawl.match.loadouts.MatchLoadout;
import rip.mine.brawl.profile.achievement.ProfileAchievement;
import rip.mine.brawl.profile.achievement.ProfileAchievementType;
import rip.mine.brawl.scoreboard.ScoreboardPreset;
import rip.mine.brawl.teams.type.PlayerTeam;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.Style;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.util.CC;
import rip.mine.pivot.util.PlayerUtil;

import java.time.Duration;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;

import static com.mongodb.client.model.Filters.eq;

@Data
@RequiredArgsConstructor
public class Profile {

    @Getter private static Brawl plugin = Brawl.getInstance();
    @Getter private static MongoCollection<Document> collection = plugin.getKitsDatabase().getProfiles();
    @Getter private static Map<UUID, Profile> profiles = new HashMap<>();

    private UUID uuid;
    public static final double MIN_PERCENT_FOR_ASSIST = 50.25;
    private List<ProfileAchievement> achievements;
    private List<Game> games;
    @Setter private String name;
    @Setter private long playTime;
    @Setter private PlayerTeam faction;
    @Setter private ProfileChatType chatType;
    @Setter private long queueTime;
    @Setter private int eloRange;
    @Setter private ScoreboardPreset preset;
    @Setter private int cps;
    @Setter private int eloMaxRange;
    @Setter private int eloMinRange;
    
    
    @Setter private long delay;
    @Setter private boolean spectatorMessage;

    private boolean spawnProt;

    private Stats stats;

    private Kit lastKit;
    private Kit selectedKit;

    private Map<String, Long> kitRentals = new HashMap<>();
    
    private Map<String, Integer> eventWins = new HashMap<>();
    
    private Map<String, Integer> regularElo = new HashMap<>();
    
    private Integer globalElo;

    private int bounty;
    private double coins = 0;
    private BukkitTask eloTask;
    
    private long combatTaggedTil;
    private BukkitRunnable tpTask;
 
    private boolean build;

    private boolean duelMode;
    private boolean customInv;
    
    private boolean allowSpectators;
    private boolean spectatorPlayersHidden;
    private boolean timerOnScoreboard;
    private boolean deathMessages;
    private boolean customTab;

    private boolean toggleLightning;
    private boolean toggleDuels;

    private Map<UUID, Double> damageReceived = new HashMap<>();
    private boolean lastTickHad;
    private boolean lobbyPlayerHidden;
    private String lastLoadout;

    public Profile(UUID uuid) {
        this.uuid = uuid;
        this.achievements = new ArrayList<>();
        this.games = new ArrayList<>();
        this.chatType = ProfileChatType.PUBLIC;
        this.stats = new Stats();
        this.preset = ScoreboardPreset.ORIGINAL;
        this.regularElo = new HashMap<>();
        this.eventWins = new HashMap<>();
        this.playTime = -1;
        this.spectatorMessage = true;
        this.allowSpectators = true;
        this.toggleLightning = true;
        this.lobbyPlayerHidden = true;
        this.deathMessages = true;
        this.timerOnScoreboard = true;
        this.cps = 0;
        this.spectatorPlayersHidden = false;
        this.toggleDuels = true;
        this.eloTask = null;
        this.delay = 0;
        this.eloRange = 0;
        this.globalElo = 1000;
        this.queueTime = 0L;
        for (PlayerTeam playerTeam : PlayerTeam.getPlayerFactions()) {
            if (playerTeam.getAllPlayerUuids().contains(uuid)) {
                this.faction = playerTeam;
            }
        }

        load();

        profiles.put(uuid, this);
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }
    
    public ProfileAchievement getAchievementByType(ProfileAchievementType type) {
        for (ProfileAchievement achievement : this.achievements) {
            if (achievement.getType() == type) {
                return achievement;
            }
        }

        return null;
    }
    
    public boolean ownsGame(Game game) {

        return getPlayer().hasPermission("games." + game.getName().replace(" ", "").toLowerCase()) ||
                (games.contains(game));
    }
    
    public List<Game> ownedGames() {
    	List<Game> games2 = new ArrayList<>();
    	for(Game game : games) {
    		if(ownsGame(game)) {
    			games2.add(game);
    		}
    	}
        return games2;
    }
    
    public List<String> applyAssists(Player killer, double finalTokens) {
        List<String> assisters = new ArrayList<>();
        for (UUID uuid : damageReceived.keySet()) {
            Player damager = Bukkit.getPlayer(uuid);

            if (damager != null && damager != killer) {
                double pct = getPctDamaged(damager);
                if (pct >= MIN_PERCENT_FOR_ASSIST) {
                    double tokens = pct * finalTokens;
                    String tok = Style.DOUBLE_FORMAT.format(tokens);
                    String percent = Style.DOUBLE_FORMAT.format(pct * 100D);
                    Profile profile = Profile.getByUuid(damager.getUniqueId());
                    PlayerData playerData = PlayerData.getByUuid(damager.getUniqueId());
                    assisters.add(damager.getName());
//                    playerData.setCoins(playerData.getCoins() + 1);

                    //                    damager.sendMessage(ChatColor.YELLOW + "You received " + ChatColor.AQUA + tok + " credits " + ChatColor.YELLOW + "and " + ChatColor.AQUA + "1 coin " + ChatColor.YELLOW +
//                            "for dealing " + ChatColor.AQUA + ChatColor.BOLD + percent + "%" + ChatColor.YELLOW + " of the damage to " + ChatColor.GOLD + getPlayer().getDisplayName() + ChatColor.YELLOW + ".");

                    damager.sendMessage(CC.B_GREEN + "ASSIST! " + CC.GRAY + percent + "% on " + getPlayer().getDisplayName() + CC.AQUA + " +1C" + ' ' + CC.GOLD + '+' + tok + 'g');
                    if (PlayerUtil.getVersion(killer) == 47) {
                        killer.sendTitle(String.valueOf(Title.DEFAULT_FADE_IN), CC_SOUP.translate("&a&lYou got an assist"));
                    } else {
                        LunarClientAPI.getInstance().sendTitle(killer, TitleType.TITLE, CC_SOUP.translate("&a&lYou got an assist"), Duration.ofMillis(5000));
                        LunarClientAPI.getInstance().sendTitle(killer, TitleType.SUBTITLE, CC_SOUP.translate(killer.getDisplayName() + "&7&o has assisted you on " + getPlayer().getDisplayName()), Duration.ofMillis(6000));
                    }

                    profile.setCoins(profile.getCoins() + finalTokens);
                }
            }
        }

        return assisters;
    }

    public void selectLoadout(MatchLoadout ml) {
        lastLoadout = (ml.isCustom() ? "custom_" : "default_") + ml.getName();
    }


    public boolean hasCombatLogged() {
        return combatTaggedTil > System.currentTimeMillis() && !isSpawnProt();
    }

    public void damagedBy(Player damager, double damage) {
        UUID uuid;
        if (damager == null) {
            uuid = new UUID(420, 420);
        } else {
            uuid = damager.getUniqueId();
        }

        damageReceived.putIfAbsent(uuid, 0D);
        damageReceived.put(uuid, damageReceived.get(uuid) + damage);
        combatTaggedTil = System.currentTimeMillis() + (1000 * 15);
    }

    public double getPctDamaged(Player damager) {
        double total = damageReceived.values().stream().flatMapToDouble(DoubleStream::of).sum();
        double dealt = damageReceived.get(damager.getUniqueId());

        return total == 0 ? 0 : dealt / total;
    }

    public boolean isInMatch() {
        return Brawl.getInstance().getMatchHandler().isInMatch(getPlayer());
    }


    public Kit[] getOwned() {
        return Brawl.getInstance().getKitHandler().getKits().stream().filter(
                this::ownsKit
        ).collect(Collectors.toList()).toArray(new Kit[]{});
    }

    public boolean ownsKit(Kit kit) {
        return kit.isFree() ||
                getPlayer().hasPermission("kit." + kit.getName().toLowerCase());
    }
    
    public void addRegularElo(String matchName, int elo) {
        this.regularElo.put(matchName, elo);
    }
    
    
    public void setEventWins(String eventName, int wins) {
        this.eventWins.put(eventName, wins);
    }
    
    public void addEventWins(String eventName, int wins) {
        this.eventWins.put(eventName, (this.eventWins.get(eventName) == null ? 0 : this.eventWins.get(eventName)) + wins);
    }
    
    
    public void addAchievement(ProfileAchievement achievement) {
        this.achievements.add(achievement);
    }
    
    public void updateVisuals() {

    	/*
    	 * Add stuff in the future if you want something to update.
    	 */
    	
    }

    public boolean isWarping() {
        return tpTask != null;
    }

    public void cancelWarp() {
        getPlayer().sendMessage(ChatColor.RED + "Your previous teleportation warmup has been cancelled.");
        tpTask.cancel();
        tpTask = null;
    }
    

    public void save() {
        Document document = new Document();
        
        document.put("uuid", uuid.toString());

        if (this.name != null) {
            document.put("recentName", this.name);
            document.put("recentNameLowercase", this.name.toLowerCase());
        }
        
//        BasicDBList regularDocument = new BasicDBList();
//
//        for(Map.Entry<String, Integer> entry : this.regularElo.entrySet()) {
//
//        	BasicDBObject duelDocument = new BasicDBObject();
//
//            duelDocument.append("name", entry.getKey());
//            duelDocument.append("elo", entry.getValue());
//
//            regularDocument.add(duelDocument);
//
//        }
//        document.put("regular_elo", regularDocument);
        
//        BasicDBList premiumDocument = new BasicDBList();
//
//        for(Map.Entry<String, Integer> entry : this.premiumElo.entrySet()) {
//
//        	BasicDBObject duelDocument = new BasicDBObject();
//
//            duelDocument.append("name", entry.getKey());
//            duelDocument.append("elo", entry.getValue());
//
//            premiumDocument.add(duelDocument);
//
//        }
//        document.put("premium_elo", premiumDocument);
        
//        BasicDBList eventsDocument = new BasicDBList();
//
//        for(Map.Entry<String, Integer> entry : this.eventWins.entrySet()) {
//
//        	BasicDBObject eventDocument = new BasicDBObject();
//
//            eventDocument.append("name", entry.getKey());
//            eventDocument.append("wins", entry.getValue());
//
//            eventsDocument.add(eventDocument);
//
//        }
//        document.put("events", eventsDocument);
//        
//        
//    //    BasicDBList statsDocument = new BasicDBList();
        
        for(Map.Entry<String, Integer> entry : this.regularElo.entrySet()) {
        	document.put("elo_" + entry.getKey(), entry.getValue());
        }
        for(Map.Entry<String, Integer> entry : this.eventWins.entrySet()) {
        	document.put("event_" + entry.getKey(), entry.getValue());
        }
        
        for(Entry<StatSlot, Double> entry : this.stats.getStatSlots().entrySet()) {
        	document.put("stat_" + entry.getKey().getDbKey(), entry.getValue());
        }
        
        /*
        for(Entry<StatSlot, Double> entry : this.stats.getStatSlots().entrySet()) {

        	BasicDBObject statDocument = new BasicDBObject();

            statDocument.append("name", entry.getKey().getFriendlyName());
            statDocument.append("double", entry.getValue());

            statsDocument.add(statDocument);

        }*/
        
        
  //      document.put("stats", statsDocument);
        
        Document kitStatistics = new Document();
        for (Map.Entry<String, KitStatistics> entry : stats.getKitStatistics().entrySet()) {
            kitStatistics.put(entry.getKey(), entry.getValue().toJSON());
        }
        
        document.put("kit_stats", kitStatistics);
        document.put("deathMessages", this.deathMessages);
        document.put("timerOnScoreboard", this.timerOnScoreboard);
        document.put("customTab", this.customTab);

        BasicDBList achievementsDocument = new BasicDBList();

        for(ProfileAchievement entry : this.achievements) {

        	BasicDBObject achievementDocument = new BasicDBObject();

        	achievementDocument.append("name", entry.getType().getName());
        	achievementDocument.append("createdAt", entry.getCreatedAt());
        	achievementDocument.append("type", entry.getType().name());
        	achievementDocument.append("icon", entry.getType().getIcon());
        	
            achievementsDocument.add(achievementDocument);

        }
        
        document.put("achievements", achievementsDocument);

        
        Document factionDocument = new Document();

        if (this.faction != null) {
            factionDocument.put("uuid", this.faction.getUuid().toString());
            factionDocument.put("name", this.faction.getName());
            factionDocument.put("name_lower", this.faction.getName().toLowerCase());
        }


        
        if (!factionDocument.isEmpty()) {
            document.put("faction", factionDocument);
        }
        

        if (this.playTime != -1) {
            document.put("playTime", this.playTime);
        }
       
        
        JsonArray gameArray = new JsonArray();

        for (Game game : this.games) {
            JsonObject jsonObject = new JsonObject();
            
            jsonObject.addProperty("name", game.getName());
            gameArray.add(jsonObject);
        }
        if (gameArray.size() > 0) {
            document.put("games", gameArray.toString());
        }
        
        document.put("balance", coins);
        document.put("globalElo", globalElo);
        document.put("bounty", this.bounty);

        if(this.selectedKit != null) {
        	document.put("selectedKit", selectedKit.getName());
        }
        
        if(this.lastKit != null) {
        	document.put("lastKit", lastKit.getName());
        }

        collection.replaceOne(eq("uuid", this.uuid.toString()), document, new UpdateOptions().upsert(true));

    }
    private void load() {
        Document document = (Document) collection.find(eq("uuid", uuid.toString())).first();
        
        if (document != null) {
            if (document.containsKey("bounty")) {
                this.bounty = document.getInteger("bounty");
            }

        	if(document.containsKey("lastKit")) {
        		this.lastKit = plugin.getKitHandler().getKitByName(document.getString("lastKit"));
        	}
        	
        	if(document.containsKey("selectedKit")) {
        		this.selectedKit = plugin.getKitHandler().getKitByName(document.getString("selectedKit"));
        	}

            if (document.containsKey("customTab")) {
                this.customTab = document.getBoolean("customTab");
            }

            if (document.containsKey("deathMessages")) {
                this.deathMessages = document.getBoolean("deathMessages");
            }

            if (document.containsKey("timerOnScoreboard")) {
                this.timerOnScoreboard = document.getBoolean("timerOnScoreboard");
            }

        	if (document.containsKey("achievements")) {
        		if (document.get("achievements") instanceof String) {
        			JsonArray achievementArray = new JsonParser().parse(document.getString("achievements")).getAsJsonArray();
        			
        			for (JsonElement jsonElement : achievementArray) {
        				JsonObject jsonObject = jsonElement.getAsJsonObject();

        				try {
        					this.achievements.add(new ProfileAchievement(jsonObject.get("createdAt").getAsLong(), ProfileAchievementType.valueOf(jsonObject.get("type").getAsString())));
        				} catch (Exception ignored) {}
        			}
        		}
        	}


        	for(StatSlot entry : StatSlot.values()) {
        		if(document.containsKey("stat_" + entry.getDbKey())) {
        			this.getStats().getStatSlots().put(entry, document.getDouble("stat_" + entry.getDbKey()));
        		}
        	}
//            if(document.containsKey("stats")) {
//            	for(Object object : (ArrayList<?>)document.get("stats")) {
//            		Document statDocument = (Document)object;
//            		this.getStats().getStatSlots().put(StatSlot.parse(statDocument.getString("name")), statDocument.getDouble("double"));
//
//            	}
//            }

            if(document.containsKey("kit_stats")) {
            	Document kitStats = (Document) document.get("kit_stats");
                Map<String, KitStatistics> data = new HashMap<>();

                for (Kit kit : plugin.getKitHandler().getKits()) {
                    KitStatistics ks = new KitStatistics();

                    if (kit!= null && kitStats.containsKey(kit.getName())) {
                        ks.fromJSON((Document)kitStats.get(kit.getName()));
                    }
                    data.put(kit.getName(), ks);
                }
                stats.setKitStatistics(data);
            }
            
            if(document.containsKey("achievements")) {
            	for(Object object : (ArrayList<?>)document.get("achievements")) {
            		Document achievementDocument = (Document)object;
            		this.achievements.add(new ProfileAchievement(achievementDocument.getLong("createdAt"), ProfileAchievementType.valueOf(achievementDocument.getString("type"))));
            	}
            }
        	for(StatSlot entry : StatSlot.values()) {
        		if(document.containsKey("stat_" + entry.getDbKey())) {
        			this.getStats().getStatSlots().put(entry, document.getDouble("stat_" + entry.getDbKey()));
        		}
        	}
            for(MatchLoadout kit : plugin.getMatchHandler().getMatchLoadouts()) {
            	if(kit.getName() == null) continue;
            	if(document.containsKey("elo_" + kit.getName())) {
            		this.addRegularElo(kit.getName(), document.getInteger("elo_" + kit.getName()));
            	}
            }
            for(Game game : plugin.getGameHandler().getGames()) {
            	if(document.containsKey("event_" + game.getName())) {
            		this.addEventWins(game.getName(), document.getInteger("event_" + game.getName()));
            	}
            }
////        for(Map.Entry<String, Integer> entry : this.eventWins.entrySet()) {
////        	document.put("event_" + entry.getKey(), entry.getValue());
////        }
//            if(document.containsKey("regular_elo")) {
//            	for(Object object : (ArrayList<?>)document.get("regular_elo")) {
//            		Document eloDocument = (Document)object;
//            		this.addRegularElo(eloDocument.getString("name"), eloDocument.getInteger("elo"));
//            	}
//            }
//            
//            if(document.containsKey("premium_elo")) {
//            	for(Object object : (ArrayList<?>)document.get("premium_elo")) {
//            		Document eloDocument = (Document)object;
//            		this.addPremiumElo(eloDocument.getString("name"), eloDocument.getInteger("elo"));
//            	}
//            }
//            
//            if(document.containsKey("events")) {
//            	for(Object object : (ArrayList<?>)document.get("events")) {
//            		Document eloDocument = (Document)object;
//            		this.addEventWins(eloDocument.getString("name"), eloDocument.getInteger("wins"));
//            	}
//            }
//
            
        	if (document.containsKey("games")) {
        		if (document.get("games") instanceof String) {
        			JsonArray gameArray = new JsonParser().parse(document.getString("games")).getAsJsonArray();
        			
        			for (JsonElement jsonElement : gameArray) {
        				JsonObject jsonObject = jsonElement.getAsJsonObject();

        				try {
        					this.games.add(Brawl.getInstance().getGameHandler().getGameByName(jsonObject.get("name").getAsString()));
        				} catch (Exception ignored) {}
        			}
        		}
        	}
	        	
            if (document.containsKey("recentName")) {
            	this.name = document.getString("recentName");
            }
            
            if(document.containsKey("globalElo")) {
            	this.globalElo = document.getInteger("globalElo");
            }
	            
            if(document.containsKey("balance")) {
            	this.coins = document.getDouble("balance");
            }
            if(document.containsKey("playTime")) {
            	this.playTime = document.getLong("playTime");
            }

        	
            

        }
    }

    public String getLeaderboardPrefix(String prefix, String suffix) {
        NPCHandler npc = Brawl.getInstance().getNpcHandler();

        if(npc.getFirstKills() != null && npc.getFirstKills().equals(this.uuid)) {
            return CC_SOUP.translate(prefix + "&7[&6#1&7]" + suffix);
        }

        if(npc.getSecondKills() != null && npc.getSecondKills().equals(this.uuid)) {
            return CC_SOUP.translate(prefix + "&7[&e#2&7]" + suffix);
        }

        if(npc.getThirdKills() != null && npc.getThirdKills().equals(this.uuid)) {
            return CC_SOUP.translate(prefix + "&7[&c#3&7]" + suffix);
        }

        return "";
    }

    public static Profile getByName(String name) {
        for (Profile profile : profiles.values()) {
            if (profile.getName() != null && profile.getName().equals(name)) {
                return profile;
            }
        }

        Document document = (Document) collection.find(eq("recentNameLowercase", name.toLowerCase())).first();

        if (document != null) {
            return new Profile(UUID.fromString(document.getString("uuid")));
        }

        return null;
    }

    public static Profile getByUuid(UUID uuid) {
        Profile profile = profiles.get(uuid);

        if (profile == null) {
            profile = new Profile(uuid);
        }

        return profile;
    }

    public static Profile getByPlayer(Player player) {
        Profile profile = profiles.get(player.getUniqueId());

        if (profile == null) {
            profile = new Profile(player.getUniqueId());
        }

        return profile;
    }

    public static Map<UUID, Profile> getProfilesMap() {
        return profiles;
    }

    public static Collection<Profile> getProfiles() {
        return profiles.values();
    }

}