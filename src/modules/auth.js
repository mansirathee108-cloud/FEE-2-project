/**
 * Authentication module - backend only
 */
import { config } from '../config.js';

const SESSION_KEY = 'oakridgeUser';
const TOKEN_KEY = 'oakridgeToken';
const API_BASE = config.apiBaseUrl;

export async function login(username, password) {
  const response = await fetch(`${API_BASE}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  });

  const data = await response.json();
  if (!data.success || !data.token || !data.user) return null;

  sessionStorage.setItem(TOKEN_KEY, data.token);
  const sessionUser = {
    username: data.user.username,
    name: data.user.username.charAt(0).toUpperCase() + data.user.username.slice(1),
    role: data.user.role,
  };
  sessionStorage.setItem(SESSION_KEY, JSON.stringify(sessionUser));
  return sessionUser;
}

export async function getCurrentUser() {
  return getCurrentUserSync();
}

export function getCurrentUserSync() {
  try {
    return JSON.parse(sessionStorage.getItem(SESSION_KEY) || 'null');
  } catch { return null; }
}

export async function logout() {
  sessionStorage.removeItem(SESSION_KEY);
  sessionStorage.removeItem(TOKEN_KEY);
}

export function canAccess(user, roles) {
  if (!user) return false;
  const role = (user.role || '').toUpperCase();
  const username = (user.username || '').toLowerCase();
  const allowed = roles.map(r => r.toUpperCase());
  if (allowed.includes(role)) return true;
  if (allowed.includes(username.toUpperCase())) return true;
  return false;
}

export function getAuthHeader() {
  const token = sessionStorage.getItem(TOKEN_KEY);
  return token ? { 'Authorization': `Bearer ${token}` } : {};
}

export async function validateSession() {
  return !!getCurrentUserSync();
}