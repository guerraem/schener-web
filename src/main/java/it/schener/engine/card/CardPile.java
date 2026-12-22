package it.schener.engine.card;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** A shuffled deck with its discard pile. When the deck runs out, the discards form a new deck. */
public final class CardPile<T> {

    private final Deque<T> deck = new ArrayDeque<>();
    private final List<T> discards = new ArrayList<>();
    private final RandomGenerator random;

    public CardPile(Collection<? extends T> cards, RandomGenerator random) {
        this.random = random;
        this.discards.addAll(cards);
        reshuffle();
    }

    /** Draws a card, or nothing when both the deck and the discards are empty. */
    public Optional<T> draw() {
        if (deck.isEmpty()) {
            reshuffle();
        }
        return Optional.ofNullable(deck.poll());
    }

    public void discard(T card) {
        discards.add(card);
    }

    public int deckSize() {
        return deck.size();
    }

    public int discardSize() {
        return discards.size();
    }

    /** The visible card on top of the discards. */
    public Optional<T> topDiscard() {
        return discards.isEmpty() ? Optional.empty() : Optional.of(discards.getLast());
    }

    private void reshuffle() {
        Collections.shuffle(discards, random);
        deck.addAll(discards);
        discards.clear();
    }
}
