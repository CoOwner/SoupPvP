package net.orbitgames.brawl.match.loadouts.builder.functions;

import net.orbitgames.brawl.match.loadouts.builder.CustomPart;

import com.google.common.base.Function;

public class AmountPartFunction implements Function<CustomPart<Integer>, Integer> {

    @Override
    public Integer apply(CustomPart customPart) {
        return customPart.getCurrentPrimary().getIntData();
    }
}
