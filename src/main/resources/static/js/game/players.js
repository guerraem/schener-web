/** The players in turn order, with what they carry and what they have delivered. */

import { cargoImage, characterImage } from "../cards.js";
import { el } from "../dom.js";
import { t } from "../i18n.js";
import { cargoLabel, explainCargo } from "./explanations.js";

const CARGO_TO_WIN = 5;

export function renderPlayers(game) {
  return el("section", { class: "players" }, game.view.players.map((player) => renderPlayer(game, player)));
}

function renderPlayer(game, player) {
  const { table, gameMode, playMode } = game.view;
  const cargo = (type, delivered) => explainCargo(game,
    el("img", { src: cargoImage(player.color, type), alt: delivered ? t(`cargo.${type}`) : cargoLabel(game, type) }),
    { owner: player.color, type }, delivered);
  const active = table.current === player.color ? "current" : "";
  return el("article", { class: `player ${player.color.toLowerCase()} ${active}` },
    el("img", { class: "portrait", src: characterImage(player.color, player.figure), alt: "" }),
    el("div", {},
      el("h3", {}, player.name, player.mine && playMode === "REMOTE" && el("small", {}, ` (${t("players.you")})`)),
      el("dl", {},
        el("dt", {}, t("players.carried")),
        el("dd", { class: "carried" }, player.carried.length ? player.carried.map((type) => cargo(type, false)) : t("players.none")),
        el("dt", {}, t("players.delivered")),
        el("dd", { class: "delivered" }, player.delivered.map((type) => cargo(type, true)),
          Array.from({ length: CARGO_TO_WIN - player.delivered.length }, () => el("span", { class: "empty" }))),
        gameMode === "ADVANCED" && [
          el("dt", {}, t("players.special")), el("dd", {}, String(player.specialCards))])));
}
