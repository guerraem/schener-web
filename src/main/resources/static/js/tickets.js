/**
 * Remembers which seats this browser has taken. The current tab has its own ticket, which survives a
 * reload: two tabs of the same browser can play as different people. The recent matches, which can be
 * resumed after closing the browser, are kept only with the consent of the user.
 */

import { readJson, recall, remember } from "./consent.js";

const TAB = "schener.ticket";
const RECENT = "schener.tickets";
const MAX_RECENT = 5;

export const currentTicket = () => readJson(sessionStorage, TAB);

/** Matches that can still be resumed, the latest first. */
export const recentTickets = () =>
  recall(RECENT, []).filter(({ expiresAt }) => !expiresAt || Date.parse(expiresAt) > Date.now());

/** Keeps the ticket { gameId, token, name, expiresAt }. */
export function keepTicket(ticket) {
  sessionStorage.setItem(TAB, JSON.stringify(ticket));
  remember(RECENT, [ticket, ...othersThan(ticket)].slice(0, MAX_RECENT));
}

export function leaveTicket() {
  sessionStorage.removeItem(TAB);
}

/** The match is over: it stays in this tab, but it is not offered any more. */
export function dropRecent(ticket) {
  remember(RECENT, othersThan(ticket));
}

export function forgetTicket(ticket) {
  if (currentTicket()?.token === ticket.token) leaveTicket();
  dropRecent(ticket);
}

/** Also removes the expired ones from the browser. */
export const cleanRecent = () => remember(RECENT, recentTickets());

const othersThan = (ticket) => recentTickets().filter(({ token }) => token !== ticket.token);
