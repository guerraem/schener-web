// Same text as the printed leaflet. It may contain simple HTML.
export default [
  {
    "title": "Desenvolvimento",
    "paragraphs": [
      "O objetivo do jogo é percorrer a Via dello Schenèr para recolher as cargas e entregá-las nas cidades certas.",
      "Escolham quem começa; o jogo segue em sentido horário. Joga-se em rodadas: em cada rodada, cada jogador faz um turno."
    ]
  },
  {
    "title": "Turno do jogador",
    "paragraphs": [
      "No seu turno, você pode fazer cada uma destas ações uma única vez, na ordem que preferir:"
    ],
    "items": [
      "Mover o personagem pela estrada (obrigatória). Veja “Mover-se pela estrada”.",
      "Mudar a estrada (opcional). Veja “Mudar a estrada”.",
      "<span class=\"tag advanced\">AVANÇADO</span> Usar uma carta especial (opcional). Veja “Cartas especiais”."
    ]
  },
  {
    "title": "Ações livres",
    "items": [
      "Recolher uma carga da sua cor quando parar em uma carta adjacente. O próximo jogador escolhe uma posição no lado oposto do tabuleiro e coloca ali a sua próxima carga, tirada ao acaso do seu baralho.",
      "Entregar cargas na cidade correspondente quando parar em uma carta adjacente. Cada carga só pode ser entregue na cidade indicada na carta (cada jogador tem uma carga que pode ser entregue em qualquer uma das duas cidades)."
    ]
  },
  {
    "title": "Mudar a estrada",
    "paragraphs": [
      "Para mudar a estrada, você pode:"
    ],
    "items": [
      "girar uma carta, ou",
      "trocar de lugar duas cartas adjacentes. Se trocar duas cartas, não pode girá-las."
    ],
    "after": [
      "Você não pode desfazer uma mudança que outro jogador acabou de fazer, mas pode fazer uma mudança diferente com as mesmas cartas.",
      "<i>Exemplo 1: se um adversário trocou duas cartas, você pode trocar uma delas com outra carta.</i>",
      "<i>Exemplo 2: se um adversário girou uma carta, você pode trocá-la com uma carta adjacente.</i>"
    ]
  },
  {
    "title": "Mover-se pela estrada",
    "paragraphs": [
      "Você pode se mover cinco cartas menos o número de cargas que transporta. <i>Exemplo: se você transporta duas cargas, pode se mover três cartas.</i>",
      "O movimento é obrigatório. Se não houver um caminho válido, você pode se mover uma carta trocando de lugar o personagem com uma carta adjacente.",
      "Para se mover, siga uma estrada contínua e escolha a carta de chegada. Retire essa carta, coloque-a no descarte do baralho de terreno e ponha o seu personagem no lugar dela. No espaço que ficou livre, coloque uma nova carta tirada do baralho de terreno (<b>você escolhe a orientação</b>). <b>Quando o baralho de terreno acabar, embaralhe o descarte para formar um novo baralho.</b>",
      "Você pode atravessar outro personagem: ele é aberto em todas as direções. Também pode parar na mesma carta de outro personagem: nesse caso, o personagem da vez fica por cima.",
      "Você nunca pode atravessar uma cidade nem parar nela: para entregar, precisa parar em uma carta adjacente à cidade."
    ]
  },
  {
    "title": "Elementos das cartas de terreno",
    "paragraphs": [
      "<span class=\"tag basic\">BÁSICO</span> Ignore os elementos desenhados nas cartas e considere apenas as estradas.",
      "<span class=\"tag advanced\">AVANÇADO</span> As cartas de terreno com estes elementos têm um efeito especial no movimento:"
    ],
    "terrain": [
      {
        "design": "narrow-ew",
        "text": "Você não pode passar se estiver transportando mais de uma carga."
      },
      {
        "design": "ford",
        "text": "Quando tentar atravessar esta carta, você precisa parar aqui."
      },
      {
        "design": "landslide",
        "text": "Você não pode entrar se já tiver passado por outras cartas neste turno. Se for a primeira carta do movimento, pode continuar."
      },
      {
        "design": "customs-esw-w",
        "text": "Se atravessar a linha vermelha, esta carta conta como duas cartas de movimento."
      },
      {
        "design": "paved-esw",
        "text": "Atravessar esta carta não conta para o limite de movimento."
      },
      {
        "design": "merchant-right",
        "text": "Se terminar o movimento nesta carta, você pode tirar uma carta especial."
      }
    ]
  },
  {
    "title": "Cartas especiais",
    "paragraphs": [
      "Você pode usar uma carta especial a qualquer momento do seu turno, ou no turno de outro jogador quando o efeito permitir, mas apenas uma carta por turno. Anuncie que vai usá-la, aplique o efeito e coloque-a no descarte das cartas especiais. Cada carta é usada uma única vez.",
      "Sempre que entregar cargas em uma cidade (não importa quantas), tire uma carta especial. Você pode ter no máximo 2 cartas especiais: se tirar uma terceira, precisa descartar uma. Quando o baralho de cartas especiais acabar, embaralhe o descarte para formar um novo baralho."
    ]
  },
  {
    "title": "Fim da partida",
    "paragraphs": [
      "A partida termina no fim da rodada em que pelo menos um jogador entregou cinco cargas: vence quem entregou 5. Em caso de empate entre esses jogadores, vence quem joga por último na ordem de turno.",
      "<span class=\"tag advanced\">AVANÇADO</span> Em caso de empate, vence quem tinha mais cartas especiais no momento de entregar a última carga. Só se o empate continuar é que vale a ordem de turno."
    ]
  },
  {
    "title": "Créditos",
    "paragraphs": [
      "O jogo foi criado pela Associazione Antico Borgo di Zorzoi (Sovramonte - BL) com financiamento da Fondazione Valtes.",
      "Autores: Eduardo Guerra e Andrea Pomelli",
      "Arte gráfica: NPgraphics - Pradel Nicola"
    ]
  }
];
