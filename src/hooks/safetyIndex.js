// Safety index data hook using shared useFetch
import useFetch from './useFetch.js';
import { loadSafetyIndex } from '../modules/storage.js';

async function fetchSafetyIndex(_signal) {
  const result = await loadSafetyIndex();
  if (!result.success) throw new Error(result.error || 'Failed to load safety index');
  return result.safetyIndex;
}

export default function useSafetyIndex() {
  return useFetch(fetchSafetyIndex, []);
}