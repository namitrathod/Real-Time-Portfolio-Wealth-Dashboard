function formatCurrency(value) {
  if (value == null) return '—';
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value);
}

function formatPct(value) {
  if (value == null) return '—';
  const sign = value >= 0 ? '+' : '';
  return `${sign}${Number(value).toFixed(2)}%`;
}

export default function PortfolioSummary({ summary }) {
  if (!summary) return null;

  const pnlPositive = Number(summary.totalPnl) >= 0;

  return (
    <div className="grid grid-summary">
      <div className="card">
        <div className="card-title">Total Portfolio Value</div>
        <div className="card-value">{formatCurrency(summary.totalValue)}</div>
      </div>
      <div className="card">
        <div className="card-title">Cash Balance</div>
        <div className="card-value">{formatCurrency(summary.cashBalance)}</div>
      </div>
      <div className="card">
        <div className="card-title">Holdings Value</div>
        <div className="card-value">{formatCurrency(summary.holdingsValue)}</div>
      </div>
      <div className="card">
        <div className="card-title">Total P&amp;L</div>
        <div className={`card-value ${pnlPositive ? 'positive' : 'negative'}`}>
          {formatCurrency(summary.totalPnl)}
          <span style={{ fontSize: '0.9rem', marginLeft: 8 }}>{formatPct(summary.totalPnlPct)}</span>
        </div>
      </div>
    </div>
  );
}
