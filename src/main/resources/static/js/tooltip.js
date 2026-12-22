/**
 * A larger picture of a card with its explanation. It appears when the mouse stays on the card, when the
 * keyboard reaches it, or on touch screens with a tap (a long press on the cards that do something).
 */

import { el } from "./dom.js";

const HOVER_MS = 200;
const BOARD_HOVER_MS = 500;      // longer, not to disturb who is choosing a road
const LONG_PRESS_MS = 450;
const MARGIN = 10;

const builders = new WeakMap();
let box = null;
let owner = null;
let timer = 0;
let ignoreClick = false;

/**
 * Gives an explanation to an element and returns the element.
 *
 * @param build called when it is needed; returns { image, rotated, title, content: [...] }
 */
export function explain(node, build) {
  node.dataset.explained = "";
  builders.set(node, build);
  return node;
}

export function hideTooltip() {
  clearTimeout(timer);
  box?.remove();
  box = owner = null;
}

function show(node) {
  hideTooltip();
  if (!node.isConnected) return;
  const { image, rotated, title, content } = builders.get(node)();
  owner = node;
  box = el("div", { class: "tooltip", role: "tooltip" },
    el("img", { src: image, alt: "", class: rotated ? "rotated" : "" }),
    el("div", {}, el("h3", {}, title), content.map((part) => typeof part === "string" ? el("p", {}, part) : part)));
  document.body.append(box);
  place(node);
}

/** Beside the board, if it fits, not to hide the cards; otherwise beside the card, below it or above it. */
function place(node) {
  const { offsetWidth: width, offsetHeight: height } = box;
  const card = node.getBoundingClientRect();
  // the board element is wider than its cards, so what counts is the leftmost card
  const cards = [...node.closest(".board")?.querySelectorAll(".cell") ?? []];
  const boardLeft = Math.min(...cards.map((cell) => cell.getBoundingClientRect().left));
  const clamp = (value, max) => Math.max(MARGIN, Math.min(value, max - MARGIN));
  let left;
  let top = clamp(card.top + card.height / 2 - height / 2, innerHeight - height);
  if (cards.length > 0 && boardLeft >= width + 2 * MARGIN) left = boardLeft - width - MARGIN;
  else if (card.left >= width + 2 * MARGIN) left = card.left - width - MARGIN;
  else if (innerWidth - card.right >= width + 2 * MARGIN) left = card.right + MARGIN;
  else {
    left = clamp(card.left + card.width / 2 - width / 2, innerWidth - width);
    const below = card.bottom + MARGIN;
    top = below + height <= innerHeight ? below : Math.max(MARGIN, card.top - height - MARGIN);
  }
  box.style.left = `${left}px`;
  box.style.top = `${top}px`;
}

const explained = (event) => event.target.closest?.("[data-explained]") ?? null;

function showAfter(node, delay) {
  clearTimeout(timer);
  timer = setTimeout(() => show(node), delay);
}

document.addEventListener("pointerover", (event) => {
  if (event.pointerType === "touch") return;
  const node = explained(event);
  if (node === owner && node) return;
  hideTooltip();
  if (node) showAfter(node, node.closest(".board") ? BOARD_HOVER_MS : HOVER_MS);
});
document.documentElement.addEventListener("pointerleave", hideTooltip);
document.addEventListener("scroll", hideTooltip, true);
document.addEventListener("keydown", (event) => { if (event.key === "Escape") hideTooltip(); });

document.addEventListener("focusin", (event) => {
  const node = explained(event);
  if (node && event.target.matches(":focus-visible")) show(node);
});
document.addEventListener("focusout", hideTooltip);

document.addEventListener("pointerdown", (event) => {
  hideTooltip();
  ignoreClick = false;
  const node = explained(event);
  if (event.pointerType !== "touch" || !node) return;
  timer = setTimeout(() => { show(node); ignoreClick = true; }, LONG_PRESS_MS);
});
document.addEventListener("pointerup", () => { if (!box) clearTimeout(timer); });
document.addEventListener("pointercancel", hideTooltip);
document.addEventListener("contextmenu", (event) => { if (ignoreClick) event.preventDefault(); });

document.addEventListener("click", (event) => {
  if (ignoreClick) {             // end of a long press: only the explanation was wanted
    ignoreClick = false;
    event.preventDefault();
    event.stopPropagation();
  } else if (event.pointerType === "touch") {
    const node = explained(event);
    if (node && !event.target.closest(".clickable, button:enabled")) show(node);
  }
}, true);
