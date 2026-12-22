/** Small helpers to build the page. Text is always added as text, never as HTML. */

/**
 * Creates an element: el("button", { class: "primary", onclick: go }, "Go").
 * Properties starting with "on" are listeners; null and false properties and children are skipped.
 */
export function el(tag, properties = {}, ...children) {
  const node = document.createElement(tag);
  for (const [name, value] of Object.entries(properties)) {
    if (value === null || value === undefined || value === false) continue;
    if (name.startsWith("on")) node.addEventListener(name.slice(2), value);
    else if (name === "style") for (const [key, v] of Object.entries(value)) node.style.setProperty(key, v);
    else if (name === "value") node.value = value;
    else node.setAttribute(name, value === true ? "" : value);
  }
  node.append(...children.flat(Infinity).filter((child) => child !== null && child !== undefined && child !== false));
  return node;
}

export function button(label, onclick, kind = "", properties = {}) {
  return el("button", { type: "button", class: kind, onclick, ...properties }, label);
}

/** Shows a short message, which replaces the previous one. */
export function toast(message, kind = "") {
  const node = el("div", { class: `toast ${kind}` }, message);
  document.getElementById("toasts").replaceChildren(node);
  setTimeout(() => node.remove(), 4500);
}

/** Opens a modal dialog that is removed from the page when it closes. */
export function dialog(title, content, buttons = [], kind = "") {
  const node = el("dialog", { class: kind }, el("h2", {}, title), content);
  const close = () => node.close();
  node.append(el("div", { class: "dialog-buttons" }, buttons.map((make) => make(close))));
  node.addEventListener("close", () => node.remove());
  node.addEventListener("click", (event) => { if (event.target === node) close(); });
  document.body.append(node);
  node.showModal();
  node.scrollTop = 0;   // the focus goes to the first button, which is at the end of long texts
  return node;
}
