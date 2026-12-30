package com.mechanics.shiftplan.states;

import com.mechanics.shiftplan.exception.EventNotAllowedException;
import com.mechanics.shiftplan.exception.IllegalShiftTransitionException;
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
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;


class DrivingStateTest {

    @ParameterizedTest
    @MethodSource("com.mechanics.shiftplan.testsupport.GearShiftTestFixtures#validUpshifts")
    void requestShiftUp_toTargetGear_inDrivingState_emitsShiftPlanWithTargetGear(Gear currentGear, Gear targetGear) {
        TransmissionState driveState = new DrivingState(currentGear);
        ShiftPlan expectedPlan = ShiftPlan.between(currentGear, targetGear);

        assertThat(driveState.shiftRequested(targetGear))
                .isEqualTo(new ShiftingState(expectedPlan));
    }

    @ParameterizedTest
    @MethodSource("com.mechanics.shiftplan.testsupport.GearShiftTestFixtures#illegalPairs")
    void requestIllegalShiftUp_inDrivingState_throwsIllegalShiftTransition(Gear currentGear, Gear illegalTarget) {
        TransmissionState driveState = new DrivingState(currentGear);

        IllegalShiftTransitionException ex = catchThrowableOfType(
                () -> driveState.shiftRequested(illegalTarget),
                IllegalShiftTransitionException.class
        );

        assertThat(ex).isNotNull();
        assertThat(ex.from()).isEqualTo(currentGear);
        assertThat(ex.to()).isEqualTo(illegalTarget);
    }


    @ParameterizedTest
    @EnumSource(Gear.class)
    void illegalCallToShiftCompleted_inDrivingState_throwEventNotAllowed(Gear gear) {
        TransmissionState driveState = new DrivingState(gear);

        assertThatThrownBy(driveState::shiftCompleted)
                .isInstanceOf(EventNotAllowedException.class);
    }

    @ParameterizedTest
    @EnumSource(Gear.class)
    void rejectIllegalCallToShiftCompleted_inDrivingState_withAccurateMessage(Gear gear) {

        TransmissionState driveState = new DrivingState(gear);

        assertThatThrownBy(driveState::shiftCompleted)
                .isInstanceOf(EventNotAllowedException.class)
                .hasMessageContaining("no shift in progress");

    }

    @ParameterizedTest
    @EnumSource(Gear.class)
    void faultDetected_inDrivingState_transitionInLimpHomeState(Gear currentGear) {
        TransmissionState driveState = new DrivingState(currentGear);

        Solenoid solenoid = Solenoid.SS1;
        FaultKind faultKind = FaultKind.OPEN_CIRCUIT;

        TransmissionState nextState = driveState.faultDetected(new SolenoidFault(solenoid, faultKind));

        assertThat(nextState).isInstanceOf(LimpHomeState.class);
        LimpHomeState limpHome = (LimpHomeState) nextState;
        assertThat(limpHome.fault().solenoid()).isEqualTo(solenoid);
        assertThat(limpHome.fault().faultKind()).isEqualTo(faultKind);
    }

}