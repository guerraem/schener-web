/** The match: receives the views from the server and shows the waiting room, the table and the result. */

import { sendAction } from "../api.js";
import { connect } from "../connection.js";
import { el, toast } from "../dom.js";
import { animateNewEvents, lastEventNumber } from "../game/animation.js";
import { renderBoard } from "../game/board.js";
import { renderHand } from "../game/hand.js";
import { renderLog } from "../game/log.js";
import { renderPanel } from "../game/panel.js";
import { renderPlayers } from "../game/players.js";
import { showResult } from "../game/result.js";
import { t } from "../i18n.js";
import { dropRecent, keepTicket } from "../tickets.js";
import { hideTooltip } from "../tooltip.js";
import { renderLobby } from "./lobby.js";

export function gameScreen(ticket, { onExit, onLost }) {
  /**
   * What every part of the table receives.
   *  - view: what the server sent; picker: choice in progress (see game/picker.js)
   *  - turnedCard: orientation being tried for a new terrain card; previewed: destination touched once
   *  - handVisible: on a shared device the special cards stay face down until asked
   */
  const game = {
    view: null,
    picker: null,
    turnedCard: false,
    previewed: null,
    handVisible: false,
    act,
    pick,
    refresh: () => render(),
    playerName: (color) => game.view.players.find((player) => player.color === color)?.name ?? "",
  };
  let root;
  let busy = false;
  let seenEvents = null;
  let resultShown = false;

  const connection = connect(ticket, { onView: receive, onLost });

  function receive(view) {
    const before = game.view?.table;
    const now = view.table;
    if (view.expiresAt !== ticket.expiresAt) keepTicket(Object.assign(ticket, { expiresAt: view.expiresAt }));
    game.view = view;
    game.picker = null;
    game.turnedCard = false;
    game.previewed = null;
    if (now && before?.awaited !== now.awaited) game.handVisible = view.playMode === "REMOTE";
    render();
    if (!now) return;

    document.title = `${now.myTurn && view.playMode === "REMOTE" ? `● ${t("app.yourTurnTitle")} – ` : ""}Schenèr`;
    if (now.myTurn && before?.awaited !== now.awaited) {
      toast(t("status.yourTurn", { name: game.playerName(now.awaited) }), now.awaited.toLowerCase());
    }
    if (seenEvents !== null) animateNewEvents(root, now.events, seenEvents);
    seenEvents = lastEventNumber(now.events);
    if (now.ranking && !resultShown) {
      resultShown = true;
      dropRecent(ticket);
      showResult(view, onExit);
    }
  }

  /** Sends an action; the answer is the new state of the match. */
  async function act(action) {
    if (busy) return;
    busy = true;
    try {
      connection.receive(await sendAction(ticket, action));
    } catch (error) {
      const key = `errors.${error.code}`;
      toast(t(key) === key ? t("errors.default") : t(key), "error");
      connection.refresh();
    } finally {
      busy = false;
    }
  }

  /** Starts, or cancels with null, a choice on the board. */
  function pick(picker) {
    game.picker = picker;
    game.previewed = null;
    render();
  }

  function render(target = root) {
    root = target;
    if (!root) return;
    if (!game.view) {
      root.className = "lobby";
      root.replaceChildren(el("section", { class: "sheet" }, el("p", {}, t("app.connecting"))));
      return;
    }
    hideTooltip();
    if (!game.view.table) {
      renderLobby(root, game.view);
      return;
    }
    const logPosition = root.querySelector(".log ol")?.scrollTop ?? 0;
    root.className = "table";
    root.replaceChildren(
      renderPanel(game),
      renderBoard(game),
      el("aside", {},
        renderPlayers(game),
        game.view.gameMode === "ADVANCED" && renderHand(game),
        renderLog(game)));
    root.querySelector(".log ol").scrollTop = logPosition;
  }

  return { render, close: () => { hideTooltip(); connection.close(); } };
}
