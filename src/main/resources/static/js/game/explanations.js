/** What each card is and what it does, to show in its tooltip. */

import { cargoImage, characterImage, cityImage, specialImage, terrainFeature, terrainImage } from "../cards.js";
import { el } from "../dom.js";
import { t } from "../i18n.js";
import { explain } from "../tooltip.js";

/** The cities where a cargo must be delivered, with their pictures. */
const cities = (names) => el("div", { class: "tooltip-cities" }, names.map((city) =>
  el("figure", {}, el("img", { src: cityImage(city), alt: "" }), el("figcaption", {}, t(`cities.${city}`)))));

/** Text for screen readers, which do not see the tooltip. */
export function cargoLabel(game, type) {
  return `${t(`cargo.${type}`)} → ${game.view.destinations[type].map((city) => t(`cities.${city}`)).join(" / ")}`;
}

export function explainCargo(game, node, { owner, type }, delivered = false) {
  return explain(node, () => {
    const names = game.view.destinations[type];
    return {
      image: cargoImage(owner, type),
      title: t(`cargo.${type}`),
      content: [
        t("explain.cargoOf", { name: game.playerName(owner) }),
        ...delivered ? [t("explain.delivered")]
          : [el("strong", {}, t(names.length > 1 ? "explain.deliverEither" : "explain.deliverTo")), cities(names)],
      ],
    };
  });
}

export function explainSpecial(node, card, note = "") {
  return explain(node, () => ({
    image: specialImage(card),
    title: t(`special.${card}`),
    content: [t(`specialHelp.${card}`), note && el("em", {}, note)].filter(Boolean),
  }));
}

export function explainTerrain(game, node, design, rotated = false) {
  const feature = terrainFeature(design);
  return explain(node, () => ({
    image: terrainImage(design),
    rotated,
    title: t(`terrain.${feature}.name`),
    content: [t(feature !== "normal" && game.view.gameMode === "BASIC"
      ? "explain.basicTerrain" : `terrain.${feature}.text`)],
  }));
}

export function explainCity(game, node, city) {
  return explain(node, () => ({
    image: cityImage(city),
    title: t(`cities.${city}`),
    content: [
      t("explain.city"),
      el("ul", {}, Object.entries(game.view.destinations)
        .filter(([, names]) => names.includes(city)).map(([type]) => el("li", {}, t(`cargo.${type}`)))),
    ],
  }));
}

export function explainCharacter(node, player) {
  return explain(node, () => ({
    image: characterImage(player.color, player.figure),
    title: player.name,
    content: [t("explain.character")],
  }));
}
