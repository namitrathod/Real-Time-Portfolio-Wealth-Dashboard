import { usePortfolio } from './hooks/usePortfolio';
import { useWebSocket } from './hooks/useWebSocket';
import PortfolioSummary from './components/dashboard/PortfolioSummary';
import HoldingsTable from './components/dashboard/HoldingsTable';
import AllocationChart from './components/dashboard/AllocationChart';
import PnlChart from './components/dashboard/PnlChart';
import TradeEntryForm from './components/trading/TradeEntryForm';
import TradeHistory from './components/trading/TradeHistory';

function App() {
  const portfolio = usePortfolio();
  useWebSocket();

  if (portfolio.loading && !portfolio.summary) {
    return <div className="loading">Loading portfolio...</div>;
  }

  return (
    <div className="app">
      <header className="header">
        <div>
          <h1>Wealth Dashboard</h1>
          <p className="subtitle">{portfolio.summary?.accountName || 'Portfolio'}</p>
        </div>
        <div className="live-indicator">
          <span className="live-dot" />
          {portfolio.wsConnected ? 'Live prices connected' : 'Reconnecting...'}
        </div>
      </header>

      {portfolio.error && <div className="error-banner">{portfolio.error}</div>}

      <PortfolioSummary summary={portfolio.summary} />

      <div className="grid grid-main" style={{ marginTop: 24 }}>
        <div className="grid" style={{ gap: 24 }}>
          <HoldingsTable holdings={portfolio.holdings} livePrices={portfolio.livePrices} />
          <div className="grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 24 }}>
            <AllocationChart holdings={portfolio.holdings} />
            <PnlChart history={portfolio.pnlHistory} />
          </div>
        </div>
        <div className="grid" style={{ gap: 24 }}>
          <TradeEntryForm onTradeSubmitted={portfolio.refresh} holdings={portfolio.holdings} />
          <TradeHistory trades={portfolio.trades} />
        </div>
      </div>
    </div>
  );
}

export default App;
