## Web frontend (Tailwind + JS)

Quick start:

- Build and running  the Java web server:

  javac src/*.java
  java -cp src Executer server

- Open http://localhost:8080 in your browser.

What I added:
- `src/WebServer.java`: small HTTP server serving `web/` static files and simple API endpoints:
  - `GET /api/quote` -> returns a JSON random quote
  - `POST /api/mood` -> accepts `{ "mood": "..." }` and appends to `data/moods.txt`
  - `GET /api/moods` -> returns recorded moods
- `web/index.html`, `web/app.js` — Tailwind-based UI with quote, mood recording, and a breathing activity.

Notes:
- The server is minimal and use `com.sun.net.httpserver.HttpServer` which is included in the standard Java development kit.
- If you prefer a build tool (Maven/Gradle), we can add it.


## Features
- Mood tracking
- Motivational quotes
- Calming breathing exercise
- Web and CLI support 
## Testing
- Manual testing performed on CLI mode
- REST APIs tested using browser and curl
- Verified mood persistence and quote retrieval

