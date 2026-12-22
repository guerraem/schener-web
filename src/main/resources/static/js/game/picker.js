/**
 * Choosing places on the board. A picker knows the possible choices, each one a list of places, and
 * asks for one place at a time. It works for one card, for two adjacent cards and for a cargo and its
 * destination, because the server has already listed all the legal choices.
 */

import { cellKey, spotKey } from "./places.js";

/**
 * @param choices  [{ places: [key, ...], action }]
 * @param hints    translation key to show at each step
 * @param anyOrder whether the places of a choice can be clicked in any order
 */
function createPicker(choices, hints, anyOrder = false, picked = []) {
  const possible = choices.filter(({ places }) => anyOrder
    ? picked.every((key) => places.includes(key))
    : picked.every((key, i) => places[i] === key));
  const next = possible.flatMap(({ places }) => anyOrder
    ? places.filter((key) => !picked.includes(key))
    : places.slice(picked.length, picked.length + 1));
  return {
    hint: hints[picked.length],
    picked,
    options: new Set(next),
    /** Returns the action when the choice is complete, or the picker for the next step. */
    choose(key) {
      const now = [...picked, key];
      const done = possible.find(({ places }) =>
        places.length === now.length && now.every((k) => places.includes(k)));
      return done ? { action: done.action }
        : { picker: createPicker(choices, hints, anyOrder, now) };
    },
  };
}

export const rotatePicker = (positions) => createPicker(
  positions.map((position) => ({ places: [cellKey(position)], action: { type: "ROTATE_CARD", position } })),
  ["hint.rotate"]);

export const swapPicker = (pairs) => createPicker(
  pairs.map(({ first, second }) => ({
    places: [cellKey(first), cellKey(second)],
    action: { type: "SWAP_CARDS", position: first, other: second },
  })), ["hint.swapFirst", "hint.swapSecond"], true);

/** Picker for the target of a special card; null for the cards without a target. */
export function specialPicker({ card, targets }) {
  const choices = targets.map((target) => ({
    places: [
      target.position && cellKey(target.position), target.other && cellKey(target.other),
      target.spot && spotKey(target.spot), target.toSpot && spotKey(target.toSpot),
    ].filter(Boolean),
    action: { type: "PLAY_SPECIAL", card, ...target },
  }));
  switch (card) {
    case "MAP": return createPicker(choices, ["hint.swapFirst", "hint.swapSecond"], true);
    case "CART": return createPicker(choices, ["hint.cart"]);
    case "SIGNPOST": return createPicker(choices, ["hint.signpostFrom", "hint.signpostTo"]);
    case "DECREES": return createPicker(choices, ["hint.decrees"]);
    default: return null;
  }
}
