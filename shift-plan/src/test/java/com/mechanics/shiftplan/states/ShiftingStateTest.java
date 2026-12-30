package com.mechanics.shiftplan.states;

import com.mechanics.shiftplan.exception.EventNotAllowedException;
import com.mechanics.shiftplan.fault.FaultKind;
import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.shiftplan.ShiftPlan;
import com.mechanics.shiftplan.solenoid.Solenoid;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.transmissionstate.DrivingState;
import com.mechanics.shiftplan.transmissionstate.LimpHomeState;
import com.mechanics.shiftplan.transmissionstate.ShiftingState;
import com.mechanics.shiftplan.transmissionstate.TransmissionState;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;



class ShiftingStateTest {


    @ParameterizedTest
    @MethodSource("com.mechanics.shiftplan.testsupport.GearShiftTestFixtures#validUpshifts")
    void requestedAShift_inShiftingState_throwEventNotAllowed(Gear currentGear, Gear targetGear) {
        ShiftingState shiftingState = new ShiftingState(ShiftPlan.between(currentGear, targetGear));

        assertThatThrownBy(() -> shiftingState.shiftRequested(targetGear))
                .isInstanceOf(EventNotAllowedException.class)
                .hasMessageContaining("already a shift in progress");
    }


    @ParameterizedTest
    @MethodSource("com.mechanics.shiftplan.testsupport.GearShiftTestFixtures#validUpshifts")
    void shiftCompleted_inShiftingState_returnsToDrivingStateAtTargetGear(Gear currentGear, Gear targetgear) {

        ShiftPlan plan = ShiftPlan.between(currentGear, targetgear);
        ShiftingState shiftingState = new ShiftingState(ShiftPlan.between(currentGear, targetgear));
        assertThat(shiftingState.shiftCompleted())
                .isEqualTo(new DrivingState(plan.to()));
    }

    @ParameterizedTest
    @MethodSource("com.mechanics.shiftplan.testsupport.GearShiftTestFixtures#validUpshifts")
    void faultDetected_inShiftingState_transitionInLimpHomeState(Gear currentGear, Gear targetGear) {

        TransmissionState shiftingState = new ShiftingState(ShiftPlan.between(currentGear, targetGear));

        Solenoid solenoid = Solenoid.SS2;
        FaultKind faultKind = FaultKind.SHORT_CIRCUIT;

        TransmissionState nextState = shiftingState.faultDetected(new SolenoidFault(solenoid, faultKind));

        assertThat(nextState).isInstanceOf(LimpHomeState.class);
        LimpHomeState limpHome = (LimpHomeState) nextState;
        assertThat(limpHome.fault().solenoid()).isEqualTo(solenoid);
        assertThat(limpHome.fault().faultKind()).isEqualTo(faultKind);
    }


}

