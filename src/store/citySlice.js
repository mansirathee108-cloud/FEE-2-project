import { createSlice } from '@reduxjs/toolkit';
import { loadCityData } from './persistence.js';

const citySlice = createSlice({
  name: 'city',
  initialState: loadCityData(),
  reducers: {
    activityAdded(state, action) {
      // Avoid duplicates by ID
      const exists = state.submissions.some(s => s.id === action.payload.id);
      if (!exists) {
        state.submissions.unshift(action.payload);
      }
    },
    panicModeSet(state, action) {
      state.panicActive = action.payload;
    },
    cityDataReplaced(_state, action) {
      return action.payload;
    },
    submissionsLoaded(state, action) {
      state.submissions = action.payload;
      state.loaded = true;
    },
    setLoading(state, action) {
      state.loading = action.payload;
    },
  },
});

export const {
  activityAdded,
  panicModeSet,
  cityDataReplaced,
  submissionsLoaded,
  setLoading,
} = citySlice.actions;
export default citySlice.reducer;