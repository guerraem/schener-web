package it.schener.engine.special;

import java.util.List;

/** Cart: replace a cargo on the board, of any player, with the next one from its deck. */
final class CartEffect implements SpecialEffect {

    @Override
    public List<SpecialTarget> targets(EffectContext context) {
        return context.board().cargo().entrySet().stream()
                .filter(entry -> context.hasCargoLeft(entry.getValue().owner()))
                .<SpecialTarget>map(entry -> new SpecialTarget.Cargo(entry.getKey()))
                .toList();
    }

    @Override
    public void apply(EffectContext context, SpecialTarget target) {
        context.replaceCargo(((SpecialTarget.Cargo) target).spot());
    }
}
