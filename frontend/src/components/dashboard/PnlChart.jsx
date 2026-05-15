import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from 'recharts';

export default function PnlChart({ history }) {
  const data = (history || []).map((h) => ({
    date: h.date,
    pnl: Number(h.totalPnl),
    value: Number(h.totalValue),
  }));

  return (
    <div className="card">
      <h2 style={{ marginBottom: 16, fontSize: '1rem' }}>P&amp;L History</h2>
      {data.length === 0 ? (
        <p style={{ color: '#94a3b8', textAlign: 'center', padding: 24 }}>No history</p>
      ) : (
        <ResponsiveContainer width="100%" height={220}>
          <LineChart data={data}>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e3a5f" />
            <XAxis dataKey="date" tick={{ fill: '#94a3b8', fontSize: 11 }} />
            <YAxis tick={{ fill: '#94a3b8', fontSize: 11 }} />
            <Tooltip
              contentStyle={{ background: '#152238', border: '1px solid #1e3a5f' }}
              formatter={(v) => [`$${Number(v).toLocaleString()}`, '']}
            />
            <Line type="monotone" dataKey="pnl" stroke="#22c55e" strokeWidth={2} dot={false} />
          </LineChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
