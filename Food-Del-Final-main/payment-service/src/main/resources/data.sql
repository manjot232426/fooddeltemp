INSERT INTO payment_options (name, description, created_at, updated_at) 
SELECT 'CARD', 'Credit or Debit Card', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM payment_options WHERE name = 'CARD');

INSERT INTO payment_options (name, description, created_at, updated_at) 
SELECT 'CASH', 'Cash on Delivery', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM payment_options WHERE name = 'CASH');

INSERT INTO payment_options (name, description, created_at, updated_at) 
SELECT 'WALLET', 'Digital Wallet', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM payment_options WHERE name = 'WALLET');
