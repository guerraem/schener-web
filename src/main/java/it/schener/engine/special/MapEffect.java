package it.schener.engine.special;

import java.util.List;

/** Map: swap two adjacent cards, besides the normal change to the road. */
final class MapEffect implements SpecialEffect {

    @Override
    public List<SpecialTarget> targets(EffectContext context) {
        return context.roadWorks().swappableCards().stream()
                .<SpecialTarget>map(SpecialTarget.Cards::new)
                .toList();
    }

    @Override
    public void apply(EffectContext context, SpecialTarget target) {
        context.remember(context.roadWorks().swap(((SpecialTarget.Cards) target).pair()));
    }
}
