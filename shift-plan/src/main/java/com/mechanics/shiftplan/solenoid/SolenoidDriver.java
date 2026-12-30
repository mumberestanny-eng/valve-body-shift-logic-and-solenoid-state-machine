package com.mechanics.shiftplan.solenoid;

import java.time.Duration;

public  interface SolenoidDriver {

    void pulse(Solenoid solenoid, Duration duration);
}
