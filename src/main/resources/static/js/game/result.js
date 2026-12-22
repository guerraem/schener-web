/** Final ranking. */

import { characterImage } from "../cards.js";
import { button, dialog, el } from "../dom.js";
import { t } from "../i18n.js";

export function showResult({ players, table }, onExit) {
  const ranking = table.ranking.map((color) => players.find((player) => player.color === color));
  dialog(t("result.title", { name: ranking[0].name }),
    el("ol", { class: "ranking" }, ranking.map((player) => el("li", { class: player.color.toLowerCase() },
      el("img", { src: characterImage(player.color, player.figure), alt: "" }),
      el("strong", {}, player.name),
      el("span", {}, t("result.delivered", { n: player.delivered.length }))))),
    [(close) => button(t("app.close"), close),
      (close) => button(t("result.again"), () => { close(); onExit(); }, "primary")]);
}
