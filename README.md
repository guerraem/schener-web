# Schenèr – la via contesa (web version)

**English** · [Português](README.pt.md)

**[Schenèr on BoardGameGeek](https://boardgamegeek.com/boardgame/486133/schener-la-via-contesa)**: download the cards and rules to print and play at the table.

**[Play it online](https://schener-web.onrender.com/)**: deployed version of this web application.

<img src="src/main/resources/static/img/cover.webp" alt="A carrier on the mountain road" width="280">

The web version of a card game about the ancient Via dello Schenèr, the Alpine road between Primiero and
Feltre. Carry your cargo from one end to the other while the road changes under everyone's feet.

- 2, 3 or 4 players, basic and advanced modes
- On one shared device, or each player on their own with a match code
- Italian, English and Portuguese

**Learn to play:** video in [Italian](https://www.youtube.com/watch?v=jLE65Di2DUQ),
[English](https://www.youtube.com/watch?v=JXADaBiVxcc) or
[Portuguese](https://www.youtube.com/watch?v=Y0ubQUW6egc).

## Download and run

1. **Install Java.** You need a JDK, version 21 or newer, for example [Eclipse Temurin](https://adoptium.net).
   To check, open a terminal and type `java -version`.
2. **Download the game.** On this GitHub page, click *Code > Download ZIP* and extract the file. With Git, you
   can use `git clone` and the address shown under *Code* instead.
3. **Open a terminal in the extracted folder**, the one that contains `pom.xml`.
4. **Start the game:**

   macOS or Linux:

   ```bash
   ./mvnw spring-boot:run
   ```

   Windows:

   ```bat
   .\mvnw.cmd spring-boot:run
   ```

   The first time takes longer and needs the internet, because Maven and the libraries are downloaded.
5. **Play:** when the terminal shows `Started SchenerApplication`, open http://localhost:8080 in the browser.
6. **Stop:** press `Ctrl + C` in the terminal. Without a [database](#matches-are-kept-for-24-hours), the
   matches in progress are lost.

If something goes wrong:

- **`JAVA_HOME` or `java` not found, or `release version 21 not supported`:** install JDK 21 or newer and open
  a new terminal.
- **`Permission denied` on macOS or Linux:** run `chmod +x mvnw` and try again.
- **`Port 8080 was already in use`:** choose another port, for example `PORT=9000 ./mvnw spring-boot:run`. In
  Windows PowerShell: `$env:PORT=9000; .\mvnw.cmd spring-boot:run`. Then open that port in the browser.

### Play on several devices

On the same network, the others open `http://YOUR-COMPUTER-IP:8080`. Give them the match code: a link copied
from `localhost` works only on your computer. If they cannot connect, check that the firewall allows Java.

### Other commands

| What | Command |
| --- | --- |
| Run the tests | `./mvnw test` |
| Build the program | `./mvnw package` |
| Run the built program | `java -jar target/schener-web.jar` |

### Eclipse

1. *File > Import > Maven > Existing Maven Projects* and choose this folder.
2. To run: right-click `SchenerApplication` > *Run As > Java Application*.
3. To test: right-click `src/test/java` > *Run As > JUnit Test*.

## Code structure

```
src/main/java/it/schener/
  engine/      the rules, in plain Java (no Spring, JSON or web)
    card/      cards, colours, cities and the terrain catalogue
    board/     board, positions and changes to the road
    movement/  finds the possible paths
    special/   the effect of each special card
    game/      the match: turns, decisions, allowed actions and result
  web/         Spring: HTTP addresses, matches in use and updates to the players
    store/     where matches are kept (Upstash, or memory only)
src/main/resources/static/
  js/          the interface, one module for each part
    screens/   home page, waiting room and match
    game/      board, turn panel, players, cards, log and animation
    lang/      interface texts; rules/ has the rules and privacy/ the privacy notice
src/test/java/ tests of the rules and the API
```

The rules start at `engine/game/Game`. `EngineIndependenceTest` fails if Spring or another technology is
used inside `engine`. The browser does not know the rules: the server sends it the list of what the player
can do, and it shows only those options.

Test names describe the rule they check. `FullMatchTest` plays whole matches with random moves.

## Matches are kept for 24 hours

Each match is deleted 24 hours after it starts (`schener.sessions.lifetime`). Until then, players who
allowed data to be kept in their browser can continue it from the home page.

Only the initial shuffle and the list of moves are saved; to resume, the server replays the moves
(`MatchArchive`). If a new version changes the rules, older matches may therefore no longer open.

With no configuration, matches stay in memory and are lost when the program stops. To keep them, use an
[Upstash](https://upstash.com/pricing/redis) database (the free plan is enough).

## Configuration

All variables are optional.

| Environment variable | Purpose |
| --- | --- |
| `UPSTASH_REDIS_REST_URL` | address of the database |
| `UPSTASH_REDIS_REST_TOKEN` | password of the database (secret: never put it in the code) |
| `PRIVACY_CONTROLLER` | person or association responsible, shown in the privacy notice |
| `PRIVACY_CONTACT` | public contact for requests about data, such as an email address |
| `PRIVACY_PROCESSORS` | companies that host the site, for example `Render, Upstash` |
| `PORT` | port; 8080 if not set |

## Publish it free on Render

Use **a single server**: it keeps the matches in use in its memory.

1. On [Upstash](https://console.upstash.com), create a free Redis database in a European Union region,
   preferably Frankfurt. On its page, copy the HTTPS (REST) address and the *Token*, not the read-only one.
2. Create a GitHub repository with the contents of this folder (`Dockerfile` must be at the root).
3. On [Render](https://render.com), choose *New > Web Service* and select the repository.
4. Set *Language* to *Docker*, *Region* to Frankfurt and *Instance Type* to *Free*.
5. Under *Environment Variables*, fill in the variables above, except `PORT`. Create the service.
6. Check the logs: `Matches are saved in Upstash` means that the database is configured.

Limits of the free plans:

- **[Render](https://render.com/docs/free):** 512 MB of memory and 0.1 CPU. The server sleeps after 15
  minutes without visits and takes about 1 minute to wake up. With Upstash, the matches are still there.
- **Upstash:** 250 MB and 500,000 commands a month (one per move). Databases with no requests for about 30
  days [are deleted](https://upstash.com/docs/redis/help/faq), after a warning by email.

[Google Cloud Run](https://cloud.google.com/run/pricing) is an alternative, with the same `Dockerfile`, at
most 1 instance and a 60-minute timeout.

## Privacy (GDPR)

- Without permission, the browser keeps data only in the open tab, plus the answer itself. With permission,
  it keeps recent matches and the language. The question returns after six months.
- The choice can be changed under *Privacy* in the footer; refusing deletes the saved data at once.
- The game uses no cookies, statistics or advertising. The YouTube video is loaded only when someone clicks
  it. The addresses of the videos and the BGG page are in `js/screens/about.js`.
- **Before publishing:** set `PRIVACY_CONTROLLER` and `PRIVACY_CONTACT`, accept the data processing
  agreements (DPA) of Render and Upstash, and ask a specialist to review the texts in `js/privacy/`.

## How the rules were interpreted

Choices made in the code where the manual leaves room:

- **Rotating** is always by 180°, because the cards are not square.
- Only terrain cards can be rotated or swapped, not characters or cities.
- A player cannot **undo** the change made in the turn immediately before.
- **New cargo** goes to the opposite side (top or bottom), in any free column. The next player places it
  at once, already seeing which cargo it is.
- A delivery leaves every possible cargo in the city. The **merchant** gives the special card
  automatically, but not when a player reaches him by swapping places.
- **Caravan:** all cards without elements count as open on every side for that move.
- **Wheel:** ignores narrow passes, fords, landslides and customs. **Mule:** ignores the weight of the
  cargo and narrow passes.
- **Cart:** replaces any waiting cargo with the same player's next one; the old one goes to the bottom of
  the pile. **Signpost:** moves any waiting cargo one column sideways.
- **Decrees:** the player chooses which way round the new card goes.
- One special card per player in each turn; an inn played in someone else's turn also counts.
- The first player is drawn at random. Opponents' special cards are hidden.
- Team play is not included.

## Images

The cards are WebP files at screen resolution. If the artwork changes, `tools/export_images.py` creates
them again from the print PDFs.

## Credits

Promoted by the Associazione Antico Borgo di Zorzoi (Sovramonte, Belluno, Italy) and funded by the
Fondazione Valtes.

Designers: Eduardo Guerra and Andrea Pomelli. Graphics: NPgraphics – Pradel Nicola.

## Licence

Free for non-commercial use:

- **Code:** [PolyForm Noncommercial 1.0.0](LICENSE.md)
- **Artwork and rules:** [CC BY-NC-SA 4.0](LICENSE-ARTWORK.txt). Share and adapt them with credit, and keep
  the same licence.

Fonts and other third-party parts keep their own licences. [NOTICE.md](NOTICE.md) shows what each licence
covers and the credit to give.
