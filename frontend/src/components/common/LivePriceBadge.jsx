export default function LivePriceBadge({ ticker, livePrices, fallbackPrice }) {
  const live = livePrices[ticker];
  const price = live?.price ?? fallbackPrice;
  const changePct = live?.changePct ?? 0;
  const direction = changePct >= 0 ? 'price-up' : 'price-down';

  if (price == null) return <span>—</span>;

  return (
    <span className={`price-badge ${direction}`}>
      ${Number(price).toFixed(2)}
      {live && (
        <span style={{ marginLeft: 6, fontSize: '0.75rem' }}>
          ({changePct >= 0 ? '+' : ''}{Number(changePct).toFixed(2)}%)
        </span>
      )}
    </span>
  );
}
