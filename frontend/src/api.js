export async function updateProfile(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' });
  const resp = await fetchWithTimeout('/api/auth/me', { method: 'PUT', headers, body: JSON.stringify(payload) });
  if (!resp.ok) throw new Error('update profile failed');
  return resp.json();
}

export async function register(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' });
  const resp = await fetchWithTimeout('/api/auth/register', { method: 'POST', headers, body: JSON.stringify(payload) });
  if (!resp.ok) throw new Error('registration failed');
  return resp.json();
}
export async function getBlockAudit() {
  const headers = buildHeaders();
  const resp = await fetchWithTimeout('/api/blocks/audit', { method: 'GET', headers });
  if (!resp.ok) throw new Error('failed to load audit history');
  return resp.json();
}
const DEFAULT_TIMEOUT = 60000 // 60 seconds

async function fetchWithTimeout(url, opts = {}, timeout = DEFAULT_TIMEOUT) {
  const controller = new AbortController()
  const id = setTimeout(() => controller.abort(), timeout)
  try {
    return await fetch(url, { credentials: 'same-origin', signal: controller.signal, ...opts })
  } finally {
    clearTimeout(id)
  }
}

export async function lookupCaller(phone) {
  const url = `/api/callers/lookup?phoneNumber=${encodeURIComponent(phone)}`
  const headers = buildHeaders()
  const resp = await fetchWithTimeout(url, { method: 'GET', headers })
  if (!resp.ok) throw new Error('lookup failed')
  return resp.json()
}

export async function postReport(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' })
  const resp = await fetchWithTimeout('/api/reports', { method: 'POST', headers, body: JSON.stringify(payload) })
  if (!resp.ok) throw new Error('report failed')
  return resp.json()
}

export async function sendOtp(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' })
  const resp = await fetchWithTimeout('/api/auth/otp', { method: 'POST', headers, body: JSON.stringify(payload) })
  if (!resp.ok) throw new Error('otp send failed')
  return resp.json()
}

export async function verifyOtp(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' })
  const resp = await fetchWithTimeout('/api/auth/verify', { method: 'POST', headers, body: JSON.stringify(payload) })
  if (!resp.ok) throw new Error('verify failed')
  return resp.json()
}

export async function socialLogin(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' })
  const resp = await fetchWithTimeout('/api/auth/social', { method: 'POST', headers, body: JSON.stringify(payload) })
  if (!resp.ok) throw new Error('social login failed')
  return resp.json()
}

export async function logoutSession() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/auth/logout', { method: 'POST', headers })
  if (!resp.ok) throw new Error('logout failed')
}

export async function sendConsent(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' })
  const resp = await fetchWithTimeout('/api/contacts/consent', { method: 'PUT', headers, body: JSON.stringify(payload) })
  if (!resp.ok) throw new Error('consent failed')
  return resp.json()
}

export async function getTopSpamNumbers() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/admin/spam/top', { method: 'GET', headers })
  if (!resp.ok) throw new Error('failed to load top spam numbers')
  return resp.json()
}

export async function getSpamOverview() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/admin/spam/overview', { method: 'GET', headers })
  if (!resp.ok) throw new Error('failed to load spam overview')
  return resp.json()
}

export async function screenCaller(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' })
  const resp = await fetchWithTimeout('/api/callers/screen', { method: 'POST', headers, body: JSON.stringify(payload) })
  if (!resp.ok) throw new Error('screen caller failed')
  return resp.json()
}

export async function postCallLog(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' })
  const resp = await fetchWithTimeout('/api/calls', { method: 'POST', headers, body: JSON.stringify(payload) })
  if (!resp.ok) throw new Error('post call log failed')
  return resp.json()
}

export async function getCallLogs() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/calls', { method: 'GET', headers })
  if (!resp.ok) throw new Error('get call logs failed')
  return resp.json()
}

export async function unsubscribe() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/auth/unsubscribe/me', { method: 'POST', headers })
  if (!resp.ok) throw new Error('unsubscribe failed')
  return resp.json()
}

export async function resubscribe() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/auth/resubscribe/me', { method: 'POST', headers })
  if (!resp.ok) throw new Error('resubscribe failed')
  return resp.json()
}

export async function getProfile() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/auth/me', { method: 'GET', headers })
  if (!resp.ok) throw new Error('get profile failed')
  return resp.json()
}

export async function getBlockedNumbers() {
  const headers = buildHeaders()
  const resp = await fetchWithTimeout('/api/blocks', { method: 'GET', headers })
  if (!resp.ok) throw new Error('failed to load blocked numbers')
  return resp.json()
}

export async function blockNumber(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' });
  const resp = await fetchWithTimeout('/api/blocks', { method: 'POST', headers, body: JSON.stringify(payload) });
  if (!resp.ok) throw new Error('block number failed');
  return resp.json();
}

export async function blockNumbersBulk(payload) {
  const headers = buildHeaders({ 'Content-Type': 'application/json' });
  const resp = await fetchWithTimeout('/api/blocks/bulk', { method: 'POST', headers, body: JSON.stringify(payload) });
  if (!resp.ok) throw new Error('bulk block failed');
  return resp.json();
}

export async function unblockNumber(phoneNumber, reason) {
  const headers = buildHeaders();
  let url = `/api/blocks?phoneNumber=${encodeURIComponent(phoneNumber)}`;
  if (reason) url += `&reason=${encodeURIComponent(reason)}`;
  const resp = await fetchWithTimeout(url, { method: 'DELETE', headers });
  if (!resp.ok) throw new Error('unblock number failed');
  return resp.json();
}

function getCookie(name) {
  if (typeof document === 'undefined') return null
  const value = `; ${document.cookie}`
  const parts = value.split(`; ${name}=`)
  if (parts.length === 2) return decodeURIComponent(parts.pop().split(';').shift())
  return null
}

export function setAuthToken(token) {
  if (typeof document === 'undefined') return
  document.cookie = `mycaller_token=${encodeURIComponent(token)}; path=/; max-age=86400; SameSite=Lax`
}

export function clearAuthToken() {
  if (typeof document === 'undefined') return
  document.cookie = `mycaller_token=; path=/; max-age=0; SameSite=Lax`
}

export function getAuthToken() {
  return getCookie('mycaller_token')
}

function buildHeaders(additional = {}) {
  const headers = new Headers(additional)
  const token = getAuthToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)
  return headers
}
