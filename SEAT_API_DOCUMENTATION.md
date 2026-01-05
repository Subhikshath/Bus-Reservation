# Seat API Documentation - Postman Testing Guide

## Base URL
```
http://localhost:8081/api/seats
```

---

## 1. Get All Seats
**GET** `/api/seats`

**Description:** Retrieve all seats across all trips

**Request:** No parameters required

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "seatNumber": "1A",
    "seatPosition": "WINDOW",
    "seatType": "SEATER",
    "status": "AVAILABLE",
    "trip": {...},
    "bus": {...}
  }
]
```

---

## 2. Get Seats by Trip
**GET** `/api/seats/trip/{tripId}`

**Description:** Get all seats for a specific trip

**Path Parameters:**
- `tripId` (Long) - Required

**Example:** `GET /api/seats/trip/1`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "seatNumber": "1A",
    "status": "AVAILABLE",
    ...
  }
]
```

**Error (400 Bad Request):**
```json
{
  "success": false,
  "message": "Invalid tripId"
}
```

---

## 3. Get Available Seats
**GET** `/api/seats/available/{tripId}`

**Description:** Get all available seats for a trip

**Path Parameters:**
- `tripId` (Long) - Required

**Example:** `GET /api/seats/available/1`

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "seatNumber": "1A",
    "status": "AVAILABLE",
    ...
  }
]
```

---

## 4. Get Booked Seats
**GET** `/api/seats/booked/{tripId}`

**Description:** Get all booked seats for a trip

**Path Parameters:**
- `tripId` (Long) - Required

**Example:** `GET /api/seats/booked/1`

**Response (200 OK):**
```json
[
  {
    "id": 2,
    "seatNumber": "2B",
    "status": "BOOKED",
    ...
  }
]
```

---

## 5. Hold Seat
**POST** `/api/seats/hold`

**Description:** Hold a single seat for a user (with gender-based blocking for females)

**Request Body:**
```json
{
  "tripId": 1,
  "seatNumber": "1A",
  "userId": 1,
  "gender": "M"
}
```

**Fields:**
- `tripId` (Long) - Required
- `seatNumber` (String) - Required
- `userId` (Long) - Required
- `gender` (String) - Optional, defaults to "N". Use "F" for female (10 min hold), "M" for male (2 min hold)

**Response (200 OK):**
```json
{
  "success": true,
  "seatDetails": {
    "seatId": 1,
    "seatNumber": "1A",
    "status": "HELD",
    "holdExpiry": "2025-01-15T10:12:00"
  },
  "tripDetails": {
    "tripId": 1,
    "from": "City A",
    "to": "City B"
  },
  "busDetails": {
    "busId": 1,
    "busName": "Express Bus"
  },
  "nearbySeatsBlocked": ["1B", "1C"]
}
```

**Error (400 Bad Request):**
```json
{
  "success": false,
  "message": "Missing required fields: tripId, seatNumber, userId"
}
```

**Error (200 OK - Business Logic):**
```json
{
  "success": false,
  "message": "Seat already booked"
}
```

---

## 6. Hold Multiple Seats
**POST** `/api/seats/hold-multiple`

**Description:** Hold multiple seats at once

**Request Body:**
```json
{
  "tripId": 1,
  "seatNumbers": ["1A", "1B", "1C"],
  "userId": 1,
  "gender": "M"
}
```

**Fields:**
- `tripId` (Long) - Required
- `seatNumbers` (List<String>) - Required
- `userId` (Long) - Required
- `gender` (String) - Optional

**Response (200 OK):**
```json
{
  "success": true,
  "heldSeats": [
    {
      "success": true,
      "seatDetails": {...}
    }
  ],
  "blockedNearbySeats": ["1D"]
}
```

---

## 7. Hold Seat Group
**POST** `/api/seats/hold-group`

**Description:** Hold a group of consecutive seats

**Request Body:**
```json
{
  "tripId": 1,
  "groupName": "G1",
  "userId": 1,
  "minutes": 5
}
```

**Fields:**
- `tripId` (Long) - Required
- `groupName` (String) - Required (e.g., "G1", "G2")
- `userId` (Long) - Required
- `minutes` (Integer) - Optional, defaults to 5

**Response (200 OK):**
```json
{
  "success": true,
  "groupName": "G1",
  "seatsHeld": [...],
  "suggestedGroup": ["1A", "1B"]
}
```

---

## 8. Book Seat
**POST** `/api/seats/book`

**Description:** Book a previously held seat

**Request Body:**
```json
{
  "tripId": 1,
  "seatNumber": "1A",
  "userId": 1,
  "gender": "M"
}
```

**Fields:**
- `tripId` (Long) - Required
- `seatNumber` (String) - Required
- `userId` (Long) - Required
- `gender` (String) - Optional

**Response (200 OK):**
```json
{
  "success": true,
  "seatNumber": "1A",
  "status": "BOOKED",
  "bookingCode": "ABC123XY",
  "bookingDate": "2025-01-15",
  "bookingTime": "10:15:00"
}
```

**Error (400 Bad Request):**
```json
{
  "success": false,
  "message": "You must hold the seat before booking"
}
```

**Error (400 Bad Request):**
```json
{
  "success": false,
  "message": "Hold expired"
}
```

---

## 9. Book Multiple Seats
**POST** `/api/seats/book-multiple`

**Description:** Book multiple previously held seats

**Request Body:**
```json
{
  "tripId": 1,
  "seatNumbers": ["1A", "1B"],
  "userId": 1
}
```

**Fields:**
- `tripId` (Long) - Required
- `seatNumbers` (List<String>) - Required
- `userId` (Long) - Required

**Response (200 OK):**
```json
{
  "success": true,
  "bookingCode": "XYZ789AB",
  "bookedSeats": [
    {
      "seatNumber": "1A",
      "status": "BOOKED",
      "dynamicPrice": 500.0,
      "bookingCode": "XYZ789AB",
      "bookingDate": "2025-01-15",
      "bookingTime": "10:20:00",
      "success": true
    }
  ],
  "tripDetails": {
    "tripId": 1,
    "from": "City A",
    "to": "City B",
    "availableSeats": 38,
    "remainingSeats": 38
  },
  "busDetails": {
    "busId": 1,
    "busName": "Express Bus",
    "busType": "AC",
    "totalSeats": 40
  }
}
```

---

## 10. Book Seat Group
**POST** `/api/seats/book-group`

**Description:** Book a group of consecutive seats

**Request Body:**
```json
{
  "tripId": 1,
  "groupName": "G1",
  "userId": 1
}
```

**Fields:**
- `tripId` (Long) - Required
- `groupName` (String) - Required
- `userId` (Long) - Required

**Response (200 OK):**
```json
{
  "success": true,
  "bookingCode": "DEF456GH",
  "bookedSeats": [...],
  "tripDetails": {...}
}
```

---

## 11. Cancel Seats
**DELETE** `/api/seats/cancel`

**Description:** Cancel booked seats by booking code

**Request Body:**
```json
{
  "bookingCode": "ABC123XY",
  "seatNumbers": ["1A"]
}
```

**Fields:**
- `bookingCode` (String) - Required
- `seatNumbers` (List<String>) - Optional (if not provided, cancels all seats for that booking code)

**Response (200 OK):**
```json
{
  "cancelledSeats": [
    {
      "seatNumber": "1A",
      "status": "CANCELLED",
      "success": true
    }
  ]
}
```

**Error (200 OK - Business Logic):**
```json
{
  "success": false,
  "message": "Invalid booking code: ABC123XY"
}
```

---

## 12. Admin Release Seat
**DELETE** `/api/seats/admin/release`

**Description:** Admin endpoint to release a held seat (force release)

**Request Body:**
```json
{
  "seatId": 1
}
```

**Fields:**
- `seatId` (Long) - Required

**Response (200 OK):**
```json
{
  "seatNumber": "1A",
  "status": "AVAILABLE"
}
```

---

## 13. Check Seat Availability
**GET** `/api/seats/check-availability?tripId=1&seatNumber=1A`

**Description:** Check if a specific seat is available

**Query Parameters:**
- `tripId` (Long) - Required
- `seatNumber` (String) - Required

**Example:** `GET /api/seats/check-availability?tripId=1&seatNumber=1A`

**Response (200 OK):**
```json
{
  "tripId": 1,
  "seatNumber": "1A",
  "available": true,
  "success": true
}
```

---

## 14. Get Nearby Seats Gender
**GET** `/api/seats/nearby-gender?tripId=1&seatNumber=1A`

**Description:** Get gender information of nearby seats

**Query Parameters:**
- `tripId` (Long) - Required
- `seatNumber` (String) - Required

**Response (200 OK):**
```json
[
  {
    "seatNumber": "1B",
    "gender": "M"
  },
  {
    "seatNumber": "1C",
    "gender": "F"
  }
]
```

---

## 15. Suggest Best Available Seats
**GET** `/api/seats/suggest-best?tripId=1&count=3`

**Description:** Get best available seat suggestions

**Query Parameters:**
- `tripId` (Long) - Required
- `count` (Integer) - Required

**Response (200 OK):**
```json
{
  "suggestedSeats": ["1A", "1B", "1C"]
}
```

---

## 16. Suggest Seats Based on History
**GET** `/api/seats/suggest-history?userId=1&count=3`

**Description:** Get seat suggestions based on user's booking history

**Query Parameters:**
- `userId` (Long) - Required
- `count` (Integer) - Required

**Response (200 OK):**
```json
{
  "suggestedSeats": ["5A", "5B", "5C"]
}
```

---

## 17. Get Group Seats
**GET** `/api/seats/group-search?tripId=1&passengerCount=3`

**Description:** Find available consecutive seat groups

**Query Parameters:**
- `tripId` (Long) - Required
- `passengerCount` (Integer) - Required

**Response (200 OK):**
```json
{
  "success": true,
  "requestedCount": 3,
  "totalGroupsFound": 2,
  "groups": {
    "G1": ["1A", "1B", "1C"],
    "G2": ["2A", "2B", "2C"]
  },
  "bestGroup": ["1A", "1B", "1C"]
}
```

**Error (200 OK):**
```json
{
  "success": false,
  "message": "No consecutive group seats available"
}
```

---

## 18. Change Group Seats
**POST** `/api/seats/change-group`

**Description:** Change booked seats to a different group

**Request Body:**
```json
{
  "bookingCode": "ABC123XY",
  "newGroupId": "G2"
}
```

**Fields:**
- `bookingCode` (String) - Required
- `newGroupId` (String) - Required

**Response (200 OK):**
```json
{
  "success": true,
  "bookingCode": "NEW456YZ",
  "bookedSeats": [...]
}
```

---

## 19. Suggest Best Group
**GET** `/api/seats/suggest-best-group?tripId=1&passengerCount=3`

**Description:** Get best available group suggestion

**Query Parameters:**
- `tripId` (Long) - Required
- `passengerCount` (Integer) - Required

**Response (200 OK):**
```json
{
  "success": true,
  "bestGroup": ["1A", "1B", "1C"]
}
```

---

## 20. Get Seat Availability Summary
**GET** `/api/seats/summary/{tripId}`

**Description:** Get summary of seat availability for a trip

**Path Parameters:**
- `tripId` (Long) - Required

**Example:** `GET /api/seats/summary/1`

**Response (200 OK):**
```json
{
  "tripId": 1,
  "totalSeats": 40,
  "available": 30,
  "held": 5,
  "booked": 5,
  "success": true
}
```

---

## Common Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Missing required fields: tripId, seatNumber, userId"
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "message": "Error [operation]: [error details]"
}
```

---

## Testing Flow Example

### Complete Booking Flow:

1. **Check Availability:**
   ```
   GET /api/seats/check-availability?tripId=1&seatNumber=1A
   ```

2. **Hold Seat:**
   ```
   POST /api/seats/hold
   Body: {"tripId": 1, "seatNumber": "1A", "userId": 1, "gender": "M"}
   ```

3. **Book Seat (within hold expiry time):**
   ```
   POST /api/seats/book
   Body: {"tripId": 1, "seatNumber": "1A", "userId": 1, "gender": "M"}
   ```

4. **Verify Booking:**
   ```
   GET /api/seats/booked/1
   ```

5. **Cancel if needed:**
   ```
   DELETE /api/seats/cancel
   Body: {"bookingCode": "ABC123XY", "seatNumbers": ["1A"]}
   ```

---

## Important Notes

1. **Hold Duration:**
   - Female passengers: 10 minutes
   - Male passengers: 2 minutes
   - Default: 2 minutes

2. **Gender-Based Blocking:**
   - When a female holds a seat, adjacent seats are automatically blocked
   - This prevents male passengers from booking nearby seats

3. **Status Transitions:**
   - `AVAILABLE` → `HELD` (on hold)
   - `HELD` → `BOOKED` (on booking)
   - `HELD` → `AVAILABLE` (on expiry/cancel)
   - `BOOKED` → `AVAILABLE` (on cancel)

4. **Concurrency:**
   - Pessimistic locking is used for hold and book operations
   - Prevents double booking

5. **Validation:**
   - All endpoints validate required fields
   - Proper error messages are returned

---

## Postman Collection Setup

1. Create a new collection named "Bus Reservation - Seat APIs"
2. Set base URL variable: `baseUrl = http://localhost:8081`
3. Add all endpoints above
4. Use environment variables for:
   - `tripId`
   - `userId`
   - `seatNumber`
   - `bookingCode`

