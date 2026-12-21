# Schematicraft API integration notes

The in-game API is documented at https://schematicraft.com/api/ingame/v1/docs (the public docs page redirects from https://schematicraft.com/api/v1/docs).

Known API surface from the published reference:

- GET /api/ingame/v1/search — search schematics.
- POST /api/ingame/v1/search/ai — AI-powered search.
- GET /api/ingame/v1/schematics/{id}/download — download a schematic.
- GET /api/ingame/v1/me/library — list the user's library.
- GET /api/ingame/v1/me/status — account status.
- POST /api/ingame/v1/downloads/{downloadId}/feedback — download feedback.

All endpoints require Authorization: Bearer <key>. Keys are created in the user's Schematicraft account settings. Development keys use sk_test_...; production keys use sk_live_.... The API documents rate-limit headers and a retryable error format.

Before implementing endpoint DTOs, inspect the live OpenAPI request and response schemas. In particular, do not guess AI-search fields, pagination names, download response shape, or whether the download endpoint returns bytes directly or a download ticket.

The initial SchematicraftClient deliberately keeps the transport small and bounded. It uses a fixed HTTPS origin, does not follow redirects, caps response sizes, and never prints the bearer token. Its current generic request methods are a transport foundation, not a completed API integration. Confirm the live download behavior and permitted redirect policy before shipping it.
