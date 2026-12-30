package com.mechanics.shiftplan.exception;

import com.mechanics.shiftplan.gear.Gear;

public class IllegalShiftTransitionException extends ValveBodyShiftLogicException {

    private final Gear from;
    private final Gear to;

    public IllegalShiftTransitionException(Gear from, Gear to, String reason) {
        super(buildMessage(from, to, reason));
        this.from = from;
        this.to = to;
    }

    private static String buildMessage(Gear from, Gear to, String reason) {
        return "Illegal shift transition from " + from + " to " + to + ": " + reason;
    }

    public Gear from() { return from; }
    public Gear to() { return to; }
}
