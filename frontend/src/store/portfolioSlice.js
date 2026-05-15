import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  summary: null,
  holdings: [],
  trades: [],
  pnlHistory: [],
  livePrices: {},
  loading: true,
  error: null,
  wsConnected: false,
};

const portfolioSlice = createSlice({
  name: 'portfolio',
  initialState,
  reducers: {
    setSummary(state, action) {
      state.summary = action.payload;
      state.holdings = action.payload?.holdings || state.holdings;
    },
    setHoldings(state, action) {
      state.holdings = action.payload;
    },
    setTrades(state, action) {
      state.trades = action.payload;
    },
    setPnlHistory(state, action) {
      state.pnlHistory = action.payload;
    },
    setLoading(state, action) {
      state.loading = action.payload;
    },
    setError(state, action) {
      state.error = action.payload;
    },
    setWsConnected(state, action) {
      state.wsConnected = action.payload;
    },
    updateLivePrice(state, action) {
      const { ticker, price, change, changePct } = action.payload;
      state.livePrices[ticker] = { price, change, changePct };

      state.holdings = state.holdings.map((h) => {
        if (h.ticker !== ticker) return h;
        const currentPrice = price;
        const marketValue = currentPrice * Number(h.quantity);
        const costBasis = Number(h.avgCost) * Number(h.quantity);
        const unrealizedPnl = marketValue - costBasis;
        const unrealizedPnlPct = costBasis > 0 ? (unrealizedPnl / costBasis) * 100 : 0;
        return {
          ...h,
          currentPrice,
          marketValue,
          unrealizedPnl,
          unrealizedPnlPct,
        };
      });

      if (state.summary) {
        const holdingsValue = state.holdings.reduce((s, h) => s + (h.marketValue || 0), 0);
        const totalCost = state.holdings.reduce((s, h) => s + Number(h.avgCost) * Number(h.quantity), 0);
        const totalPnl = state.holdings.reduce((s, h) => s + (h.unrealizedPnl || 0), 0);
        state.summary = {
          ...state.summary,
          holdingsValue,
          totalValue: Number(state.summary.cashBalance) + holdingsValue,
          totalPnl,
          totalPnlPct: totalCost > 0 ? (totalPnl / totalCost) * 100 : 0,
          holdings: state.holdings,
        };
      }
    },
  },
});

export const {
  setSummary,
  setHoldings,
  setTrades,
  setPnlHistory,
  setLoading,
  setError,
  setWsConnected,
  updateLivePrice,
} = portfolioSlice.actions;

export default portfolioSlice.reducer;
