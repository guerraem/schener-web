/** The rules of the leaflet, in the current language. */

import { terrainImage } from "./cards.js";
import { button, dialog, el } from "./dom.js";
import { rules, t } from "./i18n.js";

/** The texts come from our own files, so their simple HTML is safe. */
function html(tag, text) {
  const node = el(tag);
  node.innerHTML = text;
  return node;
}

function section({ title, paragraphs = [], items = [], terrain = [], after = [] }) {
  return el("section", {},
    el("h3", {}, title),
    paragraphs.map((text) => html("p", text)),
    items.length > 0 && el("ul", {}, items.map((text) => html("li", text))),
    terrain.map(({ design, text }) => el("div", { class: "terrain-rule" },
      el("img", { src: terrainImage(design), alt: "" }), html("p", text))),
    after.map((text) => html("p", text)));
}

export function showRules() {
  dialog(t("app.rules"), el("div", { class: "rules" }, rules().map(section)),
    [(close) => button(t("app.close"), close, "primary")], "wide");
}
