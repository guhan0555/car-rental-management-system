# Sample requests

## 1. Login as admin
POST /api/auth/login
```json
{ "email": "admin@carrental.com", "password": "Admin@123" }
```
Copy the `token` from the response and send it as `Authorization: Bearer <token>`.

## 2. Add a car (ADMIN)
POST /api/cars
```json
{
  "brand": "Toyota",
  "model": "Innova",
  "registrationNumber": "TN66AB1234",
  "category": "SUV",
  "pricePerDay": 2000,
  "odometerKm": 12000,
  "lastServiceKm": 10000
}
```

## 3. Register a customer, then login as the customer
POST /api/auth/register
```json
{ "name": "Guest User", "email": "guest@example.com", "password": "guest123" }
```

## 4. Search availability
GET /api/cars/available?start=2027-03-10&end=2027-03-14&category=SUV

## 5. Book a car
POST /api/bookings
```json
{ "carId": 1, "startDate": "2027-03-10", "endDate": "2027-03-14" }
```
Repeat with overlapping dates (for example 2027-03-12 to 2027-03-16) and you get **409 Conflict**.

## 6. Return the car (ADMIN or STAFF)
PUT /api/bookings/1/return
```json
{ "actualReturnDate": "2027-03-16", "odometerKm": 15500 }
```
Expected: 2 late days, penalty = 2000 x 1.5 x 2 = 6000.00, and the car becomes UNDER_MAINTENANCE
(15500 - 10000 >= 5000).

## 7. Mark service done (ADMIN)
PUT /api/cars/1/service-done
