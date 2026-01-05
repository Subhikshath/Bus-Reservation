# Complete Postman Testing Guide for SeatController

## Base URL
```
http://localhost:8081/api/seats
```

---

## 📋 Prerequisites

Before testing seat APIs, you need to have:

1. **A User** (for userId)
2. **A Bus** (created via Bus API)
3. **A Trip** (created via Trip API - this automatically creates TripSeats)

### Step 1: Create a User (if not exists)

**POST** `http://localhost:8081/api/auth/register`

**Request Body:**
```json
{
  "email": "testuser@gmail.com",
  "password": "password123",
  "name": "Test User",
  "phone": "1234567890",
  "age": 25,
  "gender": "M",
  "role": "USER"
}
```

**Save the `userId` from response** (e.g., `1`)

---

### Step 2: Create a Bus (if not exists)

**POST** `http://localhost:8081/api/admin/buses/add` (requires admin auth)

**Request Body:**
```json
{
  "busNo": "BUS001",
  "busName": "Express Bus",
  "busType": "AC",
  "seatType": "SEATER",
  "layout": "2+2",
  "totalSeats": 40
}
```

**Save the `busId` from response**

---

### Step 3: Create a Trip (if not exists)

**POST** `http://localhost:8081/api/admin/trips/add` (requires admin auth)

**Request Body:**
```json
{
  "busNo": "BUS001",
  "busName": "Express Bus",
  "source": "Mumbai",
  "destination": "Pune",
  "travelDate": "2025-02-15",
  "departureTime": "08:00:00",
  "arrivalTime": "12:00:00",
  "price": 500.0,
  "tripType": "ONE_TIME"
}
```

**Save the `tripId` from response** (e.g., `1`)

**Note:** Creating a trip automatically creates TripSeats for all bus seats.

---

## 🧪 Testing All Endpoints

### **CATEGORY 1: BASIC FETCH ENDPOINTS**

---

#### 1. Get All Seats
**GET** `http://localhost:8081/api/seats`

**Description:** Get all seats across all trips

**Request:** No body, no parameters

**Expected Response (200 OK):**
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

#### 2. Get Seats by Trip
**GET** `http://localhost:8081/api/seats/trip/{tripId}`

**Example:** `GET http://localhost:8081/api/seats/trip/1`

**Description:** Get all seats for a specific trip (returns DTOs)

**Expected Response (200 OK):**
```json
[
  {
    "seatId": 1,
    "seatNumber": "1A",
    "seatType": "SEATER",
    "seatPosition": "A",
    "seatRow": "1",
    "seatLevel": "LOWER",
    "seatBatch": "BATCH-1",
    "status": "AVAILABLE",
    "passengerGender": null,
    "tripId": 1,
    "source": "Mumbai",
    "destination": "Pune",
    "travelDate": "2025-02-15",
    "busId": 1,
    "busName": "Express Bus",
    "busType": "AC",
    "holdExpiry": null
  }
]
```

---

#### 3. Get Available Seats
**GET** `http://localhost:8081/api/seats/available/{tripId}`

**Example:** `GET http://localhost:8081/api/seats/available/1`

**Description:** Get only available seats for a trip

**Expected Response (200 OK):**
```json
[
  {
    "seatId": 1,
    "seatNumber": "1A",
    "status": "AVAILABLE",
    ...
  }
]
```

---

#### 4. Get Booked Seats
**GET** `http://localhost:8081/api/seats/booked/{tripId}`

**Example:** `GET http://localhost:8081/api/seats/booked/1`

**Description:** Get only booked seats for a trip

**Expected Response (200 OK):**
```json
[
  {
    "seatId": 5,
    "seatNumber": "2A",
    "status": "BOOKED",
    ...
  }
]
```

---

#### 5. Get Seat Availability Summary
**GET** `http://localhost:8081/api/seats/summary/{tripId}`

**Example:** `GET http://localhost:8081/api/seats/summary/1`

**Expected Response (200 OK):**
```json
{
  "tripId": 1,
  "totalSeats": 40,
  "available": 35,
  "held": 3,
  "booked": 2,
  "success": true
}
```

---

### **CATEGORY 2: HOLD OPERATIONS**

---

#### 6. Hold Single Seat
**POST** `http://localhost:8081/api/seats/hold`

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
- `seatNumber` (String) - Required (e.g., "1A", "2B")
- `userId` (Long) - Required
- `gender` (String) - Optional. "M" = 2 min hold, "F" = 10 min hold, defaults to "N"

**Expected Response (200 OK):**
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
    "from": "Mumbai",
    "to": "Pune"
  },
  "busDetails": {
    "busId": 1,
    "busName": "Express Bus"
  },
  "nearbySeatsBlocked": ["1B", "1C"]
}
```

**Error Response (if seat already booked):**
```json
{
  "success": false,
  "message": "Seat already booked"
}
```

---

#### 7. Hold Multiple Seats
**POST** `http://localhost:8081/api/seats/hold-multiple`

**Request Body:**
```json
{
  "tripId": 1,
  "seatNumbers": ["1A", "1B", "1C"],
  "userId": 1,
  "gender": "M"
}
```

**Expected Response (200 OK):**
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

#### 8. Hold Seat Group
**POST** `http://localhost:8081/api/seats/hold-group`

**Request Body:**
```json
{
  "tripId": 1,
  "groupName": "G1",
  "userId": 1,
  "minutes": 5
}
```

**Note:** First use `/group-search` to find available groups, then use the group name (e.g., "G1", "G2")

**Expected Response (200 OK):**
```json
{
  "success": true,
  "groupName": "G1",
  "seatsHeld": [...],
  "suggestedGroup": ["1A", "1B"]
}
```

---

### **CATEGORY 3: BOOKING OPERATIONS**

---

#### 9. Book Single Seat
**POST** `http://localhost:8081/api/seats/book`

**Important:** Seat must be held first! Hold expires in 2-10 minutes.

**Request Body:**
```json
{
  "tripId": 1,
  "seatNumber": "1A",
  "userId": 1,
  "gender": "M"
}
```

**Expected Response (200 OK):**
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

**Error Response (if not held):**
```json
{
  "success": false,
  "message": "You must hold the seat before booking"
}
```

**Error Response (if hold expired):**
```json
{
  "success": false,
  "message": "Hold expired"
}
```

---

#### 10. Book Multiple Seats
**POST** `http://localhost:8081/api/seats/book-multiple`

**Request Body:**
```json
{
  "tripId": 1,
  "seatNumbers": ["1A", "1B"],
  "userId": 1
}
```

**Expected Response (200 OK):**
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
    "from": "Mumbai",
    "to": "Pune",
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

#### 11. Book Seat Group
**POST** `http://localhost:8081/api/seats/book-group`

**Request Body:**
```json
{
  "tripId": 1,
  "groupName": "G1",
  "userId": 1
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "bookingCode": "DEF456GH",
  "bookedSeats": [...],
  "tripDetails": {...}
}
```

---

### **CATEGORY 4: CANCEL & RELEASE**

---

#### 12. Cancel Seats by Booking Code
**DELETE** `http://localhost:8081/api/seats/cancel`

**Request Body:**
```json
{
  "bookingCode": "ABC123XY",
  "seatNumbers": ["1A"]
}
```

**Note:** `seatNumbers` is optional. If omitted, cancels all seats for that booking code.

**Expected Response (200 OK):**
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

**Error Response:**
```json
{
  "success": false,
  "message": "Invalid booking code: ABC123XY"
}
```

---

#### 13. Admin Release Seat (Force Release)
**DELETE** `http://localhost:8081/api/seats/admin/release`

**Request Body:**
```json
{
  "seatId": 1
}
```

**Note:** This is an admin endpoint to force release a held seat.

**Expected Response (200 OK):**
```json
{
  "seatNumber": "1A",
  "status": "AVAILABLE"
}
```

---

### **CATEGORY 5: UTILITY & SUGGESTION ENDPOINTS**

---

#### 14. Check Seat Availability
**GET** `http://localhost:8081/api/seats/check-availability?tripId=1&seatNumber=1A`

**Query Parameters:**
- `tripId` (Long) - Required
- `seatNumber` (String) - Required

**Expected Response (200 OK):**
```json
{
  "tripId": 1,
  "seatNumber": "1A",
  "available": true,
  "success": true
}
```

---

#### 15. Get Nearby Seats Gender
**GET** `http://localhost:8081/api/seats/nearby-gender?tripId=1&seatNumber=1A`

**Query Parameters:**
- `tripId` (Long) - Required
- `seatNumber` (String) - Required

**Expected Response (200 OK):**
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

#### 16. Suggest Best Available Seats
**GET** `http://localhost:8081/api/seats/suggest-best?tripId=1&count=3`

**Query Parameters:**
- `tripId` (Long) - Required
- `count` (Integer) - Required (number of suggestions)

**Expected Response (200 OK):**
```json
{
  "suggestedSeats": ["1A", "1B", "1C"]
}
```

---

#### 17. Suggest Seats Based on History
**GET** `http://localhost:8081/api/seats/suggest-history?userId=1&count=3`

**Query Parameters:**
- `userId` (Long) - Required
- `count` (Integer) - Required

**Expected Response (200 OK):**
```json
{
  "suggestedSeats": ["5A", "5B", "5C"]
}
```

---

#### 18. Get Group Seats
**GET** `http://localhost:8081/api/seats/group-search?tripId=1&passengerCount=3`

**Query Parameters:**
- `tripId` (Long) - Required
- `passengerCount` (Integer) - Required (number of consecutive seats needed)

**Expected Response (200 OK):**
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

**Error Response:**
```json
{
  "success": false,
  "message": "No consecutive group seats available"
}
```

---

#### 19. Change Group Seats
**POST** `http://localhost:8081/api/seats/change-group`

**Request Body:**
```json
{
  "bookingCode": "ABC123XY",
  "newGroupId": "G2"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "bookingCode": "NEW456YZ",
  "bookedSeats": [...]
}
```

---

#### 20. Suggest Best Group
**GET** `http://localhost:8081/api/seats/suggest-best-group?tripId=1&passengerCount=3`

**Query Parameters:**
- `tripId` (Long) - Required
- `passengerCount` (Integer) - Required

**Expected Response (200 OK):**
```json
{
  "success": true,
  "bestGroup": ["1A", "1B", "1C"]
}
```

---

## 🎯 Complete Testing Flow

### **Scenario 1: Complete Booking Flow**

1. **Get Available Seats**
   ```
   GET /api/seats/available/1
   ```
   Note down a seat number (e.g., "1A")

2. **Check Availability**
   ```
   GET /api/seats/check-availability?tripId=1&seatNumber=1A
   ```
   Should return `"available": true`

3. **Hold Seat**
   ```
   POST /api/seats/hold
   Body: {"tripId": 1, "seatNumber": "1A", "userId": 1, "gender": "M"}
   ```
   Save the `holdExpiry` time

4. **Book Seat** (within hold expiry time)
   ```
   POST /api/seats/book
   Body: {"tripId": 1, "seatNumber": "1A", "userId": 1, "gender": "M"}
   ```
   Save the `bookingCode` (e.g., "ABC123XY")

5. **Verify Booking**
   ```
   GET /api/seats/booked/1
   ```
   Should show seat "1A" as BOOKED

6. **Cancel Booking** (optional)
   ```
   DELETE /api/seats/cancel
   Body: {"bookingCode": "ABC123XY", "seatNumbers": ["1A"]}
   ```

7. **Verify Cancellation**
   ```
   GET /api/seats/available/1
   ```
   Should show seat "1A" as AVAILABLE again

---

### **Scenario 2: Group Booking Flow**

1. **Find Group Seats**
   ```
   GET /api/seats/group-search?tripId=1&passengerCount=3
   ```
   Note the group name (e.g., "G1")

2. **Hold Group**
   ```
   POST /api/seats/hold-group
   Body: {"tripId": 1, "groupName": "G1", "userId": 1, "minutes": 5}
   ```

3. **Book Group**
   ```
   POST /api/seats/book-group
   Body: {"tripId": 1, "groupName": "G1", "userId": 1}
   ```

4. **Verify**
   ```
   GET /api/seats/booked/1
   ```
   Should show all seats in group as BOOKED

---

### **Scenario 3: Multiple Seat Booking**

1. **Hold Multiple Seats**
   ```
   POST /api/seats/hold-multiple
   Body: {"tripId": 1, "seatNumbers": ["1A", "1B", "1C"], "userId": 1, "gender": "M"}
   ```

2. **Book Multiple Seats**
   ```
   POST /api/seats/book-multiple
   Body: {"tripId": 1, "seatNumbers": ["1A", "1B", "1C"], "userId": 1}
   ```

3. **Check Summary**
   ```
   GET /api/seats/summary/1
   ```
   Should show updated counts

---

## 📝 Postman Collection Setup

### Step 1: Create Environment Variables

In Postman, create an environment with:
- `baseUrl` = `http://localhost:8081`
- `tripId` = `1` (update after creating trip)
- `userId` = `1` (update after creating user)
- `seatNumber` = `1A`
- `bookingCode` = (will be set after booking)

### Step 2: Create Collection

1. Create new collection: "Bus Reservation - Seat APIs"
2. Add all 20 endpoints above
3. Use environment variables in URLs:
   - `{{baseUrl}}/api/seats/trip/{{tripId}}`
   - `{{baseUrl}}/api/seats/hold` (with body using `{{userId}}`)

### Step 3: Organize by Folders

- **Basic Fetch** (5 endpoints)
- **Hold Operations** (3 endpoints)
- **Booking Operations** (3 endpoints)
- **Cancel & Release** (2 endpoints)
- **Utility & Suggestions** (7 endpoints)

---

## ⚠️ Common Issues & Solutions

### Issue 1: "Seat not found"
**Solution:** Make sure trip exists and has seats. Create trip first.

### Issue 2: "You must hold the seat before booking"
**Solution:** Hold the seat first, then book within expiry time.

### Issue 3: "Hold expired"
**Solution:** Hold duration is 2 min (M) or 10 min (F). Book quickly or hold again.

### Issue 4: "Seat already booked"
**Solution:** Check available seats first, then hold an available seat.

### Issue 5: "Invalid tripId"
**Solution:** Verify trip exists. Use `GET /api/trips` to list all trips.

---

## ✅ Testing Checklist

- [ ] Get all seats
- [ ] Get seats by trip
- [ ] Get available seats
- [ ] Get booked seats
- [ ] Get summary
- [ ] Hold single seat
- [ ] Hold multiple seats
- [ ] Hold group
- [ ] Book single seat (after hold)
- [ ] Book multiple seats (after hold)
- [ ] Book group (after hold)
- [ ] Cancel booking
- [ ] Admin release
- [ ] Check availability
- [ ] Get nearby gender
- [ ] Suggest best seats
- [ ] Suggest by history
- [ ] Group search
- [ ] Change group
- [ ] Suggest best group

---

## 🎉 Success Criteria

All endpoints should:
- ✅ Return proper HTTP status codes (200, 400, 500)
- ✅ Return JSON responses (no proxy errors)
- ✅ Handle errors gracefully
- ✅ Validate inputs
- ✅ Work in Postman without issues

**Happy Testing!** 🚀





