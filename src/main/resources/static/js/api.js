/** All the calls to the back-end. The rules of the game are there: the browser only shows the options. */

export class ApiError extends Error {
  constructor(code) {
    super(code);
    this.code = code;
  }
}

async function call(path, { method = "GET", body, token } = {}) {
  const headers = {};
  if (body) headers["Content-Type"] = "application/json";
  if (token) headers["X-Player-Token"] = token;
  let response;
  try {
    response = await fetch(`api${path}`, { method, headers, body: body && JSON.stringify(body) });
  } catch {
    throw new ApiError("OFFLINE");
  }
  const data = await response.json().catch(() => null);
  if (!response.ok) throw new ApiError(data?.code ?? "OFFLINE");
  return data;
}

export const getInfo = () => call("/info");
export const createGame = (request) => call("/games", { method: "POST", body: request });
export const getLobby = (id) => call(`/games/${encodeURIComponent(id)}/lobby`);
export const joinGame = (id, player) =>
  call(`/games/${encodeURIComponent(id)}/players`, { method: "POST", body: player });
export const getGame = ({ gameId, token }) => call(`/games/${gameId}`, { token });
export const sendAction = ({ gameId, token }, action) =>
  call(`/games/${gameId}/actions`, { method: "POST", body: action, token });
export const openEvents = ({ gameId }) => new EventSource(`api/games/${gameId}/events`);
