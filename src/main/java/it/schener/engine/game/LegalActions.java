package it.schener.engine.game;

import it.schener.engine.board.CardPair;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.board.Position;
import it.schener.engine.card.City;
import it.schener.engine.card.SpecialCard;
import it.schener.engine.movement.Route;
import it.schener.engine.special.SpecialTarget;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Everything the current player can do now. A user interface only has to show these options.
 *
 * @param routes        cards that can be reached
 * @param swapPlaces    adjacent cards to swap places with; only when no route exists
 * @param rotatable     cards that can be rotated
 * @param swappable     pairs of cards that can be swapped
 * @param pickUps       cargo that can be picked up
 * @param deliveryCity  city where something can be delivered
 * @param specialCards  special cards that can be played, each with its possible targets
 * @param canEndTurn    whether the turn can end
 */
public record LegalActions(Collection<Route> routes, List<Position> swapPlaces, List<Position> rotatable,
                           List<CardPair> swappable, List<CargoSpot> pickUps, Optional<City> deliveryCity,
                           Map<SpecialCard, List<SpecialTarget>> specialCards, boolean canEndTurn) {

    static final LegalActions NONE = new LegalActions(List.of(), List.of(), List.of(), List.of(), List.of(),
            Optional.empty(), Map.of(), false);
}
