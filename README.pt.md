# Schenèr – la via contesa (versão web)

[English](README.md) · **Português**

**[Schenèr no BoardGameGeek](https://boardgamegeek.com/boardgame/486133/schener-la-via-contesa)**: baixe as cartas e as regras para imprimir e jogar na mesa.

Jogo para 2, 3 ou 4 pessoas, nos modos básico e avançado, em italiano, inglês e português.
Todos podem jogar no mesmo dispositivo ou cada um no seu, com um código de partida.

## Baixar e rodar

1. **Instale o Java.** É preciso um JDK, versão 21 ou mais nova, por exemplo o
   [Eclipse Temurin](https://adoptium.net). Para conferir, abra um terminal e digite `java -version`.
2. **Baixe o jogo.** Nesta página do GitHub, clique em *Code > Download ZIP* e extraia o arquivo. Com o Git,
   também dá para usar `git clone` e o endereço mostrado em *Code*.
3. **Abra um terminal na pasta extraída**, a que contém o `pom.xml`.
4. **Inicie o jogo:**

   macOS ou Linux:

   ```bash
   ./mvnw spring-boot:run
   ```

   Windows:

   ```bat
   .\mvnw.cmd spring-boot:run
   ```

   A primeira vez demora mais e precisa de internet, porque o Maven e as bibliotecas são baixados.
5. **Jogue:** quando o terminal mostrar `Started SchenerApplication`, abra http://localhost:8080 no navegador.
6. **Pare:** aperte `Ctrl + C` no terminal. Sem um [banco](#partidas-guardadas-por-24-horas), as partidas em
   andamento se perdem.

Se algo der errado:

- **`JAVA_HOME` ou `java` não encontrado, ou `release version 21 not supported`:** instale o JDK 21 ou mais novo
  e abra um terminal novo.
- **`Permission denied` no macOS ou Linux:** rode `chmod +x mvnw` e tente de novo.
- **`Port 8080 was already in use`:** escolha outra porta, por exemplo `PORT=9000 ./mvnw spring-boot:run`. No
  PowerShell do Windows: `$env:PORT=9000; .\mvnw.cmd spring-boot:run`. Depois abra essa porta no navegador.

### Jogar em vários aparelhos

Na mesma rede, os outros abrem `http://IP-DO-SEU-COMPUTADOR:8080`. Passe o código da partida: o link copiado em
`localhost` só funciona no seu computador. Se não conseguirem entrar, veja se o firewall permite o Java.

### Outros comandos

| O quê | Comando |
| --- | --- |
| Rodar os testes | `./mvnw test` |
| Gerar o programa | `./mvnw package` |
| Rodar o programa gerado | `java -jar target/schener-web.jar` |

## Eclipse

1. *File > Import > Maven > Existing Maven Projects* e escolha esta pasta.
2. Para rodar: botão direito em `SchenerApplication` > *Run As > Java Application*.
3. Para testar: botão direito em `src/test/java` > *Run As > JUnit Test*.

## Organização do código

```
src/main/java/it/schener/
  engine/      as regras, em Java puro (sem Spring, sem JSON, sem web)
    card/      cartas, cores, cidades e o catálogo de terrenos
    board/     tabuleiro, posições e mudanças na estrada
    movement/  cálculo dos caminhos possíveis
    special/   efeito de cada carta especial
    game/      a partida: turnos, decisões, ações permitidas e resultado
  web/         Spring: endereços HTTP, partidas em uso e avisos aos jogadores
    store/     onde as partidas ficam guardadas (Upstash ou só a memória)
src/main/resources/static/
  js/          a interface, um módulo para cada parte
    screens/   página inicial, sala de espera e partida
    game/      tabuleiro, painel do turno, jogadores, cartas, diário, animação
    lang/      textos da interface; rules/ tem as regras e privacy/ o aviso de privacidade
src/test/java/ testes das regras e da API
```

O ponto de entrada das regras é `engine/game/Game`. `EngineIndependenceTest` falha se alguém usar
Spring ou outra tecnologia dentro de `engine`. O navegador não conhece as regras: recebe do servidor a
lista do que o jogador pode fazer e só mostra essas opções.

Os testes têm nomes que descrevem a regra. `FullMatchTest` joga partidas inteiras com jogadas aleatórias.

## Partidas guardadas por 24 horas

Cada partida é apagada 24 horas depois de iniciada (`schener.sessions.lifetime`). Até lá, quem permitiu
guardar dados no navegador pode voltar a ela pela página inicial.

O que se guarda é o sorteio inicial e a lista de jogadas; para retomar, o servidor refaz as jogadas
(`MatchArchive`). Por isso, se uma versão nova mudar as regras, partidas antigas podem não abrir mais.

Sem configuração nenhuma, as partidas ficam só na memória e se perdem quando o programa para. Para que
sobrevivam, use um banco [Upstash](https://upstash.com/pricing/redis) (o plano gratuito basta).

## Configuração

| Variável de ambiente | Para que serve |
| --- | --- |
| `UPSTASH_REDIS_REST_URL` | endereço do banco |
| `UPSTASH_REDIS_REST_TOKEN` | senha do banco (é secreta: nunca a coloque no código) |
| `PRIVACY_CONTROLLER` | pessoa ou associação responsável, mostrada no aviso de privacidade |
| `PRIVACY_CONTACT` | contato para pedidos sobre dados, por exemplo um e-mail |
| `PRIVACY_PROCESSORS` | empresas que hospedam o site, por exemplo `Render, Upstash` |
| `PORT` | porta; 8080 se não for definida |

## Publicar grátis no Render

É preciso **um único servidor**: ele guarda na memória as partidas em uso.

1. No [Upstash](https://console.upstash.com), crie um banco Redis gratuito em uma região da União Europeia,
   de preferência Frankfurt. Na página do banco, copie o endereço HTTPS (REST) e o *Token*. Não use o
   token somente de leitura.
2. Crie um repositório no GitHub com o conteúdo desta pasta (o `Dockerfile` deve ficar na raiz).
3. No [Render](https://render.com), escolha *New > Web Service* e selecione o repositório.
4. Em *Language* escolha *Docker*, em *Region* Frankfurt e em *Instance Type* *Free*.
5. Em *Environment Variables*, preencha as variáveis da tabela acima, menos `PORT`. Crie o serviço.

Limites do [plano gratuito](https://render.com/docs/free) do Render: 512 MB de memória e 0,1 de
processador. O servidor dorme após 15 minutos sem acessos e leva cerca de 1 minuto para acordar; com o
Upstash configurado, as partidas continuam lá.

Limites do Upstash gratuito: 250 MB e 500 mil comandos por mês (um por jogada). Bancos sem nenhum acesso
por cerca de 30 dias [são apagados](https://upstash.com/docs/redis/help/faq), com aviso por e-mail.

Alternativa ao Render: [Google Cloud Run](https://cloud.google.com/run/pricing), com o mesmo
`Dockerfile`, no máximo 1 instância e tempo limite de 60 minutos.

## Privacidade (GDPR)

- Sem permissão, o navegador só guarda dados na aba aberta, além da própria resposta. Com permissão, guarda
  as partidas recentes e o idioma. A pergunta volta depois de seis meses.
- A escolha pode ser mudada em *Privacidade*, no rodapé; recusar apaga na hora o que estava guardado.
- O jogo não usa cookies, estatísticas nem publicidade. O vídeo do YouTube só é carregado quando a pessoa
  clica nele; os endereços dos vídeos e da página no BGG estão em `js/screens/about.js`.
- **Antes de publicar:** preencha `PRIVACY_CONTROLLER` e `PRIVACY_CONTACT`, aceite os acordos de
  tratamento de dados (DPA) do Render e do Upstash e peça a alguém da área que revise os textos em
  `js/privacy/`.

## Como as regras foram interpretadas

Pontos que o manual deixa em aberto e a escolha feita no código:

- **Girar** é sempre 180°, porque as cartas não são quadradas.
- Só cartas de terreno podem ser giradas ou trocadas, não personagens nem cidades.
- Não se pode **desfazer** a mudança feita no turno imediatamente anterior.
- A **nova carga** vai para o lado oposto (em cima ou embaixo), em qualquer coluna livre. Quem a coloca é
  o próximo jogador, na hora, já vendo qual é a carga.
- A entrega deixa na cidade todas as cargas possíveis. O **mercador** dá a carta especial automaticamente,
  mas não quando se chega a ele trocando de lugar.
- **Caravana**: todas as cartas sem elementos contam como abertas para todos os lados nesse movimento.
- **Roda**: ignora passagem estreita, vau, deslizamento e alfândega. **Mula**: ignora o peso das cargas e a
  passagem estreita.
- **Carroça**: troca qualquer carga à espera pela próxima do mesmo jogador; a antiga vai para o fim da
  pilha. **Placa**: move qualquer carga à espera uma coluna para o lado.
- **Decretos**: quem joga escolhe a orientação da carta nova.
- Uma carta especial por jogador em cada turno; a locanda jogada no turno de outro também conta.
- O primeiro jogador é sorteado. As cartas especiais dos adversários ficam ocultas.
- O jogo em equipes não foi incluído.

## Imagens

As cartas estão em WebP, em resolução de tela. Se o desenho mudar, `tools/export_images.py` as gera de
novo a partir dos PDFs de impressão.

## Licença

Livre para uso não comercial:

- **Código:** [PolyForm Noncommercial 1.0.0](LICENSE.md)
- **Ilustrações e regras:** [CC BY-NC-SA 4.0](LICENSE-ARTWORK.txt). Pode compartilhar e adaptar, dando o
  crédito e mantendo a mesma licença.

As fontes e outras partes de terceiros mantêm as próprias licenças. O [NOTICE.md](NOTICE.md) (em inglês) mostra
o que cada licença cobre e o crédito a dar.
