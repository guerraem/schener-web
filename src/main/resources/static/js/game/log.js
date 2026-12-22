/** What has happened, newest first. */

import { el } from "../dom.js";
import { t } from "../i18n.js";

const CARGO_EVENTS = ["CARGO_PICKED_UP", "CARGO_DELIVERED"];
const SPECIAL_EVENTS = ["SPECIAL_PLAYED", "SPECIAL_DISCARDED"];
const PLAYER_EVENTS = ["CARGO_PLACED", "STOPPED_AT_INN"];

function describe(game, { type, player, detail }) {
  const translated = CARGO_EVENTS.includes(type) ? t(`cargo.${detail}`)
    : SPECIAL_EVENTS.includes(type) ? t(`special.${detail}`)
    : PLAYER_EVENTS.includes(type) ? game.playerName(detail) : "";
  return t(`log.${type}`, { player: game.playerName(player), detail: translated });
}

export function renderLog(game) {
  return el("section", { class: "log" },
    el("h3", {}, t("log.title")),
    el("ol", {}, [...game.view.table.events].reverse().map((event) =>
      el("li", { class: `${event.player.toLowerCase()} ${event.type === "TURN_STARTED" ? "turn" : ""}` },
        describe(game, event)))));
}
