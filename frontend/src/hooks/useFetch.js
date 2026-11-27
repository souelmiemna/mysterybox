import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../services/api';

/**
 * Runs an async function and tracks loading / error / data.
 *   const { data, loading, error, reload } = useFetch(() => caseService.get(id), [id]);
 */
export default function useFetch(fn, deps = []) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const run = useCallback(fn, deps);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    let cancelled = false;
    run()
      .then((d) => !cancelled && setData(d))
      .catch((e) => !cancelled && setError({ message: errorMessage(e), status: e.response?.status }))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [run]);

  useEffect(() => load(), [load]);

  return { data, setData, loading, error, reload: load };
}
