# Testing and submission evidence

Run the backend test suite after installing JDK and Maven:

```powershell
cd backend
mvn test
```

The included workflow test proves active-reservation overlap rejection, checkout cleaning-task creation, and room readiness after task completion.

For the required manual evidence, capture:

1. Project folders and configuration files.
2. Angular dashboard and navigation.
3. A valid create form and resulting new record.
4. Searchable list and a detail/edit view.
5. An update that persists after refresh.
6. A permitted deletion or status cancellation/deactivation.
7. Postman GET, POST, PUT and DELETE/status requests.
8. MySQL Workbench tables, rows and foreign keys.

Suggested scenario: create a room type, room and guest; reserve it; use the availability endpoint to show it is unavailable for an overlapping range; attempt the second booking and capture its `409`; check in then out; complete the generated cleaning task; confirm that the room becomes `READY`.
