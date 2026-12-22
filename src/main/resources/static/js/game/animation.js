/** Shows how the characters have moved since the last update. */

import { cellKey } from "./places.js";

const STEP_MS = 260;
const MOVES = ["MOVED", "SWAPPED_PLACE"];

export const lastEventNumber = (events) => events.at(-1)?.number ?? 0;

export function animateNewEvents(root, events, seen) {
  if (matchMedia("(prefers-reduced-motion: reduce)").matches) return;
  events.filter((event) => event.number > seen && MOVES.includes(event.type))
    .forEach((event) => walk(root, event));
}

/** The character is already on its last space: it starts from the first one and walks back there. */
function walk(root, { player, path }) {
  const character = root.querySelector(`[data-character="${player}"]`);
  const end = character?.closest(".cell");
  if (!end || end.dataset.place !== cellKey(path.at(-1))) return;
  const { left, top } = end.getBoundingClientRect();
  const frames = path.map((position) => {
    const cell = root.querySelector(`[data-place="${cellKey(position)}"]`).getBoundingClientRect();
    return { transform: `translate(${cell.left - left}px, ${cell.top - top}px)` };
  });
  end.classList.add("walking");
  character.animate(frames, { duration: STEP_MS * path.length, easing: "ease-in-out" })
    .finished.finally(() => end.classList.remove("walking"));
}
