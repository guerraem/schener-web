package it.schener.engine.board;

import it.schener.engine.card.CargoCard;
import it.schener.engine.card.City;
import it.schener.engine.card.Direction;
import it.schener.engine.card.PlayerColor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Read-only access to the board, for everybody who must look at it without changing it. */
public interface BoardView {

    BoardLayout layout();

    Map<Position, TerrainTile> terrain();

    Optional<TerrainTile> terrainAt(Position position);

    Optional<City> cityAt(Position position);

    Optional<City> cityNextTo(Position position);

    Position positionOf(PlayerColor player);

    /** Characters on a space, from the bottom one to the top one. */
    List<PlayerColor> charactersAt(Position position);

    Map<CargoSpot, CargoCard> cargo();

    /** True when the space can be entered or left through a side. Characters are open on all sides. */
    boolean isOpen(Position position, Direction side);
}
