// Restaurant data hook - returns hardcoded suggestions only (no fetching)
import { useMemo } from 'react';

const SUGGESTED_RESTAURANTS = [
  { name: "Greggs", cuisine: "Bakery" },
  { name: "McNeuros", cuisine: "Fast Food" },
  { name: "McCrelly", cuisine: "Burgers" },
  { name: "Vedal's Rum Factory", cuisine: "Caribbean" },
];

function makeSuggestions() {
  return SUGGESTED_RESTAURANTS.map((r) => ({
    id: `suggestion/${r.name.toLowerCase().replaceAll(' ', '-')}`,
    name: r.name,
    cuisine: r.cuisine,
    source: 'suggestion',
  }));
}

/**
 * Filter and sort restaurants.
 * @param {Array} restaurants - Raw restaurant list
 * @param {string} searchQuery - Lowercased search string
 * @param {string} sortBy - 'name-asc' | 'name-desc' | 'cuisine'
 * @returns {Array} Filtered and sorted restaurants
 */
function applyFiltersAndSort(restaurants, searchQuery, sortBy) {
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
      case 'cuisine':
        return (a.cuisine ?? '').localeCompare(b.cuisine ?? '');
      default:
        return 0;
    }
  });

  return filtered;
}

export default function useRajpuraRestaurants() {
  // Static suggestions - no loading, no error, no fetch
  const restaurants = useMemo(makeSuggestions, []);

  const createFilteredRestaurants = (searchQuery = '', sortBy = 'name-asc') => {
    return applyFiltersAndSort(restaurants, searchQuery, sortBy);
  };

  return { restaurants, loading: false, error: null, retry: () => {}, createFilteredRestaurants };
}