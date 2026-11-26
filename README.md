# Project Hickory — Course Scheduling Helper

A web application for exploring course schedules before registration. Browse a course catalog, exclude sections you cannot attend, set scheduling preferences, and compare generated timetables. Save schedules for later or export them as text files.

The application uses sample CSV data. It does not connect to UBC Workday or perform actual course registration, prerequisite validation, or waitlist management.

## Features

- Search courses by code, name, or instructor.
- Select courses and mark individual sections as unavailable; full sections are excluded from generation.
- Set an earliest start time, maximum daily class duration, and options to avoid consecutive classes or long breaks.
- Generate up to 20 schedule combinations and browse weekly timetable previews.
- Save, view, delete, and export schedules as `.txt` files.
- Load course data and persist saved schedules using CSV files.

## Technology

| Component | Implementation |
| --- | --- |
| Frontend | HTML, CSS, JavaScript, and bundled Axios |
| Backend | Java 11, Servlet 4.0 (`javax.servlet`), Gson |
| Build and runtime | Maven, Apache Tomcat 9, Docker Compose |
| Storage | File-backed CSV repositories |
| Tests | JUnit 5, Mockito, JaCoCo, Vitest, jsdom |

## Quick start with Docker

Install Docker with the Compose plugin and start the Docker engine. Run these commands from the repository root:

```sh
cd CourseManager
mkdir -p logs/tomcat
docker compose up --build
```

Once Tomcat has started, open [http://localhost:8080/](http://localhost:8080/). The frontend and API are served by the same application; no separate frontend development server is required.

The first build downloads Maven dependencies and container images. The Docker build skips tests; use the commands below to run them separately.

To stop the application, press `Ctrl+C`, then remove its containers with:

```sh
docker compose down
```

Run Compose commands from `CourseManager/`. The configuration mounts these host paths:

| Host path | Container path | Purpose |
| --- | --- | --- |
| `courses.csv` | `/data/courses.csv` | Course catalog |
| `schedules.csv` | `/data/schedules.csv` | Saved schedules |
| `logs/tomcat/` | `/usr/local/tomcat/logs` | Tomcat logs |

Saved schedules remain in the host CSV file when containers are removed. Saving or deleting a schedule changes that file, including the supplied sample schedules.

## Using the application

1. Browse or filter the catalog and add courses to your selection.
2. Mark sections you cannot attend as unavailable.
3. Set optional scheduling constraints. The daily duration limit counts class time, excluding breaks.
4. Select **Generate Schedules** and review any reported issues.
5. Browse the results and select **Save This Schedule** for a timetable you want to keep.
6. Use the saved schedules panel to view, export, or delete saved entries.

If generation returns no results, relax the constraints or make more sections available. Always review both the issue messages and the courses included in each result.

## Local build and tests

For backend development, use JDK 11 and Maven. From `CourseManager/`:

```sh
# Run backend tests
mvn test

# Run tests, create the WAR, and enforce the coverage threshold
mvn clean verify
```

The Maven configuration sets a minimum **60% instruction coverage** for JaCoCo. After the report phase runs, open `target/site/jacoco/index.html`. Test results are written to `target/surefire-reports/`.

To build the deployable WAR separately:

```sh
mvn clean package
```

The output is `target/ROOT.war`. For a manual deployment, use Tomcat 9 with Java 11, deploy the WAR at the root context, and provide readable `/data/courses.csv` and writable `/data/schedules.csv`. Alternatively, change the `courseCatalogFile` and `savedScheduleFile` context parameters in `src/main/webapp/WEB-INF/web.xml` before building. The frontend uses root-relative API URLs.

Frontend tests require Node.js 18+ and npm. From `CourseManager/frontend-tests/`:

```sh
npm ci
npm test
```

These tests use Vitest and jsdom. Frontend coverage reporting is not configured in the supplied test package.

## Data files

Edit `CourseManager/courses.csv` to change the catalog. Keep the header and use one row per section:

```csv
courseCode,courseName,instructor,sectionId,days,start,end,isFull
CPSC110,Introduction to Programming,Dr. Lang,CPSC110-A,MONDAY|WEDNESDAY,09:00,10:30,false
```

- Use uppercase day names separated by `|`, such as `MONDAY|WEDNESDAY`.
- Write times in 24-hour `HH:mm` format. Use half-hour boundaries for reliable conflict detection with the current scheduling algorithm.
- Set `isFull` to `true` to exclude a section from generation.
- Give each section a unique ID within its course.

The file-backed catalog is read on each catalog request. After editing it, reload the catalog in the browser. If the catalog file was missing when the application started, restore it and restart the application so the file-backed repository is selected.

Saved schedules use this header, with one row per scheduled block:

```csv
id,courseCodes,day,start,end,courseCode,sectionId
```

`courseCodes` contains course codes separated by `|`. Manage saved schedules through the application to keep their rows consistent.

## HTTP API

All paths are relative to `http://localhost:8080`. Requests and responses use JSON, except for text exports.

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/courses` | Retrieve the catalog |
| `POST` | `/schedules/generate` | Generate schedules from selections and constraints |
| `GET` | `/schedules` | List saved schedules |
| `POST` | `/schedules` | Save a schedule; `/schedules/save` is also supported |
| `DELETE` | `/schedules/{id}` | Delete a saved schedule |
| `GET` | `/schedules/export?id={id}` | Download a saved schedule as text |

Example generation request:

```sh
curl -X POST http://localhost:8080/schedules/generate \
  -H 'Content-Type: application/json' \
  -d '{
    "selections": [
      {"courseCode": "CPSC110", "unavailableSectionIds": []},
      {"courseCode": "CPSC210", "unavailableSectionIds": []}
    ],
    "constraints": {
      "earliestStart": "09:00",
      "maxDailyDuration": "PT6H",
      "avoidConsecutive": false,
      "avoidLongBreaks": false
    }
  }'
```

The response contains `schedules` and `issues`. Durations use ISO-8601 strings such as `PT6H` or `PT90M`. To save a generated schedule, send one object from the `schedules` array to `POST /schedules`.

## Project structure

```text
CourseManager/
├── src/main/java/com/csh/
│   ├── dto/          Request and response objects
│   ├── errors/       API error responses
│   ├── listener/     Application initialization
│   ├── model/        Courses, sections, schedules, and preferences
│   ├── repository/   CSV and in-memory storage
│   ├── service/      Catalog, generation, and saved-schedule logic
│   ├── servlet/      HTTP endpoints
│   └── util/         Mapping, time handling, and JSON adapters
├── src/main/webapp/   Frontend assets and servlet configuration
├── src/test/java/    Backend tests
├── frontend-tests/   Frontend tests and npm configuration
├── courses.csv       Sample catalog
├── schedules.csv     Sample saved schedules
├── pom.xml           Maven build configuration
├── Dockerfile
└── docker-compose.yml
```

## Current limitations and troubleshooting

- Generation stops after 20 results; results are not ranked by preference.
- Conflict detection uses 30-minute slots. Some supplied sample sections use quarter-hour times, for which overlap detection can be inaccurate.
- The long-break option checks total idle time within a day's class span against a two-hour threshold during generation, rather than checking each individual gap.
- Unknown courses and courses with no available sections produce issue messages and are skipped. A returned schedule may therefore omit a requested course.
- Saved schedules share one store; there are no user accounts or per-user isolation.
- An empty catalog can indicate a missing or invalid CSV file. Check the file format, mounts, and application logs.
- For file permission errors, ensure the container user can read `courses.csv` and write `schedules.csv` and `logs/tomcat/`. Compose defaults to UID/GID `1000:1000` and accepts `UID`/`GID` environment overrides. On Linux, align those values with the host file ownership.
- If port 8080 is already in use, change the host side of the Compose port mapping, for example to `8081:8080`, and open the corresponding localhost URL.

Use `docker compose logs -f course-scheduling-helper` from `CourseManager/` to inspect startup and runtime errors.

The existing [release notes](release.md) report an `AppContextListenerTest` failure and coverage concerns. Those historical reports are not a current test result; run the test commands above to check your environment.

## Project documents

- [Requirements](Requirements.md)
- [Design specifications](Design%20Specifications.md)
- [Architecture notes](Architecture.md)
- [Project plan](Plan.pdf)
- [Release notes and contributor details](release.md)
- [AI use disclosure](ai_use_disclosure.pdf)
