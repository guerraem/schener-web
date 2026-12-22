/**
 * What may be kept in this browser. Without the permission of the user nothing outlives the tab, except
 * the answer itself: that is what the GDPR and the ePrivacy rules allow without asking.
 */

const PREFIX = "schener.";
const ANSWER = "schener.consent";
const ASK_AGAIN_AFTER_MS = 183 * 24 * 60 * 60 * 1000;      // about six months

export const readJson = (storage, key, fallback = null) => {
  try {
    return JSON.parse(storage.getItem(key)) ?? fallback;
  } catch {
    return fallback;
  }
};

/** "yes", "no", or null if the user has not answered, or answered long ago. */
export function consent() {
  const { value, at } = readJson(localStorage, ANSWER, {});
  return ["yes", "no"].includes(value) && Date.now() - at < ASK_AGAIN_AFTER_MS ? value : null;
}

export function setConsent(allowed) {
  localStorage.setItem(ANSWER, JSON.stringify({ value: allowed ? "yes" : "no", at: Date.now() }));
  if (!allowed) forgetEverything();
}

/** Keeps a value after the browser is closed, only if the user has agreed. */
export function remember(key, value) {
  if (consent() === "yes") localStorage.setItem(key, JSON.stringify(value));
}

export const recall = (key, fallback = null) =>
  consent() === "yes" ? readJson(localStorage, key, fallback) : fallback;

function forgetEverything() {
  Object.keys(localStorage).filter((key) => key.startsWith(PREFIX) && key !== ANSWER)
    .forEach((key) => localStorage.removeItem(key));
}

if (consent() !== "yes") forgetEverything();
