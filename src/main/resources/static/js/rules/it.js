// Same text as the printed leaflet. It may contain simple HTML.
export default [
  {
    "title": "Svolgimento",
    "paragraphs": [
      "Lo scopo del gioco è percorrere la Via dello Schenèr per raccogliere i carichi e consegnarli nelle rispettive città.",
      "Scegliete chi inizia; si prosegue in senso orario. Si gioca a round: in ogni round ciascun giocatore svolge un turno."
    ]
  },
  {
    "title": "Turno del giocatore",
    "paragraphs": [
      "Nel tuo turno puoi svolgere ciascuna di queste azioni una sola volta, nell’ordine che preferisci:"
    ],
    "items": [
      "Muovere il personaggio sulla strada (obbligatoria). Vedi “Muoversi sulla strada”.",
      "Cambiare la strada (facoltativa). Vedi “Cambiare la strada”.",
      "<span class=\"tag advanced\">AVANZATA</span> Usare una carta speciale (facoltativa). Vedi “Carte speciali”."
    ]
  },
  {
    "title": "Azioni gratuite",
    "items": [
      "Raccogliere un carico del tuo colore quando ti fermi su una carta adiacente. Il giocatore successivo sceglie una posizione sul lato opposto del tabellone e vi mette il tuo carico successivo, pescato a caso dal tuo mazzo.",
      "Consegnare i carichi nella città corrispondente quando ti fermi su una carta adiacente. Un carico si consegna solo nella città indicata sulla carta (ogni giocatore ha un carico consegnabile in entrambe le città)."
    ]
  },
  {
    "title": "Cambiare la strada",
    "paragraphs": [
      "Per cambiare la strada puoi:"
    ],
    "items": [
      "ruotare una carta, oppure",
      "scambiare di posto due carte adiacenti. Se scambi due carte, non puoi ruotarle."
    ],
    "after": [
      "Non puoi annullare un cambiamento appena fatto da un altro giocatore, ma puoi fare un cambiamento diverso con le stesse carte.",
      "<i>Esempio 1: se un avversario ha scambiato due carte, puoi scambiarne una con un’altra carta.</i>",
      "<i>Esempio 2: se un avversario ha ruotato una carta, puoi scambiarla con una carta adiacente.</i>"
    ]
  },
  {
    "title": "Muoversi sulla strada",
    "paragraphs": [
      "Puoi muoverti di cinque carte meno il numero di carichi che trasporti. <i>Esempio: se trasporti due carichi, puoi muoverti di tre carte.</i>",
      "Il movimento è obbligatorio. Se non hai un percorso valido, puoi muoverti di una carta scambiando di posto il personaggio con una carta adiacente.",
      "Per muoverti segui una strada continua e scegli la carta di arrivo. Togli quella carta, mettila negli scarti del mazzo terreno e metti al suo posto il tuo personaggio. Nello spazio lasciato libero metti una nuova carta pescata dal mazzo terreno (<b>l’orientamento lo scegli tu</b>). <b>Quando il mazzo terreno finisce, mescola gli scarti e forma un nuovo mazzo.</b>",
      "Puoi attraversare un altro personaggio: è aperto in tutte le direzioni. Puoi anche fermarti sulla stessa carta di un altro personaggio: in questo caso sopra va il personaggio di turno.",
      "Non puoi mai attraversare una città né fermarti su di essa: per consegnare devi fermarti su una carta adiacente alla città."
    ]
  },
  {
    "title": "Elementi delle carte terreno",
    "paragraphs": [
      "<span class=\"tag basic\">BASE</span> Ignora gli elementi disegnati sulle carte e considera solo le strade.",
      "<span class=\"tag advanced\">AVANZATA</span> Le carte terreno con questi elementi hanno un effetto speciale sul movimento:"
    ],
    "terrain": [
      {
        "design": "narrow-ew",
        "text": "Non puoi passare se trasporti più di un carico."
      },
      {
        "design": "ford",
        "text": "Quando provi ad attraversare questa carta, devi fermarti qui."
      },
      {
        "design": "landslide",
        "text": "Non puoi entrare se in questo turno ti sei già mosso su altre carte. Se è la prima carta del movimento, puoi proseguire."
      },
      {
        "design": "customs-esw-w",
        "text": "Se attraversi la linea rossa, la carta conta come due carte di movimento."
      },
      {
        "design": "paved-esw",
        "text": "Attraversare questa carta non conta per il limite di movimento."
      },
      {
        "design": "merchant-right",
        "text": "Se finisci il movimento su questa carta, puoi pescare una carta speciale."
      }
    ]
  },
  {
    "title": "Carte speciali",
    "paragraphs": [
      "Puoi usare una carta speciale in qualsiasi momento del tuo turno, oppure nel turno di un altro giocatore quando il suo effetto lo prevede, ma solo una carta per turno. Dichiara che la usi, applica l’effetto e mettila negli scarti delle carte speciali. Ogni carta si usa una sola volta.",
      "Ogni volta che consegni carichi in una città (non importa quanti), peschi una carta speciale. Puoi tenere al massimo 2 carte speciali: se ne peschi una terza, devi scartarne una. Quando il mazzo delle carte speciali finisce, mescola gli scarti e forma un nuovo mazzo."
    ]
  },
  {
    "title": "Fine della partita",
    "paragraphs": [
      "La partita finisce al termine del round in cui almeno un giocatore ha consegnato cinque carichi: vince chi ne ha consegnati 5. In caso di parità tra questi giocatori, vince chi gioca per ultimo nell’ordine di turno.",
      "<span class=\"tag advanced\">AVANZATA</span> In caso di parità vince chi aveva più carte speciali al momento di consegnare l’ultimo carico. Solo se la parità rimane si considera l’ordine di turno."
    ]
  },
  {
    "title": "Collaborazioni",
    "paragraphs": [
      "Il gioco è stato realizzato dall’Associazione Antico Borgo di Zorzoi (Sovramonte - BL) grazie al finanziamento della Fondazione Valtes.",
      "Autori: Eduardo Guerra e Andrea Pomelli",
      "Grafica: NPgraphics - Pradel Nicola"
    ]
  }
];
