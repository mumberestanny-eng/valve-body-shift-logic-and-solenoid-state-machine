package com.mechanics.shiftplan.solenoid;

import com.mechanics.shiftplan.gear.Gear;
import com.mechanics.shiftplan.shiftplan.ShiftPlan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class SolenoidMappingTest {

    @ParameterizedTest(name= "{0} to {1} must use {2}")
    @CsvSource({
            "FIRST, SECOND, SS1",
            "SECOND, THIRD, SS2",
            "THIRD, FOURTH, SS3",
            "FOURTH, FIFTH, SS1"
    })
    void requestForSolenoid_inCustomMap_returnCorrespondingSolenoid(Gear from, Gear to, Solenoid solenoid) {

        SolenoidMapping mapping = SolenoidMapping.customMappingFiveSpeed();
        ShiftPlan plan = ShiftPlan.between(from, to);
        assertEquals(solenoid, mapping.solenoidFor(plan));

    }

    @ParameterizedTest
    @EnumSource(value = Gear.class, names = "FIFTH", mode = EnumSource.Mode.EXCLUDE)
    void constructor_missingGear_isRejected(Gear missing) {
        Map<Gear, Solenoid> map = new EnumMap<>(Gear.class);
        for (Gear gear : Gear.values()) {
            map.put(gear, Solenoid.SS1);
        }
        map.remove(missing);

        assertThatThrownBy(() -> new SolenoidMapping(map))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No solenoid for shift above " + missing);
    }

    @Test
    void constructor_containingNullSolenoid_isRejected() {
        Map<Gear, Solenoid> map = new EnumMap<>(Gear.class);

        map.put(Gear.FIRST, Solenoid.SS1);
        map.put(Gear.SECOND, null);
        map.put(Gear.THIRD, Solenoid.SS3);
        map.put(Gear.FOURTH, Solenoid.SS1);

        assertThrows(IllegalArgumentException.class,
                () -> new SolenoidMapping(map));
    }

    @Test
    void constructor_emptyMapping_isRejected() {

        Map<Gear, Solenoid> map = new EnumMap<>(Gear.class);
        assertThrows(IllegalArgumentException.class, () -> new SolenoidMapping(map));

        assertThatThrownBy(() -> new SolenoidMapping(map))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Solenoid mapping cannot be empty");
    }

    @Test
    void callForSolenoid_withNullGearParameter_isRejected() {
        ShiftPlan plan = null;
        SolenoidMapping mapping = SolenoidMapping.customMappingFiveSpeed();
        assertThrows(NullPointerException.class, () -> mapping.solenoidFor(plan));
    }

    @Test
    void constructor_nullMap_isRejected() {
        Map<Gear, Solenoid> map = null;
        assertThrows(NullPointerException.class, () -> new SolenoidMapping(map));
    }

    @Test
    void attemptForAlteringMapping_afterCreation_mappingStayUnaffected() {
        Map<Gear, Solenoid> map = new EnumMap<>(Gear.class);
        for (Gear gear : Gear.values()) {
            map.put(gear, Solenoid.SS1);
        }

        SolenoidMapping mapping = new SolenoidMapping(map);
        map.replace(Gear.SECOND, Solenoid.SS1, Solenoid.SS2);

        ShiftPlan plan = ShiftPlan.between(Gear.SECOND, Gear.THIRD);
        assertEquals(Solenoid.SS1, mapping.solenoidFor(plan));
    }
}