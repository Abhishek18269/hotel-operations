# Database design and ER diagram

The system intentionally uses five persistent business entities. The foreign keys are real MySQL InnoDB constraints in `backend/database/schema.sql`.

```mermaid
erDiagram
    ROOM_TYPE ||--o{ ROOM : classifies
    GUEST ||--o{ RESERVATION : makes
    ROOM ||--o{ RESERVATION : booked_for
    ROOM ||--o{ HOUSEKEEPING_TASK : requires
    RESERVATION o|--o{ HOUSEKEEPING_TASK : creates

    ROOM_TYPE { bigint id PK string type_name UK decimal base_rate int max_occupancy }
    ROOM { bigint id PK string room_number UK bigint room_type_id FK string room_status boolean active }
    GUEST { bigint id PK string guest_code UK string full_name string identity_reference }
    RESERVATION { bigint id PK string reservation_number UK bigint guest_id FK bigint room_id FK date check_in_date date check_out_date string booking_status }
    HOUSEKEEPING_TASK { bigint id PK bigint room_id FK bigint reservation_id FK date task_date string task_status }
```

`HousekeepingTask.reservation_id` is optional. A task can be ad hoc (for example maintenance) or generated from a checkout. Business identifiers are unique; mandatory fields are `NOT NULL`; money uses `DECIMAL(12,2)` and booking/task dates use `DATE`.
