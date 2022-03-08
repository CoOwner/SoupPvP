package net.orbitgames.brawl.kit.menu.button;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.kit.stats.KitStatistics;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import net.orbitgames.spartan.menu.Button;

import java.util.ArrayList;
import java.util.List;

public class KitButton extends Button {

    private final Kit kit;
    private final String ownKitMsg;
    private final boolean executeClick;

    public KitButton(Kit kit) {
        this(kit, null, true);
    }

    public KitButton(Kit kit, String ownKitMsg, boolean executeClick) {
        this.kit = kit;
        this.ownKitMsg = ownKitMsg;
        this.executeClick = executeClick;
    }

    @Override
    public String getName(Player player) {
        return (player.hasPermission("kit." + kit.getName()) ? ChatColor.GREEN : ChatColor.RED) + kit.getName();
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> lore = new ArrayList<>();
        lore.add(CC_SOUP.translate(ChatColor.BLUE + CC_SOUP.getSB_BARLONG()));


        if (!player.hasPermission("kit." + kit.getName())) {
            lore.add(ChatColor.AQUA + "PRICE: " + ChatColor.DARK_GREEN + "$" + ChatColor.GREEN + kit.getCost());
            lore.add(CC_SOUP.getMENU_BAR());

        }

        for (String descriptionLine : kit.getDescription()) {
            lore.add(ChatColor.GRAY + descriptionLine);
        }

        /*
        lore.add(CC.getMENU_BAR());
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
        if (player.hasPermission("kit." + kit.getName())) {
            lore.add(ChatColor.GREEN + ChatColor.BOLD.toString() + ChatColor.UNDERLINE + ChatColor.ITALIC + "Click to select");
        } else {
            if (kitPvPProfile.getCoins() < kit.getCost()) {
                lore.add(ChatColor.RED + "ERROR: " + ChatColor.YELLOW + "Insufficient coins!");
            } else {
                lore.add(ChatColor.RED + ChatColor.BOLD.toString() + ChatColor.UNDERLINE + ChatColor.ITALIC + "Click to purchase");
            }
        }*/

        Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());

        lore.add("");

        KitStatistics statistics = kitPvPProfile.getStats().getKitStats(kit);

        lore.add(ChatColor.GRAY + " » " + ChatColor.GREEN + "Kills: " + ChatColor.RESET + statistics.getKills());
        lore.add(ChatColor.GRAY + " » " + ChatColor.RED + "Deaths: " + ChatColor.RESET + statistics.getDeaths());
        lore.add(ChatColor.GRAY + " » " + ChatColor.DARK_GREEN + "Uses: " + ChatColor.RESET + statistics.getUses());


        if (kit.isDisabled()) {
            lore.add("");
            lore.add(ChatColor.DARK_RED + ChatColor.BOLD.toString() + "NOTE:");
            lore.add(ChatColor.YELLOW + "This kit is disabled, but since you have");
            lore.add(ChatColor.YELLOW + "permission to bypass it will still appear");
            lore.add(ChatColor.YELLOW + "for debug purposes.");
        }

        lore.add("");
        lore.add(ChatColor.GRAY + "» " + (player.hasPermission("kit." + kit.getName()) ? ChatColor.GREEN + (this.ownKitMsg != null ? this.ownKitMsg : "Click to select this kit") : ChatColor.RED + "You do not own this kit!") + ChatColor.GRAY + " «");
        lore.add(CC_SOUP.translate(ChatColor.BLUE + CC_SOUP.getSB_BARLONG()));
        return lore;
    }

    @Override
    public Material getMaterial(Player player) {
        return kit.getIcon();
    }

    @Override
    public byte getDamageValue(Player player) {
        return kit.getIconData();
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {
        if(!this.executeClick) {
            return;
        }

        Profile kitPvPProfile = Profile.getByUuid(player.getUniqueId());

        if (player.hasPermission("kit." + kit.getName())) {
            kit.applyKit(player);
            if (player.hasMetadata("CopyCat") && !kitPvPProfile.getSelectedKit().equals("CopyCat")) {
                player.removeMetadata("CopyCat", Brawl.getInstance());
            }
            player.closeInventory();
        } else if (!player.hasPermission("kit." + kit.getName())) {
            if (kit.isFree()) {
                player.sendMessage(ChatColor.RED + "Kit is 'free', please contact an admin for this issue. (Line 75 KitButton.java)");
                return;
            }

            if (kitPvPProfile.getCoins() < kit.getCost()) {
                player.sendMessage(ChatColor.RED + "You don't have enough coins for this.");
                return;
            }

            if (kitPvPProfile.getCoins() >= kit.getCost()) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "addperm " + player.getName() + " kit." + kit.getName());

                player.sendMessage(ChatColor.GOLD + kit.getName() + ChatColor.YELLOW + " has successfully been purchased!");
                kitPvPProfile.setCoins(kitPvPProfile.getCoins() - kit.getCost());
            }
        }
    }
}