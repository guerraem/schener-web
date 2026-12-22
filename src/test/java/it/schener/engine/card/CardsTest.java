package it.schener.engine.card;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

class CardsTest {

    @Test
    void the_printed_game_has_37_terrain_cards() {
        List<TerrainCard> cards = TerrainCatalog.allCards();
        assertEquals(37, cards.size());
        assertEquals(37, cards.stream().map(TerrainCard::id).distinct().count());
        assertEquals(21, cards.stream().filter(card -> card.feature() == TerrainFeature.NONE).count());
        assertEquals(4, cards.stream().filter(card -> card.feature() == TerrainFeature.CUSTOMS).count());
        assertTrue(cards.stream().allMatch(card -> card.tollSide() == null || card.openings().contains(card.tollSide())));
    }

    @Test
    void only_food_can_go_to_both_cities() {
        for (CargoCard cargo : CargoCard.allOf(PlayerColor.GREEN)) {
            assertEquals(cargo.type() == CargoType.FOOD ? 2 : 1, cargo.type().destinations().size());
        }
    }

    @Test
    void discards_form_a_new_deck_when_it_runs_out() {
        CardPile<Integer> pile = new CardPile<>(List.of(1, 2, 3), new Random(1));
        Set<Integer> drawn = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            int card = pile.draw().orElseThrow();
            drawn.add(card);
            pile.discard(card);
        }
        assertEquals(Set.of(1, 2, 3), drawn);
        assertEquals(0, pile.deckSize());
        assertTrue(pile.draw().isPresent());
        assertEquals(2, pile.deckSize());
        assertEquals(0, pile.discardSize());
    }
}
