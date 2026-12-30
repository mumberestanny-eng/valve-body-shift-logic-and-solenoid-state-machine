package com.mechanics.shiftplan.transmissionstate;

import com.mechanics.shiftplan.exception.EventNotAllowedException;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.shiftplan.ShiftPlan;

import java.util.Objects;

public record ShiftingState(ShiftPlan plan) implements TransmissionState {

    public ShiftingState {
        Objects.requireNonNull(plan, "shifting plan must not be null");
    }

    @Override
    public TransmissionState shiftRequested(Gear target) {
        throw new EventNotAllowedException("Cannot request a shift to "+ target +" because there's already a shift in progress");
    }

    @Override
    public TransmissionState shiftCompleted() {
        return new DrivingState(plan.to());
    }

    @Override
    public TransmissionState faultDetected(SolenoidFault fault) {
        return new LimpHomeState(fault);
    }
}
