const WS_URL = process.env.REACT_APP_WS_URL || 'ws://localhost:8081/ws/prices';

export function createPriceWebSocket(onMessage, onConnect, onDisconnect) {
  let ws = null;
  let reconnectTimer = null;

  const connect = () => {
    ws = new WebSocket(WS_URL);

    ws.onopen = () => {
      onConnect?.();
    };

    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);
        onMessage(data);
      } catch (e) {
        console.warn('Invalid WS message', e);
      }
    };

    ws.onclose = () => {
      onDisconnect?.();
      reconnectTimer = setTimeout(connect, 3000);
    };

    ws.onerror = () => {
      ws?.close();
    };
  };

  connect();

  return () => {
    clearTimeout(reconnectTimer);
    ws?.close();
  };
}
