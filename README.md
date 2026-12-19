# Hotel Room Reservation and Housekeeping System

A full-stack hotel-operations application for a single property. It manages room types, rooms, guests, reservations and housekeeping tasks through an Angular client, a Spring Boot REST API and MySQL.

## Features

- Full CRUD for the five required persistent entities.
- Date-range availability that is calculated from overlapping active reservations.
- Reservation validation: valid dates, active room, room capacity and no overlapping active booking.
- Check-in, checkout and cancellation actions. Checkout creates (or refreshes) a cleaning task and marks the room `CLEANING`.
- Completing the final open cleaning task marks the room `READY`.
- Dashboard totals for occupancy, room status and cleaning work.
- Field validation, meaningful HTTP status codes and JSON error responses.

## Run locally

1. Install JDK 17+, Maven, Node.js 20+ and MySQL 8+.
2. Create the database by running `backend/database/schema.sql` in MySQL Workbench (the optional `sample-data.sql` can then be run).
3. Either export `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`, or copy `backend/src/main/resources/application-example.yml` to `backend/src/main/resources/application-local.yml`, set your MySQL username/password, then run:

   ```powershell
   cd backend
   mvn spring-boot:run "-Dspring-boot.run.profiles=local"
   ```

4. In another terminal:

   ```powershell
   cd frontend
   npm install
   npm start
   ```

Open `http://localhost:4200`. The API runs at `http://localhost:8080/api`.

### Development-only database option

For a quick local demo without MySQL, start the backend with the `dev` profile. It uses a file-backed H2 database and still runs the real Spring Boot API; use the default configuration and MySQL before submission.

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

## Documentation

- [API endpoints](docs/API.md)
- [Database and ER diagram](docs/ER-DIAGRAM.md)
- [Test scenarios and evidence checklist](docs/TESTING.md)
- `postman/Hotel-Operations.postman_collection.json`

No passwords, tokens or personal data are committed. Use `application-local.yml` for local database credentials.
