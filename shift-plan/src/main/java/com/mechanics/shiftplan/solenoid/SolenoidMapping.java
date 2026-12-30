package com.mechanics.shiftplan.solenoid;

import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.shiftplan.ShiftPlan;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;

public class SolenoidMapping {

    private final Map<Gear, Solenoid> gearSolenoidMap;

    public SolenoidMapping(Map<Gear, Solenoid> mappings) {

        Objects.requireNonNull(mappings, "Solenoid mapping cannot be null");

        if (mappings.isEmpty()){
            throw new IllegalArgumentException("Solenoid mapping cannot be empty");
        }

        EnumMap<Gear, Solenoid> copy = new EnumMap<>(Gear.class);
        copy.putAll(mappings);

        for (Gear lower : EnumSet.range(Gear.FIRST, Gear.FOURTH)) {
            if (copy.get(lower) == null) {
                throw new IllegalArgumentException("No solenoid for shift above " + lower);
            }
        }

        gearSolenoidMap = Collections.unmodifiableMap(copy);
    }

    public Solenoid solenoidFor(ShiftPlan plan) {
        Objects.requireNonNull(plan, "Shift plan must not be null!");

        return gearSolenoidMap.get(plan.from());
    }

    public static SolenoidMapping customMappingFiveSpeed() {
        EnumMap<Gear, Solenoid> customMap = new EnumMap<>(Gear.class);

        customMap.put(Gear.FIRST, Solenoid.SS1);
        customMap.put(Gear.FOURTH, Solenoid.SS1);
        customMap.put(Gear.SECOND, Solenoid.SS2);
        customMap.put(Gear.THIRD, Solenoid.SS3);

        return new SolenoidMapping(customMap);
    }
}
