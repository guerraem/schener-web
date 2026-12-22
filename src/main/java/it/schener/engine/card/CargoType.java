package it.schener.engine.card;

import java.util.EnumSet;
import java.util.Set;

/** The five goods. Every player has one card of each, and each good has its destination. */
public enum CargoType {
    FOOD(EnumSet.of(City.PRIMIERO, City.FELTRE)),
    FLOUR(EnumSet.of(City.PRIMIERO)),
    TEXTILES(EnumSet.of(City.PRIMIERO)),
    TIMBER(EnumSet.of(City.FELTRE)),
    MINERALS(EnumSet.of(City.FELTRE));

    private final Set<City> destinations;

    CargoType(Set<City> destinations) {
        this.destinations = destinations;
    }

    public Set<City> destinations() {
        return EnumSet.copyOf(destinations);
    }

    public boolean canBeDeliveredTo(City city) {
        return destinations.contains(city);
    }
}
