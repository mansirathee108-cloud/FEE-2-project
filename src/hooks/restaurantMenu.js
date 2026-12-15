// Restaurant menu hook - fetches from backend API
import useFetch from './useFetch.js';
import { config } from '../config.js';

const API_BASE = config.apiBaseUrl;

async function fetchMenu(_signal, restaurantName) {
  if (!restaurantName) return [];
  const url = `${API_BASE}/restaurants/menu/${encodeURIComponent(restaurantName)}`;
  const response = await fetch(url, { signal: _signal });
  if (!response.ok) throw new Error('Failed to fetch menu');
  const data = await response.json();
  if (!data.success) throw new Error(data.error || 'Failed to fetch menu');
  return data.menu;
}

export default function useRestaurantMenu(restaurantName) {
  const { data: menuData, loading, error, retry } = useFetch(
    (signal) => fetchMenu(signal, restaurantName),
    [restaurantName]
  );

  // Handle null data during loading - useFetch initializes data as null
  const menu = menuData ?? [];

  // Return just the item names for backward compatibility with existing UI
  const itemNames = menu.map((item) => item.itemName);

  return { items: itemNames, fullMenu: menu, loading, error, retry };
}