package net.orbitgames.brawl.listener;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.games.GameHandler;
import net.orbitgames.brawl.games.GamePlayerState;
import net.orbitgames.brawl.match.MatchHandler;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.profile.ProfileChatType;
import net.orbitgames.brawl.profile.achievement.ProfileAchievementListeners;
import net.orbitgames.brawl.profile.tasks.LoadPlayerTask;
import net.orbitgames.brawl.teams.type.PlayerTeam;
import net.orbitgames.brawl.util.SimpleOfflinePlayer;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitRunnable;

public class ProfileListeners implements Listener {

    public ProfileListeners() {
        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new ProfileAchievementListeners(), Brawl.getInstance());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() == AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            Profile profile = new Profile(event.getUniqueId());
            Bukkit.getScheduler().runTaskAsynchronously(Brawl.getInstance(), new LoadPlayerTask(Brawl.getInstance(), profile));
            if (profile.getName() == null || !profile.getName().equals(event.getName())) {
                profile.setName(event.getName());
                profile.save();
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        
        SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByUuid(player.getUniqueId());

    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	if (!player.hasPlayedBefore()) {
        	profile.setPlayTime(System.currentTimeMillis());
        }
    	if(profile.getPlayTime() == -1) {
    		profile.setPlayTime(System.currentTimeMillis());
    	}

        if (offlinePlayer == null) {
        	profile.setPlayTime(System.currentTimeMillis());
        	new SimpleOfflinePlayer(player);
        }
        else {
            if (!(offlinePlayer.getName().equals(player.getName()))) {
                offlinePlayer.setName(player.getName());
            }
        }
    }

   
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        Player player = event.getPlayer();

        Profile profile = Profile.getByPlayer(player);
        
        new BukkitRunnable() {
            @Override
            public void run() {
            	profile.save();
                Profile.getProfilesMap().remove(profile.getUuid());
            }
        }.runTaskAsynchronously(Brawl.getInstance());
    }


    @EventHandler(ignoreCancelled = true)
    public void onDamageByEntity(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player) {
            Player damaged = (Player) e.getEntity();
            Player damager;

            if (e.getDamager() instanceof Player) {
                damager = (Player) e.getDamager();
            }
            else if (e.getDamager() instanceof Projectile) {
                Projectile projectile = (Projectile) e.getDamager();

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

            PlayerTeam damagedFaction = Profile.getByPlayer(damaged).getFaction();
            PlayerTeam damagerFaction = Profile.getByPlayer(damager).getFaction();

            if(e.isCancelled()) return;
            
            GameHandler gh = Brawl.getInstance().getGameHandler();
            
            if(gh.getActiveGame() != null && gh.getActiveGame().getPlayers().containsKey(damaged.getUniqueId()) && gh.getActiveGame().getPlayers().get(damaged.getUniqueId()) != GamePlayerState.REMOVED) return;
            if(gh.getActiveGame() != null && gh.getActiveGame().getPlayers().containsKey(damager.getUniqueId()) && gh.getActiveGame().getPlayers().get(damager.getUniqueId()) != GamePlayerState.REMOVED) return;
           
            MatchHandler mh = Brawl.getInstance().getMatchHandler();
            if(mh.isInMatch(damaged) | mh.isInMatch(damager)) return;
            
            if (damagedFaction == null || damagerFaction == null) {
                return;
            }
            
            if (damagedFaction == damagerFaction) {
            	damager.sendMessage(ChatColor.YELLOW + "Be careful, that's your member " + ChatColor.DARK_GREEN + damaged.getName() + ChatColor.YELLOW + ".");
                return;
            }

        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
    	Profile profile = Profile.getByUuid(player.getUniqueId());
        PlayerTeam faction = profile.getFaction();
        
        if(faction == null) return;
        
        ProfileChatType chatType = profile.getChatType();
        boolean doTeamChat = event.getMessage().startsWith("@");
        boolean doGlobalChat = event.getMessage().startsWith("!");
        if (doTeamChat || doGlobalChat) {
            event.setMessage(event.getMessage().substring(1));
        }
        if (doGlobalChat || faction == null) {
            chatType = ProfileChatType.PUBLIC;
        }
        else if (doTeamChat) {
            chatType = ProfileChatType.TEAM;
        }
        
        switch (chatType) {
        	case TEAM: {
        		event.setCancelled(true);
        		faction.sendMessage(ChatColor.DARK_GREEN + "(Team) " + (faction.getLeader() == player.getUniqueId() ? "**" : (faction.getOfficers().contains(player.getUniqueId()) ? "*" : "")) + player.getName() + ": " + ChatColor.YELLOW + event.getMessage());
        		break;
        	}
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        SimpleOfflinePlayer offlinePlayer = SimpleOfflinePlayer.getByUuid(player.getUniqueId());

        if (offlinePlayer != null) {
            offlinePlayer.setDeaths(offlinePlayer.getDeaths() + 1);
        }

        if (player.getKiller() != null) {
            SimpleOfflinePlayer killerOfflinePlayer = SimpleOfflinePlayer.getByUuid(player.getKiller().getUniqueId());

            if (killerOfflinePlayer != null) {
                killerOfflinePlayer.setKills(killerOfflinePlayer.getKills() + 1);
            }
        }
    }

}
