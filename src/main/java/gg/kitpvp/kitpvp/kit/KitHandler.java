package gg.kitpvp.kitpvp.kit;

import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.kit.type.defaults.PvP;
import lombok.Getter;
import org.bukkit.Bukkit;
import rip.mine.spartan.util.ClassUtils;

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
             for (Class kitClass : ClassUtils.getClassesInPackage(KitsPlugin.getInstance(), "gg.kitpvp.kitpvp.kit.type.defaults")) {
                 if (Kit.class.isAssignableFrom(kitClass)) {
                     Kit kit = (Kit) kitClass.newInstance();
                     kits.add(kit);

                     Bukkit.getPluginManager().registerEvents(kit, KitsPlugin.getInstance());

                 }
             }
             Collections.sort(kits);
         } catch (Exception ex) {
             ex.printStackTrace();
         }
    	 try {
             for (Class kitClass : ClassUtils.getClassesInPackage(KitsPlugin.getInstance(), "gg.kitpvp.kitpvp.kit.type.additions")) {
                 if (Kit.class.isAssignableFrom(kitClass)) {
                     Kit kit = (Kit) kitClass.newInstance();
                     kits.add(kit);

                     Bukkit.getPluginManager().registerEvents(kit, KitsPlugin.getInstance());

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
