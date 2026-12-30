package com.mechanics.actuators;

import com.mechanics.shiftplan.exception.SolenoidFaultException;
import com.mechanics.shiftplan.solenoid.Solenoid;
import com.mechanics.shiftplan.solenoid.SolenoidDriver;
import com.mechanics.shiftplan.solenoid.SolenoidFault;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SimulatedSolenoidDriver implements SolenoidDriver {

    public record Pulse(Solenoid solenoid, Duration duration) {}

    private static final System.Logger LOG =
            System.getLogger(SimulatedSolenoidDriver.class.getName());

    private final List<Pulse> pulses = new ArrayList<>();
    private SolenoidFault armedFault; // null means healthy


    /**
     * Arms a single-shot fault for the next {@link #pulse(Solenoid, Duration)} call
     * targeting {@code fault.solenoid()}. Pulses on other solenoids succeed without
     * consuming the armed fault.
     */

    public void failNextPulse(SolenoidFault fault) {
        armedFault = Objects.requireNonNull(fault, "fault cannot be null");
    }

    @Override
    public void pulse(Solenoid solenoid, Duration duration) {
        Objects.requireNonNull(solenoid, "Solenoid must not be null");
        Objects.requireNonNull(duration, "Duration must not be null");

        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        if (armedFault != null && armedFault.solenoid() == solenoid) {
            SolenoidFault fault = armedFault;
            armedFault = null; // disarm first, so it fires only once
            throw new SolenoidFaultException(fault);
        }

        pulses.add(new Pulse(solenoid, duration));
        LOG.log(System.Logger.Level.INFO, "Pulsed {0} for {1}", solenoid, duration);
    }

    public List<Pulse> pulses() {
        return List.copyOf(pulses);
    }
}
