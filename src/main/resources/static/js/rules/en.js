// Same text as the printed leaflet. It may contain simple HTML.
export default [
  {
    "title": "Gameplay",
    "paragraphs": [
      "The goal of the game is to travel along the Via dello Schenèr, collecting cargo and delivering it to the right cities.",
      "Choose who goes first; play continues clockwise. The game is played in rounds: in each round, every player takes one turn."
    ]
  },
  {
    "title": "Player turn",
    "paragraphs": [
      "On your turn you may take each of these actions once, in any order:"
    ],
    "items": [
      "Move your character along the road (mandatory). See “Moving along the road”.",
      "Change the road (optional). See “Changing the road”.",
      "<span class=\"tag advanced\">ADVANCED</span> Play a special card (optional). See “Special cards”."
    ]
  },
  {
    "title": "Free actions",
    "items": [
      "Pick up a cargo of your colour when you stop on an adjacent card. The next player chooses a position on the opposite side of the board and places your next cargo there, drawn at random from your deck.",
      "Deliver cargo to the matching city when you stop on an adjacent card. Each cargo can only be delivered to the city shown on its card (each player has one cargo that can be delivered to either city)."
    ]
  },
  {
    "title": "Changing the road",
    "paragraphs": [
      "To change the road you can:"
    ],
    "items": [
      "rotate one card, or",
      "swap the positions of two adjacent cards. If you swap two cards, you cannot rotate them."
    ],
    "after": [
      "You cannot undo a change another player has just made, but you can make a different change with the same cards.",
      "<i>Example 1: if an opponent swapped two cards, you can swap one of them with another card.</i>",
      "<i>Example 2: if an opponent rotated a card, you can swap it with an adjacent card.</i>"
    ]
  },
  {
    "title": "Moving along the road",
    "paragraphs": [
      "You can move five cards minus the number of cargo you are carrying. <i>Example: if you carry two cargo, you can move three cards.</i>",
      "Moving is mandatory. If you have no valid path, you can move one card by swapping your character with an adjacent card.",
      "To move, follow a continuous road and choose your destination card. Remove that card, put it on the terrain discard pile and place your character in its spot. In the space you left, place a new card drawn from the terrain deck (<b>you choose its orientation</b>). <b>When the terrain deck runs out, shuffle the discards to form a new deck.</b>",
      "You can pass through another character: it is open in all directions. You can also stop on the same card as another character: the character whose turn it is goes on top.",
      "You can never pass through a city or stop on it: to deliver, you must stop on a card adjacent to the city."
    ]
  },
  {
    "title": "Terrain card elements",
    "paragraphs": [
      "<span class=\"tag basic\">BASIC</span> Ignore the elements drawn on the cards and consider only the roads.",
      "<span class=\"tag advanced\">ADVANCED</span> Terrain cards with these elements have a special effect on movement:"
    ],
    "terrain": [
      {
        "design": "narrow-ew",
        "text": "You cannot pass if you are carrying more than one cargo."
      },
      {
        "design": "ford",
        "text": "When you try to cross this card, you must stop here."
      },
      {
        "design": "landslide",
        "text": "You cannot enter if you have already moved through other cards this turn. If it is the first card of your move, you may continue."
      },
      {
        "design": "customs-esw-w",
        "text": "If you cross the red line, this card counts as two cards of movement."
      },
      {
        "design": "paved-esw",
        "text": "Crossing this card does not count toward your movement limit."
      },
      {
        "design": "merchant-right",
        "text": "If you end your move on this card, you may draw a special card."
      }
    ]
  },
  {
    "title": "Special cards",
    "paragraphs": [
      "You may play a special card at any time during your turn, or during another player’s turn when its effect allows it, but only one card per turn. Announce that you are playing it, apply its effect and put it on the special card discard pile. Each card is used only once.",
      "Each time you deliver cargo to a city (no matter how many), draw a special card. You can hold at most 2 special cards: if you draw a third, you must discard one. When the special card deck runs out, shuffle the discards to form a new deck."
    ]
  },
  {
    "title": "End of the game",
    "paragraphs": [
      "The game ends at the end of the round in which at least one player has delivered five cargo: the player who delivered 5 wins. If several players are tied, the one who plays last in turn order wins.",
      "<span class=\"tag advanced\">ADVANCED</span> In case of a tie, the player who had the most special cards when delivering their last cargo wins. Only if still tied does turn order decide."
    ]
  },
  {
    "title": "Credits",
    "paragraphs": [
      "The game was created by the Associazione Antico Borgo di Zorzoi (Sovramonte - BL) with funding from the Fondazione Valtes.",
      "Designers: Eduardo Guerra and Andrea Pomelli",
      "Graphics: NPgraphics - Pradel Nicola"
    ]
  }
];
