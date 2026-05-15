import LivePriceBadge from '../common/LivePriceBadge';

function formatCurrency(value) {
  if (value == null) return '—';
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value);
}

export default function HoldingsTable({ holdings, livePrices }) {
  return (
    <div className="card">
      <h2 style={{ marginBottom: 16, fontSize: '1rem' }}>Holdings</h2>
      <table>
        <thead>
          <tr>
            <th>Ticker</th>
            <th>Qty</th>
            <th>Avg Cost</th>
            <th>Live Price</th>
            <th>Market Value</th>
            <th>P&amp;L</th>
          </tr>
        </thead>
        <tbody>
          {holdings.length === 0 ? (
            <tr>
              <td colSpan={6} style={{ textAlign: 'center', color: '#94a3b8' }}>
                No holdings
              </td>
            </tr>
          ) : (
            holdings.map((h) => (
              <tr key={h.id || h.ticker}>
                <td style={{ fontWeight: 600 }}>{h.ticker}</td>
                <td>{Number(h.quantity).toFixed(2)}</td>
                <td>{formatCurrency(h.avgCost)}</td>
                <td>
                  <LivePriceBadge
                    ticker={h.ticker}
                    livePrices={livePrices}
                    fallbackPrice={h.currentPrice}
                  />
                </td>
                <td>{formatCurrency(h.marketValue)}</td>
                <td className={Number(h.unrealizedPnl) >= 0 ? 'price-up' : 'price-down'}>
                  {formatCurrency(h.unrealizedPnl)}
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
