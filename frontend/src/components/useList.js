import { useCallback, useEffect, useState } from 'react';

// Carga un listado y permite volver a pedirlo. fetchList debe ser una función estable
export default function useList(fetchList) {
  const [state, setState] = useState({ items: null, error: null });

  const reload = useCallback(async () => {
    try {
      setState({ items: await fetchList(), error: null });
    } catch (error) {
      setState((current) => ({ ...current, error: error.message }));
    }
  }, [fetchList]);

  useEffect(() => {
    reload();
  }, [reload]);

  return { ...state, reload };
}
