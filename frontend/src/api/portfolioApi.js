const API_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';
const ACCOUNT_ID = process.env.REACT_APP_ACCOUNT_ID || 'a1111111-1111-1111-1111-111111111111';

async function fetchJson(path, options = {}) {
  const res = await fetch(`${API_URL}${path}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `Request failed: ${res.status}`);
  }
  return res.json();
}

export const accountId = ACCOUNT_ID;

export const getSummary = () => fetchJson(`/api/accounts/${ACCOUNT_ID}/summary`);
export const getHoldings = () => fetchJson(`/api/accounts/${ACCOUNT_ID}/holdings`);
export const getTrades = () => fetchJson(`/api/trades/${ACCOUNT_ID}`);
export const getPnlHistory = () => fetchJson(`/api/accounts/${ACCOUNT_ID}/pnl/history`);

export const submitTrade = (trade) =>
  fetchJson('/api/trades', {
    method: 'POST',
    body: JSON.stringify({ ...trade, accountId: ACCOUNT_ID }),
  });
