# Postman Quick Reference - Seat APIs

## 🚀 Quick Start

**Base URL:** `http://localhost:8081/api/seats`

**Prerequisites:**
1. User ID (create via `/api/auth/register`)
2. Trip ID (create via `/api/admin/trips/add`)
3. Seat numbers (auto-created when trip is created)

---

## 📋 All Endpoints at a Glance

### **GET Endpoints (No Body Required)**

| # | Endpoint | Description |
|---|----------|-------------|
| 1 | `GET /api/seats` | Get all seats |
| 2 | `GET /api/seats/trip/{tripId}` | Get seats by trip |
| 3 | `GET /api/seats/available/{tripId}` | Get available seats |
| 4 | `GET /api/seats/booked/{tripId}` | Get booked seats |
| 5 | `GET /api/seats/summary/{tripId}` | Get summary |
| 6 | `GET /api/seats/check-availability?tripId=1&seatNumber=1A` | Check availability |
| 7 | `GET /api/seats/nearby-gender?tripId=1&seatNumber=1A` | Nearby gender |
| 8 | `GET /api/seats/suggest-best?tripId=1&count=3` | Suggest best |
| 9 | `GET /api/seats/suggest-history?userId=1&count=3` | Suggest by history |
| 10 | `GET /api/seats/group-search?tripId=1&passengerCount=3` | Find groups |
| 11 | `GET /api/seats/suggest-best-group?tripId=1&passengerCount=3` | Best group |

---

### **POST Endpoints (Require Body)**

| # | Endpoint | Body Example |
|---|----------|--------------|
| 12 | `POST /api/seats/hold` | `{"tripId":1,"seatNumber":"1A","userId":1,"gender":"M"}` |
| 13 | `POST /api/seats/hold-multiple` | `{"tripId":1,"seatNumbers":["1A","1B"],"userId":1,"gender":"M"}` |
| 14 | `POST /api/seats/hold-group` | `{"tripId":1,"groupName":"G1","userId":1,"minutes":5}` |
| 15 | `POST /api/seats/book` | `{"tripId":1,"seatNumber":"1A","userId":1,"gender":"M"}` |
| 16 | `POST /api/seats/book-multiple` | `{"tripId":1,"seatNumbers":["1A","1B"],"userId":1}` |
| 17 | `POST /api/seats/book-group` | `{"tripId":1,"groupName":"G1","userId":1}` |
| 18 | `POST /api/seats/change-group` | `{"bookingCode":"ABC123","newGroupId":"G2"}` |

---

### **DELETE Endpoints (Require Body)**

| # | Endpoint | Body Example |
|---|----------|--------------|
| 19 | `DELETE /api/seats/cancel` | `{"bookingCode":"ABC123","seatNumbers":["1A"]}` |
| 20 | `DELETE /api/seats/admin/release` | `{"seatId":1}` |

---

## 🎯 Common Testing Flows

### **Flow 1: Book Single Seat**
```
1. GET /api/seats/available/1
2. POST /api/seats/hold (with seatNumber from step 1)
3. POST /api/seats/book (same seatNumber, within expiry)
4. GET /api/seats/booked/1 (verify)
```

### **Flow 2: Book Multiple Seats**
```
1. GET /api/seats/available/1
2. POST /api/seats/hold-multiple (with multiple seatNumbers)
3. POST /api/seats/book-multiple (same seatNumbers)
4. GET /api/seats/summary/1 (check counts)
```

### **Flow 3: Group Booking**
```
1. GET /api/seats/group-search?tripId=1&passengerCount=3
2. POST /api/seats/hold-group (use groupName from step 1)
3. POST /api/seats/book-group (same groupName)
4. GET /api/seats/booked/1 (verify)
```

### **Flow 4: Cancel & Rebook**
```
1. DELETE /api/seats/cancel (with bookingCode)
2. GET /api/seats/available/1 (verify seat is available)
3. POST /api/seats/hold (hold again)
4. POST /api/seats/book (book again)
```

---

## 📝 Sample Request Bodies

### Hold Seat
```json
{
  "tripId": 1,
  "seatNumber": "1A",
  "userId": 1,
  "gender": "M"
}
```

### Hold Multiple
```json
{
  "tripId": 1,
  "seatNumbers": ["1A", "1B", "1C"],
  "userId": 1,
  "gender": "M"
}
```

### Book Seat
```json
{
  "tripId": 1,
  "seatNumber": "1A",
  "userId": 1,
  "gender": "M"
}
```

### Cancel Booking
```json
{
  "bookingCode": "ABC123XY",
  "seatNumbers": ["1A"]
}
```

---

## ⚡ Quick Tips

1. **Always hold before booking** - Booking without hold will fail
2. **Hold expires quickly** - 2 min (M) or 10 min (F)
3. **Check availability first** - Use `/check-availability` before holding
4. **Save booking codes** - You'll need them for cancellation
5. **Use summary endpoint** - Quick way to see seat status counts

---

## 🔍 Troubleshooting

| Error | Solution |
|-------|----------|
| "Seat not found" | Create trip first (creates seats automatically) |
| "You must hold before booking" | Call `/hold` endpoint first |
| "Hold expired" | Hold again and book quickly |
| "Seat already booked" | Check available seats first |
| "Invalid tripId" | Verify trip exists |

---

## 📊 Expected Response Times

- GET endpoints: < 200ms
- POST (hold): < 300ms
- POST (book): < 500ms
- DELETE (cancel): < 400ms

---

**For detailed examples, see `POSTMAN_TESTING_GUIDE.md`**





