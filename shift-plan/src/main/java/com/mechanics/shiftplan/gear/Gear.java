package com.mechanics.shiftplan.gear;

import com.mechanics.shiftplan.element.Element;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public enum Gear {
    FIRST(Element.K3, Element.B1, Element.B2),
    SECOND(Element.K3, Element.B2, Element.K1),
    THIRD(Element.K1, Element.B2, Element.K2),
    FOURTH(Element.K1, Element.K2, Element.K3),
    FIFTH(Element.K2, Element.K3, Element.B1);

    private static final Map<Gear, Gear> NEXT_UP = buildNextUpMap();
    private final Set<Element> elements;

    Gear(Element first, Element... rest) {
        this.elements = Collections.unmodifiableSet(EnumSet.of(first, rest));
    }

    private static Map<Gear, Gear> buildNextUpMap() {
        Gear[] gears = values();
        Map<Gear, Gear> map = new EnumMap<>(Gear.class);
        for (int i = 0; i < gears.length - 1; i++) {
            map.put(gears[i], gears[i + 1]);
        }
        return Collections.unmodifiableMap(map);
    }

    public Set<Element> elements() {
        return elements;
    }

    public Optional<Gear> nextUp() {
        return Optional.ofNullable(NEXT_UP.get(this));
    }
}