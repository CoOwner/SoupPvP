package net.orbitgames.brawl.match.data;

import java.util.Collection;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import org.bukkit.entity.Damageable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class PostMatchData {

    private WrappedItemStack[] armorContents;
    private WrappedItemStack[] inventoryContents;
    @Getter @Setter private int health;
    @Getter @Setter private Collection<PotionEffect> potionEffects;
    @Getter @Setter private int food;
    @Getter @Setter private int totalHits;
    @Getter @Setter private int longestCombo;
    @Getter @Setter private UUID opponent;
    @Getter @Setter private boolean soup;

    public static PostMatchData fromPlayer(Player player) {
        PostMatchData postMatchData = new PostMatchData();

        
        postMatchData.setArmorContents(player.getInventory().getArmorContents());
        postMatchData.setInventoryContents(player.getInventory().getContents());
        postMatchData.setHealth((int) Math.ceil(((Damageable)player).getHealth()));
        postMatchData.setFood(player.getFoodLevel());
        postMatchData.setPotionEffects(player.getActivePotionEffects());
        postMatchData.setTotalHits(0);
        postMatchData.setSoup(true);
        return (postMatchData);
    }

    public ItemStack[] getArmorContents() {
        return (WrappedItemStack.unbox(armorContents));
    }

    public void setArmorContents(ItemStack[] armorContents) {
        this.armorContents = WrappedItemStack.box(armorContents);
    }

    public ItemStack[] getInventoryContents() {
        return (WrappedItemStack.unbox(inventoryContents));
    }

    public void setInventoryContents(ItemStack[] inventoryContents) {
        this.inventoryContents = WrappedItemStack.box(inventoryContents);
    }

}