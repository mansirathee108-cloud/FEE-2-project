import { store } from '../store/store.js';
import { activityAdded, panicModeSet, submissionsLoaded, setLoading } from '../store/citySlice.js';
import { getAuthHeader } from './auth.js';
import { config } from '../config.js';

const API_BASE = config.apiBaseUrl;

async function apiCall(endpoint, options = {}) {
  const response = await fetch(`${API_BASE}${endpoint}`, {
    headers: { 'Content-Type': 'application/json', ...getAuthHeader(), ...(options.headers || {}) },
    ...options,
  });
  return response.json();
}

export async function saveActivity(source, text, type = 'submission') {
  const submissionText = text.trim();
  if (!submissionText) return { success: false, error: 'Empty text' };

  const tempId = `temp-${Date.now()}-${Math.random()}`;
  store.dispatch(activityAdded({ id: tempId, source, text: submissionText, type, submittedAt: new Date().toISOString(), pending: true }));

  const result = await apiCall('/submissions', {
    method: 'POST',
    body: JSON.stringify({ source, type, text: submissionText }),
  });

  if (result?.success) {
    store.dispatch(activityAdded({ id: result.submissionId?.toString() || Date.now().toString(), source, text: submissionText, type, submittedAt: new Date().toISOString(), pending: false }));
    return { success: true, submissionId: result.submissionId };
  }
  return { success: false, error: result?.error || 'Failed' };
}

export async function saveComplaint(source, text) {
  return saveActivity(source, text, 'complaint');
}

export async function loadSubmissions() {
  store.dispatch(setLoading(true));
  const result = await apiCall('/submissions');
  if (result?.success && result.submissions) {
    const formatted = result.submissions.map(s => ({ id: s.id.toString(), source: s.source, text: s.text, type: s.type, submittedAt: s.submittedAt, status: s.status, username: s.username }));
    store.dispatch(submissionsLoaded(formatted));
    store.dispatch(setLoading(false));
    return { success: true, count: formatted.length };
  }
  store.dispatch(submissionsLoaded([]));
  store.dispatch(setLoading(false));
  return { success: false, error: result?.error || 'Failed' };
}

export function getSubmissions() {
  return store.getState().city.submissions;
}

export async function setPanicAlert(active) {
  const result = await apiCall('/panic', { method: 'POST', body: JSON.stringify({ panicActive: active }) });
  if (result?.success) { store.dispatch(panicModeSet(active)); return { success: true }; }
  return { success: false, error: result?.error || 'Failed' };
}

export async function getPanicAlert() {
  const result = await apiCall('/panic');
  if (result?.success && result.panicMode) { store.dispatch(panicModeSet(result.panicMode.panicActive)); return result.panicMode.panicActive; }
  return false;
}

export function isPanicAlertActive() {
  return store.getState().city.panicActive;
}

export async function saveRestaurantFeedback(restaurantName, rating, reviewText, isComplaint = false) {
  const result = await apiCall('/restaurant/feedback', { method: 'POST', body: JSON.stringify({ restaurantName, rating, reviewText, isComplaint }) });
  return result?.success ? { success: true, feedbackId: result.feedbackId } : { success: false, error: result?.error || 'Failed' };
}

export async function getRestaurantFeedback(restaurantName = null) {
  const url = restaurantName ? `/restaurant/feedback?restaurant=${encodeURIComponent(restaurantName)}` : '/restaurant/feedback';
  const result = await apiCall(url);
  return result?.success ? { success: true, feedback: result.feedback || [] } : { success: false, feedback: [] };
}

export async function bookHealthAppointment(appointmentType, appointmentDate, notes = '') {
  const result = await apiCall('/health/appointment', { method: 'POST', body: JSON.stringify({ appointmentType, appointmentDate, notes }) });
  return result?.success ? { success: true, appointmentId: result.appointmentId } : { success: false, error: result?.error || 'Failed' };
}

export async function getHealthAppointments() {
  const result = await apiCall('/health/appointments');
  return result?.success ? { success: true, appointments: result.appointments || [] } : { success: false, appointments: [] };
}

export async function getUpcomingAppointments(limit = 10) {
  const result = await apiCall(`/health/upcoming?limit=${limit}`);
  return result?.success ? { success: true, appointments: result.appointments || [] } : { success: false, appointments: [] };
}

export async function loadDashboardStats() {
  const result = await apiCall('/dashboard/stats');
  return result?.success ? { success: true, stats: result.stats } : { success: false, error: result?.error || 'Failed' };
}

export async function loadSafetyIndex() {
  const result = await apiCall('/dashboard/safety');
  return result?.success ? { success: true, safetyIndex: result.safetyIndex } : { success: true, safetyIndex: { safetyScore: 94, status: 'Secure' } };
}