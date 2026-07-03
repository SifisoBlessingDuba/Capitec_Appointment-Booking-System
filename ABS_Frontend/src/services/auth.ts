export interface StoredUser {
  uuid?: string;
  UUID?: string;
  userId?: string;
  id?: string;
  name?: string;
  firstName?: string;
  lastName?: string;
  email?: string;
  phoneNumber?: string;
  nationalID?: string;
  role?: string;
  dateOfBirth?: string;
}

const TOKEN_KEY = 'token';
const USER_KEY = 'user';

let logoutTimer: number | null = null;

function parseJwt(token: string | null): Record<string, any> | null {
  if (!token) return null;
  try {
    const parts = token.split('.');
    if (parts.length < 2) return null;
    const payload = parts[1] || '';
    const b64 = payload.replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(b64)
        .split('')
        .map((char) => '%' + ('00' + char.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(json);
  } catch {
    return null;
  }
}

function getToken(): string | null {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}
function setToken(token: string | null) {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token);
    else localStorage.removeItem(TOKEN_KEY);
  } catch {}
}
function getUser(): StoredUser | null {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null');
  } catch {
    return null;
  }
}
function setUser(user: StoredUser | null) {
  try {
    if (user) localStorage.setItem(USER_KEY, JSON.stringify(user));
    else localStorage.removeItem(USER_KEY);
  } catch {}
}
function clearAuth() {
  try {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  } catch {}
  clearAutoLogout();
}

function isAuthenticated(): boolean {
  const t = getToken();
  if (!t) return false;
  const payload = parseJwt(t);
  if (!payload) return true;
  if (payload.exp && typeof payload.exp === 'number')
    return payload.exp > Math.floor(Date.now() / 1000);
  return true;
}

function dispatchLogout() {
  try {
    window.dispatchEvent(new Event('auth:logout'));
  } catch {}
}

function scheduleAutoLogout() {
  clearAutoLogout();
  const t = getToken();
  if (!t) return null;
  const payload = parseJwt(t);
  if (!payload || !payload.exp) return null;
  const ms = payload.exp * 1000 - Date.now();
  if (ms <= 0) {
    clearAuth();
    dispatchLogout();
    return null;
  }
  logoutTimer = window.setTimeout(() => {
    clearAuth();
    dispatchLogout();
  }, ms) as unknown as number;
  return logoutTimer;
}

function clearAutoLogout() {
  if (logoutTimer) {
    try {
      clearTimeout(logoutTimer);
    } catch {}
    logoutTimer = null;
  }
}

function setAuth(token: string | null, user: StoredUser | null) {
  setToken(token);
  setUser(user);
  scheduleAutoLogout();
}

export default {
  getToken,
  setToken,
  getUser,
  setUser,
  setAuth,
  clearAuth,
  isAuthenticated,
  parseJwt,
  scheduleAutoLogout,
  clearAutoLogout,
};
