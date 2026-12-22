package it.schener.engine.special;

import java.util.List;

/**
 * Inn: it is a reaction to the move of another player, so it can never be played in one's own turn.
 * The game offers it with a {@code StopAtInn} decision.
 */
final class InnEffect implements SpecialEffect {

    @Override
    public List<SpecialTarget> targets(EffectContext context) {
        return List.of();
    }

    @Override
    public void apply(EffectContext context, SpecialTarget target) {
        throw new UnsupportedOperationException("The inn is played as a reaction");
    }
}
