# Player API reference

Base URL for local testing is http://127.0.0.1:8081/api. Send application/json for request bodies. In Postman use No Auth for registration and login. For protected calls select Bearer Token and enter only the JWT. Use the ID returned by each create operation. A booking ID and an event ID are different identifiers.

## Routes

| Method and path relative to /api | Purpose |
|---|---|
| POST /auth/register | Create player, expected 201 |
| POST /auth/login | Email and password, expected 200 with token |
| GET or PUT /users/me | Read profile or change fullName and phoneNumber |
| PUT /users/me/change-password | currentPassword and newPassword |
| POST /auth/logout | Revoke the supplied token |
| GET or POST /teams | List owned teams or create a team |
| GET, PUT or DELETE /teams/{teamId} | Read, edit or deactivate |
| GET or POST /teams/{teamId}/members | List members or add a member |
| PUT or DELETE /teams/{teamId}/members/{memberId} | Edit or remove a member |
| PUT /teams/{teamId}/captain/{memberId} | Promote a current member |
| GET /scrims or /tournaments | Discover events and availability |
| GET /scrims/{id} or /tournaments/{id} | View one event |
| POST /bookings | Reserve a scrim, expected 201 |
| GET /bookings/{bookingId} | Booking receipt |
| GET /bookings/team/{teamId} | Scrim history |
| PATCH /bookings/{bookingId}/cancel | Cancel a booking, no body |
| POST /tournament-registrations | Register a team, expected 201 |
| GET /tournament-registrations/{registrationId} | Registration receipt |
| GET /tournament-registrations/team/{teamId} | Tournament history |
| PATCH /tournament-registrations/{registrationId}/cancel | Cancel a registration, no body |
| GET /results/{resultId} | Single result |
| GET /results/team/{teamId} | Match history |
| GET /results/scrim/{scrimId}/leaderboard | Scrim standings |
| GET /results/tournament/{tournamentId}/leaderboard | Tournament standings |
| POST /results | Authorized admin submits one match result |

## Request examples

Replace sample IDs with current test records and keep passwords private. Each line is a separate JSON body.

| Action | JSON |
|---|---|
| Register | `{"username":"demoPlayer","email":"player@example.test","password":"{{testPassword}}","fullName":"Demo Player"}` |
| Login | `{"email":"player@example.test","password":"{{testPassword}}"}` |
| Create team | `{"teamName":"Demo Squad","captainName":"Demo Captain","captainBgmiId":"9000000001","description":"Local test"}` |
| Add member | `{"playerName":"Demo Player","bgmiId":"9000000002","playerRole":"PLAYER"}` |
| Book scrim | `{"teamId":3,"scrimId":41}` |
| Register for tournament | `{"teamId":3,"tournamentId":41}` |
| Record result | `{"teamId":1,"tournamentId":21,"matchNumber":1,"placement":1,"kills":12}` |

Use the separate captain endpoint for a captain change. Submit exactly one of scrimId and tournamentId for a result. Check eligibility and match numbers first. Never replay examples on real records. Player bookings manage slots through backend services.

## Postman read checks

Import Player-reads.postman_collection.json. Use a private local environment. Set jwt to a fresh player token, teamId to an owned team and tournamentId to an existing tournament. Keep the token local and clear it after testing. The collection sends only GET requests to the local backend and checks response status and JSON shape. It does not perform login, create records or test cancellations.

For 401 sign in again. For 403 verify ownership and role. For 404 verify the route and record ID. For 400 check request fields, event time and eligibility. For 409 refresh history for a duplicate or already cancelled record.
