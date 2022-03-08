package net.orbitgames.brawl.kit.type.additions;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.LCCooldown;
import lombok.Getter;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.kit.item.Armor;
import net.orbitgames.brawl.kit.item.Items;
import net.orbitgames.brawl.region.RegionUtil;
import net.orbitgames.brawl.timers.Timer;
import net.orbitgames.brawl.util.DurationFormatter;
import net.orbitgames.brawl.util.XPBarTimer;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import net.orbitgames.pivot.util.trail.ParticleEffect;
import net.orbitgames.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class Ninja extends Kit {

    @Getter
    private final HashMap<UUID, Integer> shurikenUses = new HashMap<>();

    @Override
    public Material getIcon() {
        return Material.NETHER_STAR;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Throwing shurikens, blinding your",
                "enemies as you attack.",
                "",
                "Gain +30 armor durability per kill!");
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1),
                new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 1)};
    }

    @Override
    public int getCost() {
        return 5000;
    }

    @Override
    public void onSelect(Player player) {
        shurikenUses.remove(player.getUniqueId());
        shurikenUses.put(player.getUniqueId(), 4);
    }


    @Override
    public Armor getArmor() {
        return Armor.of(
                ItemBuilder.of(Material.LEATHER_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 20).color(Color.BLACK).build(),
                ItemBuilder.of(Material.LEATHER_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 20).color(Color.BLACK).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 20).color(Color.BLACK).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 20).color(Color.BLACK).build());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.NETHER_STAR).name(ChatColor.YELLOW + "Shuriken" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GRAY + "Right-click to throw a shuriken").addToLore(ChatColor.GRAY + "that makes people go blind.").amount(4).build()
        );
    }

    @Override
    public int getId() {
        return 20;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();

        if(killer != null && this.hasEquipped(killer)) {
            for(ItemStack item : killer.getInventory().getArmorContents()) {
                if(item != null) {
                    item.setDurability((short) (Math.min(item.getType().getMaxDurability(), item.getDurability() - 30)));
                }
            }
            int remainingUses = shurikenUses.get(killer.getUniqueId()) + 4;
            shurikenUses.replace(killer.getUniqueId(), remainingUses);

            for (ItemStack itemStack : killer.getInventory()) {
                if(itemStack != null && itemStack.getType() == Material.NETHER_STAR) {
                    itemStack.setAmount(Math.max(1, remainingUses));
                    break;
                }
            }

            Bukkit.getScheduler().runTask(Brawl.getInstance(), killer::updateInventory);
            killer.sendMessage(ChatColor.GRAY.toString() + ChatColor.BOLD + "JUSTU! " + ChatColor.YELLOW + "You earned an extra shuriken star, you now have " + remainingUses + " shuriken" + (remainingUses == 1 ? "" : "s left."));

            killer.updateInventory();
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if((event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) && item != null && item.getType() == Material.NETHER_STAR && this.hasEquipped(player)) {
            if (RegionUtil.inSpawn(player)) {
                player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!"); //this.hasEquipped(player), will add that once im done testing out some shit. (If you right click leaderboard it says the message to the left)
                return;
            }

            if (shurikenUses.get(player.getUniqueId()) < 1) {
                player.sendMessage(ChatColor.RED + "You have ran out of shurikens, get a kill to recharge!");
                return;
            }

            if(Timer.hasTimer(player, "Shuriken")) {
                player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Shuriken"), true) + ChatColor.RED + " before using this again!");
                return;
            }

            Item droppedItem = player.getWorld().dropItem(player.getEyeLocation(), new ItemStack(Material.NETHER_STAR));
            droppedItem.setMetadata("Shuriken", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId()));
            droppedItem.setVelocity(player.getEyeLocation().getDirection().multiply(2.20).add(new Vector(0, 0.2, 0)));
            droppedItem.setPickupDelay(Integer.MAX_VALUE);

            player.getLocation().getWorld().playSound(player.getLocation(), Sound.WITHER_SHOOT, 1F, 1F);

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (droppedItem.isOnGround()) {
                        droppedItem.remove();
                        cancel();
//                        player.sendMessage("dead item rip");
                        return;
                    }

                    ParticleEffect.ITEM_CRACK.display(new ParticleEffect.ItemData(Material.NETHER_STAR, (byte) 0), 0, 0, 0, 0, 3, droppedItem.getLocation(), 256);

                    droppedItem.getWorld().playEffect(droppedItem.getLocation(), Effect.HAPPY_VILLAGER, 1);

                    for(Entity entity : droppedItem.getNearbyEntities(1, 1, 1)) {
                        if(entity instanceof Player) {
                            if(entity.getUniqueId().equals(player.getUniqueId()) || RegionUtil.inSpawn((Player) entity)) {
                                continue;
                            }

                            droppedItem.remove();
                            cancel();

                            player.playSound(player.getLocation(), Sound.ANVIL_LAND, 1f, 1f);

                            Player found = (Player) entity;

                            found.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 1)); // 5 seconds
                            found.playSound(player.getLocation(), Sound.ANVIL_LAND, 1f, 1f);
                            found.damage(4, player);
                            break;
                        }
                    }
                }
            }.runTaskTimer(Brawl.getInstance(), 1L, 1L);

            int remainingUses = shurikenUses.get(player.getUniqueId()) - 1;
            item.setAmount(Math.max(1, remainingUses));

            shurikenUses.replace(player.getUniqueId(), remainingUses);
            Timer.addTimer(player.getUniqueId(), "Shuriken", TimeUnit.SECONDS.toMillis(10), true);
//            LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Shuriken", 10L, TimeUnit.SECONDS, Material.NETHER_STAR));
            XPBarTimer.runXpBar(player, 10);
            Bukkit.getScheduler().runTask(Brawl.getInstance(), player::updateInventory);
        }

    }
}