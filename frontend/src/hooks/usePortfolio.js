import { useCallback, useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import * as api from '../api/portfolioApi';
import {
  setSummary,
  setTrades,
  setPnlHistory,
  setLoading,
  setError,
} from '../store/portfolioSlice';

export function usePortfolio() {
  const dispatch = useDispatch();
  const state = useSelector((s) => s.portfolio);

  const refresh = useCallback(async () => {
    try {
      dispatch(setLoading(true));
      dispatch(setError(null));
      const [summary, trades, pnlHistory] = await Promise.all([
        api.getSummary(),
        api.getTrades(),
        api.getPnlHistory(),
      ]);
      dispatch(setSummary(summary));
      dispatch(setTrades(trades));
      dispatch(setPnlHistory(pnlHistory));
    } catch (err) {
      dispatch(setError(err.message));
    } finally {
      dispatch(setLoading(false));
    }
  }, [dispatch]);

  useEffect(() => {
    refresh();
    const interval = setInterval(refresh, 15000);
    return () => clearInterval(interval);
  }, [refresh]);

  return { ...state, refresh };
}
