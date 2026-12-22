package it.schener.engine.special;

import java.util.List;

/** Decrees: replace a card with an obstacle with the next one from the terrain deck. */
final class DecreesEffect implements SpecialEffect {

    @Override
    public List<SpecialTarget> targets(EffectContext context) {
        return context.board().terrain().entrySet().stream()
                .filter(entry -> entry.getValue().feature().isObstacle())
                .<SpecialTarget>map(entry -> new SpecialTarget.Terrain(entry.getKey()))
                .toList();
    }

    @Override
    public void apply(EffectContext context, SpecialTarget target) {
        context.replaceTerrain(((SpecialTarget.Terrain) target).position());
    }
}
