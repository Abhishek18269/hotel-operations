# REST API

Base URL: `http://localhost:8080/api`. All collection resources support `GET`, `GET /{id}`, `POST`, `PUT /{id}`, and `DELETE /{id}` where deletion is permitted.

| Resource | Endpoint |
|---|---|
| Room types | `/room-types` |
| Rooms | `/rooms` |
| Guests | `/guests` |
| Reservations | `/reservations` |
| Housekeeping tasks | `/housekeeping-tasks` |
| Available rooms | `GET /rooms/availability?from=YYYY-MM-DD&to=YYYY-MM-DD` |
| Dashboard | `GET /dashboard` |

Reservation workflow endpoints:

- `POST /reservations/{id}/check-in`
- `POST /reservations/{id}/check-out` — creates/refreshes a pending cleaning task and changes the room to `CLEANING`.
- `POST /reservations/{id}/cancel`

Reservation create and update requests do not accept `totalAmount`. The API calculates it from the selected room type's `baseRate` and the number of nights, and returns `nightlyRate`, `nights`, and `totalAmount` with each reservation.

Active (`CONFIRMED` or `CHECKED_IN`) reservations cannot overlap for a room. A `409 Conflict` JSON response is returned when a business rule or relationship prevents an operation; malformed requests return `400`, unknown ids return `404` and successful creates return `201`.
