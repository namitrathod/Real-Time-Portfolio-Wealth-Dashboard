import { PieChart, Pie, Cell, ResponsiveContainer, Legend, Tooltip } from 'recharts';

const COLORS = ['#3b82f6', '#22c55e', '#d4a853', '#a855f7', '#ef4444', '#06b6d4'];

export default function AllocationChart({ holdings }) {
  const data = holdings.map((h) => ({
    name: h.ticker,
    value: Number(h.marketValue) || 0,
  }));

  if (data.length === 0) {
    return (
      <div className="card">
        <h2 style={{ marginBottom: 16, fontSize: '1rem' }}>Allocation</h2>
        <p style={{ color: '#94a3b8', textAlign: 'center', padding: 24 }}>No data</p>
      </div>
    );
  }

  return (
    <div className="card">
      <h2 style={{ marginBottom: 16, fontSize: '1rem' }}>Allocation</h2>
      <ResponsiveContainer width="100%" height={220}>
        <PieChart>
          <Pie data={data} dataKey="value" nameKey="name" cx="50%" cy="50%" innerRadius={50} outerRadius={80}>
            {data.map((_, i) => (
              <Cell key={i} fill={COLORS[i % COLORS.length]} />
            ))}
          </Pie>
          <Tooltip formatter={(v) => `$${Number(v).toLocaleString()}`} />
          <Legend />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}
