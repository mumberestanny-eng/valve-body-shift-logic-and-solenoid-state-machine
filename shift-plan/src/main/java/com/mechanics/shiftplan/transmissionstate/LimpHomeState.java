package com.mechanics.shiftplan.transmissionstate;

import com.mechanics.shiftplan.exception.EventNotAllowedException;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.gear.Gear;

import java.util.Objects;

public record LimpHomeState(SolenoidFault fault) implements TransmissionState {

    public LimpHomeState{

        Objects.requireNonNull(fault, "fault detected must not be null");
    }

    @Override
    public TransmissionState shiftRequested(Gear target) {
        throw new EventNotAllowedException("Cannot request a shift to: "+ target +" due to " + fault);
    }

    @Override
    public TransmissionState shiftCompleted() {
        return this;
    }

    @Override
    public TransmissionState faultDetected(SolenoidFault fault) {
        return this;
    }
}
