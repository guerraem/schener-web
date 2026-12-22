package it.schener.engine.special;

import it.schener.engine.movement.MoveBonus;

import java.util.List;

/** Horse, mule, wheel and caravan: they help the move, so they must be played before it. */
record MoveBonusEffect(MoveBonus bonus) implements SpecialEffect {

    @Override
    public List<SpecialTarget> targets(EffectContext context) {
        return context.hasMoved() ? List.of() : List.of(new SpecialTarget.None());
    }

    @Override
    public void apply(EffectContext context, SpecialTarget target) {
        context.grant(bonus);
    }
}
