# StayEase – Complete Hotel Management System

A Java 21 desktop hotel-management application built with JavaFX, MySQL, JDBC, Maven and BCrypt.

## Modules included
- Authentication: admin/receptionist login, hashed passwords, role-aware navigation.
- Dashboard: live room, availability, booking, guest and revenue metrics.
- Rooms: add, edit, delete, list room inventory and room status.
- Guests: add, edit, delete and list guest profiles.
- Reservations: create reservations, view bookings and cancel confirmed reservations. Date overlap is checked transactionally.
- Check-in/check-out: move eligible confirmed bookings to checked-in and checked-in bookings to checked-out.
- Billing/payments: record payments and generate/update invoice summaries with room-night subtotal and 5% sample tax.
- Staff: create admin/receptionist accounts, department/designation records and activate/deactivate accounts.
- Reports: booking counts, checked-in/completed stays and monthly payment totals.

## Requirements
JDK 21, Maven 3.9+, MySQL 8+.

## Setup
1. Start MySQL Server.
2. Create database using `database/schema.sql` or run `CREATE DATABASE stayease_db;`.
3. Configure environment variables if needed:
   - `STAYEASE_DB_URL` (default `jdbc:mysql://localhost:3306/stayease_db?serverTimezone=UTC`)
   - `STAYEASE_DB_USER` (default `root`)
   - `STAYEASE_DB_PASSWORD` (default empty)
4. Run from this project folder:
   ```bash
   mvn clean javafx:run
   ```
5. Sign in using the demo account below.

## Demo login
- Email: `admin@stayease.local`
- Password: `Admin@123`

Change/remove the demo account and configure a least-privilege MySQL user before using non-demo data. Never commit real guest or payment information.

## Architecture
The JavaFX presentation layer is in `MainApp.java`; JDBC data access and database initialization are encapsulated in the `Db` helper in this educational release. The code uses prepared statements for user-entered values and a transaction/row lock for booking creation.

## OOP examples
- Abstract `User` with `Admin` and `Receptionist` subclasses.
- Abstract `Room` with `StandardRoom`, `DeluxeRoom` and `SuiteRoom`.
- `Guest`, `Booking`, `Invoice`, `Payable` domain types.
- Encapsulation, inheritance, abstraction, polymorphism, composition and interfaces are represented in the model layer.

## Notes and limitations
This is a semester-level educational prototype, not production hotel software. Payment capture is simulated (no payment gateway); tax is a configurable sample 5%; invoice display is a dialog rather than a PDF printout. The app has not undergone a security audit or production concurrency/load testing. Database initialization requires a MySQL user allowed to create/use the schema and tables.
