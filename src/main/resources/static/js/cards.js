/** Images and names of the cards. */

import { language } from "./i18n.js";

const file = (value) => value.toLowerCase();

export const characterImage = (color, figure) => `img/character/${file(color)}-${file(figure)}.webp`;
export const cargoImage = (owner, type) => `img/cargo/${file(owner)}-${file(type)}.webp`;
export const cityImage = (city) => `img/city/${file(city)}.webp`;
export const terrainImage = (design) => `img/terrain/${design}.webp`;
export const specialImage = (card) => `img/special/${language()}/${file(card)}.webp`;
export const terrainBack = "img/back/terrain.webp";
export const specialBack = "img/back/special.webp";

const FEATURES = ["ford", "narrow", "landslide", "customs", "paved", "merchant"];

/** The element drawn on a terrain card; "normal" when there is only the road. */
export const terrainFeature = (design) => FEATURES.find((name) => design.startsWith(name)) ?? "normal";
