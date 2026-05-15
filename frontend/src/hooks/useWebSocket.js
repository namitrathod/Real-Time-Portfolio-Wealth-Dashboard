import { useEffect } from 'react';
import { useDispatch } from 'react-redux';
import { createPriceWebSocket } from '../api/websocketClient';
import { setWsConnected, updateLivePrice } from '../store/portfolioSlice';

export function useWebSocket() {
  const dispatch = useDispatch();

  useEffect(() => {
    const cleanup = createPriceWebSocket(
      (data) => {
        dispatch(
          updateLivePrice({
            ticker: data.ticker,
            price: data.price,
            change: data.change,
            changePct: data.changePct,
          })
        );
      },
      () => dispatch(setWsConnected(true)),
      () => dispatch(setWsConnected(false))
    );
    return cleanup;
  }, [dispatch]);
}
