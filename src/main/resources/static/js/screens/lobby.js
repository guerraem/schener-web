/** Waiting room of a remote match. */

import { characterImage } from "../cards.js";
import { button, el, toast } from "../dom.js";
import { t } from "../i18n.js";
import { durationNotice } from "../site.js";

export function renderLobby(root, view) {
  const link = `${location.origin}${location.pathname}?game=${view.id}`;
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(link);
      toast(t("lobby.copied"));
    } catch {
      root.querySelector(".link").select();   // no permission: the player can copy it by hand
    }
  };
  const missing = view.size - view.players.length;
  root.className = "lobby";
  root.replaceChildren(el("section", { class: "sheet" },
    el("h2", {}, t("lobby.title")),
    el("p", {}, t("lobby.share")),
    el("p", { class: "big-code" }, view.id),
    el("div", { class: "share" },
      el("input", { class: "link", readonly: true, value: link, "aria-label": "link" }),
      button(t("lobby.copy"), copy, "primary")),
    el("div", { class: "seats" },
      view.players.map((player) => el("figure", { class: player.color.toLowerCase() },
        el("img", { src: characterImage(player.color, player.figure), alt: "" }),
        el("figcaption", {}, player.name))),
      Array.from({ length: missing }, () => el("figure", { class: "free" }, el("div"),
        el("figcaption", {}, t("lobby.free"))))),
    el("p", { class: "missing" }, t("lobby.missing", { n: missing })),
    el("p", { class: "notice" }, durationNotice())));
}
