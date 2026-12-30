package com.mechanics.demo;

import com.mechanics.actuators.SimulatedSolenoidDriver;
import com.mechanics.shiftplan.controller.TransmissionController;
import com.mechanics.shiftplan.fault.FaultKind;
import com.mechanics.shiftplan.solenoid.PulseConfig;
import com.mechanics.shiftplan.solenoid.Solenoid;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.solenoid.SolenoidMapping;

import java.time.Duration;

/**
 * Runnable demonstration of the 5-speed upshift sequence and single-shot fault
 * handling using the real {@link SimulatedSolenoidDriver} and
 * {@link SolenoidMapping#customMappingFiveSpeed()}.
 *
 * <p>Run from your IDE's {@code main} runner; Maven Surefire ({@code mvn test})
 * only executes test classes.
 */
public final class ShiftDemo {

    private static final Duration PULSE_DURATION = PulseConfig.DEFAULT_PULSE_DURATION_SERVICE_MANUAL;

    private ShiftDemo() {
    }

    public static void main(String[] args) {
        SolenoidMapping mapping = SolenoidMapping.customMappingFiveSpeed();
        PulseConfig config = new PulseConfig(PULSE_DURATION);

        runHealthyFiveSpeedUpshift(mapping, config);
        System.out.println("---");
        runArmedFaultScenario(mapping, config);
    }

    private static void runHealthyFiveSpeedUpshift(SolenoidMapping mapping, PulseConfig config) {
        SimulatedSolenoidDriver driver = new SimulatedSolenoidDriver();
        TransmissionController controller = new TransmissionController(driver, mapping, config);

        System.out.println("Initial state: " + controller.state());

        for (int step = 1; step <= 4; step++) {
            controller.upshiftRequested();
            System.out.println("After upshift request " + step + ": " + controller.state());
            controller.shiftCompleted();
            System.out.println("After shiftCompleted " + step + ": " + controller.state());
        }

        // Top-gear hold: 5th upshift request should be a no-op with no extra pulse.
        controller.upshiftRequested();
        System.out.println("After 5th request (at FIFTH): " + controller.state());
        System.out.println("Recorded pulses (" + driver.pulses().size() + "): " + driver.pulses());
    }

    private static void runArmedFaultScenario(SolenoidMapping mapping, PulseConfig config) {
        SimulatedSolenoidDriver faultDriver = new SimulatedSolenoidDriver();
        TransmissionController faultController =
                new TransmissionController(faultDriver, mapping, config);

        SolenoidFault armedFault = new SolenoidFault(Solenoid.SS1, FaultKind.OPEN_CIRCUIT);
        faultDriver.failNextPulse(armedFault);

        faultController.upshiftRequested();
        System.out.println("After faulted upshift: " + faultController.state());

        // Subsequent request in LimpHomeState should not emit another pulse.
        faultController.upshiftRequested();
        System.out.println("After request in LimpHomeState: " + faultController.state());
        System.out.println("Recorded pulses (" + faultDriver.pulses().size() + "): " + faultDriver.pulses());
    }
}
