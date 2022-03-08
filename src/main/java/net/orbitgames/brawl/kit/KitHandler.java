package net.orbitgames.brawl.kit;

import net.orbitgames.brawl.kit.type.defaults.PvP;
import net.orbitgames.brawl.Brawl;
import lombok.Getter;
import org.bukkit.Bukkit;
import net.orbitgames.spartan.util.ClassUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KitHandler {
    @Getter private List<Kit> kits = new ArrayList<>();

    public KitHandler() {
        loadKits();
    }

    @SuppressWarnings("unchecked")
	public void loadKits() {
    	 try {
             for (Class kitClass : ClassUtils.getClassesInPackage(Brawl.getInstance(), "net.orbitgames.brawl.kit.type.defaults")) {
                 if (Kit.class.isAssignableFrom(kitClass)) {
                     Kit kit = (Kit) kitClass.newInstance();
                     kits.add(kit);

                     kit.setup();
                     Bukkit.getPluginManager().registerEvents(kit, Brawl.getInstance());

                 }
             }
             Collections.sort(kits);
         } catch (Exception ex) {
             ex.printStackTrace();
         }
    	 try {
             for (Class kitClass : ClassUtils.getClassesInPackage(Brawl.getInstance(), "net.orbitgames.brawl.kit.type.additions")) {
                 if (Kit.class.isAssignableFrom(kitClass)) {
                     Kit kit = (Kit) kitClass.newInstance();
                     kits.add(kit);

                     kit.setup();
                     Bukkit.getPluginManager().registerEvents(kit, Brawl.getInstance());

                 }
             }
             Collections.sort(kits);
         } catch (Exception ex) {
             ex.printStackTrace();
         }
    }

    public Kit getById(int id) {
        return kits.stream().filter(k -> k.getId() == id).findAny().orElse(null);
    }

    public Kit getKitByName(String string) {
        return kits.stream().filter(k -> k.getName().equalsIgnoreCase(string)).findAny().orElse(null);
    }
    
    

    public Kit getKitByClass(Class<? extends Kit> clazz) {
        return kits.stream().filter(kit -> clazz.isAssignableFrom(kit.getClass())).findAny().orElse(null);
    }

    public Kit getDefault() {
        return getKitByClass(PvP.class);
    }
}
