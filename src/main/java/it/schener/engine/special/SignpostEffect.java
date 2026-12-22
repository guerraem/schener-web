package it.schener.engine.special;

import it.schener.engine.board.Board;

import java.util.List;
import java.util.stream.Stream;

/** Signpost: move a cargo on the board, of any player, to the space on its left or right. */
final class SignpostEffect implements SpecialEffect {

    @Override
    public List<SpecialTarget> targets(EffectContext context) {
        Board board = context.board();
        return board.cargo().keySet().stream()
                .flatMap(from -> Stream.of(from.shifted(-1), from.shifted(1))
                        .filter(board::isFree)
                        .<SpecialTarget>map(to -> new SpecialTarget.CargoShift(from, to)))
                .toList();
    }

    @Override
    public void apply(EffectContext context, SpecialTarget target) {
        SpecialTarget.CargoShift shift = (SpecialTarget.CargoShift) target;
        Board board = context.board();
        board.placeCargo(shift.to(), board.removeCargo(shift.from()));
    }
}
