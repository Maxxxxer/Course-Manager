#Problem
During course registration, students frequently encounter prerequisite failures, time collisions, and full sections. Existing Workday systems surface errors only at submission, lack personalized planning, and provide little transparency about waitlists or viable alternatives.

#Solution:
Overview

The Course Scheduling Helper is an interactive software application designed to simplify the course selection and scheduling process for college students. The system enables users to browse available courses, select their desired classes, specify personal scheduling preferences, and automatically generate valid schedule combinations.

Interaction Flow

#Home Screen / Course List
Displays all available courses for the semester.

Each course entry includes:
Course name and code (e.g., “CPEN221 – Software Development”)
Section times (days, start and end times)
Instructor

Buttons:
“Add to My Courses” 

Checkbox under each section:
"Mark as Unaviliable"


#Course Selection Screen
Lists all courses the user has added.

Allows removal of unwanted courses.

A sidebar or popup allows users to set constraints:
No classes before a specific time (e.g., no 8 a.m. classes)
Maximum daily class duration
Avoid consecutive classes or long breaks

Button: “Generate Schedules”


Schedule Generation
The system processes all selected courses and filters sections according to:
Time conflicts
User-defined constraints

Displays one of the possible valid schedule combinations.

Each schedule preview includes:
Weekly timetable layout (grid view, Monday–Friday)
List of courses and sections used

Button:"Next Possible Schedule" "Previous Possible Schedule" “Back to Edit Courses” "Save This Schedule"


Error and Feedback Handling
If no valid schedule is found:
Message displayed: “No schedules found matching your preferences.”

Saved Schedules Screen
Allows users to view and export previously generated schedules.
