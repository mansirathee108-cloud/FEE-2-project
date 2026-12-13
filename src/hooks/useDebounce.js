// Generic debounce hook — delays updating a value until after a quiet period.
import { useState, useEffect } from 'react';

/**
 * Debounce a value by waiting `delayMs` after the last change.
 * @param {*} value - The value to debounce
 * @param {number} delayMs - Milliseconds to wait before propagating the value
 * @returns {*} The debounced value
 */
export default function useDebounce(value, delayMs = 300) {
  const [debouncedValue, setDebouncedValue] = useState(value);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedValue(value);
    }, delayMs);

    return () => clearTimeout(timer);
  }, [value, delayMs]);

  return debouncedValue;
}