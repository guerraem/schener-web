/** The question about keeping data in this browser, and the privacy notice. */

import { consent, setConsent } from "./consent.js";
import { button, dialog, el, toast } from "./dom.js";
import { privacy, t } from "./i18n.js";
import { siteInfo } from "./site.js";

/** Shown until the user answers. Both answers are equally easy and the game works with either. */
export function renderConsentBanner(place, onAnswer) {
  const answer = (allowed) => { setConsent(allowed); onAnswer(allowed); };
  place.replaceChildren(...consent() ? [] : [el("section", { class: "consent", "aria-label": t("consent.title") },
    el("div", {},
      el("h2", {}, t("consent.title")),
      el("p", {}, t("consent.text")),
      button(t("consent.more"), () => showPrivacy(onAnswer), "quiet")),
    el("div", { class: "consent-buttons" },
      button(t("consent.no"), () => answer(false)),
      button(t("consent.yes"), () => answer(true))))]);
}

export function showPrivacy(onAnswer) {
  const info = siteInfo();
  const values = {
    hours: info.hours,
    controller: info.controller || t("consent.unnamedController"),
    contact: info.contact || "–",
    processors: info.processors,
  };
  const fill = (text) => text.replace(/\{(\w+)\}/g, (match, name) => values[name] ?? match);
  const sections = privacy().filter(({ needs }) => !needs || info[needs]);
  const change = (allowed) => (close) => button(t(allowed ? "consent.yes" : "consent.no"), () => {
    setConsent(allowed);
    close();
    onAnswer(allowed);
    toast(t(allowed ? "consent.saved" : "consent.deleted"));
  });
  dialog(t("consent.privacy"), el("div", { class: "rules" },
    sections.map(({ title, text }) => el("section", {},
      el("h3", {}, title), text.map((paragraph) => el("p", {}, fill(paragraph))))),
    el("section", {}, el("h3", {}, t("consent.choice")),
      el("p", {}, t(`consent.current.${consent() ?? "none"}`)))),
  [change(false), change(true), (close) => button(t("app.close"), close, "primary")], "wide");
}
