package gg.kitpvp.kitpvp.match;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.KitHandler;
import gg.kitpvp.kitpvp.match.data.PostMatchData;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.match.loadouts.defaults.ArcadeLoadout;
import gg.kitpvp.kitpvp.match.loadouts.defaults.EliteLoadout;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.util.TtlHashMap;
import lombok.Getter;
import mkremins.fanciful.FancyMessage;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import rip.mine.spartan.util.ClassUtils;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class MatchHandler {
	 public static final int INVITE_TIMEOUT = 30;
	 public static final int REMATCH_TIMEOUT = 25;

    @Getter private Set<Match> matches = new HashSet<>();
    @Getter private List<MatchLoadout> matchLoadouts = new ArrayList<>();
    @Getter private Map<MatchLoadout, UUID> matchUnrankedQueue = new HashMap<>();
    @Getter private Map<MatchLoadout, List<UUID>> matchRankedQueue = new HashMap<>();
    @Getter private Set<PlayerMatchInvite> playerMatchInvites = new HashSet<>();
    @Getter private Set<PlayerRematchInvite> playerRematchInvites = new HashSet<>();
    @Getter private Map<String, BukkitTask> duelTickThreadMap;
    @Getter private Map<String, Integer> duelCountdownMap;
    @Getter private UUID quickmatch;
    @Getter private Map<UUID, PostMatchData> inventories;
    
    public MatchHandler() {
        loadMatchTypes();
        this.duelTickThreadMap = new HashMap<String, BukkitTask>();
        this.duelCountdownMap = new HashMap<String, Integer>();
        this.inventories = new TtlHashMap<>(TimeUnit.MINUTES, 5L);
        new BukkitRunnable() {

            public void run() {
            	 Iterator<PlayerMatchInvite> playerInviteIterator = playerMatchInvites.iterator();

                 while (playerInviteIterator.hasNext()) {
                     PlayerMatchInvite invite = playerInviteIterator.next();

                     Player inviter = Bukkit.getPlayer(invite.getSender());
                     Player target = Bukkit.getPlayer(invite.getTarget());

          
                     if (!invite.isValid() || inviter == null || target == null || !Profile.getByPlayer(inviter).isDuelMode() || Profile.getByPlayer(inviter).isInMatch()) {
                         playerInviteIterator.remove();
                     }
                 }
            	 Iterator<PlayerRematchInvite> playerRematchIterator = playerRematchInvites.iterator();

                 while (playerRematchIterator.hasNext()) {
                     PlayerRematchInvite invite = playerRematchIterator.next();

                     Player player1 = Bukkit.getPlayer(invite.getPlayer1());
                     Player player2 = Bukkit.getPlayer(invite.getPlayer2());

          

                     if (!invite.isValid()) {
                    	 playerRematchIterator.remove();
                    	 if(player1 != null) {
                    	 if(player1.getInventory().contains(Rematch.REQUEST_REMATCH_ITEM)) {
                    		 player1.getInventory().remove(Rematch.REQUEST_REMATCH_ITEM);
                    	 }
                    	 }
                    	 
                    	 if(player2 != null) {
                    	 if(player2.getInventory().contains(Rematch.REQUEST_REMATCH_ITEM)) {
                    		 player2.getInventory().remove(Rematch.REQUEST_REMATCH_ITEM);
                    	 }
                    	 }
                     }
                 }
            }

        }.runTaskTimer(KitsPlugin.getInstance(), 20L, 20L);
    }

    public void addInventory(UUID uuid, PostMatchData postMatchData) {
    	this.inventories.put(uuid, postMatchData);
    }
    
    public PostMatchData getInventory(UUID uuid) {
    	return this.inventories.get(uuid);
    }
    
    public MatchLoadout getLoadoutFromClass(Class<? extends MatchLoadout> clazz) {
        return matchLoadouts.stream().filter( c->c.getClass() == clazz).findFirst().orElse(null);
    }

    public void loadMatchTypes() {
        try {
            for (Class clazz : ClassUtils.getClassesInPackage(KitsPlugin.getInstance(), "gg.kitpvp.kitpvp.match.loadouts.defaults")) {
                if (MatchLoadout.class.isAssignableFrom(clazz)) {
                    MatchLoadout loadout = (MatchLoadout) clazz.newInstance();
                    matchLoadouts.add(loadout);
                }
            }
            Collections.sort(matchLoadouts, (o1, o2) -> ((Integer) o1.getWeight()).compareTo(o2.getWeight()));

        } catch (InstantiationException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    public boolean isInMatch(Player player) {
        return matches.stream().filter(m -> m.contains(player)).findAny().isPresent();
    }

    public Match getMatch(Player player) {
        for (Match match : matches) {
            if (match != null && match.contains(player) || match.getSpectators().contains(player.getUniqueId())) {
                return match;
            }
        }
        return null;
    }
    
    
    
    public int getPlaying() {
    	int i = 0;
    	for(Match match : matches) {
    		i = i + match.getPlayers().length;
    		i = i + match.getSpectators().size();
    	}
    	return i;
    }
    
    public int getQueued() {
    	return this.matchUnrankedQueue.size() + this.matchRankedQueue.size();
    }
    
    public Match getMatchSpectator(Player player) {
        for (Match match : matches) {
            if (match.getSpectators().contains(player.getUniqueId())) {
                return match;
            }
        }
        return null;
    }

    public void quickMatch(Player clicker, Player clicked, MatchLoadout matchLoadout) {

        if (KitsPlugin.getInstance().getMatchHandler().isInMatch(clicker) || KitsPlugin.getInstance().getMatchHandler().isInMatch(clicked)) {
            return;
        }

        if (hasPlayerInvite(clicker.getUniqueId(), clicked.getUniqueId(), matchLoadout)) {
            PlayerMatchInvite pending = getPlayerInvite(clicker.getUniqueId(), clicked.getUniqueId());
            clicker.sendMessage(ChatColor.YELLOW + "You sent a " + ChatColor.LIGHT_PURPLE + Bukkit.getPlayer(pending.getTarget()).getName() + ChatColor.YELLOW + " duel request to " + ChatColor.LIGHT_PURPLE + matchLoadout.getName() + ChatColor.YELLOW + " duel.");

            return;
        }

        clicker.spigot().playEffect(clicker.getLocation(), Effect.FIREWORKS_SPARK, 2, 2, .5F, .5F, .5F, 2, 100, 2);
        clicker.spigot().playEffect(clicker.getLocation(), Effect.COLOURED_DUST, 2, 2, .5F, .5F, .5F, 2, 100, 2);
        clicker.playSound(clicker.getLocation(), Sound.NOTE_PIANO, 20F, 0.5F);

        PlayerMatchInvite pmi = PlayerMatchInvite.createMatchInvite(clicker.getUniqueId(), clicked.getUniqueId(), matchLoadout, false);
        registerInvitation(pmi);
    }

    public void acceptAny(Player clicker) {
        for (PlayerMatchInvite pmi : getAllPlayerInvites(clicker.getUniqueId())) {
            if (pmi.isValid()) {
                acceptInvitation(pmi);
                return;

            }
        }

        clicker.sendMessage(ChatColor.RED + "You have no duel invites!");

    }

    public int getMatchesAvailable(Player player) {
        int counter = 0;
        UUID uuid = player.getUniqueId();

        counter += getAllPlayerInvites(uuid).length;

        if (quickmatch != null && quickmatch != uuid) {
            counter++;
        }

        counter += matchRankedQueue.entrySet().stream().filter(e -> !e.getValue().contains(uuid)).count();
        counter += matchUnrankedQueue.entrySet().stream().filter(e -> e.getValue() != uuid).count();

        
        return counter;

    }

    /**
     * Finds the next possible match for a player.
     * <p>
     * <ol>
     * <li>Finds any requests that are valid towards this player</li>
     * <li>If any other player is in the quickmatch i</li>
     * <li>Checks if any custom matches are queued</li>
     * <li>Checks if any regular matches are queued</li>
     * <li>Finally, adds them to the quickmatch queue</li>
     * </ol>
     * </p>
     *
     * @param clicker player to queue
     */
    public void quickMatchQueue(Player clicker) {

        MatchLoadout ml = null;

        for (PlayerMatchInvite pmi : getAllPlayerInvites(clicker.getUniqueId())) {
            UUID sender = pmi.getSender();
            Player p = Bukkit.getPlayer(sender);

            if (p != null) {
            	 Profile pd = Profile.getByPlayer(p);
                if (!pd.isInMatch() && pd.isDuelMode()) {
                    quickmatch = sender;
                    ml = pmi.getKitType();


                    break;
                }
            }

        }

        if (quickmatch == null) {

            /* Custom Matches */
            for (Map.Entry<MatchLoadout, UUID> customMatchQueue : matchUnrankedQueue.entrySet()) {
                if (customMatchQueue.getKey().isCustom() && customMatchQueue.getValue() != clicker.getUniqueId()) {
                    quickmatch = customMatchQueue.getValue();
                    ml = customMatchQueue.getKey();
                }
            }

            /* Standard Matches */
            if (quickmatch == null) {

                for (MatchLoadout loadout : getMatchLoadouts()) {
                    if (matchUnrankedQueue.containsKey(loadout) && matchUnrankedQueue.get(loadout) != clicker.getUniqueId()) {
                        quickmatch = matchUnrankedQueue.get(loadout);
                        ml = loadout;
                    }
                }
            }
        }

        if (quickmatch != null) {

            if (quickmatch == clicker.getUniqueId()) {
                quickmatch = null;
                Profile pd = Profile.getByPlayer(clicker);
                pd.updateVisuals();
                clicker.updateInventory();
                pd.setQueueTime(0L);
                clicker.sendMessage(ChatColor.RED + "You are no longer in the Quick Queue.");
                clicker.playSound(clicker.getLocation(), Sound.NOTE_STICKS, 20, 0.5F);

                return;
            } else {
                Player existing = Bukkit.getPlayer(quickmatch);

                // Local matchloadout is only null if no other queues or requests were able to be found
                // meaning that the found quickmatch is in fact another queued quickmatch

                if (ml == null) {
                    ml = getLoadoutFromClass(EliteLoadout.class);
                }

                if (existing != null) {
                	existing.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + clicker.getName());
                	clicker.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + existing.getName());
                    createMatch(existing.getUniqueId(), clicker.getUniqueId(), ml, false, false);

                    return;
                }
            }

        }

        quickmatch = clicker.getUniqueId();
        Profile pd = Profile.getByPlayer(clicker);
        pd.updateVisuals();
    	KitsPlugin.getInstance().getProfileHandler().addQueueItems(clicker);
        clicker.updateInventory();
        pd.setQueueTime(System.currentTimeMillis());
        clicker.sendMessage(ChatColor.YELLOW + "You have been added to " + ChatColor.GOLD + "Quick Match queue.");
        clicker.playSound(clicker.getLocation(), Sound.NOTE_PIANO, 20F, 15F);

    }

    public void queueUnranked(Player clicker, MatchLoadout mkt) {
        if (KitsPlugin.getInstance().getMatchHandler().isInMatch(clicker)) {
            return;
        }
        Profile profile = Profile.getByUuid(clicker.getUniqueId());
        profile.setQueueTime(System.currentTimeMillis());
        
        UUID waiting = getMatchUnrankedQueue().get(mkt);

        if (waiting == null) {
            for (PlayerMatchInvite pmi : getAllPlayerInvites(clicker.getUniqueId())) {
                if (pmi.getKitType() == mkt ) {
                    waiting = pmi.getSender();
                    break;
                }
            }
        }

        if (waiting == null && quickmatch != null) {
            waiting = quickmatch;
        }

        if (waiting != null) {
            Player waiter = Bukkit.getPlayer(waiting);


            if (waiter != null) {
            	profile.setQueueTime(0L);
            	waiter.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + clicker.getName());
            	clicker.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + waiter.getName());
                createMatch(waiter.getUniqueId(), clicker.getUniqueId(), mkt, false, false);

                return;
            }

            getMatchUnrankedQueue().remove(mkt);

        }
        matchUnrankedQueue.entrySet().removeIf(e -> e.getValue() == clicker.getUniqueId());
        matchUnrankedQueue.put(mkt, clicker.getUniqueId());
        clicker.sendMessage(ChatColor.GREEN + "You are now queued for unranked " + ChatColor.DARK_AQUA + mkt.getName() + ChatColor.GREEN + '.');
        clicker.closeInventory();
    	KitsPlugin.getInstance().getProfileHandler().addQueueItems(clicker);
        if (mkt.isCustom()) {
            clicker.sendMessage(ChatColor.YELLOW + "The next §6quickmatch§e will be paired with you.");

        }


    }
    
//    public void queueRankedNEW(Player clicker, MatchLoadout mkt) {
//        if (KitsPlugin.getInstance().getMatchHandler().isInMatch(clicker)) {
//            return;
//        }
//        Profile profile = Profile.getByUuid(clicker.getUniqueId());
//        profile.setQueueTime(System.currentTimeMillis());
//        
//        UUID waiting = getMatchRankedQueue().get(mkt);
//
//        if (waiting != null) {
//            Player waiter = Bukkit.getPlayer(waiting);
//
//            Profile waiterProfile = Profile.getByUuid(waiter.getUniqueId());
//            Profile clickerProfile = Profile.getByUuid(clicker.getUniqueId());
//            Bukkit.broadcastMessage(clickerProfile.getEloMinRange() + "<=" + waiterProfile.getEloMaxRange());
//            if (waiter != null && clickerProfile.getEloMinRange() >= waiterProfile.getEloMaxRange()) {
//            	profile.setQueueTime(0L);
//            	waiter.sendMessage(ChatColor.YELLOW.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + clicker.getName());
//            	clicker.sendMessage(ChatColor.YELLOW.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + waiter.getName());
//                createMatch(waiter.getUniqueId(), clicker.getUniqueId(), mkt, false, false);
//                return;
//            }
//            Bukkit.broadcastMessage("added");
//            matchRankedQueue.put(mkt, clicker.getUniqueId());
//
//        }
//        Bukkit.broadcastMessage("added again");
//        matchRankedQueue.entrySet().removeIf(e -> e.getValue() == clicker.getUniqueId());
//        matchRankedQueue.put(mkt, clicker.getUniqueId());
//        if(profile.getEloTask() != null) {
//        	profile.getEloTask().cancel();
//        	profile.setEloTask(null);
//        }
//        profile.setEloTask(new EloRangeTask(clicker, profile.getRegularElo().get(mkt.getName())).runTaskTimer(KitsPlugin.getInstance(), 20L, 20L));
//        clicker.sendMessage(ChatColor.YELLOW + "You have been added to the " + ChatColor.GOLD + "Ranked " + mkt.getName() + ChatColor.YELLOW + " queue.");
//        clicker.closeInventory();
//    	KitsPlugin.getInstance().getProfileHandler().addQueueItems(clicker);
//
//    }
    
    public void addToRankedQueue(MatchLoadout mkt, UUID uuid) {
        if (!this.getMatchRankedQueue().containsKey(mkt)) {
            this.getMatchRankedQueue().put(mkt, new ArrayList<UUID>());
        }

        List<UUID> uuidList = this.getMatchRankedQueue().get(mkt);
        uuidList.add(uuid);
        this.getMatchRankedQueue().put(mkt, uuidList);
    }
    
    public List<UUID> getRankedQueue(MatchLoadout mkt) {
        if (!this.getMatchRankedQueue().containsKey(mkt)) {
            return new ArrayList<>();
        }
        
        return this.getMatchRankedQueue().get(mkt);
    }
    
    
    public void queueRanked(Player clicker, MatchLoadout mkt) {
        if (KitsPlugin.getInstance().getMatchHandler().isInMatch(clicker)) {
            return;
        }
        Profile profile = Profile.getByUuid(clicker.getUniqueId());
        profile.setQueueTime(System.currentTimeMillis());
        //FIRST PLAYER 1000 MIN -> 2000 MAX
        //SECOND PLAYER IS 1100 MIN -> 2100 MAX
        int min = profile.getEloMinRange();
        int max = profile.getEloMaxRange();
        int elo = profile.getEloMaxRange() - profile.getEloMinRange();
        List<UUID> waiting = getRankedQueue(mkt).stream().filter(u -> (u != clicker.getUniqueId()) && getMatchRankedQueue().get(mkt).contains(u) && elo > (Profile.getByUuid(u).getEloMaxRange() - Profile.getByUuid(u).getEloMinRange()) ).collect(Collectors.toList());
        if(!waiting.isEmpty()) {
        	Optional<UUID> waitingList = waiting.stream().findAny();
        	Player player2 = Bukkit.getPlayer(waitingList.get());
        	if(player2 != null) {
        		Profile profile2 = Profile.getByUuid(waitingList.get());
        		player2.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + clicker.getName() + ChatColor.GRAY + " (Elo: " + profile.getRegularElo().get(mkt.getName()) + ")");
    			clicker.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + player2.getName() + ChatColor.GRAY + " (Elo: " + profile2.getRegularElo().get(mkt.getName()) + ")");
    			createMatch(player2.getUniqueId(), clicker.getUniqueId(), mkt, true, false);
    			return;
        	}
        } else {
        	 matchRankedQueue.entrySet().removeIf(e -> e.getValue().contains(clicker.getUniqueId()));
             this.addToRankedQueue(mkt, clicker.getUniqueId());
             if(profile.getEloTask() != null) {
             	profile.getEloTask().cancel();
             	profile.setEloTask(null);
             }
             profile.setEloTask(new EloRangeTask(clicker, profile.getRegularElo().get(mkt.getName()), mkt).runTaskTimer(KitsPlugin.getInstance(), 20L, 20L));
             clicker.sendMessage(ChatColor.GREEN + "You are now queued for ranked " + ChatColor.DARK_AQUA + mkt.getName() + ChatColor.GREEN + '.');
             clicker.closeInventory();
         	KitsPlugin.getInstance().getProfileHandler().addQueueItems(clicker);
        }
    }
    
    public void checkForRanked(Player clicker, MatchLoadout mkt) {
        if (KitsPlugin.getInstance().getMatchHandler().isInMatch(clicker)) {
            return;
        }
        Profile profile = Profile.getByUuid(clicker.getUniqueId());
        //FIRST PLAYER 1000 MIN -> 2000 MAX
        //SECOND PLAYER IS 1100 MIN -> 2100 MAX
//        /Profile.getByUuid(u).getEloMaxRange() <= profile.getEloMaxRange() && Profile.getByUuid(u).getEloMinRange() <= profile.getEloMinRange()
        //MIN1 <= MAX2
        //player 1 - 10 -> 20
        //PLAYER 2 - 20 -> 30
        List<UUID> waiting = getRankedQueue(mkt).stream().filter(u -> (u != clicker.getUniqueId()) && getMatchRankedQueue().get(mkt).contains(u) && calculateElo(profile, Profile.getByUuid(u), mkt)).collect(Collectors.toList());
        if(!waiting.isEmpty()) {
        	Optional<UUID> waitingList = waiting.stream().findAny();
        	Player player2 = Bukkit.getPlayer(waitingList.get());
        	if(player2 != null) {
        		Profile profile2 = Profile.getByUuid(waitingList.get());
        		player2.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + clicker.getName() + ChatColor.GRAY + " (Elo: " + profile.getRegularElo().get(mkt.getName()) + ")");
    			clicker.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "Match Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.GOLD + player2.getName() + ChatColor.GRAY + " (Elo: " + profile2.getRegularElo().get(mkt.getName()) + ")");
    			createMatch(player2.getUniqueId(), clicker.getUniqueId(), mkt, true, false);
    			return;
        	}
        } else {
        	
        }
    }

    public boolean calculateElo(Profile profile1, Profile profile2, MatchLoadout mkt) {
    	//player1Elo > player2Min && player1Elo < player2Max && player2Elo > player1Min && player2Elo < player1Max
    	int player1Elo = profile1.getRegularElo().get(mkt.getName());
    	int player2Elo = profile2.getRegularElo().get(mkt.getName());
    	int player1Max = profile1.getEloMaxRange();
    	int player2Max = profile2.getEloMaxRange();
    	int player1Min = profile1.getEloMinRange();
    	int player2Min = profile2.getEloMinRange();
    	if(player1Elo > player2Min && player1Elo < player2Max && player2Elo > player1Min && player2Elo < player1Max) {
    		return true;
    	}
    	return false;
    }
    
    public boolean hasPlayerInvite(UUID sender, UUID target) {
        return (hasPlayerInvite(sender, target, null));
    }

    public boolean hasPlayerInvite(UUID sender, UUID target, MatchLoadout kitType) {
        return (getPlayerInvite(sender, target, kitType) != null);
    }

    public PlayerMatchInvite getPlayerInvite(UUID sender, UUID target) {
        return (getPlayerInvite(sender, target, null));
    }

    public PlayerMatchInvite[] getAllPlayerInvites(UUID target) {
        return playerMatchInvites.stream().filter(i -> i.getTarget() == target && i.isValid()).toArray(s -> new PlayerMatchInvite[s]);
    }

    public PlayerRematchInvite[] getAllPlayerRematches(UUID target) {
        return playerRematchInvites.stream().filter(i -> (i.getPlayer1() == target || i.getPlayer2() == target) && i.isValid()).toArray(s -> new PlayerRematchInvite[s]);
    }

    public PlayerMatchInvite getPlayerInvite(UUID sender, UUID target, MatchLoadout kitType) {
        for (PlayerMatchInvite invite : playerMatchInvites) {
            if ((sender == null || invite.getSender().equals(sender)) && invite.getTarget().equals(target) && (kitType == null || invite.getKitType().equals(kitType)) && invite.isValid()) {
                return (invite);
            }
        }

        return (null);
    }


    public void declineInvitation(PlayerMatchInvite acceptedInvite) {
        Iterator<PlayerMatchInvite> inviteIterator = playerMatchInvites.iterator();

        while (inviteIterator.hasNext()) {
            PlayerMatchInvite invite = inviteIterator.next();

            if (invite.getSender().equals(acceptedInvite.getSender()) && invite.getTarget().equals(acceptedInvite.getTarget()) && invite.getKitType().equals(acceptedInvite.getKitType())) {
                inviteIterator.remove();

                Player inviter = Bukkit.getPlayer(invite.getSender());
                Player invited = Bukkit.getPlayer(invite.getTarget());

                if (inviter != null && invited != null) {
                    inviter.sendMessage(ChatColor.GOLD + invited.getDisplayName() + ChatColor.YELLOW + " has declined your duel request...");
                }

            }
        }

    }

    public void registerInvitation(PlayerMatchInvite newInvite) {
        Iterator<PlayerMatchInvite> inviteIterator = playerMatchInvites.iterator();

        while (inviteIterator.hasNext()) {
            PlayerMatchInvite invite = inviteIterator.next();

            if (invite.getSender().equals(newInvite.getSender()) && invite.getTarget().equals(newInvite.getTarget()) && invite.getKitType().equals(newInvite.getKitType())) {
                inviteIterator.remove();
            }
        }

        inviteIterator = playerMatchInvites.iterator();

        while (inviteIterator.hasNext()) {
            PlayerMatchInvite invite = inviteIterator.next();

            if (invite.getSender().equals(newInvite.getTarget()) && invite.getTarget().equals(newInvite.getSender()) && invite.getKitType().equals(newInvite.getKitType())) {
                inviteIterator.remove();
                acceptInvitation(invite);
                return;
            }
        }

        Player senderPlayer = Bukkit.getPlayer(newInvite.getSender());
        Player targetPlayer = Bukkit.getPlayer(newInvite.getTarget());

        Profile targetData = Profile.getByPlayer(targetPlayer);

        if (!targetData.isDuelMode()) {

            senderPlayer.sendMessage(ChatColor.RED + "That player is not in the 1v1 arena!");
            return;
        }

        if (newInvite.isRematch()) {
            for (TextComponent[] parts : createRematchNotification(targetPlayer.getName())) {
                targetPlayer.spigot().sendMessage(parts);
            }

        } else {
        	senderPlayer.sendMessage(ChatColor.YELLOW + "You have sent a " + ChatColor.GOLD + newInvite.getKitType().getName() + ChatColor.YELLOW + " duel request to " + ChatColor.GOLD + targetPlayer.getName() + ChatColor.YELLOW + ".");
            new FancyMessage(ChatColor.GOLD + senderPlayer.getName() + ChatColor.YELLOW + " has sent you a " + ChatColor.GOLD + newInvite.getKitType().getName() + ChatColor.YELLOW + " duel request. " + ChatColor.GRAY + "(Click Here to accept)")
            .tooltip(ChatColor.YELLOW + "Click to accept request.").command("/accept " + senderPlayer.getName()).send(targetPlayer);
        }
//
//        MComponentBuilder bmc = new MComponentBuilder(Style.HEADER);
//        bmc.append("Type ").color(net.md_5.bungee.api.ChatColor.YELLOW)
//                .append("/accept ").color(net.md_5.bungee.api.ChatColor.RED)
//                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/accept " + senderPlayer.getName()))
//                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new MComponentBuilder("§6Click to accept match!").create()))
//                .append(" to accept!").color(net.md_5.bungee.api.ChatColor.YELLOW);
//
//        targetPlayer.spigot().sendMessage(bmc.create());

        playerMatchInvites.add(newInvite);
    }
    
    public void registerRematch(PlayerRematchInvite newInvite) {
//        Iterator<PlayerRematchInvite> inviteIterator = playerRematchInvites.iterator();
//
//        while (inviteIterator.hasNext()) {
//            PlayerRematchInvite invite = inviteIterator.next();
//
//            if (invite.getPlayer1().equals(newInvite.getPlayer1()) && invite.getPlayer2().equals(newInvite.getPlayer2()) && invite.getKitType().equals(newInvite.getKitType())) {
//                inviteIterator.remove();
//            }
//        }
//
//        inviteIterator = playerRematchInvites.iterator();
//
//        while (inviteIterator.hasNext()) {
//            PlayerRematchInvite invite = inviteIterator.next();
//
//            if (invite.getPlayer1().equals(newInvite.getPlayer2()) && invite.getPlayer2().equals(newInvite.getPlayer1()) && invite.getKitType().equals(newInvite.getKitType())) {
//                inviteIterator.remove();
//                acceptInvitation(invite);
//                return;
//            }
//        }
//
//        Player senderPlayer = Bukkit.getPlayer(newInvite.getSender());
//        Player targetPlayer = Bukkit.getPlayer(newInvite.getTarget());
//
//        Profile targetData = Profile.getByPlayer(targetPlayer);
//
//        if (!targetData.isDuelMode()) {
//
//            senderPlayer.sendMessage(ChatColor.RED + "That player is not in the arena!");
//            return;
//        }
//
//        if (newInvite.isRematch()) {
//        	senderPlayer.sendMessage(ChatColor.YELLOW + "You have sent a " + ChatColor.GOLD + newInvite.getKitType().getName() + ChatColor.YELLOW + " rematch request to " + ChatColor.GOLD + targetPlayer.getName() + ChatColor.YELLOW + ".");
//            new FancyMessage(ChatColor.GOLD + senderPlayer.getName() + ChatColor.YELLOW + " has sent you a " + ChatColor.GOLD + newInvite.getKitType().getName() + ChatColor.YELLOW + " rematch request. " + ChatColor.GRAY + "(Click Here to accept)")
//            .tooltip(ChatColor.YELLOW + "Click to accept request.").command("/accept " + senderPlayer.getName()).send(targetPlayer);
//
//        } else {
//        	senderPlayer.sendMessage(ChatColor.YELLOW + "You have sent a " + ChatColor.GOLD + newInvite.getKitType().getName() + ChatColor.YELLOW + " duel request to " + ChatColor.GOLD + targetPlayer.getName() + ChatColor.YELLOW + ".");
//            new FancyMessage(ChatColor.GOLD + senderPlayer.getName() + ChatColor.YELLOW + " has sent you a " + ChatColor.GOLD + newInvite.getKitType().getName() + ChatColor.YELLOW + " duel request. " + ChatColor.GRAY + "(Click Here to accept)")
//            .tooltip(ChatColor.YELLOW + "Click to accept request.").command("/accept " + senderPlayer.getName()).send(targetPlayer);
//        }
////
////        MComponentBuilder bmc = new MComponentBuilder(Style.HEADER);
////        bmc.append("Type ").color(net.md_5.bungee.api.ChatColor.YELLOW)
////                .append("/accept ").color(net.md_5.bungee.api.ChatColor.RED)
////                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/accept " + senderPlayer.getName()))
////                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new MComponentBuilder("§6Click to accept match!").create()))
////                .append(" to accept!").color(net.md_5.bungee.api.ChatColor.YELLOW);
////
////        targetPlayer.spigot().sendMessage(bmc.create());

        playerRematchInvites.add(newInvite);
    }


    public void acceptInvitation(PlayerMatchInvite acceptedInvite) {
        Iterator<PlayerMatchInvite> inviteIterator = playerMatchInvites.iterator();

        while (inviteIterator.hasNext()) {
            PlayerMatchInvite invite = inviteIterator.next();

            if (invite.getSender().equals(acceptedInvite.getSender()) && invite.getTarget().equals(acceptedInvite.getTarget()) && invite.getKitType().equals(acceptedInvite.getKitType())) {
                inviteIterator.remove();
            }
        }

        Player senderPlayer = Bukkit.getPlayer(acceptedInvite.getSender());
        Player targetPlayer = Bukkit.getPlayer(acceptedInvite.getTarget());
        senderPlayer.sendMessage(ChatColor.GOLD + targetPlayer.getName() + ChatColor.YELLOW + " has accepted your " + ChatColor.GOLD + acceptedInvite.getKitType().getName() + ChatColor.YELLOW + " duel request.");
        targetPlayer.sendMessage(ChatColor.YELLOW + "You have accepted " + ChatColor.GOLD + senderPlayer.getName() + ChatColor.YELLOW + " with kit of " + ChatColor.GOLD + acceptedInvite.getKitType().getName() + ChatColor.YELLOW + ".");
        createMatch(
                senderPlayer.getUniqueId(),
                targetPlayer.getUniqueId(),
                acceptedInvite.getKitType(),
                false,
                false
        );
        
    }

    public boolean inUnrankedQueue(UUID uuid) {
    	if(matchUnrankedQueue.values().contains(uuid)) {
    		return true;
    	}
    	return false;
    }
    
    public boolean inRankedQueue(UUID uuid) {
    	Collection<List<UUID>> queued = matchRankedQueue.values();
    	for(List<UUID> queuedLOL : queued) {
    		if(queuedLOL.contains(uuid));
    		return true;
    	}
    	return false;
    }
    
    public boolean inQueue(UUID uuid) {
    	if(quickmatch == uuid || matchRankedQueue.values().contains(uuid) || inRankedQueue(uuid) || Profile.getByUuid(uuid) != null && Profile.getByUuid(uuid).getEloTask() != null) {
    		return true;
    	}
    	return false;
    }
    
    public boolean inQuickQueue(UUID uuid) {
    	if(quickmatch == uuid) {
    		return true;
    	}
    	return false;
    }
    
    public void cleanup(UUID uuid) {
    	matchUnrankedQueue.entrySet().removeIf(e -> e.getValue() == uuid);
    	this.removeFromRankedQueue(uuid);
        playerMatchInvites.removeIf(i -> i.getSender() == uuid);
        Profile profile = Profile.getByUuid(uuid);
        profile.setEloTask(null);
        if (quickmatch == uuid) {
            quickmatch = null;
        }
    }
    

    public void removeFromCustomQueue(UUID uuid) {
        matchUnrankedQueue.entrySet().removeIf(e -> e.getKey().isCustom() && e.getValue() == uuid);
    }
    public void removeFromRankedQueue(UUID uuid) {
    	for(Entry<MatchLoadout, List<UUID>> entry : matchRankedQueue.entrySet()) {
    		MatchLoadout mkt = entry.getKey();
    		List<UUID> queued = entry.getValue();
    		if(queued.contains(uuid)) {
    			queued.remove(uuid);
    		}
    		matchRankedQueue.put(mkt, queued);
    	}
    }

    public void createMatch(UUID sender, UUID target, MatchLoadout kitType, boolean ranked, boolean premium) {
        cleanup(sender);
        cleanup(target);

        Match match = new Match(new ObjectId().toHexString(), sender, target, kitType, ranked, premium);
        matches.add(match);
        if(kitType == this.getLoadoutFromClass(ArcadeLoadout.class)) {
        	match.setArcade(true);
        	KitHandler kh = KitsPlugin.getInstance().getKitHandler();
        	match.setArcadeKit(kh.getKits().get(ThreadLocalRandom.current().nextInt(kh.getKits().size())));
        }
        match.setArena((match.getKitType().isSumo() ? KitsPlugin.getInstance().getArenaHandler().getRandomSumoArena() : KitsPlugin.getInstance().getArenaHandler().getRandomArena()));
        match.messageAll(ChatColor.YELLOW + "You are playing on arena " + ChatColor.GOLD + match.getArena().getName() + ChatColor.YELLOW + ".");
        match.setMatchAmount(kitType.getFirstTo());
        match.setup();
        
    }


    public void dispose(Match match) {
        matches.removeIf(m -> m.getPlayer1() == match.getPlayer1() && m.getPlayer2() == match.getPlayer2());
    }

    private static TextComponent[][] createRematchNotification(String sender) {
        TextComponent firstAndLast = new TextComponent(ChatColor.GRAY + "██████████");
        TextComponent padding = new TextComponent(ChatColor.GRAY + "██");
        TextComponent spacer = new TextComponent(" ");
        TextComponent grayDot = new TextComponent(ChatColor.GRAY + "█");
        TextComponent goldDot = new TextComponent(ChatColor.GOLD + "█");

        TextComponent namePart = new TextComponent(ChatColor.AQUA + sender + ChatColor.YELLOW + " has requested a");
        TextComponent requestPart = new TextComponent(ChatColor.GOLD.toString() + ChatColor.BOLD + "REMATCH");

        ClickEvent.Action runCommand = ClickEvent.Action.RUN_COMMAND;
        HoverEvent.Action showText = HoverEvent.Action.SHOW_TEXT;

        TextComponent commandPart = new TextComponent(ChatColor.AQUA + "Click here to accept");
        commandPart.setClickEvent(new ClickEvent(runCommand, "/accept " + sender));
        commandPart.setHoverEvent(new HoverEvent(showText, new BaseComponent[]{ new TextComponent(ChatColor.GREEN + "Click here to accept") }));

        return new TextComponent[][]{
                new TextComponent[]{ firstAndLast },
                new TextComponent[]{ padding, goldDot, goldDot, goldDot, goldDot, goldDot, grayDot, grayDot, grayDot },
                new TextComponent[]{ padding, goldDot, grayDot, grayDot, grayDot, grayDot, goldDot, padding },
                new TextComponent[]{ padding, goldDot, grayDot, grayDot, grayDot, grayDot, goldDot, padding },
                new TextComponent[]{ padding, goldDot, goldDot, goldDot, goldDot, goldDot, grayDot, grayDot, grayDot, spacer, namePart },
                new TextComponent[]{ padding, goldDot, grayDot, goldDot, grayDot, grayDot, grayDot, padding, spacer, requestPart },
                new TextComponent[]{ padding, goldDot, grayDot, grayDot, goldDot, grayDot, grayDot, padding, spacer, commandPart },
                new TextComponent[]{ padding, goldDot, grayDot, grayDot, grayDot, goldDot, grayDot, padding },
                new TextComponent[]{ padding, goldDot, grayDot, grayDot, grayDot, grayDot, goldDot, padding },
                new TextComponent[]{ firstAndLast },
        };
    }

}
