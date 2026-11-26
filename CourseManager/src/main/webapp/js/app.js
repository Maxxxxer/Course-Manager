(function () {
  const DAY_ORDER = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];
  const HARD_START_MINUTES = 6 * 60; // never show before 06:00
  const HARD_END_MINUTES = 22 * 60; // never show after 22:00
  const BOUNDS_BUFFER_MINUTES = 30;
  const DEFAULT_WINDOW = { start: 8 * 60, end: 18 * 60 };

  const state = {
    courses: [],
    selected: [],
    unavailable: {}, // courseCode -> Set of sectionIds
    filter: "",
    generated: { schedules: [], index: 0, issues: [] },
    saved: [],
    savedPreviewId: null,
    timeBounds: DEFAULT_WINDOW,
  };

  const els = {};

  document.addEventListener("DOMContentLoaded", init);

  // Initialize UI: cache DOM nodes, wire events, and load data.
  function init() {
    cacheElements();
    bindEvents();
    setStatus("Loading courses...");
    loadCourses();
    loadSavedSchedules();
  }

  // Cache frequently used DOM elements to avoid repeated lookups.
  function cacheElements() {
    els.courseList = document.getElementById("courseList");
    els.courseFilter = document.getElementById("courseFilter");
    els.refreshCoursesBtn = document.getElementById("refreshCoursesBtn");
    els.selectedCourses = document.getElementById("selectedCourses");
    els.clearSelectionsBtn = document.getElementById("clearSelectionsBtn");
    els.earliestStart = document.getElementById("earliestStart");
    els.maxDailyHours = document.getElementById("maxDailyHours");
    els.maxDailyMinutes = document.getElementById("maxDailyMinutes");
    els.avoidConsecutive = document.getElementById("avoidConsecutive");
    els.avoidLongBreaks = document.getElementById("avoidLongBreaks");
    els.generateBtn = document.getElementById("generateBtn");
    els.issuesArea = document.getElementById("issuesArea");
    els.resultsPanel = document.getElementById("resultsPanel");
    els.resultsMeta = document.getElementById("resultsMeta");
    els.prevScheduleBtn = document.getElementById("prevScheduleBtn");
    els.nextScheduleBtn = document.getElementById("nextScheduleBtn");
    els.backToEditBtn = document.getElementById("backToEditBtn");
    els.saveScheduleBtn = document.getElementById("saveScheduleBtn");
    els.timetable = document.getElementById("timetable");
    els.scheduleDetails = document.getElementById("scheduleDetails");
    els.savedList = document.getElementById("savedList");
    els.refreshSavedBtn = document.getElementById("refreshSavedBtn");
    els.statusBar = document.getElementById("statusBar");
  }

  // Attach all event listeners for filters, buttons, and saved-schedule controls.
  function bindEvents() {
    els.courseFilter.addEventListener("input", (e) => {
      state.filter = e.target.value.trim().toLowerCase();
      renderCourses();
    });

    els.refreshCoursesBtn.addEventListener("click", () => loadCourses());
    // Removed openSavedBtn (hero scroll) per request.

    els.courseList.addEventListener("click", (e) => {
      const addBtn = e.target.closest("[data-add-course]");
      if (addBtn) {
        addCourse(addBtn.dataset.addCourse);
        return;
      }
    });

    els.clearSelectionsBtn.addEventListener("click", () => {
      state.selected = [];
      state.unavailable = {};
      state.generated = { schedules: [], index: 0, issues: [] };
      renderSelected();
      renderCourses();
      els.resultsPanel.classList.add("hidden");
      setStatus("Selections cleared.");
    });

    els.generateBtn.addEventListener("click", handleGenerate);
    els.prevScheduleBtn.addEventListener("click", () => navigateSchedule(-1));
    els.nextScheduleBtn.addEventListener("click", () => navigateSchedule(1));
    els.backToEditBtn.addEventListener("click", () => {
      els.resultsPanel.classList.add("hidden");
      document.getElementById("selectionPanel").scrollIntoView({ behavior: "smooth" });
    });
    els.saveScheduleBtn.addEventListener("click", saveCurrentSchedule);

    els.refreshSavedBtn.addEventListener("click", () => loadSavedSchedules());

    els.savedList.addEventListener("click", (e) => {
      const viewBtn = e.target.closest("[data-view-saved]");
      const deleteBtn = e.target.closest("[data-delete-saved]");
      const exportBtn = e.target.closest("[data-export-saved]");
      if (viewBtn) {
        viewSaved(viewBtn.dataset.viewSaved);
      } else if (deleteBtn) {
        deleteSaved(deleteBtn.dataset.deleteSaved);
      } else if (exportBtn) {
        exportSaved(exportBtn.dataset.exportSaved);
      }
    });
  }

  // Update status bar text with optional error coloring.
  function setStatus(message, isError = false) {
    els.statusBar.textContent = message;
    els.statusBar.style.color = isError ? "#fecaca" : "#cbd5e1";
  }

  // Fetch courses from backend, derive time bounds, and re-render listings/previews.
  async function loadCourses() {
    try {
      setStatus("Loading courses...");
      const res = await axios.get("/courses", { headers: { Accept: "application/json" } });
      state.courses = Array.isArray(res.data) ? res.data : [];
      state.timeBounds = computeBoundsFromCourses(state.courses);
      renderCourses();
      refreshTimetables();
      setStatus(`Courses refreshed from server (${state.courses.length} courses).`);
    } catch (err) {
      console.error(err);
      setStatus("Failed to load courses. Check the backend service.", true);
    }
  }

  // Render the filtered course list into the catalog panel.
  function renderCourses() {
    const list = document.createDocumentFragment();
    const filter = state.filter;
    const filtered = state.courses.filter((course) => {
      if (!filter) return true;
      const target = `${course.code} ${course.name} ${course.instructor}`.toLowerCase();
      return target.includes(filter);
    });

    if (filtered.length === 0) {
      const empty = document.createElement("div");
      empty.className = "muted";
      empty.textContent = filter ? "No courses match this filter." : "No courses available.";
      list.appendChild(empty);
    } else {
      filtered.forEach((course) => list.appendChild(renderCourseCard(course)));
    }

    els.courseList.replaceChildren(list);
  }

  // Build a single course card with its sections and add-to-list button.
  function renderCourseCard(course) {
    const card = document.createElement("div");
    card.className = "course-card";

    const meta = document.createElement("div");
    meta.className = "course-meta";
    meta.innerHTML = `
      <span class="code">${course.code} — ${course.name ?? "Untitled course"}</span>
      <span class="instructor">${course.instructor || "Instructor TBD"}</span>
    `;

    const sectionList = document.createElement("div");
    sectionList.className = "section-list";
    (course.sections || []).forEach((section) => {
      const sectionEl = document.createElement("div");
      sectionEl.className = "section";
      const isUnavailable = isSectionUnavailable(course.code, section.id);
      const disabled = !!section.isFull;
      const days = Array.from(section.days || []).map((d) => d.slice(0, 3)).join(", ");
      sectionEl.innerHTML = `
        <div class="section-info" title="${disabled ? "Section full" : "Mark as unavailable"}">
          <span class="label-text">${section.id} · ${days} · ${section.start} - ${section.end}</span>
        </div>
        <button type="button" class="unavail-toggle ${isUnavailable ? "active" : ""}" data-toggle-unavail data-course="${course.code}" data-section="${section.id}" title="${isUnavailable ? "Marked unavailable" : "Mark as unavailable"}">
          ✕
        </button>
      `;
      // Only button toggles availability; checkbox removed for cleaner UI.
      const toggleBtn = sectionEl.querySelector("[data-toggle-unavail]");
      toggleBtn?.addEventListener("click", () => {
        const next = !isSectionUnavailable(course.code, section.id);
        toggleUnavailable(course.code, section.id, next);
        renderCourses();
      });
      sectionList.appendChild(sectionEl);
    });

    meta.appendChild(sectionList);

    const actions = document.createElement("div");
    const alreadyAdded = state.selected.includes(course.code);
    const unavailableIds = state.unavailable[course.code] || new Set();
    const hasAvailableSection = (course.sections || []).some((s) => !s.isFull && !unavailableIds.has(s.id));
    const btn = document.createElement("button");
    btn.className = alreadyAdded ? "ghost small" : "primary small";
    btn.dataset.addCourse = course.code;
    btn.textContent = alreadyAdded ? "Added" : "Add to My Courses";
    btn.disabled = alreadyAdded || !hasAvailableSection;
    btn.title = alreadyAdded
      ? "Already in My Courses"
      : hasAvailableSection
      ? "Add this course"
      : "All sections are unavailable/full";
    btn.addEventListener("click", () => addCourse(course.code));
    actions.appendChild(btn);

    card.appendChild(meta);
    card.appendChild(actions);
    return card;
  }

  // Add course code to current selection if not already present.
  function addCourse(courseCode) {
    if (!courseCode || state.selected.includes(courseCode)) return;
    state.selected.push(courseCode);
    renderSelected();
    renderCourses();
    setStatus(`Added ${courseCode} to My Courses.`);
  }

  // Render pills for selected courses along with unavailable counts.
  function renderSelected() {
    const frag = document.createDocumentFragment();
    if (state.selected.length === 0) {
      const empty = document.createElement("div");
      empty.className = "muted";
      empty.textContent = "No courses added yet.";
      frag.appendChild(empty);
    } else {
      state.selected.forEach((code) => {
        const pill = document.createElement("div");
        pill.className = "pill";
        const unavailableCount = state.unavailable[code]?.size || 0;
        pill.innerHTML = `<span>${code}</span> ${unavailableCount ? `<span class="tag warn">${unavailableCount} unavailable</span>` : ""}`;
        const btn = document.createElement("button");
        btn.setAttribute("aria-label", `Remove ${code}`);
        btn.textContent = "✕";
        btn.addEventListener("click", () => removeCourse(code));
        pill.appendChild(btn);
        frag.appendChild(pill);
      });
    }
    els.selectedCourses.replaceChildren(frag);
  }

  // Remove a course from the current selection and refresh UI.
  function removeCourse(code) {
    state.selected = state.selected.filter((c) => c !== code);
    delete state.unavailable[code];
    renderSelected();
    renderCourses();
    setStatus(`Removed ${code} from My Courses.`);
  }

  // Toggle a section’s unavailable flag for a given course.
  function toggleUnavailable(courseCode, sectionId, checked) {
    if (!courseCode || !sectionId) return;
    if (!state.unavailable[courseCode]) {
      state.unavailable[courseCode] = new Set();
    }
    if (checked) {
      state.unavailable[courseCode].add(sectionId);
    } else {
      state.unavailable[courseCode].delete(sectionId);
    }
    renderSelected();
  }

  // Check whether a section is currently marked unavailable.
  function isSectionUnavailable(courseCode, sectionId) {
    const set = state.unavailable[courseCode];
    return set ? set.has(sectionId) : false;
  }

  // Gather UI constraint inputs into a preferences object.
  function buildConstraints() {
    const earliestStart = els.earliestStart.value || null;
    const hours = parseInt(els.maxDailyHours.value, 10);
    const minutes = parseInt(els.maxDailyMinutes.value, 10);
    const maxDailyDuration = toDuration(hours, minutes);
    return {
      earliestStart,
      maxDailyDuration,
      avoidConsecutive: els.avoidConsecutive.checked,
      avoidLongBreaks: els.avoidLongBreaks.checked,
    };
  }

  // Convert hour/minute inputs into an ISO-8601 duration string (e.g., PT6H30M).
  function toDuration(hours, minutes) {
    const h = Number.isFinite(hours) ? hours : 0;
    const m = Number.isFinite(minutes) ? minutes : 0;
    if (h <= 0 && m <= 0) return null;
    const parts = [];
    if (h > 0) parts.push(`${h}H`);
    if (m > 0) parts.push(`${m}M`);
    return `PT${parts.join("")}`;
  }

  // Submit selections/constraints to backend and populate generated schedules.
  async function handleGenerate() {
    if (state.selected.length === 0) {
      renderIssues(["Select at least one course before generating."]);
      return;
    }
    const payload = {
      selections: state.selected.map((code) => ({
        courseCode: code,
        unavailableSectionIds: Array.from(state.unavailable[code] || []),
      })),
      constraints: buildConstraints(),
    };
    try {
      setStatus("Generating schedules...");
      renderIssues([]);
      const res = await axios.post("/schedules/generate", payload, {
        headers: { "Content-Type": "application/json" },
      });
      const data = res.data || {};
      state.generated = {
        schedules: Array.isArray(data.schedules) ? data.schedules : [],
        index: 0,
        issues: Array.isArray(data.issues) ? data.issues : [],
      };
      renderIssues(state.generated.issues);
      renderResults();
      setStatus(`Generation complete. ${state.generated.schedules.length} schedule(s) found.`);
    } catch (err) {
      console.error(err);
      const message = err.response?.data?.message || "Failed to generate schedules.";
      renderIssues([message]);
      setStatus(message, true);
    }
  }

  // Render informational or warning messages in the issues area.
  function renderIssues(list) {
    if (!els.issuesArea) return;
    if (!list || list.length === 0) {
      els.issuesArea.innerHTML = "";
      return;
    }
    const ul = document.createElement("ul");
    list.forEach((item) => {
      const li = document.createElement("li");
      li.textContent = item;
      ul.appendChild(li);
    });
    els.issuesArea.innerHTML = '<strong>Notes</strong>';
    els.issuesArea.appendChild(ul);
  }

  // Display the current schedule index with timetable and details; handle empty states.
  function renderResults() {
    const { schedules, index, issues } = state.generated;
    els.resultsPanel.classList.remove("hidden");
    if (!schedules || schedules.length === 0) {
      els.resultsMeta.textContent = issues.length ? issues.join("; ") : "No schedules found.";
      els.timetable.innerHTML = "";
      els.scheduleDetails.textContent = "Try relaxing constraints or unmarking unavailable sections.";
      disableNavButtons();
      return;
    }
    const schedule = schedules[index];
    els.resultsMeta.textContent = `Showing ${index + 1} of ${schedules.length} ${issues.length ? "· " + issues.join(" · ") : ""}`;
    renderTimetable(els.timetable, schedule.blocks || []);
    renderScheduleDetails(schedule);
    disableNavButtons();
  }

  // Render textual section list sorted by day/start time.
  function renderScheduleDetails(schedule) {
    if (!schedule || !schedule.blocks) {
      els.scheduleDetails.textContent = "No blocks to display.";
      return;
    }
    const list = document.createElement("div");
    list.innerHTML = "<strong>Sections</strong>";
    const items = document.createElement("ul");
    items.style.paddingLeft = "18px";
    const sorted = [...schedule.blocks].sort((a, b) => {
      const dayDiff = DAY_ORDER.indexOf(a.day) - DAY_ORDER.indexOf(b.day);
      if (dayDiff !== 0) return dayDiff;
      return toMinutes(a.start) - toMinutes(b.start);
    });
    sorted.forEach((block) => {
      const li = document.createElement("li");
      li.textContent = `${prettyDay(block.day)} ${block.start}–${block.end} · ${block.courseCode} (${block.sectionId})`;
      items.appendChild(li);
    });
    list.appendChild(items);
    els.scheduleDetails.replaceChildren(list);
  }

  // Move backward/forward through generated schedules.
  function navigateSchedule(step) {
    const total = state.generated.schedules.length;
    if (!total) return;
    state.generated.index = Math.min(total - 1, Math.max(0, state.generated.index + step));
    renderResults();
  }

  // Enable/disable navigation buttons based on current index and total.
  function disableNavButtons() {
    const { index, schedules } = state.generated;
    const total = schedules.length;
    els.prevScheduleBtn.disabled = index <= 0;
    els.nextScheduleBtn.disabled = index >= total - 1 || total === 0;
    els.saveScheduleBtn.disabled = total === 0;
  }

  // Render timetable grid with time/weekday columns and positioned blocks.
  function renderTimetable(target, blocks) {
    target.innerHTML = "";
    if (!blocks || blocks.length === 0) {
      target.textContent = "No schedule generated.";
      return;
    }
    const scheduleBounds = boundsFromBlocks(blocks);
    const bounds = scheduleBounds || state.timeBounds || DEFAULT_WINDOW;
    const daySet = new Set(blocks.map((b) => b.day));
    const baseDays = DAY_ORDER.slice(0, 5);
    const weekendDays = DAY_ORDER.slice(5).filter((day) => daySet.has(day));
    const days = weekendDays.length ? baseDays.concat(weekendDays) : baseDays;

    const grid = document.createElement("div");
    grid.className = "timetable-grid";
    grid.style.setProperty("--day-count", days.length);
    const span = bounds.end - bounds.start;
    const isCompact = target.classList.contains("compact");
    const desiredHeight = isCompact ? 420 : 620; // tighter default vertical span
    const pxPerMinute = Math.max(0.6, desiredHeight / span);
    grid.style.setProperty("--px-per-minute", `${pxPerMinute}px`);
    grid.style.setProperty("--minutes-span", `${span}`);

    const timeCol = document.createElement("div");
    timeCol.className = "time-col";
    timeCol.style.height = `${span * pxPerMinute}px`;
    const labelStart = Math.floor(bounds.start / 30) * 30;
    const labelEnd = Math.ceil(bounds.end / 30) * 30;
    for (let t = labelStart; t <= labelEnd; t += 30) {
      const label = document.createElement("div");
      label.textContent = minutesToTime(t);
      label.style.top = `${(t - bounds.start) * pxPerMinute}px`;
      timeCol.appendChild(label);
    }
    grid.appendChild(timeCol);

    days.forEach((day) => {
      const col = document.createElement("div");
      col.className = "day-col";
      const label = document.createElement("div");
      label.className = "day-label";
      label.textContent = prettyDay(day);
      col.appendChild(label);

      const blockContainer = document.createElement("div");
      blockContainer.className = "day-blocks";

      const dayBlocks = blocks.filter((b) => b.day === day);
      dayBlocks.forEach((block) => {
        const blockEl = document.createElement("div");
        blockEl.className = "block";
        const startRaw = toMinutes(block.start);
        const endRaw = Math.max(startRaw + 30, toMinutes(block.end));
        const start = Math.max(bounds.start, startRaw);
        const end = Math.max(start + 30, Math.min(bounds.end, endRaw));
        const topPx = (start - bounds.start) * pxPerMinute;
        let heightPx = Math.max(24, (end - start) * pxPerMinute);
        if (heightPx >= 70) {
          heightPx = 70; // cap overly tall blocks so they fit comfortably
        }
        blockEl.style.top = `${topPx}px`;
        blockEl.style.height = `${heightPx}px`;
        blockEl.innerHTML = `<span class="title">${block.courseCode} · ${block.sectionId}</span><span class="time">${block.start} – ${block.end}</span>`;
        blockContainer.appendChild(blockEl);
      });
      col.appendChild(blockContainer);
      grid.appendChild(col);
    });
    target.appendChild(grid);
  }

  // Compute earliest/latest times across provided blocks (30m buffer), or null if none.
  function boundsFromBlocks(blocks) {
    let min = Number.POSITIVE_INFINITY;
    let max = Number.NEGATIVE_INFINITY;
    blocks.forEach((b) => {
      min = Math.min(min, toMinutes(b.start));
      max = Math.max(max, toMinutes(b.end));
    });
    const hasBounds = isFinite(min) && isFinite(max) && max > min;
    return hasBounds ? normalizeBounds(min, max) : null;
  }

  // Scan catalog sections to derive default timetable bounds.
  function computeBoundsFromCourses(courses) {
    let min = Number.POSITIVE_INFINITY;
    let max = Number.NEGATIVE_INFINITY;
    (courses || []).forEach((course) => {
      (course.sections || []).forEach((section) => {
        min = Math.min(min, toMinutes(section.start));
        max = Math.max(max, toMinutes(section.end));
      });
    });
    const hasBounds = isFinite(min) && isFinite(max) && max > min;
    return hasBounds ? normalizeBounds(min, max) : DEFAULT_WINDOW;
  }

  // Re-render timetables/previews when course-derived bounds change.
  function refreshTimetables() {
    if (state.generated.schedules.length && !els.resultsPanel.classList.contains("hidden")) {
      renderResults();
    }
    if (state.saved.length) {
      renderSavedList();
    }
  }

  // Convert HH:MM string to total minutes.
  function toMinutes(timeString) {
    if (!timeString) return 0;
    const [h, m] = timeString.split(":").map(Number);
    return h * 60 + (m || 0);
  }

  // Convert total minutes to HH:MM string.
  function minutesToTime(totalMinutes) {
    const h = Math.floor(totalMinutes / 60);
    const m = totalMinutes % 60;
    return `${`${h}`.padStart(2, "0")}:${`${m}`.padStart(2, "0")}`;
  }

  // Shorten day names to three-letter labels.
  function prettyDay(day) {
    return day ? day.slice(0, 3) : "";
  }

  // Normalize bounds within hard limits and 30-minute rounding.
  function normalizeBounds(min, max) {
    if (!isFinite(min) || !isFinite(max)) return { ...DEFAULT_WINDOW };
    const start = Math.max(HARD_START_MINUTES, Math.floor((min - BOUNDS_BUFFER_MINUTES) / 30) * 30);
    const end = Math.min(HARD_END_MINUTES, Math.ceil((max + BOUNDS_BUFFER_MINUTES) / 30) * 30);
    return { start, end };
  }

  // Persist the currently displayed generated schedule.
  async function saveCurrentSchedule() {
    const schedule = state.generated.schedules[state.generated.index];
    if (!schedule) {
      setStatus("No schedule to save.", true);
      return;
    }
    try {
      const res = await axios.post("/schedules", schedule, { headers: { "Content-Type": "application/json" } });
      const saved = res.data;
      setStatus(`Saved schedule ${saved.id || ""}`.trim() + ".");
      loadSavedSchedules();
    } catch (err) {
      console.error(err);
      const message = err.response?.data?.message || "Failed to save schedule.";
      setStatus(message, true);
    }
  }

  // Load all saved schedules from backend and render list.
  async function loadSavedSchedules() {
    try {
      setStatus("Loading saved schedules...");
      const res = await axios.get("/schedules", { headers: { Accept: "application/json" } });
      state.saved = Array.isArray(res.data) ? res.data : [];
      renderSavedList();
      setStatus(`Loaded ${state.saved.length} saved schedule(s).`);
    } catch (err) {
      console.error(err);
      setStatus("Failed to load saved schedules.", true);
    }
  }

  // Render saved schedule rows and inline previews when expanded.
  function renderSavedList() {
    const frag = document.createDocumentFragment();
    if (state.saved.length === 0) {
      const empty = document.createElement("div");
      empty.className = "muted";
      empty.textContent = "No saved schedules yet.";
      frag.appendChild(empty);
    } else {
      state.saved.forEach((sched) => {
        const row = document.createElement("div");
        row.className = "saved-row";
        const meta = document.createElement("div");
        meta.className = "meta";
        meta.innerHTML = `<strong>${sched.id || "Untitled"}</strong><span class="muted">Courses: ${(sched.courseCodes || []).join(", ")}</span>`;
        const actions = document.createElement("div");
        actions.className = "actions";
        const isOpen = state.savedPreviewId === sched.id;
        actions.innerHTML = `
          <button class="ghost small" data-view-saved="${sched.id}">${isOpen ? "Close" : "View"}</button>
          <button class="ghost small" data-export-saved="${sched.id}">Export</button>
          <button class="ghost small" data-delete-saved="${sched.id}">Delete</button>
        `;
        row.appendChild(meta);
        row.appendChild(actions);

        if (isOpen) {
          const preview = document.createElement("div");
          preview.className = "saved-preview-inline";
          const title = document.createElement("h4");
          title.textContent = `Schedule ${sched.id}`;
          const grid = document.createElement("div");
          grid.className = "timetable compact";
          renderTimetable(grid, sched.blocks || []);
          preview.appendChild(title);
          preview.appendChild(grid);
          row.appendChild(preview);
        }
        frag.appendChild(row);
      });
    }
    els.savedList.replaceChildren(frag);
  }

  // Toggle preview visibility for a saved schedule.
  function viewSaved(id) {
    if (state.savedPreviewId === id) {
      state.savedPreviewId = null;
    } else {
      const sched = state.saved.find((s) => s.id === id);
      if (!sched) return;
      state.savedPreviewId = id;
    }
    renderSavedList();
  }

  // Open export endpoint for a saved schedule in a new tab.
  function exportSaved(id) {
    if (!id) return;
    window.open(`/schedules/export?id=${encodeURIComponent(id)}`, "_blank");
  }

  // Delete a saved schedule and refresh list.
  async function deleteSaved(id) {
    if (!id) return;
    try {
      await axios.delete(`/schedules/${encodeURIComponent(id)}`);
      setStatus(`Deleted schedule ${id}.`);
      state.savedPreviewId = state.savedPreviewId === id ? null : state.savedPreviewId;
      loadSavedSchedules();
    } catch (err) {
      console.error(err);
      const message = err.response?.data?.message || "Failed to delete schedule.";
      setStatus(message, true);
    }
  }
})();
