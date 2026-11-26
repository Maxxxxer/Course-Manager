How to install and use:
Install docker
Install VSCode
Use VSCode to open the file to the CourseManager directory
Go to terminal -> new terminal
Enter "docker compose build"
Enter "docker compose up"
Open your browser and go to http://localhost:8080/

How to run tests and see coverage:
Backend tests (in CourseManager\src\test):
Use IntelliJ IDEA "run with coverage"

Frontend tests (in CourseManager\frontend-tests\tests):
Install Node.js (18+ recommended) with npm
Use VSCode to open the file to the CourseManager\frontend-tests directory
Go to terminal -> new terminal
Enter "npm ci"
Enter "npm test"

Known bugs:
Cannot pass the AppContextListenerTest
Backend test coverage still does not meet expectations; some methods are not covered
Cannot see coverage of frontend tests
The courses and schedules in the project are randomly generated and cannot be integrated with UBC's system. Courses can only be manually entered into a CSV file and cannot be directly imported

Contribution statement:
Yichang Chen:
Created complete page structure with 5 major sections
Designed dark theme with 8 custom color variables
Built comprehensive CSS component library (buttons, forms, cards, grids)
Implemented responsive design for all screen sizes
Delivered: index.html, style.css

Jerry Zhang:
Implemented state management and application architecture
Integrated all 6 REST API endpoints with async/await
Created dynamic UI rendering system (course list, timetable, schedules)
Built event handling for 15+ interactive elements
Delivered: app.js, API integration docs

Max Zhang:
Created 5 Model classes and 8 DTO classes
Implemented Repository pattern with 3 implementations (in-memory, file-based)
Built utility classes: DtoMapper, TimeUtils, GsonFactory
Developed application infrastructure (listeners, error handling)
Delivered: 45+ Java classes, Maven config, unit tests

Yijia Wang:
Implemented 3 Service classes including complex schedule generation algorithm
Created 4 Servlet classes handling 6 REST endpoints
Built Cartesian product algorithm and conflict detection
Implemented constraint validation system
Delivered: 800+ lines of service code, 600+ lines of servlet code, API documentation
