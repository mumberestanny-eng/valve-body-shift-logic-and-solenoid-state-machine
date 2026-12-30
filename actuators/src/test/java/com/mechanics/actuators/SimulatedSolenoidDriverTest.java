package com.mechanics.actuators;

import com.mechanics.shiftplan.exception.SolenoidFaultException;
import com.mechanics.shiftplan.fault.FaultKind;
import com.mechanics.shiftplan.solenoid.Solenoid;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SimulatedSolenoidDriverTest {

    private final SimulatedSolenoidDriver driver = new SimulatedSolenoidDriver();
    private final Solenoid solenoid = Solenoid.values()[0];
    private final Duration duration = Duration.ofMillis(100);

    @Test
    void failsOnlyTheNextPulse() {
        SolenoidFault fault =
                new SolenoidFault(Solenoid.SS1, FaultKind.OPEN_CIRCUIT);

        driver.failNextPulse(fault);

        assertThrows(SolenoidFaultException.class,
                () -> driver.pulse(solenoid, duration));
        assertDoesNotThrow(() -> driver.pulse(solenoid, duration));
    }

    @Test
    void faultOnSs2DoesNotFailPulseOnSs1() {
        SolenoidFault fault =
                new SolenoidFault(Solenoid.SS2, FaultKind.OPEN_CIRCUIT);

        driver.failNextPulse(fault);

        assertDoesNotThrow(() -> driver.pulse(Solenoid.SS1, duration));

        SolenoidFaultException thrown = assertThrows(SolenoidFaultException.class,
                () -> driver.pulse(Solenoid.SS2, duration));
        assertEquals(fault, thrown.fault());

        // Fault was consumed by SS2, so a follow-up SS2 pulse succeeds.
        assertDoesNotThrow(() -> driver.pulse(Solenoid.SS2, duration));
        assertEquals(
                List.of(
                        new SimulatedSolenoidDriver.Pulse(Solenoid.SS1, duration),
                        new SimulatedSolenoidDriver.Pulse(Solenoid.SS2, duration)
                ),
                driver.pulses()
        );
    }

    @Test
    void recordsEachPulseInOrder() {
        Duration firstDuration = Duration.ofMillis(40);
        Duration secondDuration = Duration.ofMillis(65);

        driver.pulse(Solenoid.SS1, firstDuration);
        driver.pulse(Solenoid.SS2, secondDuration);
        driver.pulse(Solenoid.SS3, duration);

        assertEquals(
                List.of(
                        new SimulatedSolenoidDriver.Pulse(Solenoid.SS1, firstDuration),
                        new SimulatedSolenoidDriver.Pulse(Solenoid.SS2, secondDuration),
                        new SimulatedSolenoidDriver.Pulse(Solenoid.SS3, duration)
                ),
                driver.pulses()
        );
    }

    @Test
    void invalidArgumentsDoNotConsumeTheArmedFault() {
        SolenoidFault fault =
                new SolenoidFault(Solenoid.SS1, FaultKind.OPEN_CIRCUIT);
        driver.failNextPulse(fault);

        assertThrows(NullPointerException.class,
                () -> driver.pulse(null, duration));
        assertThrows(NullPointerException.class,
                () -> driver.pulse(Solenoid.SS1, null));
        assertThrows(IllegalArgumentException.class,
                () -> driver.pulse(Solenoid.SS1, Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> driver.pulse(Solenoid.SS1, Duration.ofMillis(-5)));

        // Armed fault should still be intact and fire on the first valid SS1 pulse.
        SolenoidFaultException thrown = assertThrows(SolenoidFaultException.class,
                () -> driver.pulse(Solenoid.SS1, duration));
        assertEquals(fault, thrown.fault());

        // And once consumed, subsequent pulses succeed and are recorded.
        assertDoesNotThrow(() -> driver.pulse(Solenoid.SS1, duration));
        assertEquals(
                List.of(new SimulatedSolenoidDriver.Pulse(Solenoid.SS1, duration)),
                driver.pulses()
        );
    }
}