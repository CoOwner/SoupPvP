package net.orbitgames.brawl.kit;

import net.orbitgames.brawl.kit.item.Armor;
import net.orbitgames.brawl.kit.item.Items;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.util.CC_SOUP;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import net.orbitgames.brawl.util.XPBarTimer;

import java.util.List;

public abstract class Kit implements Listener, Comparable {

	@Getter @Setter private boolean disabled = false;

    public final boolean hasEquipped(Player player) {
        Profile pd = Profile.getByPlayer(player);

        return pd.getSelectedKit() == this && !pd.isDuelMode(); //disable build mode if you want arcade to work
    }

    public void setup() {

    }

    public final void applyKit(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        for (PotionEffect potion : player.getActivePotionEffects()) {
            player.removePotionEffect(potion.getType());
        }

        XPBarTimer.remove(player.getPlayer());
        onSelect(player);

        player.sendMessage(CC_SOUP.getMENU_BAR());
        player.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "Kit Applied");
        player.sendMessage("");
        player.sendMessage(ChatColor.YELLOW + " Kit: " + ChatColor.GRAY + this.getName());
        player.sendMessage("");
        player.sendMessage(ChatColor.YELLOW + " Description: ");
        player.sendMessage(ChatColor.GRAY.toString() + this.getDescription());
        player.sendMessage(CC_SOUP.getMENU_BAR());

        Armor armor = getArmor();
        Items items = getItems();

        if (armor != null) {
            armor.apply(player);
        }

        if (items != null) {
            player.getInventory().addItem(items.getItems());
        }

        if (getPotionEffects() != null) {
            for (PotionEffect pe : getPotionEffects()) {
                player.addPotionEffect(pe, true);
            }
        }

        while (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(new ItemStack(Material.MUSHROOM_SOUP));
        }

        player.getInventory().setHeldItemSlot(0);

        Profile pd = Profile.getByUuid(player.getUniqueId());

        pd.setCustomInv(false);
        pd.setDuelMode(false);
        pd.setLastKit(this);
        pd.setSelectedKit(this);

        pd.getStats().getKitStats(this).setUses(pd.getStats().getKitStats(this).getUses() + 1);

        player.setWalkSpeed(0.2F); //speed change

//        if(player.hasMetadata("CopyCat")) {
//            player.removeMetadata("CopyCat", Brawl.getInstance());
//        }

        if (player.getMaxHealth() >= 21 && !pd.getSelectedKit().getName().equalsIgnoreCase("Tank")) {
            player.setMaxHealth(20);
        }
        pd.save();
    }

    public final void applyKitnoMSG(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        for (PotionEffect potion : player.getActivePotionEffects()) {
            player.removePotionEffect(potion.getType());
        }

        XPBarTimer.remove(player.getPlayer());
        onSelect(player);

        Armor armor = getArmor();
        Items items = getItems();

        if (armor != null) {
            armor.apply(player);
        }

        if (items != null) {
            player.getInventory().addItem(items.getItems());
        }

        if (getPotionEffects() != null) {
            for (PotionEffect pe : getPotionEffects()) {
                player.addPotionEffect(pe, true);
            }
        }

        while (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(new ItemStack(Material.MUSHROOM_SOUP));
        }

        player.getInventory().setHeldItemSlot(0);

        Profile pd =  Profile.getByUuid(player.getUniqueId());

        pd.setCustomInv(false);
        pd.setDuelMode(false);
        pd.setLastKit(this);
        pd.setSelectedKit(this);

        pd.getStats().getKitStats(this).setUses(pd.getStats().getKitStats(this).getUses() + 1);

        player.setWalkSpeed(0.2F); //speed change

//        if(player.hasMetadata("CopyCat")) {
//            player.removeMetadata("CopyCat", Brawl.getInstance());
//        }

        if (player.getMaxHealth() >= 21 && !pd.getSelectedKit().getName().equalsIgnoreCase("Tank")) {
            player.setMaxHealth(20);
        }

        pd.save();
    }

    public final void applyDuel(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        for (PotionEffect potion : player.getActivePotionEffects()) {
            player.removePotionEffect(potion.getType());
        }

        onSelect(player);

        player.sendMessage(ChatColor.YELLOW + "You have chosen the " + ChatColor.GOLD + getName() + ChatColor.YELLOW + " kit.");

        Armor armor = getArmor();
        Items items = getItems();

        if (armor != null) {
            armor.apply(player);
        }

        if (items != null) {
            player.getInventory().addItem(items.getItems());
        }

        if (getPotionEffects() != null) {
            for (PotionEffect pe : getPotionEffects()) {
                player.addPotionEffect(pe, true);
            }
        }

        while (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(new ItemStack(Material.MUSHROOM_SOUP));
        }

        player.getInventory().setHeldItemSlot(0);

        Profile pd =  Profile.getByUuid(player.getUniqueId());

        pd.setCustomInv(false);
        pd.setDuelMode(true);
        pd.setSelectedKit(null); //use "pd.setSelectedKit(this);" if you want arcade to work
        pd.setSpawnProt(false);

        pd.save();
    }

    @Override
    public final int compareTo(Object kit) {
        if (kit instanceof Kit) {
            return Integer.valueOf(getId()).compareTo(((Kit) kit).getId());
        }
        return -1;
    }

    public boolean isFree() {
        return false;
    }

    public String getName() {
        return getClass().getSimpleName();
    }

    public abstract Material getIcon();

    public abstract List<String> getDescription();

    public abstract int getId();

    public byte getIconData() {
        return (byte) 0;
    }

    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{};
    }

    public abstract Armor getArmor();

    public abstract Items getItems();

    public abstract int getCost();

    public abstract void onSelect(Player player);

}
