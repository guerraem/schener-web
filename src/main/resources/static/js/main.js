/** Entry point: shows the header and switches between the screens. */

import { consent } from "./consent.js";
import { button, dialog, el, toast } from "./dom.js";
import { language, languages, setLanguage, t } from "./i18n.js";
import { renderConsentBanner, showPrivacy } from "./privacyDialog.js";
import { showRules } from "./rulesDialog.js";
import { gameScreen } from "./screens/game.js";
import { homeScreen } from "./screens/home.js";
import { loadSiteInfo } from "./site.js";
import { cleanRecent, currentTicket, forgetTicket, keepTicket, leaveTicket } from "./tickets.js";

/** The visible screen: { render(), close?() }. */
let screen = null;

function open(next) {
  screen?.close?.();
  screen = next;
  document.title = "Schenèr – la via contesa";
  window.scrollTo(0, 0);
  render();
}

function render() {
  renderHeader();
  renderFooter();
  screen.render(document.getElementById("screen"));
}

function goHome(inviteCode = "") {
  leaveTicket();
  history.replaceState(null, "", location.pathname);
  open(homeScreen({ inviteCode, onSeat: play }));
}

function play(ticket) {
  keepTicket(ticket);
  history.replaceState(null, "", `?game=${ticket.gameId}`);
  open(gameScreen(ticket, {
    onExit: goHome,
    onLost: (error) => {
      forgetTicket(ticket);
      goHome();
      toast(t(`errors.${error.code}`), "error");
    },
  }));
}

function renderHeader() {
  const playing = currentTicket() !== null;
  document.getElementById("top").replaceChildren(
    el("div", { class: "brand" }, el("strong", {}, "Schenèr"), el("span", {}, "la via contesa")),
    el("nav", {},
      button(t("app.rules"), showRules, "quiet"),
      playing && button(t("app.exit"), confirmExit, "quiet"),
      el("div", { class: "languages" }, languages.map((code) =>
        button(code.toUpperCase(), () => { setLanguage(code); render(); }, "language",
          { "aria-pressed": String(code === language()) })))));
}

function renderFooter() {
  document.getElementById("bottom").replaceChildren(
    button(t("consent.privacy"), () => showPrivacy(onConsent), "quiet"));
  renderConsentBanner(document.getElementById("consent"), onConsent);
}

/** If the user agrees during a match, that match can be resumed too. */
function onConsent(allowed) {
  const ticket = currentTicket();
  if (allowed && ticket) keepTicket(ticket);
  if (allowed) setLanguage(language());
  render();
}

function confirmExit() {
  dialog(t("app.exit"), el("p", {}, t(consent() === "yes" ? "app.exitConfirm" : "app.exitForever")), [
    (close) => button(t("app.cancel"), close),
    (close) => button(t("app.exit"), () => { close(); goHome(); }, "primary"),
  ]);
}

await loadSiteInfo();
cleanRecent();
const invited = new URLSearchParams(location.search).get("game") ?? "";
const ticket = currentTicket();
if (ticket && (!invited || invited === ticket.gameId)) play(ticket);
else goHome(invited);
