"""Generates the Postman collection + environment. Edit here, then: python3 tools/build_postman.py"""
import json, pathlib

OUT = pathlib.Path(__file__).resolve().parent.parent / "postman"
JSON_HEADERS = [{"key": "Content-Type", "value": "application/json"},
                {"key": "Accept", "value": "application/json"}]
AUTH_COOKIE = {"key": "Cookie", "value": "token={{token}}"}


def req(name, method, path, tests, body=None, headers=None, prerequest=None):
    item = {
        "name": name,
        "request": {
            "method": method,
            "header": (headers if headers is not None else JSON_HEADERS),
            "url": {"raw": "{{baseUrl}}" + path, "host": ["{{baseUrl}}"],
                    "path": [p for p in path.split("?")[0].split("/") if p]},
        },
        "event": [{"listen": "test", "script": {"type": "text/javascript", "exec": tests.strip().split("\n")}}],
    }
    if "?" in path:
        item["request"]["url"]["query"] = [
            {"key": kv.split("=")[0], "value": kv.split("=")[1]} for kv in path.split("?")[1].split("&")]
    if body is not None:
        item["request"]["body"] = {"mode": "raw", "raw": json.dumps(body, indent=2, ensure_ascii=False)
                                   if not isinstance(body, str) else body}
    if prerequest:
        item["event"].insert(0, {"listen": "prerequest",
                                 "script": {"type": "text/javascript", "exec": prerequest.strip().split("\n")}})
    return item


BOOKING_BODY = {
    "firstname": "{{firstname}}", "lastname": "{{lastname}}", "totalprice": 150, "depositpaid": True,
    "bookingdates": {"checkin": "2027-03-01", "checkout": "2027-03-05"}, "additionalneeds": "Breakfast",
}
# Postman stores the number placeholder as a string; send totalprice as a literal number instead
BOOKING_RAW = json.dumps(BOOKING_BODY, indent=2)

NEW_NAMES = """
// unique guest per run, so the name filter finds exactly our booking
pm.collectionVariables.set("firstname", "Pm" + Math.floor(Math.random() * 1e6));
pm.collectionVariables.set("lastname", "Run-" + Date.now());
"""

COMMON = """
pm.test("Response time is acceptable", () => pm.expect(pm.response.responseTime).to.be.below(parseInt(pm.environment.get("maxResponseMs") || "5000")));
"""

BOOKING_SCHEMA = {
    "type": "object",
    "required": ["firstname", "lastname", "totalprice", "depositpaid", "bookingdates"],
    "properties": {
        "firstname": {"type": "string"}, "lastname": {"type": "string"}, "totalprice": {"type": "integer"},
        "depositpaid": {"type": "boolean"},
        "bookingdates": {"type": "object", "required": ["checkin", "checkout"],
                         "properties": {"checkin": {"type": "string"}, "checkout": {"type": "string"}}},
        "additionalneeds": {"type": "string"},
    },
}

collection = {
    "info": {
        "name": "Restful-Booker API tests",
        "description": "Positive, negative and auth tests for Restful-Booker. Run the whole collection in order "
                       "(Collection Runner or Newman) - requests pass the token and booking id to each other.",
        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
    },
    "variable": [{"key": "bookingSchema", "value": json.dumps(BOOKING_SCHEMA)},
                 {"key": "firstname", "value": ""}, {"key": "lastname", "value": ""},
                 {"key": "bookingId", "value": ""}, {"key": "token", "value": ""}],
    "item": [
        {"name": "01 Health", "item": [
            req("Ping", "GET", "/ping", COMMON + """
pm.test("Status is 201 (Restful-Booker's documented ping response)", () => pm.response.to.have.status(201));
""", headers=[]),
        ]},
        {"name": "02 Auth", "item": [
            req("Create token - valid credentials", "POST", "/auth", COMMON + """
pm.test("Status is 200", () => pm.response.to.have.status(200));
const token = pm.response.json().token;
pm.test("Token is returned", () => pm.expect(token).to.be.a("string").and.not.empty);
pm.collectionVariables.set("token", token);
""", body='{\n  "username": "{{username}}",\n  "password": "{{password}}"\n}'),
            req("Create token - wrong password", "POST", "/auth", """
pm.test("No token for wrong password", () => pm.expect(pm.response.json().token).to.be.undefined);
pm.test("Reason is 'Bad credentials'", () => pm.expect(pm.response.json().reason).to.eql("Bad credentials"));
""", body='{\n  "username": "{{username}}",\n  "password": "wrong-password"\n}'),
        ]},
        {"name": "03 Booking CRUD", "item": [
            req("Create booking", "POST", "/booking", COMMON + """
pm.test("Status is 200", () => pm.response.to.have.status(200));
const json = pm.response.json();
pm.test("Booking id is returned", () => pm.expect(json.bookingid).to.be.a("number").above(0));
pm.test("Booking matches schema", () => pm.expect(tv4.validate(json.booking, JSON.parse(pm.collectionVariables.get("bookingSchema")))).to.be.true);
pm.test("Booking echoes the request", () => {
    pm.expect(json.booking.firstname).to.eql(pm.collectionVariables.get("firstname"));
    pm.expect(json.booking.totalprice).to.eql(150);
    pm.expect(json.booking.bookingdates.checkin).to.eql("2027-03-01");
});
pm.collectionVariables.set("bookingId", json.bookingid);
""", body=BOOKING_RAW, prerequest=NEW_NAMES),
            req("Get booking", "GET", "/booking/{{bookingId}}", COMMON + """
pm.test("Status is 200", () => pm.response.to.have.status(200));
const b = pm.response.json();
pm.test("Booking matches schema", () => pm.expect(tv4.validate(b, JSON.parse(pm.collectionVariables.get("bookingSchema")))).to.be.true);
pm.test("Saved data is returned", () => {
    pm.expect(b.firstname).to.eql(pm.collectionVariables.get("firstname"));
    pm.expect(b.lastname).to.eql(pm.collectionVariables.get("lastname"));
    pm.expect(b.depositpaid).to.eql(true);
});
""", headers=[JSON_HEADERS[1]]),
            req("List bookings filtered by name", "GET", "/booking?firstname={{firstname}}&lastname={{lastname}}", COMMON + """
pm.test("Status is 200", () => pm.response.to.have.status(200));
const ids = pm.response.json().map(x => x.bookingid);
pm.test("Exactly our booking is returned", () => pm.expect(ids).to.eql([parseInt(pm.collectionVariables.get("bookingId"))]));
""", headers=[JSON_HEADERS[1]]),
            req("Update booking (PUT)", "PUT", "/booking/{{bookingId}}", COMMON + """
pm.test("Status is 200", () => pm.response.to.have.status(200));
const b = pm.response.json();
pm.test("All fields replaced", () => {
    pm.expect(b.totalprice).to.eql(300);
    pm.expect(b.depositpaid).to.eql(false);
    pm.expect(b.bookingdates.checkout).to.eql("2027-03-10");
});
""", body=json.dumps({**BOOKING_BODY, "totalprice": 300, "depositpaid": False,
                      "bookingdates": {"checkin": "2027-03-02", "checkout": "2027-03-10"},
                      "additionalneeds": "Late checkout"}, indent=2),
                headers=JSON_HEADERS + [AUTH_COOKIE]),
            req("Partial update booking (PATCH)", "PATCH", "/booking/{{bookingId}}", COMMON + """
pm.test("Status is 200", () => pm.response.to.have.status(200));
const b = pm.response.json();
pm.test("Only firstname changed", () => {
    pm.expect(b.firstname).to.eql("Patched");
    pm.expect(b.totalprice).to.eql(300);
    pm.expect(b.additionalneeds).to.eql("Late checkout");
});
""", body='{\n  "firstname": "Patched"\n}', headers=JSON_HEADERS + [AUTH_COOKIE]),
        ]},
        {"name": "04 Negative & security", "item": [
            req("Update without token is forbidden", "PUT", "/booking/{{bookingId}}", """
pm.test("Status is 403", () => pm.response.to.have.status(403));
""", body=BOOKING_RAW),
            req("Update with invalid token is forbidden", "PUT", "/booking/{{bookingId}}", """
pm.test("Status is 403", () => pm.response.to.have.status(403));
""", body=BOOKING_RAW, headers=JSON_HEADERS + [{"key": "Cookie", "value": "token=invalid-token"}]),
            req("Delete without token is forbidden", "DELETE", "/booking/{{bookingId}}", """
pm.test("Status is 403", () => pm.response.to.have.status(403));
""", headers=[]),
            req("Malformed JSON is rejected", "POST", "/booking", """
pm.test("Status is 400", () => pm.response.to.have.status(400));
""", body='{"firstname":'),
            req("Unknown booking id returns 404", "GET", "/booking/999999999", """
pm.test("Status is 404", () => pm.response.to.have.status(404));
""", headers=[JSON_HEADERS[1]]),
        ]},
        {"name": "05 Cleanup", "item": [
            req("Delete booking", "DELETE", "/booking/{{bookingId}}", """
// Restful-Booker returns 201 here (BUG-08 in docs/bug-reports.md); accept any 2xx
pm.test("Delete succeeds (2xx)", () => pm.expect(pm.response.code).to.be.within(200, 299));
""", headers=[AUTH_COOKIE]),
            req("Deleted booking returns 404", "GET", "/booking/{{bookingId}}", """
pm.test("Status is 404", () => pm.response.to.have.status(404));
""", headers=[JSON_HEADERS[1]]),
        ]},
    ],
}

# totalprice/depositpaid were serialized from Python values, so they are real JSON numbers/booleans already.
OUT.mkdir(exist_ok=True)
(OUT / "restful-booker.postman_collection.json").write_text(json.dumps(collection, indent=2, ensure_ascii=False) + "\n")


def env(name, base_url, user, password, max_ms):
    return {"name": name, "values": [
        {"key": "baseUrl", "value": base_url, "enabled": True},
        {"key": "username", "value": user, "enabled": True},
        {"key": "password", "value": password, "type": "secret", "enabled": True},
        {"key": "maxResponseMs", "value": str(max_ms), "enabled": True},
    ], "_postman_variable_scope": "environment"}


(OUT / "restful-booker.postman_environment.json").write_text(json.dumps(
    env("Restful-Booker (public demo)", "https://restful-booker.herokuapp.com", "admin", "password123", 5000),
    indent=2) + "\n")
(OUT / "local.postman_environment.json").write_text(json.dumps(
    env("Restful-Booker (local docker)", "http://localhost:3001", "admin", "password123", 2000), indent=2) + "\n")
(OUT / "client-template.postman_environment.json").write_text(json.dumps(
    env("CLIENT - fill in, save as *.secret.postman_environment.json", "https://staging.example.com/api", "", "", 2000),
    indent=2) + "\n")
print("written to", OUT)
