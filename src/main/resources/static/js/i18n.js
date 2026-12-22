/** Languages. To add one: a file in lang/, one in rules/, one in privacy/, the card images in img/special/ and a line here. */

import { recall, remember, readJson } from "./consent.js";
import en from "./lang/en.js";
import it from "./lang/it.js";
import pt from "./lang/pt.js";
import privacyEn from "./privacy/en.js";
import privacyIt from "./privacy/it.js";
import privacyPt from "./privacy/pt.js";
import rulesEn from "./rules/en.js";
import rulesIt from "./rules/it.js";
import rulesPt from "./rules/pt.js";

const LANGUAGES = { it, en, pt };
const RULES = { it: rulesIt, en: rulesEn, pt: rulesPt };
const PRIVACY = { it: privacyIt, en: privacyEn, pt: privacyPt };
const KEY = "schener.language";

const detect = () => {
  const wanted = [readJson(sessionStorage, KEY), recall(KEY), ...navigator.languages.map((l) => l.slice(0, 2))];
  return wanted.find((l) => l in LANGUAGES) ?? "en";
};

let current = detect();
document.documentElement.lang = current;

export const languages = Object.keys(LANGUAGES);
export const language = () => current;
export const rules = () => RULES[current];
export const privacy = () => PRIVACY[current];

export function setLanguage(value) {
  current = value;
  sessionStorage.setItem(KEY, JSON.stringify(value));
  remember(KEY, value);
  document.documentElement.lang = value;
}

/** Translates a key such as "actions.endTurn", replacing {names} with values. */
export function t(key, values = {}) {
  const find = (texts) => key.split(".").reduce((node, part) => node?.[part], texts);
  const text = find(LANGUAGES[current]) ?? find(LANGUAGES.en) ?? key;
  return text.replace(/\{(\w+)\}/g, (match, name) => values[name] ?? match);
}
