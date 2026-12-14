# StayEase User Guide

## Start
1. Install JDK 21, Maven and MySQL 8.
2. Start MySQL.
3. Create `stayease_db` or run `database/schema.sql`.
4. Configure database environment variables if your local credentials differ.
5. Open a terminal in the project root and run `mvn clean javafx:run`.

## Demo login
`admin@stayease.local` / `Admin@123`

## Suggested demo sequence
1. Rooms: review seeded rooms; add a room.
2. Guests: add a test guest.
3. Reservations: select the guest, room and dates; note the booking reference.
4. Check-in / Check-out: select the reservation and advance its status when eligible.
5. Billing: record a payment for a booking and generate its invoice summary.
6. Staff: create a receptionist account and test its restricted navigation.
7. Reports: review operational counts and monthly payment totals.

Use fictitious data only. The demo account and sample settings must be changed before any real deployment.
