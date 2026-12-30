package com.mechanics.shiftplan.controller;

import com.mechanics.shiftplan.exception.SolenoidFaultException;
import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.shiftplan.ShiftPlan;
import com.mechanics.shiftplan.solenoid.PulseConfig;
import com.mechanics.shiftplan.solenoid.SolenoidDriver;
import com.mechanics.shiftplan.solenoid.SolenoidFault;
import com.mechanics.shiftplan.solenoid.SolenoidMapping;
import com.mechanics.shiftplan.transmissionstate.DrivingState;
import com.mechanics.shiftplan.transmissionstate.ShiftingState;
import com.mechanics.shiftplan.transmissionstate.TransmissionState;

import java.util.Objects;

/**
 * Coordinates gear state and solenoid actuation.
 * <p><b>Not thread-safe</b> until Phase 3: confine each instance to one thread.
 */

public class TransmissionController {

    private  final SolenoidDriver driver;
    private  TransmissionState currentState;
    private  final SolenoidMapping solenoidMapping;
    private  final PulseConfig config;

    public TransmissionController(SolenoidDriver driver, SolenoidMapping solenoidMapping, PulseConfig config) {

        this.driver = Objects.requireNonNull(driver, "Solenoid driver must not be null");
        this.solenoidMapping = Objects.requireNonNull(solenoidMapping, "Solenoid mapping must not be null");
        this.config = Objects.requireNonNull(config, "Pulse config must not be null");
        this.currentState = new DrivingState(Gear.FIRST);
    }

    /**
     * Requests a single-step upshift from the current driving gear.
     *
     * <p>Deliberately ignores requests (no state change, no solenoid pulse, no exception)
     * when not in a shiftable driving state:
     * <ul>
     *     <li>Already in {@link Gear#FIFTH} (no higher gear exists).</li>
     *     <li>Currently in {@code ShiftingState} (duplicate/overlapping requests are ignored).</li>
     *     <li>Currently in {@code LimpHomeState} (requests are ignored rather than failing).</li>
     * </ul>
     */

    public void upshiftRequested() {
        if (!(currentState instanceof DrivingState driving)) {
            return;
        }

        driving.currentGear().nextUp().ifPresent(nextGear -> {
            TransmissionState nextState = driving.shiftRequested(nextGear);
            currentState = nextState;

            if (nextState instanceof ShiftingState(ShiftPlan plan)) {
                pulseFor(plan);
            }
        });
    }

    private void pulseFor(ShiftPlan plan) {
        try {
            driver.pulse(solenoidMapping.solenoidFor(plan), config.pulseDuration());
        } catch (SolenoidFaultException f) {
            faultDetected(f.fault());
        }
    }

    public void shiftCompleted() {
        currentState = currentState.shiftCompleted();
    }

    public void faultDetected(SolenoidFault fault) {
        currentState = currentState.faultDetected(fault);
    }

    public TransmissionState state() {
        return currentState;
    }

}



