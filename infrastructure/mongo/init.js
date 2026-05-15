db = db.getSiblingDB('audit');

db.audit_logs.createIndex({ eventType: 1, timestamp: -1 });
db.audit_logs.createIndex({ tradeId: 1 });
db.audit_logs.createIndex({ accountId: 1 });

db.trade_notes.createIndex({ tradeId: 1 }, { unique: true });
db.trade_notes.createIndex({ accountId: 1, createdAt: -1 });

print('MongoDB audit indexes created');
