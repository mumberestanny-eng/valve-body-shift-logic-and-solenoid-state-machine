package com.mechanics.shiftplan.controller;

import com.mechanics.shiftplan.exception.SolenoidFaultException;
import com.mechanics.shiftplan.fault.FaultKind;
import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.solenoid.PulseConfig;
import com.mechanics.shiftplan.solenoid.Solenoid;
import com.mechanics.shiftplan.solenoid.SolenoidDriver;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.solenoid.SolenoidMapping;
import com.mechanics.shiftplan.transmissionstate.DrivingState;
import com.mechanics.shiftplan.transmissionstate.LimpHomeState;
import com.mechanics.shiftplan.transmissionstate.ShiftingState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class TransmissionControllerTest {

    private static final Duration PULSE_DURATION = Duration.ofMillis(45);

    @Mock
    private SolenoidDriver driver;

    private SolenoidMapping solenoidMapping;
    private PulseConfig config;
    private TransmissionController controller;

    @BeforeEach
    void setUp() {
        solenoidMapping = SolenoidMapping.customMappingFiveSpeed();
        config = new PulseConfig(PULSE_DURATION);
        controller = new TransmissionController(driver, solenoidMapping, config);
    }

    @Test
    void startsInFirstGearWithoutPulsingDriver() {
        assertThat(controller.state()).isEqualTo(new DrivingState(Gear.FIRST));
        verifyNoInteractions(driver);
    }

    @Test
    void upshiftRequested_validRequest_pulsesSS1OnceAndEntersShiftingState() {
        controller.upshiftRequested();

        assertThat(controller.state()).isInstanceOf(ShiftingState.class);
        verify(driver).pulse(Solenoid.SS1, PULSE_DURATION);
        verifyNoMoreInteractions(driver);
    }

    @Test
    void upshiftRequested_whileShifting_ignoresSecondRequestWithoutPulsing() {
        controller.upshiftRequested();
        controller.upshiftRequested();

        assertThat(controller.state()).isInstanceOf(ShiftingState.class);
        verify(driver, times(1)).pulse(Solenoid.SS1, PULSE_DURATION);
        verifyNoMoreInteractions(driver);
    }

    @Test
    void upshiftRequested_fourShiftsInOrderThenFifthAtTopGear_holdsFifthAndPulsesFourTimes() {
        for (int i = 0; i < 4; i++) {
            controller.upshiftRequested();
            controller.shiftCompleted();
        }

        // Fifth request while already in FIFTH is ignored by the Javadoc contract.
        controller.upshiftRequested();

        assertThat(controller.state()).isEqualTo(new DrivingState(Gear.FIFTH));

        InOrder inOrder = inOrder(driver);
        inOrder.verify(driver).pulse(Solenoid.SS1, PULSE_DURATION); // 1 -> 2
        inOrder.verify(driver).pulse(Solenoid.SS2, PULSE_DURATION); // 2 -> 3
        inOrder.verify(driver).pulse(Solenoid.SS3, PULSE_DURATION); // 3 -> 4
        inOrder.verify(driver).pulse(Solenoid.SS1, PULSE_DURATION); // 4 -> 5
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void upshiftRequested_whenDriverThrowsFaultOnSS1_transitionsToLimpHomeState() {
        SolenoidFault fault = new SolenoidFault(Solenoid.SS1, FaultKind.SHORT_CIRCUIT);
        doThrow(new SolenoidFaultException(fault))
                .when(driver)
                .pulse(eq(Solenoid.SS1), eq(PULSE_DURATION));

        controller.upshiftRequested();

        assertThat(controller.state()).isEqualTo(new LimpHomeState(fault));
        verify(driver, times(1)).pulse(Solenoid.SS1, PULSE_DURATION);
        verifyNoMoreInteractions(driver);
    }

    @Test
    void upshiftRequested_whileInLimpHome_doesNotPulseDriver() {
        SolenoidFault fault = new SolenoidFault(Solenoid.SS1, FaultKind.OPEN_CIRCUIT);
        doThrow(new SolenoidFaultException(fault))
                .when(driver)
                .pulse(eq(Solenoid.SS1), eq(PULSE_DURATION));

        controller.upshiftRequested();
        controller.upshiftRequested();

        assertThat(controller.state()).isEqualTo(new LimpHomeState(fault));
        verify(driver, times(1)).pulse(Solenoid.SS1, PULSE_DURATION);
        verifyNoMoreInteractions(driver);
    }
}