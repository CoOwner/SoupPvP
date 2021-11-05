package gg.kitpvp.kitpvp.match.loadouts.builder.functions;

import gg.kitpvp.kitpvp.match.loadouts.builder.CustomPart;
import gg.kitpvp.kitpvp.match.loadouts.builder.values.CustomBooleanValue;
import gg.kitpvp.kitpvp.match.loadouts.builder.values.CustomValue;

import com.google.common.base.Function;

public class EnabledPartFunction implements Function<CustomPart<Boolean>, Boolean> {

    @Override
    public Boolean apply(CustomPart customPart) {
        CustomValue cv = customPart.getCurrentPrimary();

        return cv instanceof CustomBooleanValue && ((CustomBooleanValue) cv).getData();
    }
}
