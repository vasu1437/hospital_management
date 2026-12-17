# Edge cases and business rules

| Scenario | Expected backend behavior |
|---|---|
| Duplicate department code or name | Reject with HTTP 409 Conflict. |
| Duplicate doctor code or email | Reject with HTTP 409 Conflict. |
| Duplicate patient code | Reject with HTTP 409 Conflict. |
| Required field missing / invalid email / invalid phone / future DOB | Reject with HTTP 400 and field-level validation errors. |
| Doctor assigned to a non-existent department | Reject with HTTP 404. |
| Doctor assigned to inactive department | Reject with HTTP 409. |
| Department deactivated | Deactivate its doctors and block their available slots; preserve linked appointments. |
| Doctor deactivated | Block its available slots; preserve appointment records. |
| Slot start time not before end time | Reject with HTTP 409. |
| Slot is in the past or starts earlier than current time today | Reject with HTTP 409. |
| Two slots overlap for the same doctor/date | Reject with HTTP 409. The doctor row is locked while creating/updating slots so simultaneous changes are serialized. |
| Two users book the same slot concurrently | A pessimistic database lock serializes the booking operations; only the first valid booking can set the slot to BOOKED. |
| Book a blocked or booked slot | Reject with HTTP 409. |
| Book a slot whose doctor/department is inactive | Reject with HTTP 409. |
| Book with inactive or missing patient | Reject with HTTP 409 / 404. |
| Reschedule to an unavailable, past or inactive-doctor slot | Reject; original booking remains booked because the target is checked before the original slot is released. |
| Successful reschedule | Old appointment becomes RESCHEDULED, original slot is released, and a new BOOKED appointment record is created. |
| Cancel appointment | Status becomes CANCELLED and the slot is released; appointment row is retained. |
| Cancel or reschedule an appointment that is not BOOKED | Reject with HTTP 409. |
| Mark future appointment completed/no-show | Reject with HTTP 409. |
| Edit a booked slot | Reject with HTTP 409. |
| Edit a slot with historical appointment references | Reject to prevent historical appointment dates/times from changing. |
| Delete a slot with a booking | Reject. A slot with past history is blocked rather than physically deleted. |
| Read/update/delete an unknown ID | Return HTTP 404. |
| Database unique constraint is hit by a race | Return HTTP 409 with a safe message. |

## Intentional project limitations
- This is a student administrative demonstration only. It has no login, role-based authorization, audit log, encryption policy, production deployment hardening or clinical functionality.
- Do not store diagnoses, prescriptions, treatment advice, medical histories, insurance or billing data.
- The free-text `reasonForVisit` field is limited to 160 characters and should contain an administrative label only, not clinical details.
- MySQL transactions and pessimistic locks provide application-level booking protection. Production deployments should add authentication/authorization, migrations, audit logging, monitoring, backups and security review.
