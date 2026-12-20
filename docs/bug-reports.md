# Bug reports – Restful-Booker

Found while building this suite (public instance `https://restful-booker.herokuapp.com`, December 2026).
Every bug has an automated test in [`KnownBugsTest`](../src/test/java/com/khoi/api/tests/KnownBugsTest.java) that asserts the
correct behaviour, so it fails until the bug is fixed. BUG-02, 04, 05, 07 and 09 are tagged `open-bug`; they run in the
default suite and show up as failures in the report. Reproduce all of them with:

```bash
./mvnw test -Pknown-bugs
```

| ID | Title | Severity |
|---|---|---|
| BUG-01 | Missing required field returns 500 instead of 400 | Major |
| BUG-02 | Booking accepted with checkout before checkin | Major |
| BUG-03 | Negative total price accepted | Major |
| BUG-04 | Invalid date saved as `0NaN-aN-aN` | Major |
| BUG-05 | Non-numeric price silently saved as `null` | Major |
| BUG-06 | Empty first name accepted | Minor |
| BUG-07 | Wrong credentials return 200 instead of 401 | Minor |
| BUG-08 | DELETE returns 201 Created; second DELETE returns 405 | Minor |
| BUG-09 | PUT does not clear an omitted optional field | Major |
| BUG-10 | POST /booking returns 200 instead of 201 | Trivial |

---

### BUG-01 – Missing required field returns 500 instead of 400
- **Severity:** Major · **Priority:** High
- **Endpoint:** `POST /booking`
- **Steps:** send a valid booking body without `firstname` (same for `lastname`, `totalprice`, `depositpaid`, `bookingdates`).
- **Expected:** `400 Bad Request` with a message naming the missing field.
- **Actual:** `500 Internal Server Error`, body `Internal Server Error`.
- **Impact:** client errors look like server crashes; monitoring raises false alarms; clients get no hint what to fix.

```bash
curl -i -X POST https://restful-booker.herokuapp.com/booking \
  -H 'Content-Type: application/json' -H 'Accept: application/json' \
  -d '{"lastname":"Brown","totalprice":111,"depositpaid":true,"bookingdates":{"checkin":"2027-01-01","checkout":"2027-01-05"}}'
# HTTP/1.1 500 Internal Server Error
```

### BUG-02 – Booking accepted with checkout before checkin
- **Severity:** Major · **Priority:** High
- **Endpoint:** `POST /booking` (also `PUT`)
- **Steps:** create a booking with `checkin` `2027-01-10` and `checkout` `2027-01-05`.
- **Expected:** `400` – checkout must be on or after checkin.
- **Actual:** `200`, booking saved with impossible dates.

### BUG-03 – Negative total price accepted
- **Severity:** Major · **Priority:** High
- **Steps:** create a booking with `"totalprice": -5`.
- **Expected:** `400`.
- **Actual:** `200`, `totalprice: -5` stored.

### BUG-04 – Invalid date saved as `0NaN-aN-aN`
- **Severity:** Major · **Priority:** High
- **Steps:** create a booking with `"checkin": "not-a-date"`.
- **Expected:** `400`.
- **Actual:** `200`, stored value is `"checkin": "0NaN-aN-aN"` – corrupt data that later breaks date filters.

### BUG-05 – Non-numeric price silently saved as `null`
- **Severity:** Major · **Priority:** Medium
- **Steps:** create a booking with `"totalprice": "abc"`.
- **Expected:** `400`.
- **Actual:** `200`, `totalprice` stored as `null` – data loss without any error.

### BUG-06 – Empty first name accepted
- **Severity:** Minor · **Priority:** Medium
- **Steps:** create a booking with `"firstname": ""`.
- **Expected:** `400` (required field must not be blank).
- **Actual:** `200`.

### BUG-07 – Wrong credentials return 200 instead of 401
- **Severity:** Minor · **Priority:** Low
- **Endpoint:** `POST /auth`
- **Steps:** send `{"username":"admin","password":"wrong"}`.
- **Expected:** `401 Unauthorized`.
- **Actual:** `200 OK` with body `{"reason":"Bad credentials"}` – clients that only check the status code treat it as a successful login.

### BUG-08 – DELETE returns 201 Created; second DELETE returns 405
- **Severity:** Minor · **Priority:** Low
- **Endpoint:** `DELETE /booking/{id}`
- **Expected:** `200`/`204` on delete; `404` when the booking no longer exists.
- **Actual:** `201 Created` on delete; `405 Method Not Allowed` on a repeated delete.

### BUG-09 – PUT does not clear an omitted optional field
- **Severity:** Major · **Priority:** Medium
- **Endpoint:** `PUT /booking/{id}`
- **Steps:**
  1. Create a booking with `"additionalneeds": "Breakfast"`.
  2. `PUT` a full booking body **without** `additionalneeds`.
  3. `GET` the booking.
- **Expected:** PUT replaces the whole resource, so `additionalneeds` is gone.
- **Actual:** `additionalneeds` is still `"Breakfast"` – PUT behaves like PATCH for optional fields; stale data survives updates.

### BUG-10 – POST /booking returns 200 instead of 201
- **Severity:** Trivial · **Priority:** Low
- **Expected:** `201 Created` (REST convention for resource creation), ideally with a `Location` header.
- **Actual:** `200 OK`.
