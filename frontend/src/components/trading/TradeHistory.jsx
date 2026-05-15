import StatusBadge from '../common/StatusBadge';

function formatCurrency(value) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value);
}

export default function TradeHistory({ trades }) {
  return (
    <div className="card">
      <h2 style={{ marginBottom: 16, fontSize: '1rem' }}>Trade History</h2>
      <table>
        <thead>
          <tr>
            <th>Ticker</th>
            <th>Side</th>
            <th>Qty</th>
            <th>Price</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          {!trades?.length ? (
            <tr>
              <td colSpan={5} style={{ textAlign: 'center', color: '#94a3b8' }}>
                No trades yet
              </td>
            </tr>
          ) : (
            trades.map((t) => (
              <tr key={t.id}>
                <td style={{ fontWeight: 600 }}>{t.ticker}</td>
                <td>{t.side}</td>
                <td>{Number(t.quantity).toFixed(2)}</td>
                <td>{formatCurrency(t.price)}</td>
                <td>
                  <StatusBadge status={t.status} />
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
