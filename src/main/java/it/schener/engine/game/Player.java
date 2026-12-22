package it.schener.engine.game;

import it.schener.engine.card.CargoCard;
import it.schener.engine.card.City;
import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.card.SpecialCard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** A player with their character, cargo and special cards. */
public final class Player {

    public static final int CARGO_TO_WIN = 5;
    public static final int MAX_SPECIAL_CARDS = 2;

    private final PlayerColor color;
    private final Figure figure;
    private final Deque<CargoCard> cargoDeck;
    private final List<CargoCard> carried = new ArrayList<>();
    private final List<CargoCard> delivered = new ArrayList<>();
    private final List<SpecialCard> hand = new ArrayList<>();
    private int specialCardsAtLastDelivery;

    Player(PlayerSetup setup, RandomGenerator random) {
        this.color = setup.color();
        this.figure = setup.figure();
        List<CargoCard> cards = new ArrayList<>(CargoCard.allOf(color));
        Collections.shuffle(cards, random);
        this.cargoDeck = new ArrayDeque<>(cards);
    }

    public PlayerColor color() {
        return color;
    }

    public Figure figure() {
        return figure;
    }

    public List<CargoCard> carried() {
        return Collections.unmodifiableList(carried);
    }

    public List<CargoCard> delivered() {
        return Collections.unmodifiableList(delivered);
    }

    public List<SpecialCard> hand() {
        return Collections.unmodifiableList(hand);
    }

    public int cargoLeftInDeck() {
        return cargoDeck.size();
    }

    /** Special cards held when the last cargo was delivered: it breaks ties in advanced mode. */
    public int specialCardsAtLastDelivery() {
        return specialCardsAtLastDelivery;
    }

    public boolean hasDeliveredAll() {
        return delivered.size() >= CARGO_TO_WIN;
    }

    public boolean carriesCargoFor(City city) {
        return carried.stream().anyMatch(cargo -> cargo.type().canBeDeliveredTo(city));
    }

    Optional<CargoCard> drawCargo() {
        return Optional.ofNullable(cargoDeck.poll());
    }

    void returnCargoToDeck(CargoCard cargo) {
        cargoDeck.addLast(cargo);
    }

    void load(CargoCard cargo) {
        carried.add(cargo);
    }

    /** Moves to the delivered pile everything that can be left in a city. */
    List<CargoCard> unloadAt(City city) {
        List<CargoCard> unloaded = carried.stream().filter(cargo -> cargo.type().canBeDeliveredTo(city)).toList();
        carried.removeAll(unloaded);
        delivered.addAll(unloaded);
        specialCardsAtLastDelivery = hand.size();
        return unloaded;
    }

    void take(SpecialCard card) {
        hand.add(card);
    }

    void giveUp(SpecialCard card) {
        hand.remove(card);
    }

    boolean hasTooManySpecialCards() {
        return hand.size() > MAX_SPECIAL_CARDS;
    }
}
