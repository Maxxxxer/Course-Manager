**1. Functional Requirements

*1.1 Home Screen / Course List

FR1.1 The system shall display all available courses for the current semester.

FR1.2 Each course entry shall show:
Course name and code
Instructor name
Section times (days, start, and end times)

FR1.3 Each course shall include a button labeled “Add to My Courses.”

FR1.4 Clicking “Add to My Courses” shall add the course to the user’s course list.

FR1.5 Each section shall include a checkbox labeled “Mark as Unavailable.”

FR1.6 Marking a section as unavailable shall exclude it from schedule generation.

FR1.7 The system shall prevent adding duplicate courses.

*1.2 Course Selection Screen

FR2.1 The system shall list all courses added by the user.

FR2.2 Each listed course shall include a Remove button.

FR2.3 Users shall be able to set scheduling constraints via a sidebar or popup.

FR2.4 The following constraints shall be supported:
Earliest allowed class start time (e.g., no classes before 9:00 a.m.)
Maximum total class duration per day
Option to avoid consecutive classes
Option to avoid long breaks between classes

FR2.5 The screen shall include a “Generate Schedules” button.

FR2.6 The system shall validate that at least one course is selected before generation.

*1.3 Schedule Generation

FR3.1 The system shall generate all valid non-conflicting combinations of selected course sections.

FR3.2 The system shall exclude sections marked as unavailable or full.

FR3.3 The system shall respect all user-defined constraints during generation.

FR3.4 Each valid schedule shall include:
Weekly timetable (Monday–Friday grid)
List of selected courses and section details

FR3.5 The interface shall include:
Next Possible Schedule and Previous Possible Schedule buttons
Back to Edit Courses button
Save This Schedule button

FR3.6 When the user saves a schedule, it shall persist in local or user-specific storage.

*1.4 Error & Feedback Handling

FR4.1 If no valid schedules are found, the system shall display:
“No schedules found matching your preferences.”

FR4.2 The system shall display an error if course data is missing or invalid.

FR4.3 The system shall not crash due to incomplete or incorrect input.

FR4.4 The system shall visually indicate progress or feedback after each major user action.

*1.5 Saved Schedules

FR5.1 The system shall allow users to view all previously saved schedules.

FR5.2 Each saved schedule shall be displayed in the same timetable format.

FR5.3 The user shall be able to export a saved schedule (e.g., as PDF or text).

FR5.4 Users shall be able to delete saved schedules.

**2. Non-Functional Requirements

*2.1 Performance

NFR1.1 Schedule generation for up to 10 courses shall complete within 3 seconds.

NFR1.2 The interface shall update within 1 second after any user action.

*2.2 Usability

NFR2.1 All main features (add, remove, generate, save) shall be accessible in ≤2 clicks.

NFR2.2 The timetable grid shall clearly indicate days, time slots, and overlapping sections.

NFR2.3 All messages and buttons shall use plain, understandable language.

*2.3 Reliability

NFR3.1 The system shall not lose user data during schedule generation or navigation.

NFR3.2 Saved schedules shall persist after restarting the application.

*2.4 Compatibility

NFR4.1 The system shall run on major browsers (Chrome, Firefox, Edge).

NFR4.2 The backend shall be implemented in Java, and communicate via JSON.

NFR4.3 The frontend shall use HTML, CSS, and JavaScript.

*2.5 Maintainability

NFR5.1 The system shall use modular code structure separating:
Data management
Constraint checking
User interface

NFR5.2 Each module shall include comments describing class and method functionality.

**3. Data Requirements

DR1.1 Each course entry shall include:
Name, code, instructor, list of sections
Each section: days, start/end time, availability status

DR1.2 User preferences shall include earliest start time, max daily duration, and boolean flags for consecutive or long-break avoidance.

DR1.3 All course and user data shall be stored in JSON format.

**4. Testing Requirements

TR1.1 Verify that courses and sections are displayed correctly.

TR1.2 Verify that unavailable or conflicting sections are excluded from valid schedules.

TR1.3 Verify that user constraints are respected in all generated schedules.

TR1.4 Verify that valid schedules are displayed correctly in the timetable.

TR1.5 Verify that saved schedules persist and can be exported or deleted.
