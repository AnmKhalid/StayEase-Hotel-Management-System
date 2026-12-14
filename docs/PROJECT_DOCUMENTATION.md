# StayEase – Project Documentation

## Problem statement
Hotel staff need a centralized way to manage room inventory, guest records, reservations, arrivals/departures and payments. Manual or disconnected records can lead to booking conflicts and inaccurate reporting.

## Objectives
- Centralize front-desk hotel workflows in a desktop GUI.
- Maintain room, guest, reservation, staff and payment records.
- Prevent overlapping reservations for the same room.
- Demonstrate Java OOP, JavaFX, JDBC and relational database concepts.

## Actors
**Admin:** full access to rooms, guests, bookings, staff, billing and reports.  
**Receptionist:** access to rooms, guests, reservations, check-in/out and billing; staff/reports navigation is hidden.

## Functional requirements
1. Authenticate active users.
2. Manage room inventory and status.
3. Maintain guest profiles.
4. Create and cancel reservations.
5. Prevent overlapping room reservations.
6. Check guests in and out.
7. Record payments and generate invoice summaries.
8. Manage staff accounts and roles.
9. Display dashboard KPIs and monthly payment reports.

## Architecture
JavaFX desktop presentation with JavaFX controls; domain classes demonstrate OOP; JDBC prepared statements connect to MySQL. The booking creation workflow uses a transaction and row lock.

## Booking conflict rule
A new reservation for [check-in, check-out) conflicts with an existing CONFIRMED or CHECKED_IN reservation when existing.check_in < new.check_out and existing.check_out > new.check_in.

## Database entities
Users, Staff, Guests, Rooms, Bookings, Payments, Invoices, Services and Booking_Services. Foreign keys protect booking-to-guest/room and payment/invoice relationships.

## OOP mapping
- Encapsulation: private domain fields.
- Inheritance: Admin/Receptionist extend User; room types extend Room.
- Abstraction: abstract User and Room classes.
- Polymorphism: overridden role and room-type methods.
- Interface: Payable.
- Composition: Booking refers to Guest and Room.
- Exception handling: database and input errors are surfaced to the user.

## Scope boundaries
Single hotel; one room per booking; payments are recorded as simulated transactions; no external payment processor; sample tax rate is 5%; no customer-facing web portal.

## Testing checklist
- Reject invalid date ranges.
- Reject overlapping reservations for the same room.
- Allow non-overlapping reservations.
- Prevent deleting referenced rooms/guests when foreign keys reject it.
- Verify inactive users cannot log in.
- Verify role-based navigation.
- Verify payment totals and invoice calculations.
- Verify check-in/check-out status transitions.
