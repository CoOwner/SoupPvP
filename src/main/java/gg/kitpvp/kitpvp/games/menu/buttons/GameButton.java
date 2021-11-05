package gg.kitpvp.kitpvp.games.menu.buttons;

import com.google.common.base.Strings;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.games.Game;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.util.ItemBuilder;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.util.TimeUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

@AllArgsConstructor
public class GameButton extends Button {

    private Game game;

    @Override
    public String getName(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	
    	return (profile.ownsGame(game) ? ChatColor.GREEN : ChatColor.RED) + ChatColor.BOLD.toString() + game.getLongName();
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> data = ItemBuilder.wrap(game.getDescription(), ChatColor.GRAY.toString());
        data.add(0, ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        if(game.isDisabled() || KitsPlugin.getInstance().getMapHandler().getMap(game) == null) {
        	data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        	data.add(ChatColor.RED + "This event has been disabled or");
        	data.add(ChatColor.RED + "has no maps loaded for it.");
        } else {
        	data.add(" ");
        	data.add(ChatColor.GRAY + "Required Rank: " + ChatColor.WHITE + game.getRank().getColor() + game.getRank().getName());
        }
        if(KitsPlugin.getInstance().getGameHandler().getCooldown().get(game) != null) {
        	if(KitsPlugin.getInstance().getGameHandler().getCooldown().get(game) > 0L) {
        		if(KitsPlugin.getInstance().getGameHandler().getCooldown().get(game) > System.currentTimeMillis()) {
        			data.add(ChatColor.GRAY + "Cooldown: " + ChatColor.RED + TimeUtils.formatIntoDetailedString((int) TimeUnit.MILLISECONDS.toSeconds(KitsPlugin.getInstance().getGameHandler().getCooldown().get(game) - System.currentTimeMillis())));
        		}
        	}
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        return data;
    }
    

    @Override
    public Material getMaterial(Player player) {
    	return game.getIcon();
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {
    	if(game.isDisabled() || KitsPlugin.getInstance().getMapHandler().getMap(game) == null) {
    		player.sendMessage(ChatColor.RED + "Event has been disabled or has no maps loaded for it.");
    		return;
    	}
    	if(KitsPlugin.getInstance().getGameHandler().getCooldown().get(game) != null && KitsPlugin.getInstance().getGameHandler().getCooldown().get(game) > System.currentTimeMillis()) {
    		player.sendMessage(ChatColor.RED + "Event is on cooldown. Please wait " + ChatColor.GOLD + TimeUtils.formatIntoDetailedString((int) TimeUnit.MILLISECONDS.toSeconds(KitsPlugin.getInstance().getGameHandler().getCooldown().get(game) - System.currentTimeMillis())) + ChatColor.RED + " before activating this event!");
    		return;
    	}
    	
    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	if(profile.ownsGame(game)) {
    		if(KitsPlugin.getInstance().getGameHandler().getUpcomingGame() != null || KitsPlugin.getInstance().getGameHandler().getActiveGame() != null) {
    			player.sendMessage(ChatColor.RED + "Event has already started.");
    			return;
    		}
    		KitsPlugin.getInstance().getGameHandler().startGame(game, 45, player.getUniqueId());
    		return;
    	}
    	player.sendMessage(ChatColor.RED + "You do not have access to this event!");
    }
}
