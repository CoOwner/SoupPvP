package gg.kitpvp.kitpvp.killstreaks;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.Kit;
import rip.mine.spartan.util.ClassUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.Getter;

import org.bukkit.Bukkit;

public class KillstreakHandler {

    @Getter private List<Killstreak> killstreaks = new ArrayList<>();

    public KillstreakHandler() {
        loadKillstreaks();
    }
    
    public void loadKillstreaks() {
   	 try {
         for (Class killstreakClass : ClassUtils.getClassesInPackage(KitsPlugin.getInstance(), "gg.kitpvp.kitpvp.killstreaks.type")) {
             if (Killstreak.class.isAssignableFrom(killstreakClass)) {
                 Killstreak killstreak = (Killstreak) killstreakClass.newInstance();
                 killstreaks.add(killstreak);

                 Bukkit.getPluginManager().registerEvents(killstreak, KitsPlugin.getInstance());

             }
         }
         Collections.sort(killstreaks);
     } catch (Exception ex) {
         ex.printStackTrace();
     }
    }

    public Killstreak getById(int id) {
        return killstreaks.stream().filter(k -> k.getId() == id).findAny().orElse(null);
    }

    public Killstreak getKillstreakByName(String string) {
        return killstreaks.stream().filter(k -> k.getName().equalsIgnoreCase(string)).findAny().orElse(null);
    }
    
    

    public Killstreak getKillstreakByClass(Class<? extends Killstreak> clazz) {
        return killstreaks.stream().filter(killstreak -> clazz.isAssignableFrom(killstreak.getClass())).findAny().orElse(null);
    }
}
