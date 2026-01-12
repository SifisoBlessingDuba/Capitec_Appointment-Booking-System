// Centralized auth helper for token and user management
// Stores token and user in localStorage, parses JWT, and schedules auto-logout on token expiry.
type UserObj = Record<string, any> | null

const TOKEN_KEY = 'token'
const USER_KEY = 'user'

let logoutTimer: number | null = null

function parseJwt(token: string | null): Record<string, any> | null {
  if (!token) return null
  try {
  const parts = token.split('.')
  if (parts.length < 2) return null
  const payload = parts[1] || ''
  // base64url -> base64
  const b64 = payload.replace(/-/g, '+').replace(/_/g, '/')
    const json = decodeURIComponent(
      atob(b64)
        .split('')
        .map(function (c) {
          return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
        })
        .join(''),
    )
    return JSON.parse(json)
  } catch (e) {
    return null
  }
}

function getToken(): string | null {
  try { return localStorage.getItem(TOKEN_KEY) } catch { return null }
}

function setToken(token: string | null) {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token)
    else localStorage.removeItem(TOKEN_KEY)
  } catch {}
}

function getUser(): UserObj {
  try { return JSON.parse(localStorage.getItem(USER_KEY) || 'null') } catch { return null }
}

function setUser(u: UserObj) {
  try {
    if (u) localStorage.setItem(USER_KEY, JSON.stringify(u))
    else localStorage.removeItem(USER_KEY)
  } catch {}
}

function clearAuth() {
  try { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY) } catch {}
  clearAutoLogout()
}

function isAuthenticated(): boolean {
  const t = getToken()
  if (!t) return false
  const payload = parseJwt(t)
  if (!payload) return true // token present but not JWT-formatted; assume valid
  if (payload.exp && typeof payload.exp === 'number') {
    const nowSec = Math.floor(Date.now() / 1000)
    return payload.exp > nowSec
  }
  return true
}

function scheduleAutoLogout(redirect = true) {
  clearAutoLogout()
  const t = getToken()
  if (!t) return null
  const payload = parseJwt(t)
  if (!payload || !payload.exp) return null
  const expiresAt = payload.exp * 1000
  const ms = expiresAt - Date.now()
  if (ms <= 0) {
    // already expired
    clearAuth()
    if (redirect && typeof window !== 'undefined') window.location.href = '/login'
    return null
  }
  // schedule
  logoutTimer = window.setTimeout(() => {
    clearAuth()
    // emit an event so UI can react
    try { window.dispatchEvent(new Event('auth:logout')) } catch {}
    if (redirect && typeof window !== 'undefined') window.location.href = '/login'
  }, ms) as unknown as number
  return logoutTimer
}

function clearAutoLogout() {
  if (logoutTimer) {
    try { clearTimeout(logoutTimer) } catch {}
    logoutTimer = null
  }
}

function setAuth(token: string | null, user: UserObj | null) {
  setToken(token)
  setUser(user)
  // schedule auto logout
  scheduleAutoLogout()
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
}
