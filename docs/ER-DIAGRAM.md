# Entity relationship diagram

```mermaid
erDiagram
    DEPARTMENTS ||--o{ DOCTORS : contains
    DOCTORS ||--o{ AVAILABILITY_SLOTS : publishes
    PATIENTS ||--o{ APPOINTMENTS : books
    DOCTORS ||--o{ APPOINTMENTS : attends
    AVAILABILITY_SLOTS ||--o{ APPOINTMENTS : referenced_by_history

    DEPARTMENTS {
      BIGINT department_id PK
      VARCHAR department_code UK
      VARCHAR department_name UK
      VARCHAR location
      BOOLEAN active
    }
    DOCTORS {
      BIGINT doctor_id PK
      VARCHAR doctor_code UK
      VARCHAR full_name
      VARCHAR qualification
      VARCHAR phone
      VARCHAR email UK
      BIGINT department_id FK
      BOOLEAN active
    }
    PATIENTS {
      BIGINT patient_id PK
      VARCHAR patient_code UK
      VARCHAR full_name
      DATE date_of_birth
      VARCHAR gender
      VARCHAR phone
      VARCHAR email
      VARCHAR address
      BOOLEAN active
    }
    AVAILABILITY_SLOTS {
      BIGINT slot_id PK
      BIGINT doctor_id FK
      DATE slot_date
      TIME start_time
      TIME end_time
      VARCHAR slot_status
    }
    APPOINTMENTS {
      BIGINT appointment_id PK
      VARCHAR appointment_number UK
      BIGINT patient_id FK
      BIGINT doctor_id FK
      BIGINT slot_id FK
      DATE appointment_date
      VARCHAR reason_for_visit
      VARCHAR status
      DATETIME created_at
    }
```

## Relationship notes
- One department can contain many doctors. A doctor belongs to one department.
- One doctor can publish many availability slots.
- A patient can have many appointment records.
- An appointment links one patient, one doctor and one availability slot.
- A slot can be referenced by multiple historical appointment rows over time (for example, a cancelled booking followed by a new booking). The slot status and transaction lock enforce one active booking at a time.
- `active`, `RESCHEDULED` and `CANCELLED` preserve administrative history instead of deleting patient/doctor/appointment history.
