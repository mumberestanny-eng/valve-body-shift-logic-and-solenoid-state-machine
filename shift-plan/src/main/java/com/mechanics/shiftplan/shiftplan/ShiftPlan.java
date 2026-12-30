package com.mechanics.shiftplan.shiftplan;

import com.mechanics.shiftplan.element.Element;
import com.mechanics.shiftplan.exception.IllegalShiftTransitionException;
import com.mechanics.shiftplan.gear.Gear;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;


public record ShiftPlan(Gear from,
                        Gear to,
                        Set<Element> held,
                        Set<Element> applied,
                        Set<Element> released) {

    public ShiftPlan{
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        Objects.requireNonNull(held, "held must not be null");
        Objects.requireNonNull(applied, "applied must not be null");
        Objects.requireNonNull(released, "released must not be null");

        validateTransition(from, to);

        if (held.isEmpty() || applied.isEmpty() || released.isEmpty()) {
            throw new IllegalShiftTransitionException(
                    from, to, "shift plan must contain held, applied, and released elements");
        }

        held = Set.copyOf(held);
        applied = Set.copyOf(applied);
        released = Set.copyOf(released);
    }

    public static ShiftPlan between(Gear from, Gear to){

        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");

        validateTransition(from, to);


        EnumSet<Element> toRelease = EnumSet.copyOf(from.elements());
        toRelease.removeAll(to.elements());

        EnumSet<Element> toApply = EnumSet.copyOf(to.elements());
        toApply.removeAll(from.elements());

        EnumSet<Element> toHold = EnumSet.copyOf(from.elements());
        toHold.retainAll(to.elements());


        return new ShiftPlan(
                from,
                to,
                toHold,
                toApply,
                toRelease
        );
    }

    private static String rejectionReason(Gear from, Gear to) {
        int cmp = to.compareTo(from);
        if (cmp == 0) {
            return "same-gear shift is not allowed";
        }
        if (cmp < 0) {
            return "downshift is not allowed";
        }
        return "skipping gears is not allowed";
    }

    private static void validateTransition(Gear from, Gear to) {
        if (from.nextUp().filter(to::equals).isEmpty()) {
            throw new IllegalShiftTransitionException(from, to, rejectionReason(from, to));
        }
    }

}
