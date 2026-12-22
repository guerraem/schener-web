package it.schener.engine.special;

import java.util.List;

/** The effect of a special card that a player plays in their own turn. */
public interface SpecialEffect {

    /** Everything the card can be played on now. An empty list means that it cannot be played. */
    List<SpecialTarget> targets(EffectContext context);

    void apply(EffectContext context, SpecialTarget target);
}
