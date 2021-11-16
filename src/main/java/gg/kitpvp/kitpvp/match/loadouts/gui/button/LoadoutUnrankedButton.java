package gg.kitpvp.kitpvp.match.loadouts.gui.button;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.match.Match;
import gg.kitpvp.kitpvp.match.loadouts.MatchLoadout;
import gg.kitpvp.kitpvp.profile.Profile;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.craftbukkit.libs.joptsimple.internal.Strings;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.util.Callback;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class LoadoutUnrankedButton extends Button {
    private MatchLoadout loadout;
    private Callback<MatchLoadout> callback;
    private boolean last;
    private boolean queue;

    @Override
    public String getName(Player player) {
        boolean inQueue = player.getUniqueId() == KitsPlugin.getInstance().getMatchHandler().getMatchUnrankedQueue().get(loadout);
        return (last ? "§eLast: " : "") + ChatColor.GOLD + ChatColor.BOLD + loadout.getName();
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> data = new ArrayList<String>();
        if (callback == null && queue && !loadout.isCustom()) {
//        	  data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 30));
            data.add("");
            data.add(ChatColor.AQUA.toString() + ChatColor.BOLD + ChatColor.UNDERLINE + "Unranked" + ':');
            data.add(ChatColor.GOLD + "   In game: " + ChatColor.WHITE + this.getInGame(loadout));
            data.add(ChatColor.GOLD + "   In queue: " + ChatColor.WHITE + (KitsPlugin.getInstance().getMatchHandler().getMatchUnrankedQueue().get(loadout) != null ? "1" : "0"));
            data.add(ChatColor.GOLD + "   Your elo: " + ChatColor.WHITE + Profile.getByUuid(player.getUniqueId()).getRegularElo().get(loadout.getName()));
            data.add("");
            data.add(ChatColor.YELLOW + "Click here to select " + ChatColor.DARK_AQUA + loadout.getName() + ChatColor.YELLOW + ".");
//        	  data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat('-', 30));
        }

        return data;
    }
    
    public int getInGame(MatchLoadout loadout) {
    	int i = 0;
    	for(Match match : KitsPlugin.getInstance().getMatchHandler().getMatches()) {
    		if(match.getKitType() != loadout) {
    			continue;
    		}
    		i++;
    	}
    	return i;
    }

    @Override
    public Material getMaterial(Player player) {
        return loadout.getIcon();
    }

    @Override
    public byte getDamageValue(Player player) {
        return (byte) (loadout.getIcon() == Material.RAW_FISH ? 3 : (loadout.getIcon() == Material.POTION ? 16421 : 0));
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {
        playSuccess(player);

        if (player.getUniqueId() == KitsPlugin.getInstance().getMatchHandler().getMatchUnrankedQueue().get(loadout)) {
            KitsPlugin.getInstance().getMatchHandler().getMatchUnrankedQueue().remove(loadout);

            player.sendMessage(String.format("§cYou have left the §6%s§e queue.", loadout.getName()));
        } else {
            KitsPlugin.getInstance().getMatchHandler().queueUnranked(player, loadout);
        }


//        if (callback == null && queue && (!loadout.isCustom() || (clickType.isLeftClick() && !clickType.isShiftClick()))) {
//            playSuccess(player);
//
//            if (player.getUniqueId() == KitsPlugin.getInstance().getMatchHandler().getMatchUnrankedQueue().get(loadout)) {
//                KitsPlugin.getInstance().getMatchHandler().getMatchUnrankedQueue().remove(loadout);
//
//                player.sendMessage(String.format("§cYou have left the §6%s§e queue.", loadout.getName()));
//            } else {
//                KitsPlugin.getInstance().getMatchHandler().queueUnranked(player, loadout);
//            }
//        } else if (!loadout.isCustom() || (clickType.isLeftClick() && callback != null)) {
//            callback.callback(loadout);
//        }
//
    }
}
