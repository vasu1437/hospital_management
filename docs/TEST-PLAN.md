# Test plan and submission evidence

Run tests in this order and record Pass/Fail plus the date tested.

| Test | Steps | Expected result |
|---|---|---|
| Department create/read | Create a department and refresh the directory. | Row is saved in MySQL and shown in Angular. |
| Department duplicate | Submit the same code/name again. | HTTP 409; duplicate is not saved. |
| Doctor CRUD | Create, search, edit and deactivate a doctor. | Changes persist; deactivation blocks its open slots. |
| Patient CRUD | Register, search, edit and deactivate a patient. | Changes persist; patient appointment history is retained. |
| Slot create | Create a future slot for an active doctor. | Slot appears with AVAILABLE status. |
| Slot overlap | Create another slot whose time overlaps for the same doctor/date. | HTTP 409; overlapping slot is not saved. |
| Slot time validation | Submit end time before/equal to start time or a past date. | Request is rejected. |
| Appointment create | Book one available slot for an active patient. | Appointment is BOOKED; slot changes to BOOKED. |
| Duplicate booking | Try booking the same slot again (two Postman requests or two browser actions). | Second request receives HTTP 409. |
| Appointment reschedule | Move a BOOKED appointment to another AVAILABLE slot. | Old record is RESCHEDULED; new booking is created; old slot is released; new slot is BOOKED. |
| Appointment cancel | Cancel a BOOKED appointment. | Status becomes CANCELLED; slot returns to AVAILABLE. |
| Inactive patient | Deactivate patient and attempt a new booking. | Request is rejected. |
| API validation | Send missing values, malformed email or invalid phone. | HTTP 400 with fieldErrors where applicable. |
| Persistence | Restart backend and refresh Angular. | Records remain because data is stored in MySQL. |

## Required screenshots from the assignment
1. Project setup: Angular and Spring Boot folder structure and configuration.
2. Home/dashboard: cards and navigation.
3. Create: one valid new record saved.
4. Read/list: searchable records and a detail/table view.
5. Update: edit an existing record and show the saved result.
6. Delete/status: deactivation or appointment cancellation and updated list.
7. API/backend: Postman request and response for GET, POST, PUT and DELETE/status.
8. Database: MySQL tables, sample rows, PK/FK relationships.

Keep screenshots free of real patient data and credentials. Use the optional demo data or fictitious records.
