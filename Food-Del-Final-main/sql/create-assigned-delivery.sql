-- Create a delivery assigned to the agent user

USE delivery_db;

-- First, find the agent ID for the logged-in user (agent@fooddel.com is user_id 4)
-- The agent should have been created when the user registered
SELECT * FROM delivery_agents WHERE id = 4;

-- If no agent exists, create one
INSERT IGNORE INTO delivery_agents (id, name, phone, status)
VALUES (4, 'Agent User', '5551234567', 'AVAILABLE');

-- Now create a delivery assigned to this agent
INSERT INTO deliveries (
    order_id, 
    agent_id, 
    pickup_address, 
    delivery_address, 
    status,
    delivery_cost,
    distance_km,
    assigned_at,
    accepted_at
)
VALUES (
    1,  -- Order ID
    4,  -- Agent ID (matches user agent@fooddel.com)
    'Test Restaurant, 123 Main St',
    'Customer Address, 456 Oak Ave',
    'ACCEPTED',  -- Status is ACCEPTED so agent can proceed with pickup
    5.99,
    3.5,
    NOW(),
    NOW()
);

-- Verify
SELECT 
    d.id as delivery_id,
    d.order_id,
    d.agent_id,
    d.status,
    d.pickup_address,
    d.delivery_address,
    da.name as agent_name
FROM deliveries d
LEFT JOIN delivery_agents da ON d.agent_id = da.id
WHERE d.agent_id = 4
ORDER BY d.id DESC;
