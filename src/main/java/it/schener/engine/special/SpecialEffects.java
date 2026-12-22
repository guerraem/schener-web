package it.schener.engine.special;

import it.schener.engine.card.SpecialCard;
import it.schener.engine.movement.MoveBonus;

import java.util.List;

/** Links every special card to its effect. */
public final class SpecialEffects {

    private SpecialEffects() {
    }

    public static SpecialEffect of(SpecialCard card) {
        return switch (card) {
            case HORSE -> new MoveBonusEffect(MoveBonus.EXTRA_STEP);
            case MULE -> new MoveBonusEffect(MoveBonus.IGNORE_LOAD);
            case WHEEL -> new MoveBonusEffect(MoveBonus.IGNORE_OBSTACLES);
            case CARAVAN -> new MoveBonusEffect(MoveBonus.OPEN_NORMAL_CARDS);
            case MAP -> new MapEffect();
            case CART -> new CartEffect();
            case SIGNPOST -> new SignpostEffect();
            case DECREES -> new DecreesEffect();
            case INN -> new InnEffect();
        };
    }
}
