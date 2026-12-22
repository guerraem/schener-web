/** Information about this installation: how long matches are kept and who is responsible for the data. */

import { getInfo } from "./api.js";
import { language, t } from "./i18n.js";

let info = { hours: 24, persistent: false, controller: "", contact: "", processors: "" };

export const siteInfo = () => info;

export async function loadSiteInfo() {
  info = await getInfo().catch(() => info);
}

/** What players must know before they start or resume a match. */
export const durationNotice = () =>
  `${t("duration.notice", { hours: info.hours })}${info.persistent ? "" : ` ${t("duration.memoryOnly")}`}`;

/** For example "Wed, 14:32". */
export const formatExpiry = (expiresAt) => new Intl.DateTimeFormat(language(),
  { weekday: "short", hour: "2-digit", minute: "2-digit" }).format(new Date(expiresAt));
