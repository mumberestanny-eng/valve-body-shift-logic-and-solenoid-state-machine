package com.mechanics.shiftplan.solenoid;

import java.time.Duration;
import java.util.Objects;

public record PulseConfig(Duration pulseDuration) {

    public static final Duration DEFAULT_PULSE_DURATION_SERVICE_MANUAL = Duration.ofMillis(1500);

    public PulseConfig{
        Objects.requireNonNull(pulseDuration, "Pulse duration cannot be null");

        if (pulseDuration.isZero()){
            throw new IllegalArgumentException("Pulse duration cannot be zero");
        }

        if (pulseDuration.isNegative()) {
            throw new IllegalArgumentException("Pulse duration cannot be less than zero");
        }
    }

}
