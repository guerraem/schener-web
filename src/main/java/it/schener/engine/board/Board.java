package it.schener.engine.board;

import it.schener.engine.card.CargoCard;
import it.schener.engine.card.City;
import it.schener.engine.card.Direction;
import it.schener.engine.card.PlayerColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.IntStream;

/**
 * What lies on the table: terrain cards, cities, characters and waiting cargo. Every space of the grid
 * holds a terrain card, a city, or one or more characters. The board checks its own consistency but
 * knows nothing about turns.
 */
public final class Board implements BoardView {

    private final BoardLayout layout;
    private final Map<Position, TerrainTile> terrain = new TreeMap<>();
    /** The last character moved is the last of the map, and lies on top when a space is shared. */
    private final Map<PlayerColor, Position> characters = new LinkedHashMap<>();
    private final Map<CargoSpot, CargoCard> cargo = new LinkedHashMap<>();

    public Board(BoardLayout layout) {
        this.layout = layout;
    }

    @Override
    public BoardLayout layout() {
        return layout;
    }

    // ------------------------------------------------------------------ terrain

    @Override
    public Map<Position, TerrainTile> terrain() {
        return Collections.unmodifiableMap(terrain);
    }

    @Override
    public Optional<TerrainTile> terrainAt(Position position) {
        return Optional.ofNullable(terrain.get(position));
    }

    public void placeTerrain(Position position, TerrainTile tile) {
        if (!layout.isInsideGrid(position) || cityAt(position).isPresent() || !charactersAt(position).isEmpty()) {
            throw new IllegalStateException("A terrain card cannot be placed on " + position);
        }
        terrain.put(position, tile);
    }

    public TerrainTile removeTerrain(Position position) {
        TerrainTile removed = terrain.remove(position);
        if (removed == null) {
            throw new IllegalStateException("There is no terrain card on " + position);
        }
        return removed;
    }

    public void rotateTerrain(Position position) {
        terrain.put(position, removeTerrain(position).turned());
    }

    public void swapTerrain(CardPair pair) {
        TerrainTile first = removeTerrain(pair.first());
        TerrainTile second = removeTerrain(pair.second());
        terrain.put(pair.first(), second);
        terrain.put(pair.second(), first);
    }

    // ------------------------------------------------------------------ cities

    @Override
    public Optional<City> cityAt(Position position) {
        return layout.cities().entrySet().stream()
                .filter(entry -> entry.getValue().equals(position))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    @Override
    public Optional<City> cityNextTo(Position position) {
        return position.neighbours().stream().flatMap(neighbour -> cityAt(neighbour).stream()).findFirst();
    }

    // ------------------------------------------------------------------ characters

    @Override
    public Position positionOf(PlayerColor player) {
        return characters.get(player);
    }

    @Override
    public List<PlayerColor> charactersAt(Position position) {
        return characters.entrySet().stream()
                .filter(entry -> entry.getValue().equals(position))
                .map(Map.Entry::getKey)
                .toList();
    }

    public void placeCharacter(PlayerColor player, Position position) {
        if (!layout.isInsideGrid(position) || cityAt(position).isPresent() || terrain.containsKey(position)) {
            throw new IllegalStateException("A character cannot be placed on " + position);
        }
        characters.remove(player);
        characters.put(player, position);
    }

    // ------------------------------------------------------------------ cargo

    @Override
    public Map<CargoSpot, CargoCard> cargo() {
        return Collections.unmodifiableMap(cargo);
    }

    public void placeCargo(CargoSpot spot, CargoCard card) {
        if (!layout.isValid(spot) || cargo.containsKey(spot)) {
            throw new IllegalStateException("A cargo cannot be placed on " + spot);
        }
        cargo.put(spot, card);
    }

    public CargoCard removeCargo(CargoSpot spot) {
        CargoCard removed = cargo.remove(spot);
        if (removed == null) {
            throw new IllegalStateException("There is no cargo on " + spot);
        }
        return removed;
    }

    public List<CargoSpot> freeSpots(BoardSide side) {
        return IntStream.range(0, layout.columns())
                .mapToObj(column -> new CargoSpot(side, column))
                .filter(this::isFree)
                .toList();
    }

    public boolean isFree(CargoSpot spot) {
        return layout.isValid(spot) && !cargo.containsKey(spot);
    }

    /** Spots with a cargo of the player that touch the given space. */
    public List<CargoSpot> cargoOf(PlayerColor owner, Position nextTo) {
        List<CargoSpot> spots = new ArrayList<>();
        cargo.forEach((spot, card) -> {
            if (card.owner() == owner && layout.nextTo(spot).equals(nextTo)) {
                spots.add(spot);
            }
        });
        return spots;
    }

    // ------------------------------------------------------------------ roads

    @Override
    public boolean isOpen(Position position, Direction side) {
        TerrainTile tile = terrain.get(position);
        return tile != null ? tile.isOpen(side) : !charactersAt(position).isEmpty();
    }
}
