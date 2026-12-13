// Central configuration - reads from Vite env vars with fallbacks for local dev
export const config = {
  // OpenWeatherMap API key for weather widget
  weatherApiKey: import.meta.env.VITE_WEATHER_KEY || '',
  // Backend API base URL - defaults to localhost for local development
  apiBaseUrl: import.meta.env.VITE_API_URL || 'http://localhost:8081/api',
};