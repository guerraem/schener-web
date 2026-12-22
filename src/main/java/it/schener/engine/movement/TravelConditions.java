package it.schener.engine.movement;

import java.util.Set;

/**
 * What a character can do in the current move.
 *
 * @param allowance       cards it can move
 * @param load            cargo it carries, as seen by the narrow pass
 * @param terrainEffects  whether the elements on the cards count (advanced mode)
 * @param ignoreObstacles whether narrow passes, fords, landslides and customs are ignored
 * @param openNormalCards whether normal cards count as open in all directions
 */
public record TravelConditions(int allowance, int load, boolean terrainEffects,
                               boolean ignoreObstacles, boolean openNormalCards) {

    private static final int BASE_MOVEMENT = 5;

    /** Five cards minus the cargo carried, plus the effect of the special card played this turn. */
    public static TravelConditions of(int carriedCargo, boolean terrainEffects, Set<MoveBonus> bonuses) {
        int load = bonuses.contains(MoveBonus.IGNORE_LOAD) ? 0 : carriedCargo;
        int extra = bonuses.contains(MoveBonus.EXTRA_STEP) ? 1 : 0;
        return new TravelConditions(BASE_MOVEMENT - load + extra, load, terrainEffects,
                bonuses.contains(MoveBonus.IGNORE_OBSTACLES), bonuses.contains(MoveBonus.OPEN_NORMAL_CARDS));
    }
}
