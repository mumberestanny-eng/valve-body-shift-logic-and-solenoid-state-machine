package com.mechanics.shiftplan.solenoid;

import com.mechanics.shiftplan.fault.FaultKind;

import java.util.Objects;

public record SolenoidFault(Solenoid solenoid, FaultKind faultKind) {

    public SolenoidFault{
        Objects.requireNonNull(solenoid, "Solenoid must not be null");
        Objects.requireNonNull(faultKind, "FaultKind must not be null");
    }
}
