/** Whose turn it is, what they can do and the buttons to do it. */

import { cargoImage } from "../cards.js";
import { button, el } from "../dom.js";
import { t } from "../i18n.js";
import { formatExpiry } from "../site.js";
import { cargoLabel, explainCargo } from "./explanations.js";
import { rotatePicker, swapPicker } from "./picker.js";

export function renderPanel(game) {
  const { view } = game;
  const { table } = view;
  const color = (table.awaited ?? table.ranking[0]).toLowerCase();
  const [title, hints, buttons] = table.ranking ? [t("status.over"), [], []]
    : table.myTurn ? myTurn(game) : waiting(game);
  return el("section", { class: `panel ${color}${table.myTurn ? " mine" : ""}`, "aria-live": "polite" },
    el("div", { class: "panel-text" },
      el("h2", {}, title),
      hints.map((hint) => el("p", {}, hint))),
    table.myTurn && table.decision?.type === "PLACE_CARGO" && explainCargo(game, el("img", { class: "card-in-panel",
      src: cargoImage(table.decision.cargo.owner, table.decision.cargo.type),
      alt: cargoLabel(game, table.decision.cargo.type) }), table.decision.cargo),
    el("div", { class: "panel-buttons" }, buttons),
    el("div", { class: "facts" },
      el("span", { class: table.lastRound ? "last-round" : "" },
        table.lastRound ? t("status.lastRound") : t("status.round", { n: table.round })),
      el("span", {}, t(view.gameMode === "BASIC" ? "status.basic" : "status.advanced")),
      view.playMode === "REMOTE" && el("span", {}, t("status.code", { id: view.id })),
      !table.ranking && el("span", {}, t("duration.until", { time: formatExpiry(view.expiresAt) }))));
}

/** What the other players see: who everybody is waiting for, and why. */
function waiting(game) {
  const { awaited, decision } = game.view.table;
  const name = game.playerName(awaited);
  const reason = {
    PLACE_CARGO: () => t("status.waitCargo", { name, owner: game.playerName(decision.cargo.owner) }),
    ORIENT_TERRAIN: () => t("status.waitOrient", { name }),
    DISCARD_SPECIAL: () => t("status.waitDiscard", { name }),
    SECRET: () => t("status.waitDecide", { name }),
  }[decision?.type] ?? (() => t("status.waitMove", { name }));
  return [t("status.wait", { name }), [reason()], []];
}

function myTurn(game) {
  const { table } = game.view;
  const title = t("status.yourTurn", { name: game.playerName(table.awaited) });
  if (game.picker) {
    return [title, [t(game.picker.hint)], [button(t("app.cancel"), () => game.pick(null))]];
  }
  return table.decision ? [title, ...decide(game, table.decision)] : [title, ...play(game, table)];
}

function decide(game, decision) {
  switch (decision.type) {
    case "ORIENT_TERRAIN":
      return [[t("hint.orient")], [
        button(t("actions.turnCard"), () => { game.turnedCard = !game.turnedCard; game.refresh(); }),
        button(t("actions.confirm"), () => game.act({ type: "ORIENT_TERRAIN", answer: game.turnedCard }), "primary")]];
    case "PLACE_CARGO":
      return [[t("hint.placeCargo", { owner: game.playerName(decision.cargo.owner) })], []];
    case "STOP_AT_INN":
      return [[t("hint.inn", { traveller: game.playerName(decision.traveller) })], [
        button(t("actions.innNo"), () => game.act({ type: "ANSWER_INN", answer: false })),
        button(t("actions.innYes"), () => game.act({ type: "ANSWER_INN", answer: true }), "primary")]];
    default:
      return [[t("hint.discard")], []];
  }
}

function play(game, table) {
  const { actions } = table;
  const city = actions.deliveryCity && t(`cities.${actions.deliveryCity}`);
  const canPickUp = actions.pickUps.length > 0;

  const move = game.previewed ? t("hint.confirmMove")
    : table.moved ? t("hint.moved")
    : actions.routes.length > 0 ? t("hint.move", { n: table.allowance })
    : actions.swapPlaces.length > 0 ? t("hint.blocked") : t("hint.stuck");
  const hints = [canPickUp && t("hint.pickUp"), city && t("hint.deliver", { city }), move].filter(Boolean);

  const buttons = [
    canPickUp && button(t("actions.pickUp"), () => game.act({ type: "PICK_UP", spot: actions.pickUps[0] }), "primary"),
    city && button(t("actions.deliver", { city }), () => game.act({ type: "DELIVER" }), "primary"),
    button(t("actions.rotate"), () => game.pick(rotatePicker(actions.rotatable)), "",
      { disabled: actions.rotatable.length === 0 }),
    button(t("actions.swap"), () => game.pick(swapPicker(actions.swappable)), "",
      { disabled: actions.swappable.length === 0 }),
    button(t("actions.endTurn"), () => game.act({ type: "END_TURN" }), !canPickUp && !city ? "primary" : "",
      { disabled: !actions.canEndTurn }),
  ].filter(Boolean);
  return [hints, buttons];
}
