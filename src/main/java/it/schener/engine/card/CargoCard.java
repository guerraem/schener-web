package it.schener.engine.card;

import java.util.Arrays;
import java.util.List;

/** A cargo card: a good that belongs to one player. */
public record CargoCard(PlayerColor owner, CargoType type) {

    /** The five cargo cards of a player. */
    public static List<CargoCard> allOf(PlayerColor owner) {
        return Arrays.stream(CargoType.values()).map(type -> new CargoCard(owner, type)).toList();
    }
}
