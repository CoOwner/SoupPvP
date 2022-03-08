package net.orbitgames.brawl.kit.stats;

import net.orbitgames.brawl.kit.Kit;
import net.orbitgames.brawl.profile.Profile;
import lombok.AllArgsConstructor;
import lombok.Data;

import com.google.common.base.Function;

@Data
@AllArgsConstructor
public class MetaProperty {
    private Kit kit;
    private String key;
    private double def;

    public double get(Profile data) {
        return (double) data.getStats().getKitStats(kit).getProperties().getOrDefault(key, def);
    }

    public void set(Profile pd, double data) {
        pd.getStats().getKitStats(kit).getProperties().put(key, data);
    }

    public void mod(Profile data, Function<Double, Double> func) {
        set(data, func.apply(get(data)));
    }

}
