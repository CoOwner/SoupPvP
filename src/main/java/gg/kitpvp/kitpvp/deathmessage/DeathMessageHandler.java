package gg.kitpvp.kitpvp.deathmessage;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.deathmessage.listeners.DamageListener;
import gg.kitpvp.kitpvp.deathmessage.objects.Damage;
import gg.kitpvp.kitpvp.deathmessage.trackers.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeathMessageHandler {

    private static final Map<String, List<Damage>> damage = new HashMap<>();

    public static void init() {
        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new DamageListener(), KitsPlugin.getInstance());

        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new GeneralTracker(), KitsPlugin.getInstance());
        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new PVPTracker(), KitsPlugin.getInstance());
        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new EntityTracker(), KitsPlugin.getInstance());
        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new FallTracker(), KitsPlugin.getInstance());
        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new ArrowTracker(), KitsPlugin.getInstance());
        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new VoidTracker(), KitsPlugin.getInstance());
        KitsPlugin.getInstance().getServer().getPluginManager().registerEvents(new BurnTracker(), KitsPlugin.getInstance());
    }

    public static List<Damage> getDamage(Player player) {
        return (damage.get(player.getName()));
    }

    public static void addDamage(Player player, Damage addedDamage) {
        if (!damage.containsKey(player.getName())) {
            damage.put(player.getName(), new ArrayList<>());
        }

        List<Damage> damageList = damage.get(player.getName());

        while (damageList.size() > 30) {
            damageList.remove(0);
        }

        damageList.add(addedDamage);
    }

    public static void clearDamage(Player player) {
        damage.remove(player.getName());
    }
}