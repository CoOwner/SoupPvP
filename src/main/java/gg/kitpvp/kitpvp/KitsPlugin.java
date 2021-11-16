package gg.kitpvp.kitpvp;

import gg.kitpvp.kitpvp.arena.ArenaHandler;
import gg.kitpvp.kitpvp.command.params.*;
import gg.kitpvp.kitpvp.command.params.UsernameParameterType.Username;
import gg.kitpvp.kitpvp.database.FlatFileJsonDataHandler;
import gg.kitpvp.kitpvp.database.KitsDatabase;
import gg.kitpvp.kitpvp.deathmessage.DeathMessageHandler;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.games.GameHandler;
import gg.kitpvp.kitpvp.games.maps.GameMapHandler;
import gg.kitpvp.kitpvp.killstreak.KillStreakManager;
import gg.kitpvp.kitpvp.kit.Kit;
import gg.kitpvp.kitpvp.kit.KitHandler;
import gg.kitpvp.kitpvp.koth.Koth;
import gg.kitpvp.kitpvp.koth.KothRunnable;
import gg.kitpvp.kitpvp.leaderboards.LeaderboardManager;
import gg.kitpvp.kitpvp.leaderboards.Leaderboards;
import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import gg.kitpvp.kitpvp.leaderboards.npc.NPCHandler;
import gg.kitpvp.kitpvp.match.MatchHandler;
import gg.kitpvp.kitpvp.nametags.KitPvPNametagProvider;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.ProfileHandler;
import gg.kitpvp.kitpvp.region.RegionHandler;
import gg.kitpvp.kitpvp.region.Tag;
import gg.kitpvp.kitpvp.scoreboard.KitPvPScoreboardConfiguration;
import gg.kitpvp.kitpvp.scoreboard.ScoreboardAnimation;
import gg.kitpvp.kitpvp.spectator.SpectatorHandler;
import gg.kitpvp.kitpvp.tab.TabProvider;
import gg.kitpvp.kitpvp.teams.Team;
import gg.kitpvp.kitpvp.timers.Timer;
import gg.kitpvp.kitpvp.timers.TimerManager;
import gg.kitpvp.kitpvp.util.EntityHider;
import gg.kitpvp.kitpvp.util.EntityHider.Policy;
import gg.kitpvp.kitpvp.util.SimpleOfflinePlayer;
import gg.kitpvp.kitpvp.warps.Warp;
import gg.kitpvp.kitpvp.warps.WarpHandler;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import rip.mine.spartan.command.FrozenCommandHandler;
import rip.mine.spartan.nametag.FrozenNametagHandler;
import rip.mine.spartan.scoreboard.FrozenScoreboardHandler;
import rip.mine.spartan.tab.FrozenTabHandler;
import rip.mine.spartan.util.ClassUtils;
import rip.mine.spartan.util.TimeUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class KitsPlugin extends JavaPlugin {

    @Getter private static KitsPlugin instance;

    @Getter public static String verticalLine;

    @Getter private static FlatFileJsonDataHandler jsonData = new FlatFileJsonDataHandler();
    
    @Getter private KitHandler kitHandler;
    @Getter private RegionHandler regionHandler;
    @Getter private MatchHandler matchHandler;
    @Getter private GameHandler gameHandler;
    @Getter private KitsDatabase kitsDatabase;
    @Getter private ProfileHandler profileHandler;
    @Getter private ArenaHandler arenaHandler;
    @Setter @Getter private Koth activeKoth;
    @Getter private GameMapHandler mapHandler;
    @Getter private SpectatorHandler spectatorHandler;
    @Getter private WarpHandler warpHandler;
    @Getter private EntityHider entityHider;
    @Getter private ScoreboardAnimation scoreboardAnimation;
    @Getter private KillStreakManager killStreakManager;
    @Getter private NPCHandler npcHandler;

    @Override
    public void onEnable() {
        instance = this;

        SimpleOfflinePlayer.load(this);

        verticalLine = "\u2758";
        
        this.activeKoth = null;
        this.entityHider = new EntityHider(this, Policy.BLACKLIST);
        profileHandler = new ProfileHandler(this);
        this.npcHandler = new NPCHandler(this);
        spectatorHandler = new SpectatorHandler(this);
        this.arenaHandler = new ArenaHandler(this);

        gameHandler = new GameHandler();
        kitHandler = new KitHandler();
        this.killStreakManager = new KillStreakManager(this);
        this.warpHandler = new WarpHandler(this);
        regionHandler = new RegionHandler();
        matchHandler = new MatchHandler();

        this.scoreboardAnimation = new ScoreboardAnimation(this, 5L);

        FrozenScoreboardHandler.setConfiguration(KitPvPScoreboardConfiguration.create(this));
        new KothRunnable(this);

        
		Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				Timer.clearCacheCooldown();
			}
		}, 20L, 20L);


        // Load config
        this.getConfig().options().copyDefaults(true);
        this.saveConfig();
    	this.mapHandler = new GameMapHandler(KitsPlugin.getInstance());
        this.kitsDatabase = new KitsDatabase(this);	
        

        FrozenCommandHandler.registerAll(this);

        ClassUtils.getClassesInPackage(this, "gg.kitpvp.kitpvp.listener").stream().filter(Listener.class::isAssignableFrom).forEach(clazz -> {
            try {
                Bukkit.getPluginManager().registerEvents((Listener) clazz.newInstance(), this);
            } catch (InstantiationException | IllegalAccessException e) {
                e.printStackTrace();
            }
        });

        FrozenCommandHandler.registerParameterType(Kit.class, new KitParameterType());
        FrozenCommandHandler.registerParameterType(Tag.class, new TagParameterType());
        FrozenCommandHandler.registerParameterType(Warp.class, new WarpParameterType());
        FrozenCommandHandler.registerParameterType(Username.class, new UsernameParameterType());
        FrozenCommandHandler.registerParameterType(StatSlot.class, new StatSlotParameterType());
        FrozenCommandHandler.registerParameterType(Game.class, new EventParameterType());
        FrozenCommandHandler.registerParameterType(ChallengerParameterType.Challenger.class, new ChallengerParameterType());

        DeathMessageHandler.init();
        Team.load();
        Leaderboards.init();
        new LeaderboardManager(this);
        new TimerManager(this);

        jsonData.loadRegions();
        FrozenNametagHandler.registerProvider(new KitPvPNametagProvider());
//        FrozenTabHandler.setLayoutProvider(new TabProvider());
    }

    public static void saveData() {
    	long timeTaken = System.currentTimeMillis();
    	long time = System.currentTimeMillis();
        long startMs = System.currentTimeMillis();

//    	Bukkit.broadcastMessage(ChatColor.YELLOW + "Saving data to MongoDB..." + ChatColor.GRAY + " (This might cause lag...)");
//    	Bukkit.broadcast(ChatColor.GOLD + "Saving data...", "kitpvp.admin");
    	
    	time = System.currentTimeMillis();
//    	Bukkit.broadcast(ChatColor.YELLOW + "Saving faction data...", "kitpvp.admin");
    	Team.save();
//    	Bukkit.broadcast(ChatColor.GREEN + "Saved faction data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)", "kitpvp.admin");
        System.out.println(ChatColor.GREEN + "Saved faction data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)");
    	
     	time = System.currentTimeMillis();
//    	Bukkit.broadcast(ChatColor.YELLOW + "Saving profile data...", "kitpvp.admin");
    	for(Entry<UUID, Profile> entry : Profile.getProfilesMap().entrySet()) {
    		Profile profile = entry.getValue();
    		profile.save();
    	}
//    	Bukkit.broadcast(ChatColor.GREEN + "Saved profile data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)", "kitpvp.admin");
        System.out.println(ChatColor.GREEN + "Saved faction data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)");
//    	Bukkit.broadcast(ChatColor.YELLOW + "Saving basic profile data...", "kitpvp.admin");
    	for(Entry<UUID, Profile> entry : Profile.getProfilesMap().entrySet()) {
    		Profile profile = entry.getValue();
    		profile.save();
    	}
//    	Bukkit.broadcast(ChatColor.GREEN + "Saved basic profile data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)", "kitpvp.admin");
        System.out.println(ChatColor.GREEN + "Saved basic profile data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)");

     	time = System.currentTimeMillis();
//    	Bukkit.broadcast(ChatColor.YELLOW + "Saving region data...", "kitpvp.admin");
    	jsonData.saveRegions();
//    	Bukkit.broadcast(ChatColor.GREEN + "Saved region data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)", "kitpvp.admin");
//    	Bukkit.broadcastMessage(ChatColor.YELLOW + "Save Complete. Time Taken: " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString((int) TimeUnit.MILLISECONDS.toSeconds( (System.currentTimeMillis() - timeTaken) )) + ChatColor.GRAY + " (" + (System.currentTimeMillis() - timeTaken) + "ms)");
        System.out.println(ChatColor.YELLOW + "Save Complete. Time Taken: " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString((int) TimeUnit.MILLISECONDS.toSeconds( (System.currentTimeMillis() - timeTaken) )) + ChatColor.GRAY + " (" + (System.currentTimeMillis() - timeTaken) + "ms)");


        System.out.println("Saving teams to Mongo...");


        int saved = 0;
        int time2 = (int) (System.currentTimeMillis() - startMs);
        Arrays.asList(ChatColor.DARK_PURPLE + "Saved all players to Mongo.", ChatColor.DARK_AQUA + "Players: " + ChatColor.WHITE + Profile.getProfiles().size(), ChatColor.DARK_AQUA + "Elapsed: " + ChatColor.WHITE + time2 + "ms", ChatColor.DARK_AQUA + "Errors: " + ChatColor.WHITE + 0)
                .forEach(KitsPlugin.getInstance()::sendOPMessage);
        System.out.println("Saved " + saved + " profiles to Mongo in " + time2 + "ms.");
    }

    public void sendOPMessage(String message) {
        for (final Player player : getInstance().getServer().getOnlinePlayers()) {
            if (player.isOp()) {
                player.sendMessage(message);
            }
        }
    }
    
    @Override
    public void onDisable() {
        try {
            SimpleOfflinePlayer.save(this);
        } catch (IOException e) {
            e.printStackTrace();
        }

    	saveData();
        jsonData.saveRegions();
        mapHandler.save();
        arenaHandler.saveArenas();
        warpHandler.save();
        profileHandler.disable();
        
    }
}
