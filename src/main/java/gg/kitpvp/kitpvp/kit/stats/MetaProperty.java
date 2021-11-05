package gg.kitpvp.kitpvp.kit.stats;

import gg.kitpvp.kitpvp.kit.Kit;
import gg.kitpvp.kitpvp.profile.Profile;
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
