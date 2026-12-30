package com.mechanics.shiftplan.testsupport;

import com.mechanics.shiftplan.gear.Gear;
import org.junit.jupiter.params.provider.Arguments;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class GearShiftTestFixtures {

    public record GearPair(Gear from, Gear to) {}

    public static final Set<GearPair> LEGAL_PAIRS = Set.of(
            new GearPair(Gear.FIRST, Gear.SECOND),
            new GearPair(Gear.SECOND, Gear.THIRD),
            new GearPair(Gear.THIRD, Gear.FOURTH),
            new GearPair(Gear.FOURTH, Gear.FIFTH)
    );

    private GearShiftTestFixtures() {}

    public static Stream<Arguments> validUpshifts() {
        return LEGAL_PAIRS.stream()
                .map(pair -> Arguments.of(pair.from(), pair.to()));
    }

    public static Stream<Arguments> illegalPairs() {
        List<Arguments> cases = new ArrayList<>();
        Gear[] gears = Gear.values();

        for (Gear from : gears) {
            for (Gear to : gears) {
                GearPair pair = new GearPair(from, to);
                if (!LEGAL_PAIRS.contains(pair)) {
                    cases.add(Arguments.of(from, to));
                }
            }
        }
        return cases.stream();
    }
}
