package com.mechanics.shiftplan.transmissionstate;

import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.gear.Gear;

public sealed interface TransmissionState
        permits DrivingState, LimpHomeState, ShiftingState {


    TransmissionState shiftRequested(Gear target);
    TransmissionState shiftCompleted();
    TransmissionState faultDetected(SolenoidFault fault);

}
