/** The special cards that this browser can see. On a shared device they start face down. */

import { specialBack, specialImage } from "../cards.js";
import { button, el } from "../dom.js";
import { t } from "../i18n.js";
import { explainSpecial } from "./explanations.js";
import { specialPicker } from "./picker.js";

export function renderHand(game) {
  const { table, playMode } = game.view;
  const local = playMode === "LOCAL";
  const title = local ? t("hand.of", { name: game.playerName(table.handOwner) }) : t("hand.title");
  const mustDiscard = table.myTurn && table.decision?.type === "DISCARD_SPECIAL";
  const visible = game.handVisible;
  const toggle = () => { game.handVisible = !visible; game.refresh(); };
  return el("section", { class: `hand ${table.handOwner.toLowerCase()}` },
    el("h3", {}, title),
    table.hand.length === 0 ? el("p", {}, t("hand.empty"))
      : el("div", { class: "hand-cards" }, table.hand.map((card) => visible
        ? renderCard(game, card, mustDiscard)
        : el("img", { src: specialBack, alt: t("hand.title") }))),
    local && table.hand.length > 0 && button(t(visible ? "hand.hide" : "hand.show"), toggle, "quiet"));
}

function renderCard(game, card, mustDiscard) {
  const option = game.view.table.actions?.specialCards.find((special) => special.card === card);
  const play = () => {
    const picker = specialPicker(option);
    if (picker) game.pick(picker); else game.act({ type: "PLAY_SPECIAL", card });
  };
  const run = mustDiscard ? () => game.act({ type: "DISCARD_SPECIAL", card }) : option ? play : null;
  const note = run ? "" : t(card === "INN" ? "hand.inn" : "hand.notNow");
  // the explanation is on a wrapper, because disabled buttons do not react to the mouse
  return explainSpecial(el("div", {},
    el("button", { type: "button", class: `special ${mustDiscard ? "discard" : ""}`, disabled: !run, onclick: run },
      el("img", { src: specialImage(card), alt: `${t(`special.${card}`)}: ${t(`specialHelp.${card}`)} ${note}` }))),
  card, note);
}
