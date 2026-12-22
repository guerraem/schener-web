/** The board: terrain, cities, characters and waiting cargo, with the places that can be clicked. */

import { cargoImage, characterImage, cityImage, terrainBack, terrainFeature, terrainImage } from "../cards.js";
import { el } from "../dom.js";
import { t } from "../i18n.js";
import { cargoLabel, explainCargo, explainCharacter, explainCity, explainTerrain } from "./explanations.js";
import { cellKey, spotKey } from "./places.js";

const canHover = matchMedia("(hover: hover)").matches;

export function renderBoard(game) {
  const { table } = game.view;
  const columns = table.cells.map((cell) => cell.column);
  const first = Math.min(...columns);
  const count = Math.max(...columns) - first + 1;
  const place = (row, column) => ({ "grid-row": row + 2, "grid-column": column - first + 1 });
  const click = clickablePlaces(game);

  const board = el("div", { class: "board", style: { "--columns": count, "--rows": table.rows + 2 } },
    table.cells.map((cell) => renderCell(game, cell, place(cell.row, cell.column), click)),
    renderSpots(game, place, click),
    first < 0 && renderPiles(table, place(table.rows - 1, first)));
  return el("div", { class: `board-area ${first < 0 ? "" : "wide"}` }, board,
    first >= 0 && el("div", { class: "piles-below" }, renderPiles(table, {})));
}

/** Map from place to what a click on it does. */
function clickablePlaces(game) {
  const { table } = game.view;
  const places = new Map();
  const { decision, actions } = table;

  if (game.picker) {
    for (const key of game.picker.options) {
      places.set(key, { kind: "option", run: () => {
        const { action, picker } = game.picker.choose(key);
        if (action) game.act(action); else game.pick(picker);
      } });
    }
    return places;
  }
  if (table.myTurn && decision?.type === "PLACE_CARGO") {
    for (const spot of decision.spots) {
      places.set(spotKey(spot), { kind: "option", run: () => game.act({ type: "PLACE_CARGO", spot }) });
    }
  }
  if (table.myTurn && decision?.type === "ORIENT_TERRAIN") {
    places.set(cellKey(decision.position), { kind: "option", run: () => {
      game.turnedCard = !game.turnedCard;
      game.refresh();
    } });
  }
  if (actions) {
    for (const route of actions.routes) {
      const key = cellKey(route.destination);
      const go = () => game.act({ type: "MOVE", position: route.destination });
      const preview = () => { game.previewed = key; game.refresh(); };
      // without a mouse there is no preview, so the first touch shows the road and the second one goes
      places.set(key, { kind: "route", route, run: canHover || game.previewed === key ? go : preview });
    }
    for (const position of actions.swapPlaces) {
      places.set(cellKey(position), { kind: "route", run: () => game.act({ type: "SWAP_PLACE", position }) });
    }
    for (const spot of actions.pickUps) {
      places.set(spotKey(spot), { kind: "pick-up", run: () => game.act({ type: "PICK_UP", spot }) });
    }
  }
  return places;
}

/** Properties that make a place react to the mouse, to touch and to the keyboard. */
function interactive(game, key, click) {
  const target = click.get(key);
  const picked = game.picker?.picked.includes(key) ? "picked" : "";
  if (!target) return { "data-place": key, class: picked };
  const properties = {
    "data-place": key,
    class: `clickable ${target.kind} ${picked}`,
    role: "button",
    tabindex: 0,
    onclick: target.run,
    onkeydown: (event) => {
      if (event.key === "Enter" || event.key === " ") { event.preventDefault(); target.run(); }
    },
  };
  if (target.route) {
    const show = (event) => showRoute(event.currentTarget.closest(".board"), target.route);
    const hide = (event) => hideRoute(event.currentTarget.closest(".board"));
    Object.assign(properties, { onmouseenter: show, onfocus: show, onmouseleave: hide, onblur: hide });
  }
  return properties;
}

function renderCell(game, cell, style, click) {
  const { players, table } = game.view;
  const key = cellKey(cell);
  const { class: classes = "", ...properties } = interactive(game, key, click);
  const base = { ...properties, style, class: `card cell ${classes}` };

  if (cell.city) {
    return explainCity(game, el("div", { ...base, class: `${base.class} city` },
      el("img", { src: cityImage(cell.city), alt: "" }),
      el("span", { class: "city-name" }, t(`cities.${cell.city}`))), cell.city);
  }
  if (cell.terrain) {
    const isNew = table.decision?.type === "ORIENT_TERRAIN" && cellKey(table.decision.position) === key;
    const rotated = cell.rotated !== (isNew && game.turnedCard);
    const steps = game.previewed && click.get(game.previewed)?.route?.steps;
    const step = steps ? steps.findIndex((position) => cellKey(position) === key) + 1 : 0;
    return explainTerrain(game, el("div", { ...base, class: `${base.class}${isNew ? " new" : ""}${step ? " on-route" : ""}`,
      "data-step": step || null },
    el("img", { src: terrainImage(cell.terrain), alt: t(`terrain.${terrainFeature(cell.terrain)}.name`),
      class: rotated ? "rotated" : "" })), cell.terrain, rotated);
  }
  const current = cell.characters.includes(table.current) ? table.current.toLowerCase() : "";
  // who is playing is always on top, so that they can see where they are
  const characters = [...cell.characters].sort((a, b) => (a === table.current) - (b === table.current));
  return el("div", { ...base, class: `${base.class} characters-here ${current && `current ${current}`}` },
    characters.map((color, i) => {
      const player = players.find((p) => p.color === color);
      return explainCharacter(el("img", { src: characterImage(color, player.figure), alt: player.name,
        "data-character": color, class: i < characters.length - 1 ? "under" : "" }), player);
    }));
}

function renderSpots(game, place, click) {
  const { table } = game.view;
  const spots = [];
  for (const side of ["TOP", "BOTTOM"]) {
    for (let column = 0; column < table.columns; column++) {
      const spot = { side, column };
      const key = spotKey(spot);
      const cargo = table.cargo.find((c) => spotKey(c.spot) === key);
      if (!cargo && !click.has(key)) continue;
      const { class: classes = "", ...properties } = interactive(game, key, click);
      const label = cargo && `${game.playerName(cargo.owner)}: ${cargoLabel(game, cargo.type)}`;
      const node = el("div", { ...properties, class: `card spot ${classes} ${cargo ? "" : "free"}`,
        style: place(side === "TOP" ? -1 : table.rows, column) },
      cargo && el("img", { src: cargoImage(cargo.owner, cargo.type), alt: label }));
      spots.push(cargo ? explainCargo(game, node, cargo) : node);
    }
  }
  return spots;
}

function renderPiles(table, style) {
  const deck = t("board.terrainDeck", { n: table.terrainLeft });
  return el("div", { class: "piles", style },
    el("div", { class: "pile", title: deck },
      el("img", { src: terrainBack, alt: deck }), el("span", {}, String(table.terrainLeft))),
    table.terrainDiscard && el("div", { class: "pile", title: t("board.discards") },
      el("img", { src: terrainImage(table.terrainDiscard), alt: t("board.discards") })));
}

function showRoute(board, route) {
  hideRoute(board);
  route.steps.forEach((position, i) => {
    const cell = board.querySelector(`[data-place="${cellKey(position)}"]`);
    cell.classList.add("on-route");
    cell.dataset.step = i + 1;
  });
}

function hideRoute(board) {
  board?.querySelectorAll(".on-route").forEach((cell) => {
    cell.classList.remove("on-route");
    delete cell.dataset.step;
  });
}
