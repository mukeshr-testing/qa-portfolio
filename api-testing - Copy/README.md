# API Testing — Postman Collection

## Overview
This Postman collection tests the ReqRes.in REST API covering User Management and Authentication flows.

## How to Import
1. Open Postman
2. Click **Import** (top left)
3. Select `reqres_api_collection.json`
4. Click **Import**

## Test Cases Covered

| ID | Method | Endpoint | Scenario |
|---|---|---|---|
| TC_API_001 | GET | /users | Get all users — validates 200, data array |
| TC_API_002 | GET | /users/:id | Get single user — validates correct user returned |
| TC_API_003 | GET | /users/9999 | Negative — non-existent user returns 404 |
| TC_API_004 | POST | /users | Create user — validates 201 and ID generation |
| TC_API_005 | PUT | /users/:id | Update user — validates updated fields |
| TC_API_006 | DELETE | /users/:id | Delete user — validates 204 No Content |
| TC_AUTH_001 | POST | /login | Valid login — captures auth token |
| TC_AUTH_002 | POST | /login | Negative — missing password returns 400 |

## What Each Test Validates
- ✅ Status codes (200, 201, 204, 400, 404)
- ✅ Response body structure and field presence
- ✅ Response time under 2000ms
- ✅ Content-Type headers
- ✅ Token capture and chaining
