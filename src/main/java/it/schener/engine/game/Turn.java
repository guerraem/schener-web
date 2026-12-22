package it.schener.engine.game;

import it.schener.engine.board.RoadChange;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.movement.MoveBonus;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** What has already been done in the current turn. */
final class Turn {

    private boolean moved;
    private boolean roadChanged;
    private final Set<MoveBonus> bonuses = EnumSet.noneOf(MoveBonus.class);
    private final List<RoadChange> roadChanges = new ArrayList<>();
    /** Each player can use one special card per turn, including reactions in the turn of others. */
    private final Set<PlayerColor> usedSpecialCard = EnumSet.noneOf(PlayerColor.class);
    private final Set<PlayerColor> declinedInn = EnumSet.noneOf(PlayerColor.class);

    boolean hasMoved() {
        return moved;
    }

    void markMoved() {
        moved = true;
    }

    boolean hasChangedRoad() {
        return roadChanged;
    }

    void markRoadChanged() {
        roadChanged = true;
    }

    void remember(RoadChange change) {
        roadChanges.add(change);
    }

    List<RoadChange> roadChanges() {
        return List.copyOf(roadChanges);
    }

    void grant(MoveBonus bonus) {
        bonuses.add(bonus);
    }

    Set<MoveBonus> bonuses() {
        return Set.copyOf(bonuses);
    }

    /** False once the player has used a special card or has already let the traveller pass. */
    boolean canUseInn(PlayerColor player) {
        return !usedSpecialCard.contains(player) && !declinedInn.contains(player);
    }

    void markInnDeclined(PlayerColor player) {
        declinedInn.add(player);
    }

    boolean hasUsedSpecialCard(PlayerColor player) {
        return usedSpecialCard.contains(player);
    }

    void markSpecialCardUsed(PlayerColor player) {
        usedSpecialCard.add(player);
    }
}
