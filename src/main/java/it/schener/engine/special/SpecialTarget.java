package it.schener.engine.special;

import it.schener.engine.board.CardPair;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.board.Position;

/** What a special card is played on. */
public sealed interface SpecialTarget {

    /** Cards that only change the move of the player. */
    record None() implements SpecialTarget {
    }

    record Cards(CardPair pair) implements SpecialTarget {
    }

    record Terrain(Position position) implements SpecialTarget {
    }

    record Cargo(CargoSpot spot) implements SpecialTarget {
    }

    record CargoShift(CargoSpot from, CargoSpot to) implements SpecialTarget {
    }
}
