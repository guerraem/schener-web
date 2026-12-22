package it.schener.web;

import it.schener.web.dto.ActionRequest;
import it.schener.web.dto.ActionRequest.Type;
import it.schener.web.dto.GameView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Chooses any of the actions that the server offers, as somebody clicking at random would do. */
final class RandomBrowser {

    private final Random random;

    RandomBrowser(long seed) {
        this.random = new Random(seed);
    }

    ActionRequest choose(GameView view) {
        GameView.TableView table = view.table();
        if (table.decision() != null) {
            return switch (table.decision().type()) {
                case "ORIENT_TERRAIN" -> answer(Type.ORIENT_TERRAIN);
                case "STOP_AT_INN" -> answer(Type.ANSWER_INN);
                case "PLACE_CARGO" ->
                        new ActionRequest(Type.PLACE_CARGO, null, null, any(table.decision().spots()), null, null, null);
                case "DISCARD_SPECIAL" ->
                        new ActionRequest(Type.DISCARD_SPECIAL, null, null, null, null, any(table.hand()), null);
                default -> throw new IllegalStateException(table.decision().type());
            };
        }
        return any(options(table.actions()));
    }

    private static List<ActionRequest> options(GameView.ActionsView actions) {
        List<ActionRequest> options = new ArrayList<>();
        actions.routes().forEach(route ->
                options.add(new ActionRequest(Type.MOVE, route.destination(), null, null, null, null, null)));
        actions.swapPlaces().forEach(position ->
                options.add(new ActionRequest(Type.SWAP_PLACE, position, null, null, null, null, null)));
        actions.rotatable().stream().limit(2).forEach(position ->
                options.add(new ActionRequest(Type.ROTATE_CARD, position, null, null, null, null, null)));
        actions.swappable().stream().limit(2).forEach(pair ->
                options.add(new ActionRequest(Type.SWAP_CARDS, pair.first(), pair.second(), null, null, null, null)));
        actions.pickUps().forEach(spot ->
                options.add(new ActionRequest(Type.PICK_UP, null, null, spot, null, null, null)));
        if (actions.deliveryCity() != null) {
            options.add(new ActionRequest(Type.DELIVER, null, null, null, null, null, null));
        }
        actions.specialCards().forEach(special -> special.targets().stream().limit(3).forEach(target ->
                options.add(new ActionRequest(Type.PLAY_SPECIAL, target.position(), target.other(), target.spot(),
                        target.toSpot(), special.card(), null))));
        if (actions.canEndTurn()) {
            options.add(new ActionRequest(Type.END_TURN, null, null, null, null, null, null));
        }
        return options;
    }

    private ActionRequest answer(Type type) {
        return new ActionRequest(type, null, null, null, null, null, random.nextBoolean());
    }

    private <T> T any(List<T> options) {
        return options.get(random.nextInt(options.size()));
    }
}
