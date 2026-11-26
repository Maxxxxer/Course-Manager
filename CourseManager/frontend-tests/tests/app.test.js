import { describe, it, expect, vi, beforeEach } from "vitest";
import { readFileSync } from "fs";
import { JSDOM } from "jsdom";
import path from "path";
import { pathToFileURL } from "url";

const htmlPath = path.resolve("../src/main/webapp/index.html");
const scriptPath = path.resolve("../src/main/webapp/js/app.js");

function loadDom() {
  const html = readFileSync(htmlPath, "utf-8");
  const dom = new JSDOM(html, { runScripts: "outside-only", url: "http://localhost/" });
  global.window = dom.window;
  global.document = dom.window.document;
  global.HTMLElement = dom.window.HTMLElement;
  global.Node = dom.window.Node;
  global.CustomEvent = dom.window.CustomEvent;
  return dom;
}

describe("frontend interactions", () => {
  beforeEach(() => {
    vi.resetModules();
    global.window = undefined;
    global.document = undefined;
    global.axios = undefined;
  });

  it("adds a course to selections and triggers generation payload", async () => {
    const dom = loadDom();
    dom.window.addEventListener("error", (e) => {
      throw e.error || e.message || e;
    });

    const sampleCourses = [
      {
        code: "CPSC110",
        name: "Intro",
        instructor: "TBD",
        sections: [
          { id: "A1", days: ["MONDAY"], start: "09:00", end: "10:30", isFull: false },
          { id: "A2", days: ["WEDNESDAY"], start: "09:00", end: "10:30", isFull: false },
        ],
      },
    ];

    const generatePayloads = [];

    global.axios = {
      get: vi.fn(async (url) => {
        if (url === "/courses") return { data: sampleCourses };
        if (url === "/schedules") return { data: [] };
        throw new Error("unexpected get " + url);
      }),
      post: vi.fn(async (url, payload) => {
        if (url === "/schedules/generate") {
          generatePayloads.push(payload);
          return {
            data: {
              schedules: [
                {
                  id: "sched-1",
                  courseCodes: ["CPSC110"],
                  blocks: [
                    { day: "MONDAY", start: "09:00", end: "10:30", courseCode: "CPSC110", sectionId: "A1" },
                  ],
                },
              ],
              issues: [],
            },
          };
        }
        if (url === "/schedules") {
          return { data: payload };
        }
        throw new Error("unexpected post " + url);
      }),
      delete: vi.fn(async () => ({ data: {} })),
    };

    await import(pathToFileURL(scriptPath).href);
    dom.window.document.dispatchEvent(new dom.window.Event("DOMContentLoaded"));

    await waitFor(() => global.axios.get.mock.calls.some((c) => c[0] === "/courses"));

    const addBtn = await waitFor(() => dom.window.document.querySelector("[data-add-course='CPSC110']"));
    addBtn.dispatchEvent(new dom.window.MouseEvent("click", { bubbles: true }));

    const selected = await waitFor(() => dom.window.document.querySelector("#selectedCourses .pill"));
    expect(selected.textContent).toContain("CPSC110");

    const generateBtn = dom.window.document.getElementById("generateBtn");
    generateBtn.click();

    await waitFor(() => generatePayloads.length > 0);
    expect(generatePayloads[0].selections[0].courseCode).toBe("CPSC110");
    await waitFor(() => !dom.window.document.getElementById("resultsPanel").classList.contains("hidden"));
  });
});

async function waitFor(checkFn, timeout = 2000, interval = 25) {
  const start = Date.now();
  // eslint-disable-next-line no-constant-condition
  while (true) {
    const result = checkFn();
    if (result) return result;
    if (Date.now() - start > timeout) {
      throw new Error("waitFor timed out");
    }
    await new Promise((resolve) => setTimeout(resolve, interval));
  }
}
