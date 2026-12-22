/** First page: create a match, join one or go back to a recent one. */

import { createGame, getLobby, joinGame } from "../api.js";
import { characterImage } from "../cards.js";
import { button, el, toast } from "../dom.js";
import { t } from "../i18n.js";
import { durationNotice, formatExpiry } from "../site.js";
import { recentTickets } from "../tickets.js";
import { renderAbout } from "./about.js";

const COLORS = ["PURPLE", "GREEN", "YELLOW", "ORANGE"];

const newPlayer = (index) => ({ name: "", color: COLORS[index], figure: index % 2 ? "MALE" : "FEMALE" });

export function homeScreen({ inviteCode, onSeat }) {
  const state = {
    view: inviteCode ? "join" : "menu",
    playMode: "LOCAL",
    gameMode: "BASIC",
    size: 2,
    players: COLORS.map((_, index) => newPlayer(index)),
    code: inviteCode,
    lobby: null,
    guest: newPlayer(0),
    busy: false,
  };
  let root;

  const update = (changes) => { Object.assign(state, changes); render(); };

  /** Runs a request, showing its error and avoiding double clicks. */
  async function run(request) {
    if (state.busy) return;
    state.busy = true;
    try {
      await request();
    } catch (error) {
      toast(t(`errors.${error.code ?? "OFFLINE"}`), "error");
    } finally {
      state.busy = false;
    }
  }

  function create() {
    const players = state.players.slice(0, state.playMode === "LOCAL" ? state.size : 1);
    if (players.some((player) => !player.name.trim())) return toast(t("home.missingName"), "error");
    if (new Set(players.map((player) => player.color)).size < players.length) {
      return toast(t("home.sameColor"), "error");
    }
    const { playMode, gameMode, size } = state;
    return run(async () => keep(await createGame({ playMode, gameMode, size, players }), players));
  }

  function findMatch() {
    if (!state.code.trim()) return;
    return run(async () => {
      const lobby = await getLobby(state.code.trim());
      const taken = lobby.players.map((player) => player.color);
      const color = taken.includes(state.guest.color)
        ? COLORS.find((candidate) => !taken.includes(candidate)) : state.guest.color;
      update({ lobby, guest: { ...state.guest, color: color ?? state.guest.color } });
    });
  }

  function join() {
    if (!state.guest.name.trim()) return toast(t("home.missingName"), "error");
    return run(async () => {
      try {
        keep(await joinGame(state.lobby.id, state.guest), [state.guest]);
      } catch (error) {
        update({ lobby: await getLobby(state.lobby.id) });   // somebody was faster: show the free characters
        throw error;
      }
    });
  }

  const keep = (ticket, players) =>
    onSeat({ ...ticket, name: players.map((player) => player.name.trim()).join(", ") });

  // ------------------------------------------------------------------ pieces

  function choice(label, hint, selected, onclick) {
    return el("button", { type: "button", class: "choice", "aria-pressed": String(selected), onclick },
      el("strong", {}, label), hint && el("span", {}, hint));
  }

  function playerForm(player, title, taken = []) {
    return el("fieldset", { class: `player-form ${player.color.toLowerCase()}` },
      el("legend", {}, title),
      el("input", { type: "text", maxlength: 20, placeholder: t("home.name"), "aria-label": t("home.name"),
        value: player.name, autocomplete: "off", oninput: (event) => { player.name = event.target.value; } }),
      el("div", { class: "characters" }, COLORS.map((color) => ["FEMALE", "MALE"].map((figure) => {
        const isTaken = taken.includes(color);
        const label = `${t(`colors.${color}`)}, ${t(`figures.${figure}`)}${isTaken ? ` (${t("home.taken")})` : ""}`;
        return el("button", { type: "button", class: "character", title: label, "aria-label": label,
          disabled: isTaken, "aria-pressed": String(player.color === color && player.figure === figure),
          onclick: () => { player.color = color; player.figure = figure; render(); } },
        el("img", { src: characterImage(color, figure), alt: "" }));
      }))));
  }

  // ------------------------------------------------------------------ views

  function menu() {
    return [
      el("p", { class: "intro" }, t("home.intro")),
      el("div", { class: "menu" },
        button(t("home.create"), () => update({ view: "create" }), "primary big"),
        button(t("home.join"), () => update({ view: "join" }), "big")),
      resumeList(),
      el("p", { class: "notice" }, durationNotice()),
    ];
  }

  /** Matches that this browser can go on with. */
  function resumeList() {
    const tickets = recentTickets();
    return tickets.length > 0 && el("section", { class: "resume" },
      el("h2", {}, t("home.resumeTitle")),
      tickets.map((ticket) => el("div", { class: "resume-match" },
        el("div", {},
          el("strong", {}, ticket.name),
          el("span", {}, t("home.resumeMatch", { id: ticket.gameId }),
            ticket.expiresAt && ` · ${t("duration.until", { time: formatExpiry(ticket.expiresAt) })}`)),
        button(t("home.continue"), () => onSeat(ticket), "", {
          "aria-label": `${t("home.continue")} ${ticket.gameId}` }))));
  }

  function createForm() {
    const local = state.playMode === "LOCAL";
    return [
      el("h2", {}, t("home.create")),
      el("h3", {}, t("home.where")),
      el("div", { class: "choices" },
        choice(t("home.local"), t("home.localHint"), local, () => update({ playMode: "LOCAL" })),
        choice(t("home.remote"), t("home.remoteHint"), !local, () => update({ playMode: "REMOTE" }))),
      el("h3", {}, t("home.mode")),
      el("div", { class: "choices" },
        choice(t("home.basic"), t("home.basicHint"), state.gameMode === "BASIC", () => update({ gameMode: "BASIC" })),
        choice(t("home.advanced"), t("home.advancedHint"), state.gameMode === "ADVANCED",
          () => update({ gameMode: "ADVANCED" }))),
      el("h3", {}, t("home.players")),
      el("div", { class: "choices small" }, [2, 3, 4].map((size) =>
        choice(String(size), null, state.size === size, () => update({ size })))),
      el("div", { class: "player-forms" }, local
        ? state.players.slice(0, state.size).map((player, i) => playerForm(player, t("home.player", { n: i + 1 })))
        : playerForm(state.players[0], t("home.you"))),
      el("p", { class: "notice" }, durationNotice(), " ", t("home.nickname")),
      el("div", { class: "form-buttons" },
        button(t("app.cancel"), () => update({ view: "menu" })),
        button(t(local ? "home.start" : "home.createRemote"), create, "primary")),
    ];
  }

  function joinForm() {
    const { lobby } = state;
    const back = () => update({ view: "menu", lobby: null, code: "" });
    if (!lobby) {
      const known = recentTickets().filter((ticket) => ticket.gameId === state.code.trim().toUpperCase());
      return [
        el("h2", {}, t("home.join")),
        el("form", { class: "code-form", onsubmit: (event) => { event.preventDefault(); findMatch(); } },
          el("label", {}, t("home.code"),
            el("input", { type: "text", class: "code", maxlength: 5, autocomplete: "off", autocapitalize: "characters",
              value: state.code, oninput: (event) => { state.code = event.target.value; } })),
          el("div", { class: "form-buttons" },
            button(t("app.cancel"), back),
            el("button", { type: "submit", class: "primary" }, t("home.find")))),
        known.map((ticket) => button(t("home.resumeAs", { name: ticket.name }), () => onSeat(ticket), "quiet")),
      ];
    }
    return [
      el("h2", {}, t("home.matchOf", { id: lobby.id, n: lobby.players.length, size: lobby.size })),
      el("p", {}, t(lobby.gameMode === "BASIC" ? "status.basic" : "status.advanced"), ": ",
        lobby.players.map((player) => player.name).join(", ")),
      lobby.started ? el("p", { class: "warning" }, t("errors.GAME_FULL"))
        : playerForm(state.guest, t("home.you"), lobby.players.map((player) => player.color)),
      !lobby.started && el("p", { class: "notice" }, durationNotice(), " ", t("home.nickname")),
      el("div", { class: "form-buttons" },
        button(t("app.cancel"), back),
        !lobby.started && button(t("home.enter"), join, "primary")),
    ];
  }

  function render(target = root) {
    root = target;
    const content = { menu, create: createForm, join: joinForm }[state.view]();
    root.className = "home";
    root.replaceChildren(
      el("img", { class: "cover", src: "img/cover.webp", alt: "" }),
      el("section", { class: "sheet" },
        el("h1", {}, "Schenèr", el("small", {}, "la via contesa")), ...content.filter(Boolean)),
      ...state.view === "menu" ? [renderAbout()] : []);
  }

  return { render };
}
