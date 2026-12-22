package it.schener.web;

import it.schener.engine.board.CardPair;
import it.schener.engine.card.PlayerColor;
import it.schener.engine.game.Game;
import it.schener.engine.special.SpecialTarget;
import it.schener.web.dto.ActionRequest;

import org.springframework.stereotype.Component;

/** Translates a request into a call to the engine. */
@Component
class ActionExecutor {

    void execute(Game game, PlayerColor player, ActionRequest action) {
        switch (needed(action.type())) {
            case MOVE -> game.move(player, needed(action.position()));
            case SWAP_PLACE -> game.swapPlace(player, needed(action.position()));
            case ROTATE_CARD -> game.rotateCard(player, needed(action.position()));
            case SWAP_CARDS -> game.swapCards(player, pair(action));
            case PICK_UP -> game.pickUpCargo(player, needed(action.spot()));
            case DELIVER -> game.deliverCargo(player);
            case PLAY_SPECIAL -> game.playSpecialCard(player, needed(action.card()), target(action));
            case END_TURN -> game.endTurn(player);
            case ORIENT_TERRAIN -> game.orientTerrain(player, needed(action.answer()));
            case PLACE_CARGO -> game.placeCargo(player, needed(action.spot()));
            case DISCARD_SPECIAL -> game.discardSpecialCard(player, needed(action.card()));
            case ANSWER_INN -> game.answerInn(player, needed(action.answer()));
        }
    }

    private static SpecialTarget target(ActionRequest action) {
        return switch (action.card()) {
            case MAP -> new SpecialTarget.Cards(pair(action));
            case DECREES -> new SpecialTarget.Terrain(needed(action.position()));
            case CART -> new SpecialTarget.Cargo(needed(action.spot()));
            case SIGNPOST -> new SpecialTarget.CargoShift(needed(action.spot()), needed(action.toSpot()));
            case HORSE, MULE, WHEEL, CARAVAN, INN -> new SpecialTarget.None();
        };
    }

    private static CardPair pair(ActionRequest action) {
        return new CardPair(needed(action.position()), needed(action.other()));
    }

    private static <T> T needed(T value) {
        if (value == null) {
            throw new ApiException(ApiException.Code.BAD_REQUEST);
        }
        return value;
    }
}
