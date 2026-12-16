# Parallel File Processing System

A Spring Boot service that counts word frequencies in a large text or CSV file by splitting the file
into fixed-size chunks and processing those chunks in parallel on a thread pool.

Upload a file to `POST /api/files/upload` and the service answers with a JSON object mapping every
token it found to the number of times it appeared.

## How it works

1. **Upload** — `FileController` accepts a multipart upload, writes it to a temporary file and passes
   the path to the service.
2. **Split** — `FileChunker.splitIntoChunks(path, 500)` reads the file and cuts it into chunks of 500
   lines.
3. **Process in parallel** — each chunk becomes a `FileProcessingTask`, submitted to a fixed thread
   pool (`ThreadPoolConfig`) sized to the number of available processors.
4. **Count** — a task splits each line on commas, then on whitespace, strips anything that is not a
   letter or digit, and counts the remaining tokens in a
   `ConcurrentHashMap<String, AtomicInteger>`.
5. **Merge** — `ParallelProcessorService` sums the partial maps into one result and returns it.

## Project structure

```
src/main/java/com/global/hr
├── ParallelFileProcessorApplication.java   # Spring Boot entry point
├── config/ThreadPoolConfig.java            # Fixed thread pool bean, one thread per CPU
├── controller/FileController.java          # POST /api/files/upload
├── service/ParallelProcessorService.java   # Splits, dispatches and merges the work
├── tasks/FileProcessingTask.java           # Counts the tokens of one chunk (Callable)
└── utils/FileChunker.java                  # Splits the file into line chunks

src/main/resources
├── application.properties                  # Multipart limits
└── static/dashboard.html                   # Small upload page
```

## Requirements

- Java 17 or newer
- Maven — the wrapper (`mvnw` / `mvnw.cmd`) is included, so no local Maven install is needed

## Run it

```bash
./mvnw spring-boot:run
```

The service starts on `http://localhost:8080`. Open `http://localhost:8080/dashboard.html` for the
upload page, or call the endpoint directly:

```bash
curl -F "file=@sample.csv" http://localhost:8080/api/files/upload
```

```json
{ "hello": 3, "world": 2, "42": 1 }
```

## API

| Method | Endpoint | Body | Returns |
| --- | --- | --- | --- |
| POST | `/api/files/upload` | multipart form field `file` | JSON object: token → occurrence count |

## Configuration

| Property | Default | Meaning |
| --- | --- | --- |
| `spring.servlet.multipart.max-file-size` | `100MB` | Largest accepted upload |
| `spring.servlet.multipart.max-request-size` | `100MB` | Largest accepted request |

## Tech stack

Java 17, Spring Boot 3.4.4 (Spring Web), Maven, and the `java.util.concurrent` toolkit: a fixed
thread pool, `Callable`, `Future`, `ConcurrentHashMap` and `AtomicInteger`. JUnit 5 covers the
context-load test.

## Known limitations

- `FileChunker` uses `Files.readAllLines`, so the whole file is loaded into memory before it is
  split. Memory use grows with file size; a streaming splitter is the next step for files that do
  not fit.
- The analysis implemented is token frequency counting. Splitting on commas is a convenience for CSV
  input; there is no JSON or XML parsing.
- The result is returned as one JSON body, which is fine for a summary but large for a big
  vocabulary.

## Author

**Remon Kaheel** — Software Engineer, Backend Developer (Java / Spring Boot)

- Email: oremoo97@gmail.com
- LinkedIn: [remon-kaheel](https://www.linkedin.com/in/remon-kaheel-52b025264/)
- GitHub: [@Remonkaheel](https://github.com/Remonkaheel)

B.Sc. in Computer Science — Faculty of Computer Science and Artificial Intelligence,
Banha University (2021 – 2025).
