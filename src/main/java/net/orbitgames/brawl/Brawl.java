package net.orbitgames.brawl;

import net.orbitgames.brawl.command.params.*;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.kit.KitHandler;
import net.orbitgames.brawl.listener.*;
import net.orbitgames.brawl.profile.ProfileHandler;
import org.bukkit.plugin.PluginManager;
import net.orbitgames.brawl.arena.ArenaHandler;
import net.orbitgames.brawl.command.params.*;
import net.orbitgames.brawl.command.params.UsernameParameterType.Username;
import net.orbitgames.brawl.database.FlatFileJsonDataHandler;
import net.orbitgames.brawl.database.KitsDatabase;
import net.orbitgames.brawl.deathmessage.DeathMessageHandler;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.maps.GameMapHandler;
import net.orbitgames.brawl.killstreak.KillStreakManager;
import net.orbitgames.brawl.kit.command.CommandManager;
import net.orbitgames.brawl.koth.Koth;
import net.orbitgames.brawl.koth.KothRunnable;
import net.orbitgames.brawl.leaderboards.LeaderboardManager;
import net.orbitgames.brawl.leaderboards.Leaderboards;
import net.orbitgames.brawl.leaderboards.StatSlot;
import net.orbitgames.brawl.leaderboards.npc.NPCHandler;
import net.orbitgames.brawl.listener.*;
import net.orbitgames.brawl.match.MatchHandler;
import net.orbitgames.brawl.nametags.KitPvPNametagProvider;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.profile.achievement.ProfileAchievementListeners;
import net.orbitgames.brawl.region.RegionHandler;
import net.orbitgames.brawl.region.Tag;
import net.orbitgames.brawl.scoreboard.KitPvPScoreboardConfiguration;
import net.orbitgames.brawl.scoreboard.ScoreboardAnimation;
import net.orbitgames.brawl.spectator.SpectatorHandler;
import net.orbitgames.brawl.teams.Team;
import net.orbitgames.brawl.timers.Timer;
import net.orbitgames.brawl.timers.TimerManager;
import net.orbitgames.brawl.util.EntityHider;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;
import net.orbitgames.brawl.warps.Warp;
import net.orbitgames.brawl.warps.WarpHandler;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import net.orbitgames.spartan.command.FrozenCommandHandler;
import net.orbitgames.spartan.nametag.FrozenNametagHandler;
import net.orbitgames.spartan.scoreboard.FrozenScoreboardHandler;
import net.orbitgames.spartan.util.TimeUtils;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class Brawl extends JavaPlugin {

    @Getter private static Brawl instance;

    @Getter public static String verticalLine;

    @Getter private static FlatFileJsonDataHandler jsonData = new FlatFileJsonDataHandler();
    
    @Getter private KitHandler kitHandler;
    @Getter private RegionHandler regionHandler;
    @Getter private MatchHandler matchHandler;
    @Getter private GameHandler gameHandler;
    @Getter private KitsDatabase kitsDatabase;
    @Getter private ProfileHandler profileHandler;
    @Getter private ArenaHandler arenaHandler;
    @Setter @Getter private Koth activeKoter;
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
        this.entityHider = new EntityHider(this, EntityHider.Policy.BLACKLIST);
        profileHandler = new ProfileHandler(this);
        this.npcHandler = new NPCHandler(this);
        spectatorHandler = new SpectatorHandler(this);
        this.arenaHandler = new ArenaHandler(this);

        registerManagersAndBasics();

//        ClassUtils.getClassesInPackage(this, "net.orbitgames.brawl.listener").stream().filter(Listener.class::isAssignableFrom).forEach(clazz -> {
//            try {
//                Bukkit.getPluginManager().registerEvents((Listener) clazz.newInstance(), this);
//            } catch (InstantiationException | IllegalAccessException e) {
//                e.printStackTrace();
//            }
//        });


        gameHandler = new GameHandler();
        kitHandler = new KitHandler();
        this.killStreakManager = new KillStreakManager(this);
        this.warpHandler = new WarpHandler(this);
        regionHandler = new RegionHandler();
        matchHandler = new MatchHandler();

        this.scoreboardAnimation = new ScoreboardAnimation(this, 5L);

        FrozenScoreboardHandler.setConfiguration(KitPvPScoreboardConfiguration.create(this));
        new KothRunnable(this);
        new CommandManager().register();

        
		Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			@Override
			public void run() {
				Timer.clearCacheCooldown();
			}
		}, 20L, 20L);


        // Load config
        this.getConfig().options().copyDefaults(true);
        this.saveConfig();
    	this.mapHandler = new GameMapHandler(Brawl.getInstance());
        this.kitsDatabase = new KitsDatabase(this);	
        

        FrozenCommandHandler.registerAll(this);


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

//        Bukkit.getScheduler().scheduleAsyncRepeatingTask(Brawl.getInstance(), () -> {
//            long start = System.currentTimeMillis();
//            long startMs = System.currentTimeMillis();
//            long finish = System.currentTimeMillis() - start;
//
//            int saved = 0;
//            int time2 = (int) (System.currentTimeMillis() - startMs);
//
//            Arrays.asList(ChatColor.DARK_PURPLE + "Saved all players to Mongo.", ChatColor.DARK_AQUA + "Alive: " + ChatColor.WHITE + Profile.getProfiles().size(), ChatColor.DARK_AQUA + "Elapsed: " + ChatColor.WHITE + time2 + "ms", ChatColor.DARK_AQUA + "Errors: " + ChatColor.WHITE + 0)
//                    .forEach(Brawl.getInstance()::sendOPMessage);
//            System.out.println("Saved " + saved + " profiles to Mongo in " + time2 + "ms.");
//        }, 20 * 200L, 20 * 200L);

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
//        System.out.println(ChatColor.GREEN + "Saved faction data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)");
    	
     	time = System.currentTimeMillis();
//    	Bukkit.broadcast(ChatColor.YELLOW + "Saving profile data...", "kitpvp.admin");
    	for(Entry<UUID, Profile> entry : Profile.getProfilesMap().entrySet()) {
    		Profile profile = entry.getValue();
    		profile.save();
    	}
//    	Bukkit.broadcast(ChatColor.GREEN + "Saved profile data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)", "kitpvp.admin");
//        System.out.println(ChatColor.GREEN + "Saved faction data" + ChatColor.GRAY + " (" + (System.currentTimeMillis() - time) + "ms)");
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
                .forEach(Brawl.getInstance()::sendOPMessage);
        System.out.println("Saved " + saved + " profiles to Mongo in " + time2 + "ms.");
    }

    private void registerManagersAndBasics() {
        registerListeners();
    }

    private void registerListeners() {
        PluginManager pm = this.getServer().getPluginManager();
        pm.registerEvents(new BountyListener(), this);
        pm.registerEvents(new ConnectionListener(), this);
        pm.registerEvents(new ElevatorSignListener(), this);
        pm.registerEvents(new GameListener(), this);
//        pm.registerEvents(new ItemListener(), this);
        pm.registerEvents(new KitListener(), this);
        pm.registerEvents(new KothListener(), this);
        pm.registerEvents(new MatchRestrictionListener(), this);
        pm.registerEvents(new MoveListener(), this);
        pm.registerEvents(new NPCListeners(this), this);
        pm.registerEvents(new PlayerInteractListener(), this);
        pm.registerEvents(new ProfileAchievementListeners(), this);
        pm.registerEvents(new ProfileListeners(), this);
        pm.registerEvents(new ProtectListener(), this);
        pm.registerEvents(new PVPListener(), this);
        pm.registerEvents(new RepairSignListener(), this);
        pm.registerEvents(new ResetInventoryListener(), this);
        pm.registerEvents(new SoupListener(), this);
        pm.registerEvents(new SpawnListener(), this);
        pm.registerEvents(new SpectatorListener(), this);
        pm.registerEvents(new StrengthNerfListener(), this);
        pm.registerEvents(new ToolInteractListener(), this);
        pm.registerEvents(new VoidGlitchFixListener(), this);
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
