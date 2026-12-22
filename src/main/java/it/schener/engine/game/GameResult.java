package it.schener.engine.game;

import it.schener.engine.card.PlayerColor;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/** The final ranking, from the winner to the last. */
public record GameResult(List<PlayerColor> ranking) {

    public PlayerColor winner() {
        return ranking.getFirst();
    }

    /**
     * More deliveries first. Ties are broken by the special cards held at the last delivery (always zero
     * in basic mode) and then in favour of who plays later.
     */
    static GameResult of(List<Player> turnOrder) {
        Comparator<Integer> ranking = Comparator
                .comparingInt((Integer i) -> turnOrder.get(i).delivered().size())
                .thenComparingInt(i -> turnOrder.get(i).specialCardsAtLastDelivery())
                .thenComparingInt(i -> i)
                .reversed();
        return new GameResult(IntStream.range(0, turnOrder.size()).boxed()
                .sorted(ranking)
                .map(i -> turnOrder.get(i).color())
                .toList());
    }
}
