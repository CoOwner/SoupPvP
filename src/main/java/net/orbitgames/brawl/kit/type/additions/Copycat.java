package net.orbitgames.brawl.kit.type.additions;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.kit.item.Armor;
import net.orbitgames.brawl.kit.item.Items;
import net.orbitgames.brawl.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import net.orbitgames.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;

public class Copycat extends Kit {

    @Override
    public Material getIcon() {
        return Material.MONSTER_EGG;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Start with the basic PvP Kit",
                "then after every kill you will",
                "receive your victim’s kit");
    }

    public byte getIconData() {
        return (byte) 98;
    }

    @Override
    public int getCost() {
        return 2500;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("CopyCat", new FixedMetadataValue(Brawl.getInstance(), null));
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public Armor getArmor() {
        return Armor.of(Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS);
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public int getId() {
        return 22;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        Player killer = player.getKiller();

        if(killer != null && killer.hasMetadata("CopyCat")) {
            Profile profile = Profile.getByUuid(player.getUniqueId());

            killer.playSound(killer.getLocation(), Sound.CAT_MEOW, 1F, 1F);

            if (profile.getSelectedKit() != null) {
                profile.getSelectedKit().applyKitnoMSG(killer);
            }

            Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                Profile killerProfile = Profile.getByUuid(killer.getUniqueId());
                killerProfile.setLastKit(this);
                killerProfile.save();
            }, 10L);

            Bukkit.getScheduler().scheduleSyncDelayedTask(Brawl.getInstance(), new Runnable() {
                public void run() {
                    if (player.hasMetadata("CopyCat")) {
                        player.playSound(player.getLocation(), Sound.CAT_HISS, 1F, 1F);
                    }
                }
            }, 40L);
        }

        if(player.hasMetadata("CopyCat")) {
            player.removeMetadata("CopyCat", Brawl.getInstance());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if(player.hasMetadata("CopyCat")) {
            player.removeMetadata("CopyCat", Brawl.getInstance());
        }
    }
}
