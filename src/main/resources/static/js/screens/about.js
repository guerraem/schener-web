/** Presents the printed card game: who promoted it, where to download it and the video of the rules. */

import { button, el } from "../dom.js";
import { language, t } from "../i18n.js";
import { showRules } from "../rulesDialog.js";

const GAME_PAGE = "https://boardgamegeek.com/boardgame/486133/schener-la-via-contesa";
const VIDEOS = { it: "jLE65Di2DUQ", en: "JXADaBiVxcc", pt: "Y0ubQUW6egc" };

const outside = (href, text, kind = "") =>
  el("a", { href, target: "_blank", rel: "noopener", class: kind }, text);

export function renderAbout() {
  return el("section", { class: "sheet about" },
    el("div", {},
      el("h2", {}, t("about.title")),
      el("p", {}, t("about.promoted")),
      el("p", {}, t("about.authors")),
      el("p", {}, t("about.download")),
      el("div", { class: "about-links" },
        outside(GAME_PAGE, t("about.gamePage"), "button primary"),
        button(t("about.rules"), showRules))),
    el("div", {},
      el("h2", {}, t("about.learn")),
      renderVideo(VIDEOS[language()])));
}

/** YouTube is contacted only when the visitor asks for the video: until then there is just our own picture. */
function renderVideo(id) {
  const place = el("div", { class: "video" });
  const play = () => place.replaceChildren(el("iframe", {
    src: `https://www.youtube-nocookie.com/embed/${id}?autoplay=1&rel=0&hl=${language()}`,
    title: t("about.learn"),
    allow: "autoplay; encrypted-media; fullscreen; picture-in-picture",
    allowfullscreen: true,
    referrerpolicy: "strict-origin-when-cross-origin",   // YouTube refuses to play without a referrer
  }));
  place.append(el("button", { type: "button", class: "video-cover", "aria-label": t("about.play"), onclick: play },
    el("img", { src: `img/video/${language()}.webp`, alt: "" }), el("span", { "aria-hidden": "true" }, "▶")));
  return [place, el("p", { class: "video-note" }, t("about.videoNote"), " ",
    outside(`https://www.youtube.com/watch?v=${id}`, t("about.onYouTube")))];
}
