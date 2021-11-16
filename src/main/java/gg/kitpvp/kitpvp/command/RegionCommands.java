package gg.kitpvp.kitpvp.command;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.region.Region;
import gg.kitpvp.kitpvp.region.Tag;
import gg.kitpvp.kitpvp.region.select.Selection;
import rip.mine.spartan.command.Command;


import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class RegionCommands {

    @Command(names = { "rg", "region", "rg help", "region help", "rg ?", "region ?"}, permission = "kitpvp.region")
    public static void help(Player sender) {
    	sender.sendMessage("");
    	sender.sendMessage(ChatColor.GOLD + "Region Commands");
    	sender.sendMessage(ChatColor.WHITE + "  /region create <regionName> <regionType>" + ChatColor.GRAY + " (Create a region)");
    	sender.sendMessage(ChatColor.WHITE + "  /region remove <regionName>" + ChatColor.GRAY + " (Remove a region)");
    	sender.sendMessage(ChatColor.WHITE + "  /region list    " + ChatColor.GRAY + " (List all region and region types)");
    	sender.sendMessage(ChatColor.WHITE + "  /region wand" + ChatColor.GRAY + " (Grants region wand)");
    	sender.sendMessage("");
    }
    
    @Command(names = {"rg remove", "region remove"}, permission = "kitpvp.region")
    public static void del(Player sender, @Param(name = "regionName") String name) {
        if (KitsPlugin.getInstance().getRegionHandler().getRegion(name) == null) {
            sender.sendMessage(ChatColor.RED + "Region '" + name + "' does not exist!");

            return;
        }

        KitsPlugin.getInstance().getRegionHandler().deleteRegion(name);
        sender.sendMessage(ChatColor.YELLOW + "You have removed region " + ChatColor.GOLD + name + ChatColor.YELLOW + ".");
        KitsPlugin.getJsonData().saveRegions();
    }

    @Command(names = {"rg wand", "region wand"}, permission = "kitpvp.region")
    public static void regionWand(Player sender) {
    	
        if (sender.getInventory().contains(Selection.SELECTION_WAND)) {
        	sender.sendMessage(ChatColor.RED + "You already have a Region Wand in your inventory");
        	return;
        }
        
        sender.getInventory().addItem(Selection.SELECTION_WAND);
        sender.sendMessage(ChatColor.YELLOW + "You have been given the " + ChatColor.GOLD + "Region Wand" + ChatColor.YELLOW + ".");
    }

    @Command(names = {"rg create", "region create"}, permission = "kitpvp.region")
    public static void create(Player sender, @Param(name = "name") String name, @Param(name = "type") Tag type) {
        Selection sel = Selection.createOrGetSelection(sender);

        if (!sel.isFullObject()) {
            sender.sendMessage(ChatColor.RED + "Please select a region.");
            return;
        }

        Region region = sel.getCuboid();
        region.setName(name);
        region.setType(type);

        if (KitsPlugin.getInstance().getRegionHandler().getRegion(name) != null) {
            sender.sendMessage(ChatColor.RED + "Region '" + name + "' already exists!");

            return;
        }

        KitsPlugin.getInstance().getRegionHandler().addRegion(region);
        sender.sendMessage(ChatColor.YELLOW + "Region " + ChatColor.GOLD + region + ChatColor.YELLOW + " created.");
        KitsPlugin.getJsonData().saveRegions();

    }
    
    @Command(names = {"rg setfirstlocation", "region setfirstlocation"}, permission = "kitpvp.region")
    public static void setFirstLocation(Player sender) {
        Selection selection = Selection.createOrGetSelection(sender);

        selection.setPoint1(sender.getLocation());
        Block clicked = sender.getLocation().getBlock();
        String message = ChatColor.YELLOW + "Set first position set to " + ChatColor.GOLD + "(" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ() + ")" + ChatColor.YELLOW + ".";

        if (selection.isFullObject()) {
            message += ChatColor.GRAY + " (" + selection.getCuboid().volume() + " blocks)";
        }
        sender.sendMessage(message);

    }
    
    @Command(names = {"rg setsecondlocation", "region setsecondlocation"}, permission = "kitpvp.region")
    public static void setSecondLocation(Player sender) {
        Selection selection = Selection.createOrGetSelection(sender);

        selection.setPoint2(sender.getLocation());
        Block clicked = sender.getLocation().getBlock();
        String message = ChatColor.YELLOW + "Set second position set to " + ChatColor.GOLD + "(" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ() + ")" + ChatColor.YELLOW + ".";

        if (selection.isFullObject()) {
            message += ChatColor.GRAY + " (" + selection.getCuboid().volume() + " blocks)";
        }
        sender.sendMessage(message);

    }

    @Command(names = {"rg list", "region list"}, permission = "kitpvp.region")
    public static void list(Player sender) {
    	sender.sendMessage("");
    	sender.sendMessage(ChatColor.GOLD + "Regions Created");
        for (Region reg : KitsPlugin.getInstance().getRegionHandler().getRegions()) {
            String msg = String.format("  §f%s §7(%s) §7- (§f%s, %s, %s§7) §7(§f%s, %s, %s§7)",
                    reg.getName(),
                    reg.getType(),
                    reg.getLowerCorner().getBlockX(),
                    reg.getLowerCorner().getBlockY(),
                    reg.getLowerCorner().getBlockZ(),

                    reg.getUpperCorner().getBlockX(),
                    reg.getUpperCorner().getBlockY(),
                    reg.getUpperCorner().getBlockZ()

            );
            sender.sendMessage(msg);
        }
        sender.sendMessage(ChatColor.GREEN + "Region Types");
        Tag[] values;
        for (int length = (values = Tag.values()).length, i = 0; i < length; ++i) {
            final Tag tag = values[i];
            sender.sendMessage(ChatColor.WHITE + "  " + tag.toString());
        }
        sender.sendMessage("");
    }
}
