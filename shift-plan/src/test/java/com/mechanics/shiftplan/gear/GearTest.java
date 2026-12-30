package com.mechanics.shiftplan.gear;


import com.mechanics.shiftplan.element.Element;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GearTest {

    @Test
    void nextUpChainCoversAllGearsAndEndsAtTop() {
        List<Gear> visited = new ArrayList<>();
        Optional<Gear> current = Optional.of(Gear.FIRST);

        while (current.isPresent()) {
            Gear gear = current.get();
            assertThat(visited).doesNotContain(gear); // catches cycles
            visited.add(gear);
            current = gear.nextUp();
        }

        assertThat(visited).containsExactlyInAnyOrder(Gear.values());
        assertThat(Gear.FIFTH.nextUp()).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("expectedElements")
    void elementsMatchExpectedSetForEachGear(Gear gear, Set<Element> expected) {
        assertThat(gear.elements()).containsExactlyInAnyOrderElementsOf(expected);
    }

    static Stream<Arguments> expectedElements() {
        return Stream.of(
                Arguments.of(Gear.FIRST, EnumSet.of(Element.K3, Element.B1, Element.B2)),
                Arguments.of(Gear.SECOND, EnumSet.of(Element.K3, Element.B2, Element.K1)),
                Arguments.of(Gear.THIRD, EnumSet.of(Element.K1, Element.B2, Element.K2)),
                Arguments.of(Gear.FOURTH, EnumSet.of(Element.K1, Element.K2, Element.K3)),
                Arguments.of(Gear.FIFTH, EnumSet.of(Element.K2, Element.K3, Element.B1))
        );
    }

    @ParameterizedTest
    @EnumSource(Gear.class)
    void elementsSetIsUnmodifiable(Gear gear) {
        Set<Element> elements = gear.elements();

        assertThatThrownBy(() -> elements.add(Element.B1))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void nextUpMatchesAdjacentValuesOrder() {
        Gear[] gears = Gear.values();

        for (int i = 0; i < gears.length - 1; i++) {
            assertThat(gears[i].nextUp()).contains(gears[i + 1]);
        }
        assertThat(gears[gears.length - 1].nextUp()).isEmpty();
    }
}