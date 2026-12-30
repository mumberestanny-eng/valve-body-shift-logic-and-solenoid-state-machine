package com.mechanics.shiftplan.exception;


import com.mechanics.shiftplan.solenoid.SolenoidFault;

import java.util.Objects;

public class SolenoidFaultException extends ValveBodyShiftLogicException{

    private final SolenoidFault fault;

    public SolenoidFaultException(SolenoidFault fault) {
        super(faultReason(Objects.requireNonNull(fault, "Solenoid fault must not be null")));
        this.fault = fault;
    }

    public SolenoidFault fault() {
        return fault;
    }

    private static String faultReason(SolenoidFault fault) {
        return "Solenoid fault detected: " + fault.solenoid() + " (" + fault.faultKind() + ")";
    }
}
