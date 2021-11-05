package gg.kitpvp.kitpvp.settings.buttons;

import com.google.common.collect.Lists;
import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.util.CC_SOUP;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import rip.mine.spartan.menu.Button;

import java.util.List;

public class DeathMessageButton extends Button {

    @Override
    public String getName(Player player) {
        return CC_SOUP.translate("&6&lDeath Messages");
    }

    @Override
    public List<String> getDescription(Player player) {
        Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
        List<String> lore = Lists.newArrayList();
        lore.add(CC_SOUP.translate("&7Click to toggle death messages."));
        lore.add("");
        lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isDeathMessages() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Visible"));
        lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isDeathMessages() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&c " : "") + "Not Visible"));
        lore.add("");
//                lore.add(CC_SOUP.translate("&c&lNOTE: &eThis setting includes the &lrating &edeath messages."));
        return lore;
    }

    @Override
    public void clicked(Player player, int slot, ClickType clickType) {
        Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());
        kitPvPProfile.setDeathMessages(!kitPvPProfile.isDeathMessages());
        kitPvPProfile.save();
    }

    @Override
    public Material getMaterial(Player player) {
        return Material.SKULL_ITEM;
    }

    @Override
    public byte getDamageValue(Player player) {
        return 1;
    }
}
