# StayEase – Complete Hotel Management System

A Java 21 desktop hotel-management application built with JavaFX, MySQL, JDBC, Maven and BCrypt.

## Application screenshots

The screenshots below show the application running locally, including its main workspace and core hotel-management workflows.

### Login and dashboard

![StayEase login screen](screenshots/login-screen.webp)

![StayEase dashboard overview](screenshots/dashboard-overview.webp)

### Room management

Manage room numbers, categories, floors, nightly rates and operational status.

![Room inventory](screenshots/rooms-inventory.webp)

![Add room form](screenshots/rooms-add-room.webp)

### Guest management

Register guests and maintain their contact details.

![Guest directory](screenshots/guests-directory.webp)

![Guest registration form](screenshots/guests-registration.webp)

### Reservations

Create reservations by selecting a guest, room and check-in/check-out dates. The application checks for overlapping bookings.

![Reservation creation form](screenshots/reservation-creation.webp)

### Billing and invoices

Record payments and review invoice summaries, including the room subtotal and sample tax.

![Billing and invoice screen](screenshots/billing-invoice.webp)

### Staff management

Create staff accounts and assign roles, departments and designations.

![Staff management screen](screenshots/staff-management.webp)

### Reports

Review booking counts, completed stays and monthly revenue summaries.

![Reports dashboard](screenshots/reports-dashboard.webp)

## Modules included

- **Authentication:** admin/receptionist login, hashed passwords and role-aware navigation.
- **Dashboard:** live room, availability, booking, guest and revenue metrics.
- **Rooms:** add, edit, delete and list room inventory and room status.
- **Guests:** add, edit, delete and list guest profiles.
- **Reservations:** create reservations, view bookings and cancel confirmed reservations. Date overlap is checked transactionally.
- **Check-in/check-out:** move eligible confirmed bookings to checked-in and checked-in bookings to checked-out.
- **Billing/payments:** record payments and generate/update invoice summaries with room-night subtotal and 5% sample tax.
- **Staff:** create admin/receptionist accounts, department/designation records and activate/deactivate accounts.
- **Reports:** booking counts, checked-in/completed stays and monthly payment totals.

## Requirements

- JDK 21 (recommended for this project)
- Maven 3.9+
- MySQL 8+

## Setup

1. Start MySQL Server.
2. Create the database using `database/schema.sql` or run:
   ```sql
   CREATE DATABASE stayease_db;
   ```
3. Configure database environment variables if needed:
   - `STAYEASE_DB_URL` (default `jdbc:mysql://localhost:3306/stayease_db?serverTimezone=UTC`)
   - `STAYEASE_DB_USER` (default `root`)
   - `STAYEASE_DB_PASSWORD` (default empty)
4. Run from the project folder (the folder containing `pom.xml`):
   ```bash
   mvn clean javafx:run
   ```
5. Sign in using the demo account below.

### Windows PowerShell example

If you created a dedicated MySQL account for the application, set its credentials in the same terminal before launching:

```powershell
$env:STAYEASE_DB_URL = "jdbc:mysql://localhost:3306/stayease_db?serverTimezone=UTC"
$env:STAYEASE_DB_USER = "stayease_user"
$env:STAYEASE_DB_PASSWORD = "YOUR_DATABASE_PASSWORD"
mvn clean javafx:run
```

Replace `YOUR_DATABASE_PASSWORD` with the password you assigned to that MySQL user. Do not commit real credentials to GitHub.

## Demo login

- **Email:** `admin@stayease.local`
- **Password:** `Admin@123`

Change/remove the demo account and use a least-privilege MySQL user before using non-demo data. Never commit real guest or payment information.

## Architecture

The JavaFX presentation layer is in `MainApp.java`; JDBC data access and database initialization are encapsulated in the `Db` helper in this educational release. The code uses prepared statements for user-entered values and a transaction/row lock for booking creation.

## OOP examples

- Abstract `User` with `Admin` and `Receptionist` subclasses.
- Abstract `Room` with `StandardRoom`, `DeluxeRoom` and `SuiteRoom`.
- `Guest`, `Booking`, `Invoice` and `Payable` domain types.
- Encapsulation, inheritance, abstraction, polymorphism, composition and interfaces are represented in the model layer.

## Notes and limitations

This is a semester-level educational prototype, not production hotel software. Payment capture is simulated (no payment gateway); tax is a sample 5%; invoice display is a dialog rather than a PDF printout. The app has not undergone a security audit or production concurrency/load testing. Database initialization requires a MySQL user allowed to create/use the schema and tables.
