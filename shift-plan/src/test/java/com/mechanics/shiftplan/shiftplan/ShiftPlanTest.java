package com.mechanics.shiftplan.shiftplan;

import com.mechanics.shiftplan.element.Element;
import com.mechanics.shiftplan.exception.IllegalShiftTransitionException;
import com.mechanics.shiftplan.gear.Gear;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;


class ShiftPlanTest {


    @ParameterizedTest
    @MethodSource("upshifts")
    void upshiftPlanMatchesManual(
            Gear from,
            Gear to,
            Set<Element> held,
            Set<Element> applied,
            Set<Element> released
    ) {
        ShiftPlan plan = ShiftPlan.between(from, to);

        assertThat(plan.held()).containsExactlyInAnyOrderElementsOf(held);
        assertThat(plan.applied()).containsExactlyInAnyOrderElementsOf(applied);
        assertThat(plan.released()).containsExactlyInAnyOrderElementsOf(released);
    }

    @ParameterizedTest
    @MethodSource("upshifts")
    void upshiftAppliesAndReleasesExactlyOneElement(Gear from, Gear to){
        ShiftPlan plan = ShiftPlan.between(from, to);

        assertAll(
                () -> assertEquals(1, plan.applied().size(), "expected exactly one oncoming element"),
                () -> assertEquals(1, plan.released().size(), "expected exactly one off-going element")
        );
    }

    static Stream<Arguments> upshifts() {
        return Stream.of(
                // FIRST {K3, B1, B2} -> SECOND {K3, B2, K1}
                Arguments.of(
                        Gear.FIRST, Gear.SECOND,
                        Set.of(Element.K3, Element.B2),
                        Set.of(Element.K1),
                        Set.of(Element.B1)
                ),
                // SECOND {K3, B2, K1} -> THIRD {K1, B2, K2}
                Arguments.of(
                        Gear.SECOND, Gear.THIRD,
                        Set.of(Element.K1, Element.B2),
                        Set.of(Element.K2),
                        Set.of(Element.K3)
                ),
                // THIRD {K1, B2, K2} -> FOURTH {K1, K2, K3}
                Arguments.of(
                        Gear.THIRD, Gear.FOURTH,
                        Set.of(Element.K1, Element.K2),
                        Set.of(Element.K3),
                        Set.of(Element.B2)
                ),
                // FOURTH {K1, K2, K3} -> FIFTH {K2, K3, B1}
                Arguments.of(
                        Gear.FOURTH, Gear.FIFTH,
                        Set.of(Element.K2, Element.K3),
                        Set.of(Element.B1),
                        Set.of(Element.K1)
                )
        );
    }

    @Test
    void validClutchToClutchFromSecondToThird() {
        ShiftPlan plan = ShiftPlan.between(Gear.SECOND, Gear.THIRD);

        assertThat(plan.from()).isEqualTo(Gear.SECOND);
        assertThat(plan.to()).isEqualTo(Gear.THIRD);
        assertThat(plan.held()).containsExactlyInAnyOrder(Element.K1, Element.B2);
        assertThat(plan.applied()).containsExactlyInAnyOrder(Element.K2);
        assertThat(plan.released()).containsExactlyInAnyOrder(Element.K3);
    }

    // --- Gear data tests ---

    @ParameterizedTest
    @MethodSource("gearElements")
    void gearHasExpectedElements(Gear gear, Set<Element> expected) {
        assertThat(gear.elements()).containsExactlyInAnyOrderElementsOf(expected);
    }

    static Stream<Arguments> gearElements() {
        return Stream.of(
                Arguments.of(Gear.FIRST, Set.of(Element.K3, Element.B1, Element.B2)),
                Arguments.of(Gear.SECOND, Set.of(Element.K3, Element.B2, Element.K1)),
                Arguments.of(Gear.THIRD, Set.of(Element.K1, Element.B2, Element.K2)),
                Arguments.of(Gear.FOURTH, Set.of(Element.K1, Element.K2, Element.K3)),
                Arguments.of(Gear.FIFTH, Set.of(Element.K2, Element.K3, Element.B1))
        );
    }

    // --- Immutability tests ---

    @ParameterizedTest
    @EnumSource(Gear.class)
    void gearElementsAreUnmodifiable(Gear gear) {
        assertThatThrownBy(() -> gear.elements().add(Element.B1))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shiftPlanSetsAreUnmodifiable() {
        ShiftPlan plan = ShiftPlan.between(Gear.FIRST, Gear.SECOND);

        assertThatThrownBy(() -> plan.held().add(Element.B1))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> plan.applied().add(Element.B1))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> plan.released().add(Element.B1))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    // --- Call-twice test ---

    @Test
    void callingBetweenTwiceReturnsEqualPlansWithoutMutatingState() {
        ShiftPlan first = ShiftPlan.between(Gear.SECOND, Gear.THIRD);
        ShiftPlan second = ShiftPlan.between(Gear.SECOND, Gear.THIRD);

        assertThat(second).isEqualTo(first);
    }



    @ParameterizedTest
    @MethodSource("com.mechanics.shiftplan.testsupport.GearShiftTestFixtures#illegalPairs")
    void rejectsIllegalDownshifts(Gear from, Gear to) {
        assertThatThrownBy(() -> ShiftPlan.between(from, to))
                .isInstanceOf(IllegalShiftTransitionException.class);
    }


    @ParameterizedTest
    @MethodSource("illegalPairsWithReason")
    void rejectsIllegalTransitionsWithAccurateMessage(
            Gear from, Gear to, String expectedReason) {
        IllegalShiftTransitionException ex = assertThrows(
                IllegalShiftTransitionException.class,
                () -> ShiftPlan.between(from, to)
        );

        assertEquals(from, ex.from());
        assertEquals(to, ex.to());
        assertThat(ex.getMessage()).contains(expectedReason);
    }

    static Stream<Arguments> illegalPairsWithReason() {
        return Stream.of(
                Arguments.of(Gear.FIRST, Gear.FIRST, "same-gear shift is not allowed"),
                Arguments.of(Gear.FIRST, Gear.FIFTH, "skipping gears is not allowed"),
                Arguments.of(Gear.THIRD, Gear.SECOND, "downshift is not allowed")
        );
    }

    @Test
    void constructorRejectsIllegalGearTransition() {
        IllegalShiftTransitionException ex = assertThrows(
                IllegalShiftTransitionException.class,
                () -> new ShiftPlan(
                        Gear.FIRST,
                        Gear.FIFTH,
                        Set.of(Element.K1),
                        Set.of(Element.K2),
                        Set.of(Element.B1)
                )
        );

        assertThat(ex.from()).isEqualTo(Gear.FIRST);
        assertThat(ex.to()).isEqualTo(Gear.FIFTH);
        assertThat(ex.getMessage()).contains("skipping gears is not allowed");
    }
}