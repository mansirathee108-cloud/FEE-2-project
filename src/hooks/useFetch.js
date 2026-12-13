// Reusable async hook: runs an async function, cancels on unmount, returns { data, loading, error, retry }
import { useState, useEffect, useCallback, useRef } from 'react';

export default function useFetch(asyncFn, deps = []) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const mountedRef = useRef(true);
  const asyncFnRef = useRef(asyncFn);
  asyncFnRef.current = asyncFn;

  const execute = useCallback(async () => {
    const controller = new AbortController();
    setLoading(true);
    setError(null);

    try {
      const result = await asyncFnRef.current(controller.signal);
      if (mountedRef.current) {
        setData(result);
        setLoading(false);
      }
    } catch (err) {
      if (err.name === 'AbortError' || !mountedRef.current) return;
      setError(err.message || 'Something went wrong');
      setLoading(false);
    }
  }, []);

  const retry = useCallback(() => {
    execute();
  }, [execute]);

  // Run on mount and when deps change
  useEffect(() => {
    mountedRef.current = true;
    execute();
    return () => {
      mountedRef.current = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [execute, ...deps]);

  return { data, loading, error, retry };
}