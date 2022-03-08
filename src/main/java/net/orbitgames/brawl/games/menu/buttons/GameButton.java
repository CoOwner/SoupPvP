package net.orbitgames.brawl.games.menu.buttons;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.games.Game;
import net.orbitgames.brawl.util.ItemBuilder;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.pivot.PivotConstants;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.pivot.util.StringUtil;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.util.TimeUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

@AllArgsConstructor
public class GameButton extends Button {

    private Game game;

    @Override
    public String getName(Player player) {
    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	
    	return (profile.ownsGame(game) ?
				CC.D_GREEN + "✔ " + CC.GRAY + "[Owned] " + ChatColor.GREEN
				: CC.D_RED + "✖ " + ChatColor.RED) + ChatColor.BOLD.toString() + game.getLongName();
    }

    @Override
    public List<String> getDescription(Player player) {
		Profile profile = Profile.getByUuid(player.getUniqueId());
		List<String> data = ItemBuilder.wrap(game.getDescription(), ChatColor.GRAY.toString());
		data.add(" ");

    	if (profile.ownsGame(game)) {
//    		data.add("");
    		data.add(CC.D_GREEN + "✔ " + CC.GREEN + "You already own this event!");
//			data.add("");
		}

//        data.add(0, ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        if(game.isDisabled() || Brawl.getInstance().getMapHandler().getMap(game) == null) {
//        	data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        	data.add(ChatColor.RED + "This event is currently unavailable.");
        	if (player.hasPermission("kitpvp.admin") && Brawl.getInstance().getMapHandler().getMap(game) == null) {
        		data.add("");
				data.add(ChatColor.RED + ChatColor.BOLD.toString() + CC.D_RED + "⚠" + " There are no maps loaded. " + CC.D_RED + "⚠");
			}
        } else {
        	data.add(" ");
//        	data.add(ChatColor.GRAY + "You need " + CC.B_RED + game.getRank().getName() + CC.GRAY + " to host this event");
//			data.add(" ");
        }
        if(Brawl.getInstance().getGameHandler().getCooldown().get(game) != null) {
        	if(Brawl.getInstance().getGameHandler().getCooldown().get(game) > 0L) {
        		if(Brawl.getInstance().getGameHandler().getCooldown().get(game) > System.currentTimeMillis()) {
					data.add(" ");
        			data.add(ChatColor.RED + "You must wait " + ChatColor.BOLD + TimeUtils.formatIntoDetailedString((int) TimeUnit.MILLISECONDS.toSeconds(Brawl.getInstance().getGameHandler().getCooldown().get(game) - System.currentTimeMillis())) + ChatColor.RED + " to host this event");
        		}
        	}
        }
//        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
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

		if(game.isDisabled()) {
			player.sendMessage(CC.BD_RED + "Event has been disabled");
			return;
		}

    	if(Brawl.getInstance().getMapHandler().getMap(game) == null) {
    		if (player.hasPermission("kitpvp.staff")) {
				player.sendMessage(ChatColor.RED + "This event has no maps loaded for it.");
			}
    		return;
    	}

		if(Brawl.getInstance().getGameHandler().getCooldown().get(game) != null && Brawl.getInstance().getGameHandler().getCooldown().get(game) > System.currentTimeMillis()) {
			player.sendMessage(CC.YELLOW + "You have access to this game-event, it's currently on " + CC.B_RED + "cooldown" + CC.YELLOW + "!");
			player.sendMessage(CC.YELLOW + "Please wait another " + CC.B_RED + TimeUtils.formatIntoDetailedString((int) TimeUnit.MILLISECONDS.toSeconds(Brawl.getInstance().getGameHandler().getCooldown().get(game) - System.currentTimeMillis())) + CC.YELLOW + " before hosting it again!");
			return;
		}
    	
    	Profile profile = Profile.getByUuid(player.getUniqueId());
    	if(profile.ownsGame(game)) {
    		if(Brawl.getInstance().getGameHandler().getUpcomingGame() != null || Brawl.getInstance().getGameHandler().getActiveGame() != null) {
    			player.sendMessage(ChatColor.RED + "Event has already started.");
    			return;
    		}
    		Brawl.getInstance().getGameHandler().startGame(game, 45, player.getUniqueId());
    		return;
    	}
		player.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR_SMALL);
		player.sendMessage(CC.YELLOW + "You do not have access to " + CC.B_RED + game.getName() + CC.YELLOW + "!");
		player.sendMessage(CC.YELLOW + "Purchase games at our store or complete achievements to open up crates and get rewards.");
		player.sendMessage(CC.GOLD + "Donate at: " + CC.YELLOW + StringUtil.STORE_LINK);
		player.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR_SMALL);
    }
}
