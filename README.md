# Signal • Real-time chat

A shared room for a small group. The browser opens a STOMP session over a native WebSocket, receives presence updates and merges new messages with the last 100 saved posts by numeric ID.

## Start

Install Docker Desktop with Compose. Run `docker compose up --build` from this directory, or double-click Start.cmd on Windows. Open http://localhost:8080 in two tabs and join as Jay and Mira. First run needs internet for images and dependencies.

Alternatively install JDK 17 and Maven 3.9. Run `mvn clean verify` followed by `mvn spring-boot:run`. This uses ./data instead of the Docker volume.

## Exercise the app

1. Send a message from Jay. Check Mira receives it without refreshing.
2. Send <b>hello</b>. The message should appear literally, without formatting.
3. Close the second tab. Check the online count drops. Refresh and rejoin to check history.
4. Stop and restart the server. Earlier messages should still be visible. Use `docker compose down` to stop containers while retaining data.

## Protocol

| Route | Operation |
| --- | --- |
| /socket | WebSocket handshake |
| /app/join | Send {"text":"Jay"} to register a display name |
| /app/post | Send {"text":"Hello"} after joining |
| /topic/posts | Subscribe to stored posts |
| /topic/people | Subscribe to connected display names |
| GET /history | Newest 100 posts first |

Room.java binds names to sessions and serializes writes before broadcasting. Inbound.java blocks direct client publication to broker topics. The UI uses text nodes for messages. The H2 sequence provides stable ordering.

## Scope

This is a local, single-instance demo. Display names are unverified and can repeat. All participants can read the room history. The database keeps all messages until removed. Use authentication, retention limits and an external broker before public deployment. No latency or throughput benchmark is claimed.

