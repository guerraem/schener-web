/** Keeps the view of a match up to date: events from the server, plus a slow check as a safety net. */

import { getGame, openEvents } from "./api.js";

/** The check also counts as traffic, so free hosting does not put the application to sleep. */
const CHECK_EVERY_MS = 45_000;
/** While the server is not answering, for example because it is waking up. */
const RETRY_MS = 5_000;
const GONE = ["GAME_NOT_FOUND", "NOT_IN_THIS_GAME"];

export function connect(ticket, { onView, onLost }) {
  let generation = 0;
  let version = -1;
  let closed = false;
  let events = null;
  let retryTimer = 0;

  const receive = (view) => {
    // answers can arrive in the wrong order; the generation changes when the server rebuilds the match
    if (closed || view.generation < generation) return;
    const isRebuilt = view.generation > generation;
    if (!isRebuilt && view.version < version) return;
    const isNew = isRebuilt || view.version > version;
    ({ generation, version } = view);
    if (isNew) onView(view);
  };

  const refresh = async () => {
    try {
      receive(await getGame(ticket));
    } catch (error) {
      if (closed) return;
      if (GONE.includes(error.code)) {
        onLost(error);
      } else {
        clearTimeout(retryTimer);
        retryTimer = setTimeout(refresh, RETRY_MS);
      }
    }
  };

  /** Browsers reconnect by themselves, except when the server answers with an error. */
  const listen = () => {
    if (closed) return;
    events = openEvents(ticket);
    events.addEventListener("change", (event) => { if (Number(event.data) !== version) refresh(); });
    events.addEventListener("error", () => {
      if (events.readyState === EventSource.CLOSED) setTimeout(listen, RETRY_MS);
    });
  };
  listen();
  const timer = setInterval(refresh, CHECK_EVERY_MS);
  const onVisible = () => { if (!document.hidden) refresh(); };
  document.addEventListener("visibilitychange", onVisible);
  refresh();

  return {
    receive,
    refresh,
    close() {
      closed = true;
      events.close();
      clearInterval(timer);
      clearTimeout(retryTimer);
      document.removeEventListener("visibilitychange", onVisible);
    },
  };
}
