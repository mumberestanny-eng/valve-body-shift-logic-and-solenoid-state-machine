package com.mechanics.shiftplan.transmissionstate;

import com.mechanics.shiftplan.exception.EventNotAllowedException;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.shiftplan.ShiftPlan;

import java.util.Objects;

public record DrivingState(Gear currentGear) implements TransmissionState {

    public DrivingState{
        Objects.requireNonNull(currentGear, "currentGear must not be null");
    }

    @Override
    public TransmissionState shiftRequested(Gear target) {
        return new ShiftingState(ShiftPlan.between(currentGear, target));
    }

    @Override
    public TransmissionState shiftCompleted() {
        throw new EventNotAllowedException("Cannot complete shift in " + currentGear + " gear, no shift in progress");
    }

    @Override
    public TransmissionState faultDetected(SolenoidFault fault) {
        return new LimpHomeState(fault);
    }
}
