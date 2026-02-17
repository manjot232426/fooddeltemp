-- Create a test delivery to verify agent pages work

USE delivery_db;

-- First, check if we have an agent
SELECT * FROM delivery_agents;

-- Create a test delivery (adjust order_id to match your actual order)
INSERT INTO deliveries (
    order_id, 
    agent_id, 
    pickup_address, 
    delivery_address, 
    status,
    delivery_cost,
    distance_km
)
VALUES (
    1,  -- Change this to your actual order ID
    NULL,  -- Will be assigned to available agent
    'Test Restaurant, 123 Main St',
    'Customer Address, 456 Oak Ave',
    'PENDING',
    5.99,
    3.5
);

-- Verify it was created
SELECT * FROM deliveries;

-- Check the delivery with details
SELECT 
    d.id as delivery_id,
    d.order_id,
    d.status as delivery_status,
    d.pickup_address,
    d.delivery_address,
    da.name as agent_name
FROM deliveries d
LEFT JOIN delivery_agents da ON d.agent_id = da.id
ORDER BY d.id DESC
LIMIT 5;
