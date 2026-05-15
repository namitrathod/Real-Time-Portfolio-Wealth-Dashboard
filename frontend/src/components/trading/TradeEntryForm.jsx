import { useState } from 'react';
import { submitTrade } from '../../api/portfolioApi';

const TICKERS = ['AAPL', 'MSFT', 'GOOGL', 'JPM', 'GS'];

export default function TradeEntryForm({ onTradeSubmitted, holdings }) {
  const [ticker, setTicker] = useState('AAPL');
  const [side, setSide] = useState('BUY');
  const [quantity, setQuantity] = useState('1');
  const [price, setPrice] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState(null);

  const holding = holdings?.find((h) => h.ticker === ticker);
  const suggestedPrice = holding?.currentPrice;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setMessage(null);
    try {
      const trade = await submitTrade({
        ticker,
        side,
        quantity: parseFloat(quantity),
        price: parseFloat(price || suggestedPrice || 100),
      });
      setMessage(`Trade ${trade.id?.slice(0, 8)}... submitted (${trade.status})`);
      onTradeSubmitted?.();
    } catch (err) {
      setMessage(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="card">
      <h2 style={{ marginBottom: 16, fontSize: '1rem' }}>Place Trade</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Ticker</label>
          <select value={ticker} onChange={(e) => setTicker(e.target.value)}>
            {TICKERS.map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
        </div>
        <div className="form-group">
          <label>Side</label>
          <select value={side} onChange={(e) => setSide(e.target.value)}>
            <option value="BUY">BUY</option>
            <option value="SELL">SELL</option>
          </select>
        </div>
        <div className="form-group">
          <label>Quantity</label>
          <input
            type="number"
            min="0.000001"
            step="any"
            value={quantity}
            onChange={(e) => setQuantity(e.target.value)}
            required
          />
        </div>
        <div className="form-group">
          <label>Limit Price {suggestedPrice ? `(~$${Number(suggestedPrice).toFixed(2)})` : ''}</label>
          <input
            type="number"
            min="0.01"
            step="0.01"
            value={price}
            onChange={(e) => setPrice(e.target.value)}
            placeholder={suggestedPrice ? String(suggestedPrice) : '213.00'}
          />
        </div>
        <button type="submit" className="btn" disabled={submitting}>
          {submitting ? 'Submitting...' : `Submit ${side}`}
        </button>
      </form>
      {message && (
        <p style={{ marginTop: 12, fontSize: '0.8rem', color: '#94a3b8' }}>{message}</p>
      )}
    </div>
  );
}
