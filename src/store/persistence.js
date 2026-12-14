const STORAGE_KEY = 'cityData';

export function loadCityData() {
  try {
    const stored = JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}');
    return {
      submissions: Array.isArray(stored.submissions)
        ? stored.submissions.filter((submission) => submission?.pending !== true)
        : [],
      panicActive: Boolean(stored.panicActive),
      loaded: Boolean(stored.loaded),
      loading: false,
    };
  } catch {
    return { submissions: [], panicActive: false, loaded: false, loading: false };
  }
}

export function persistCityData(cityData) {
  try {
    // Don't persist loading state
    const { loading: _loading, ...dataToPersist } = cityData;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(dataToPersist));
  } catch {
    // Keep the in-memory Redux state usable when browser storage is unavailable.
  }
}