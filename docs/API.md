# Backend API

This optional development API is outside the YatraLM path. Local generation, offline retrieval and scripted samples do not need a server. No endpoint is an automatic fallback.

Health and both chat routes are implemented. Trip, destination, preference and feedback endpoints remain planned.

| Method | Route | Purpose |
| --- | --- | --- |
| GET | `/health` | Check server availability |
| POST | `/v1/chat` | Request an assistant response |
| POST | `/v1/chat/stream` | Stream an assistant response |
| POST | `/v1/trips/generate` | Generate a validated itinerary |
| POST | `/v1/trips/{id}/revise` | Revise an itinerary |
| GET | `/v1/trips` | List cloud-synchronized trips |
| POST | `/v1/trips` | Save a trip for cloud synchronization |
| DELETE | `/v1/trips/{id}` | Delete a cloud-synchronized trip |
| GET | `/v1/destinations` | List available destination records |
| PUT | `/v1/preferences` | Update synchronized travel preferences |
| POST | `/v1/feedback` | Submit consented assistant feedback |

## Chat contract

GET /health returns `{"status":"ok","mock":true}`. Both POST routes require application/json. Send a message of 1–500 trimmed characters. The optional previousCity field accepts Puri, Jaipur or Darjeeling for follow-ups. Requests are limited to 131072 bytes.

```json
{"message":"Show costs","previousCity":"Puri"}
```

The regular response contains reply, mock and optionally city. The streaming response uses application/x-ndjson. Each line is a JSON object. Concatenate delta values exactly and attach the sample itinerary only after the final done event. A shortened example follows.

```json
{"delta":"Three days","mock":true}
{"delta":" in Puri","mock":true}
{"done":"ok","mock":true,"city":"Puri"}
```

Errors contain an error code and mock flag. HTTP 400 covers invalid_request, 415 expected_json, 408 request_timeout, 502 provider_failed and 504 provider_timeout. After streaming starts, failures end with an error event. EOF before done indicates interruption. The server accepts the body within five seconds and allows ninety seconds for generation. The Android client uses a three-second connect timeout, 100-second socket timeout and 105-second request timeout.

Implementation references include [Ktor responses](https://ktor.io/docs/server-responses.html), [client streaming](https://ktor.io/docs/client-responses.html) and [timeouts](https://ktor.io/docs/client-timeout.html).

## CP4

POST routes default to mock. Use mode live for Adaption. History accepts up to four alternating user/assistant pairs of at most 8000 characters per message. No system roles are accepted. A live request to a mock-only server returns 503 live_disabled. Health reports mock false when configured for live use. Stream deltas and completion events carry the selected mode in the mock flag.

```json
{"mode":"live","message":"Shorten it","history":[{"role":"user","content":"Plan Puri"},{"role":"assistant","content":"Three days in Puri"}]}
```

The backend calls the [Adaption Responses API](https://docs.adaptionlabs.ai/api/resources/responses/methods/create) with a hosted model or stack, store false and a 1200-token output limit. It converts [SSE text deltas](https://docs.adaptionlabs.ai/inference-stacks/generate-a-model-response/) to NDJSON. No automatic application retries.
