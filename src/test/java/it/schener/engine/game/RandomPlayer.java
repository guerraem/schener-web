package it.schener.engine.game;

import it.schener.engine.card.PlayerColor;
import it.schener.engine.movement.Route;

import java.util.List;
import java.util.Random;

/** Plays legal random actions, preferring those that make the match progress. */
public final class RandomPlayer {

    private final Random random;

    public RandomPlayer(Random random) {
        this.random = random;
    }

    /** Performs one action of whoever has to act. */
    public void act(Game game) {
        PlayerColor player = game.awaitedPlayer().orElseThrow();
        if (game.pendingDecision().isPresent()) {
            decide(game, player, game.pendingDecision().get());
            return;
        }
        LegalActions actions = game.legalActions();
        if (actions.deliveryCity().isPresent()) {
            game.deliverCargo(player);
        } else if (!actions.pickUps().isEmpty()) {
            game.pickUpCargo(player, pick(actions.pickUps()));
        } else if (!actions.specialCards().isEmpty() && random.nextInt(3) == 0) {
            var card = pick(List.copyOf(actions.specialCards().keySet()));
            game.playSpecialCard(player, card, pick(actions.specialCards().get(card)));
        } else if (!actions.rotatable().isEmpty() && random.nextInt(4) == 0) {
            game.rotateCard(player, pick(actions.rotatable()));
        } else if (!actions.swappable().isEmpty() && random.nextInt(4) == 0) {
            game.swapCards(player, pick(actions.swappable()));
        } else if (!actions.routes().isEmpty()) {
            game.move(player, pick(List.copyOf(actions.routes()).stream().map(Route::destination).toList()));
        } else if (!actions.swapPlaces().isEmpty()) {
            game.swapPlace(player, pick(actions.swapPlaces()));
        } else {
            game.endTurn(player);
        }
    }

    private void decide(Game game, PlayerColor player, Decision decision) {
        switch (decision) {
            case Decision.OrientTerrain d -> game.orientTerrain(player, random.nextBoolean());
            case Decision.PlaceCargo d -> game.placeCargo(player, pick(d.spots()));
            case Decision.DiscardSpecial d -> game.discardSpecialCard(player, pick(game.player(player).hand()));
            case Decision.StopAtInn d -> game.answerInn(player, random.nextBoolean());
        }
    }

    private <T> T pick(List<T> options) {
        return options.get(random.nextInt(options.size()));
    }
}
