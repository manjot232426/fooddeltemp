# Phase 2: Tracking & Visibility - API Documentation

## Overview
Real-time location tracking, ETA calculation, and customer tracking features for the delivery management system.

## New Features Implemented

### 1. Real-time Location Tracking
- Agent location updates with GPS coordinates
- Location history and route replay
- Speed, heading, and accuracy tracking
- WebSocket real-time updates

### 2. ETA Calculation
- Dynamic ETA based on current location and status
- Time-of-day traffic adjustments (peak/normal/night)
- Status-aware calculations
- Estimated arrival time

### 3. Customer Tracking View
- Live delivery tracking
- Agent location on map
- Status updates with messages
- Remaining distance calculation

### 4. Location-based Updates
- Real-time WebSocket notifications
- Per-delivery tracking channels
- Per-agent location channels

---

## API Endpoints

### Agent Location Management

#### 1. Update Agent Location
Agent sends location update (typically every 10-30 seconds while active).

```http
POST /api/agents/{agentId}/location
```

**Request Body:**
```json
{
  "latitude": 40.7128,
  "longitude": -74.0060,
  "speed": 25.5,
  "heading": 180.0,
  "accuracy": 10.0,
  "deliveryId": 123
}
```

**Response:**
```json
{
  "id": 1,
  "agentId": 1,
  "deliveryId": 123,
  "latitude": 40.7128,
  "longitude": -74.0060,
  "speed": 25.5,
  "heading": 180.0,
  "accuracy": 10.0,
  "timestamp": "2026-02-11T10:30:00",
  "agentName": "John Doe"
}
```

**Fields:**
- `latitude` - GPS latitude (-90 to 90)
- `longitude` - GPS longitude (-180 to 180)
- `speed` - Speed in km/h (optional)
- `heading` - Direction in degrees 0-360 (optional, 0=North, 90=East)
- `accuracy` - GPS accuracy in meters (optional)
- `deliveryId` - Current delivery ID (optional)

#### 2. Get Latest Agent Location
Get the most recent location for an agent.

```http
GET /api/agents/{agentId}/location
```

**Response:** Same as update response

#### 3. Get Location History
Get location history for a time range.

```http
GET /api/agents/{agentId}/location/history?startTime=2026-02-11T08:00:00&endTime=2026-02-11T18:00:00
```

**Query Parameters:**
- `startTime` - ISO 8601 datetime
- `endTime` - ISO 8601 datetime

**Response:** Array of location objects

#### 4. Get Recent Locations
Get recent locations (last N minutes).

```http
GET /api/agents/{agentId}/location/recent?minutes=30
```

**Query Parameters:**
- `minutes` - Number of minutes to look back (default: 30)

**Response:** Array of location objects

---

### Delivery Tracking (Customer View)

#### 5. Get Delivery Tracking
Complete tracking information for a delivery.

```http
GET /api/deliveries/{deliveryId}/tracking
```

**Response:**
```json
{
  "deliveryId": 123,
  "orderId": 999,
  "status": "PICKED_UP",
  "pickupAddress": "Pizza Palace, 123 Main St",
  "deliveryAddress": "456 Oak Ave, Apt 2B",
  "agentName": "John Doe",
  "agentPhone": "555-0101",
  "currentLocation": {
    "id": 1,
    "agentId": 1,
    "deliveryId": 123,
    "latitude": 40.7128,
    "longitude": -74.0060,
    "speed": 25.5,
    "heading": 180.0,
    "accuracy": 10.0,
    "timestamp": "2026-02-11T10:30:00",
    "agentName": "John Doe"
  },
  "estimatedMinutes": 15,
  "estimatedArrival": "2026-02-11T10:45:00",
  "distanceRemainingKm": 4.2,
  "statusMessage": "Your order is on the way! ETA: 15 minutes"
}
```

**Status Messages:**
- `ASSIGNED` - "Looking for a delivery agent..."
- `ACCEPTED` - "Agent is on the way to pick up your order"
- `ARRIVED_AT_PICKUP` - "Agent has arrived at the restaurant"
- `PICKED_UP` - "Your order is on the way! ETA: X minutes"
- `IN_TRANSIT` - "Your order is on the way! ETA: X minutes"
- `ARRIVED_AT_DELIVERY` - "Agent has arrived at your location"
- `DELIVERED` - "Order delivered successfully!"

#### 6. Get Delivery Location
Get current agent location for a delivery.

```http
GET /api/deliveries/{deliveryId}/location
```

**Response:** Location object

#### 7. Get Delivery Route
Get complete route history for a delivery (for replay).

```http
GET /api/deliveries/{deliveryId}/route
```

**Response:** Array of location objects ordered by timestamp

---

### Admin Dashboard

#### 8. Get All Active Locations
Get latest location for all active agents.

```http
GET /api/locations/active
```

**Response:** Array of location objects for all agents

---

## WebSocket Real-time Updates

### Connection
Connect to WebSocket endpoint:
```
ws://localhost:8086/ws
```

### Subscribe to Channels

#### Agent Location Updates
```javascript
stompClient.subscribe('/topic/agent/{agentId}/location', (message) => {
  const location = JSON.parse(message.body);
  updateAgentMarker(location);
});
```

#### Delivery Location Updates
```javascript
stompClient.subscribe('/topic/delivery/{deliveryId}/location', (message) => {
  const location = JSON.parse(message.body);
  updateDeliveryMap(location);
});
```

#### Delivery Tracking Updates
```javascript
stompClient.subscribe('/topic/delivery/{deliveryId}/tracking', (message) => {
  const tracking = JSON.parse(message.body);
  updateTrackingInfo(tracking);
});
```

---

## ETA Calculation Logic

### Speed Assumptions
- **Normal hours** (10 AM - 5 PM, 8 PM - 10 PM): 30 km/h
- **Peak hours** (7-10 AM, 5-8 PM): 20 km/h
- **Night hours** (10 PM - 6 AM): 40 km/h

### Time Buffers
- **Pickup buffer**: 5 minutes (restaurant preparation)
- **Dropoff buffer**: 3 minutes (finding parking, walking)

### Calculation by Status

**ASSIGNED/ACCEPTED:**
```
ETA = (distance_to_restaurant + delivery_distance) / speed + pickup_buffer + dropoff_buffer
```

**ARRIVED_AT_PICKUP:**
```
ETA = delivery_distance / speed + pickup_buffer + dropoff_buffer
```

**PICKED_UP/IN_TRANSIT:**
```
ETA = remaining_distance / speed + dropoff_buffer
```

**ARRIVED_AT_DELIVERY:**
```
ETA = dropoff_buffer
```

### Distance Calculation
Uses Haversine formula for great-circle distance between GPS coordinates:
```
a = sin²(Δlat/2) + cos(lat1) × cos(lat2) × sin²(Δlon/2)
c = 2 × atan2(√a, √(1−a))
distance = R × c  (where R = 6371 km)
```

---

## Testing Guide

### Test Scenario 1: Location Tracking

1. **Assign and Accept Delivery**
```bash
# Assign delivery
curl -X POST http://localhost:8086/api/deliveries/assign \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1001,
    "pickupAddress": "Restaurant A",
    "deliveryAddress": "Customer B"
  }'

# Accept delivery
curl -X POST http://localhost:8086/api/agents/1/deliveries/1/accept
```

2. **Send Location Updates**
```bash
# Agent heading to restaurant
curl -X POST http://localhost:8086/api/agents/1/location \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 40.7128,
    "longitude": -74.0060,
    "speed": 30.0,
    "heading": 90.0,
    "accuracy": 10.0,
    "deliveryId": 1
  }'

# Agent at restaurant
curl -X POST http://localhost:8086/api/agents/1/location \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 40.7150,
    "longitude": -74.0080,
    "speed": 0.0,
    "deliveryId": 1
  }'
```

3. **Check Tracking**
```bash
curl http://localhost:8086/api/deliveries/1/tracking
```

### Test Scenario 2: Customer Tracking View

1. **Get Tracking Info**
```bash
curl http://localhost:8086/api/deliveries/1/tracking
```

2. **Get Current Location**
```bash
curl http://localhost:8086/api/deliveries/1/location
```

3. **Get Route History**
```bash
curl http://localhost:8086/api/deliveries/1/route
```

### Test Scenario 3: Admin Dashboard

1. **View All Active Agents**
```bash
curl http://localhost:8086/api/locations/active
```

2. **View Agent History**
```bash
curl "http://localhost:8086/api/agents/1/location/history?startTime=2026-02-11T08:00:00&endTime=2026-02-11T18:00:00"
```

3. **View Recent Locations**
```bash
curl "http://localhost:8086/api/agents/1/location/recent?minutes=60"
```

---

## Frontend Integration Examples

### Customer Tracking Page

```javascript
// Initialize map
const map = L.map('map').setView([40.7128, -74.0060], 13);

// Subscribe to tracking updates
stompClient.subscribe('/topic/delivery/123/tracking', (message) => {
  const tracking = JSON.parse(message.body);
  
  // Update ETA
  document.getElementById('eta').textContent = 
    `${tracking.estimatedMinutes} minutes`;
  
  // Update status message
  document.getElementById('status').textContent = 
    tracking.statusMessage;
  
  // Update agent location on map
  if (tracking.currentLocation) {
    updateAgentMarker(
      tracking.currentLocation.latitude,
      tracking.currentLocation.longitude
    );
  }
});

// Initial load
fetch('/api/deliveries/123/tracking')
  .then(res => res.json())
  .then(tracking => {
    renderTrackingInfo(tracking);
  });
```

### Agent Mobile App

```javascript
// Send location updates every 15 seconds
setInterval(() => {
  navigator.geolocation.getCurrentPosition((position) => {
    fetch(`/api/agents/${agentId}/location`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        latitude: position.coords.latitude,
        longitude: position.coords.longitude,
        speed: position.coords.speed * 3.6, // m/s to km/h
        heading: position.coords.heading,
        accuracy: position.coords.accuracy,
        deliveryId: currentDeliveryId
      })
    });
  });
}, 15000);
```

### Admin Dashboard

```javascript
// Load all active agents
fetch('/api/locations/active')
  .then(res => res.json())
  .then(locations => {
    locations.forEach(loc => {
      addAgentMarker(loc.agentId, loc.latitude, loc.longitude);
    });
  });

// Subscribe to all agent updates
agents.forEach(agent => {
  stompClient.subscribe(`/topic/agent/${agent.id}/location`, (message) => {
    const location = JSON.parse(message.body);
    updateAgentMarker(location.agentId, location.latitude, location.longitude);
  });
});
```

---

## Performance Considerations

### Location Update Frequency
- **Active delivery**: Every 10-15 seconds
- **Available (no delivery)**: Every 30-60 seconds
- **Offline**: No updates

### Data Retention
- Keep location data for 30 days
- Run cleanup job daily: `locationService.cleanupOldLocations(30)`

### Database Indexes
```sql
CREATE INDEX idx_agent_location_agent_timestamp 
  ON agent_locations(agent_id, timestamp DESC);

CREATE INDEX idx_agent_location_delivery_timestamp 
  ON agent_locations(delivery_id, timestamp DESC);

CREATE INDEX idx_agent_location_active 
  ON agent_locations(is_active, agent_id);
```

---

## Next Steps (Phase 3)

1. Smart agent assignment based on proximity
2. Performance metrics and analytics
3. Agent ratings and reviews
4. Photo proof of delivery
5. Issue reporting system

---

## Database Schema

```sql
CREATE TABLE agent_locations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  agent_id BIGINT NOT NULL,
  delivery_id BIGINT,
  latitude DOUBLE NOT NULL,
  longitude DOUBLE NOT NULL,
  speed DOUBLE,
  heading DOUBLE,
  accuracy DOUBLE,
  timestamp TIMESTAMP NOT NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  INDEX idx_agent_timestamp (agent_id, timestamp DESC),
  INDEX idx_delivery_timestamp (delivery_id, timestamp DESC)
);
```
