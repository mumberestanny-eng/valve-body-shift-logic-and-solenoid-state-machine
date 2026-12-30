package com.mechanics.shiftplan.states;

import com.mechanics.shiftplan.exception.EventNotAllowedException;
import com.mechanics.shiftplan.fault.FaultKind;
import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.solenoid.Solenoid;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.transmissionstate.LimpHomeState;
import com.mechanics.shiftplan.transmissionstate.TransmissionState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LimpHomeStateTest {

    @ParameterizedTest
    @EnumSource(Gear.class)
    void requestShiftUp_inLimpHomeState_throwEventNotAllowed(Gear target) {
        Solenoid faultSolenoid = Solenoid.SS3;
        TransmissionState limpHomeState =
                new LimpHomeState(new SolenoidFault(faultSolenoid, FaultKind.OPEN_CIRCUIT));

        assertThatThrownBy(() -> limpHomeState.shiftRequested(target))
                .isInstanceOf(EventNotAllowedException.class)
                .hasMessageContaining(faultSolenoid.name());
    }


    @Test
    void shiftCompleted_inLimpHomeState_returnsSameInstance() {
        SolenoidFault fault = new SolenoidFault(Solenoid.SS2, FaultKind.SHORT_CIRCUIT);
        LimpHomeState state = new LimpHomeState(fault);

        assertThat(state.shiftCompleted()).isSameAs(state);
        assertThat(state.fault()).isEqualTo(fault);
    }


    @Test
    void faultDetected_inLimpHomeState_ignoresSecondFaultAndKeepsFirst() {
        SolenoidFault firstFault = new SolenoidFault(Solenoid.SS2, FaultKind.SHORT_CIRCUIT);
        SolenoidFault secondFault = new SolenoidFault(Solenoid.SS3, FaultKind.OPEN_CIRCUIT);

        LimpHomeState limpHomeState = new LimpHomeState(firstFault);
        TransmissionState result = limpHomeState.faultDetected(secondFault);

        assertThat(result).isSameAs(limpHomeState);
        assertThat(limpHomeState.fault()).isEqualTo(firstFault);
    }
}