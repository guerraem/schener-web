package it.schener.engine.special;

import it.schener.engine.board.Board;
import it.schener.engine.board.CargoSpot;
import it.schener.engine.board.Position;
import it.schener.engine.board.RoadChange;
import it.schener.engine.board.RoadWorks;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.movement.MoveBonus;

/** What a special card can see and do in a match. The game implements it. */
public interface EffectContext {

    Board board();

    RoadWorks roadWorks();

    boolean hasMoved();

    boolean hasCargoLeft(PlayerColor owner);

    void grant(MoveBonus bonus);

    void remember(RoadChange change);

    /** Discards a terrain card and puts the next one from the deck in its place. */
    void replaceTerrain(Position position);

    /** Puts a cargo at the bottom of its deck and the next one from that deck in its place. */
    void replaceCargo(CargoSpot spot);
}
