package it.schener.web.dto;

import it.schener.engine.board.CardPair;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.board.Position;
import it.schener.engine.card.CargoCard;
import it.schener.engine.card.CargoType;
import it.schener.engine.card.City;
import it.schener.engine.card.Figure;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.card.SpecialCard;
import it.schener.engine.game.GameEvent;
import it.schener.engine.game.GameMode;
import it.schener.web.PlayMode;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The match as seen by one browser. {@code table} is {@code null} while players are still missing.
 *
 * @param generation grows when the match is rebuilt after a pause; versions are comparable within it
 * @param version grows at every change
 * @param expiresAt when the match will be deleted
 * @param size    number of players expected
 * @param destinations where each cargo can be delivered
 */
public record GameView(String id, long generation, int version, Instant expiresAt, PlayMode playMode, GameMode gameMode, int size,
                       Map<CargoType, Set<City>> destinations, List<PlayerView> players, TableView table) {

    /**
     * @param mine whether this browser plays for them
     */
    public record PlayerView(String name, PlayerColor color, Figure figure, boolean mine, List<CargoType> carried,
                             List<CargoType> delivered, int cargoLeft, int specialCards) {
    }

    /**
     * @param awaited   who must act now; {@code null} when the match is over
     * @param myTurn    whether this browser must act
     * @param hand      the special cards this browser can see
     * @param handOwner whose cards they are
     * @param decision  pending decision, or {@code null}
     * @param actions   options of the current player; {@code null} for the others
     * @param ranking   final ranking, or {@code null}
     */
    public record TableView(int rows, int columns, List<CellView> cells, List<CargoView> cargo, int terrainLeft,
                            String terrainDiscard, int specialLeft, int round, boolean lastRound,
                            PlayerColor current, PlayerColor awaited, boolean myTurn, boolean moved,
                            boolean roadChanged, int allowance, List<SpecialCard> hand, PlayerColor handOwner,
                            DecisionView decision, ActionsView actions, List<PlayerColor> ranking,
                            List<GameEvent> events) {
    }

    /** A space: exactly one of terrain, city and characters (from bottom to top) is present. */
    public record CellView(int row, int column, String terrain, boolean rotated, City city,
                           List<PlayerColor> characters) {
    }

    public record CargoView(CargoSpot spot, PlayerColor owner, CargoType type) {
    }

    /**
     * @param type SECRET when only its owner may know what it is about
     */
    public record DecisionView(String type, PlayerColor player, Position position, CargoCard cargo,
                               List<CargoSpot> spots, PlayerColor traveller) {
    }

    public record ActionsView(List<RouteView> routes, List<Position> swapPlaces, List<Position> rotatable,
                              List<CardPair> swappable, List<CargoSpot> pickUps, City deliveryCity,
                              List<SpecialView> specialCards, boolean canEndTurn) {
    }

    public record RouteView(Position destination, List<Position> steps, int cost) {
    }

    public record SpecialView(SpecialCard card, List<TargetView> targets) {
    }

    /** Uses the same field names as {@link ActionRequest}, so it can be sent back as it is. */
    public record TargetView(Position position, Position other, CargoSpot spot, CargoSpot toSpot) {
    }
}
