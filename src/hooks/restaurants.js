// Restaurant data hook - fetches from backend API
import { useMemo } from 'react';
import useFetch from './useFetch.js';
import { config } from '../config.js';

const API_BASE = config.apiBaseUrl;

async function fetchRestaurants(_signal) {
  const response = await fetch(`${API_BASE}/restaurants`, { signal: _signal });
  if (!response.ok) throw new Error('Failed to fetch restaurants');
  const data = await response.json();
  if (!data.success) throw new Error(data.error || 'Failed to fetch restaurants');
  return data.restaurants;
}

function applyFiltersAndSort(restaurants, searchQuery, sortBy) {
  // Handle null/undefined during loading
  if (!restaurants || !Array.isArray(restaurants)) return [];

  const query = searchQuery.trim().toLowerCase();

  // Filter
  let filtered = restaurants.filter((r) => {
    const nameMatch = r.name.toLowerCase().includes(query);
    const cuisineMatch = r.cuisine?.toLowerCase().includes(query);
    return nameMatch || cuisineMatch;
  });

  // Sort
  filtered = [...filtered].sort((a, b) => {
    switch (sortBy) {
      case 'name-asc':
        return a.name.localeCompare(b.name);
      case 'name-desc':
        return b.name.localeCompare(a.name);
      default:
        return 0;
    }
  });

  return filtered;
}

export default function useRajpuraRestaurants() {
  const { data: restaurants = [], loading, error, retry } = useFetch(fetchRestaurants, []);

  const createFilteredRestaurants = (searchQuery = '', sortBy = 'name-asc') => {
    return applyFiltersAndSort(restaurants, searchQuery, sortBy);
  };

  return { restaurants, loading, error, retry, createFilteredRestaurants };
z}