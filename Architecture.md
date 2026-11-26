CourseModel (Model)
Responsibility: Holds catalog data (courses, sections, times, capacity flag).
Resides: Client.
Communicates:
AppController: “set/update catalog list after /courses”.
CourseListView: “provide list to render”.

SelectionAndPrefsModel (Model)
Responsibility: Stores selected courses/sections and user constraints (e.g., no classes before X, avoid back-to-back).
Resides: Client.
Communicates:
AppController: “add/remove selection”, “read prefs for generation”.
ResultsView: “persist last generated set for display”.

CourseListView (View)
Responsibility: Show all courses with an “Add” and “Mark Unavailable” checkbox per section.
Resides: Client.
Communicates:
AppController: “user clicked add/remove/mark”, “request refresh”.

ResultsView (View)
Responsibility: Show generated schedules as simple cards or a basic grid.
Resides: Client.
Communicates:
AppController: “render these results”, “next/previous schedule”.

AppController (Controller)
Responsibility: Orchestrates everything on the client (load catalog, handle clicks, send generate request).
Resides: Client.
Communicates:
Server /courses: GET → receives catalog JSON.
Server /schedules/generate: POST { selections, constraints } → receives { schedules, issues[] }.
CourseModel / SelectionAndPrefsModel / Views: read/write and trigger re-render.
