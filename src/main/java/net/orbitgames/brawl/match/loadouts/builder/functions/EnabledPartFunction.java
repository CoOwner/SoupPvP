package net.orbitgames.brawl.match.loadouts.builder.functions;

import net.orbitgames.brawl.match.loadouts.builder.CustomPart;
import net.orbitgames.brawl.match.loadouts.builder.values.CustomBooleanValue;
import net.orbitgames.brawl.match.loadouts.builder.values.CustomValue;

import com.google.common.base.Function;

public class EnabledPartFunction implements Function<CustomPart<Boolean>, Boolean> {

    @Override
    public Boolean apply(CustomPart customPart) {
        CustomValue cv = customPart.getCurrentPrimary();

        return cv instanceof CustomBooleanValue && ((CustomBooleanValue) cv).getData();
    }
}
