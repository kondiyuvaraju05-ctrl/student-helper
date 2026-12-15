# STUDENT HELPER – ACADEMIC MANAGEMENT APPLICATION
## Complete Software Requirements Specification & Project Documentation

---

### Document Control & Project Metadata

| Field | Details |
|---|---|
| **Project Title** | Student Helper – Academic Management Application |
| **Document Type** | Complete Internship Project Report & Software Requirements Specification (SRS) |
| **Version** | 1.0 (Final Release) |
| **Platform** | Android Mobile Operating System (API 24+ / Android 7.0 Nougat to Android 16) |
| **Reference Design Stack** | Java, XML, Android SDK, SQLite, RecyclerView, Material Design Cards |
| **Database Engine** | Local Relational SQLite (`student_helper.db`) |
| **Development Environment** | Android Studio & Gradle Build System |
| **Developer** | Yuvaraju Kondi |
| **Organization** | Sysslan IT Solutions |
| **Project Category** | Android Development Internship Project |

---

# Preliminary Pages

## Certificate of Project Completion

> This is to certify that the Android Development Internship Project entitled **"Student Helper – Academic Management Application"** has been successfully designed, developed, and documented by **Yuvaraju Kondi** during the Android Development Internship program at **Sysslan IT Solutions**.
>
> The work embodied in this report represents an original effort in designing and implementing a modular, offline-first academic management mobile application for Android devices.
>
> **Internship Supervisor:** ___________________________  
> **Organization:** Sysslan IT Solutions  
> **Date:** ___________________________  
> **Signature & Seal:** ___________________________

---

## Student Declaration

> I, **Yuvaraju Kondi**, hereby declare that the project report titled **"Student Helper – Academic Management Application"** submitted to **Sysslan IT Solutions** is a genuine record of work carried out by me during my Android Development Internship. All requirements, architectural designs, database schemas, user interface workflows, and test validations documented herein have been prepared in accordance with software engineering standards.
>
> **Developer Name:** Yuvaraju Kondi  
> **Signature:** ___________________________  
> **Date:** ___________________________

---

## Acknowledgment

I would like to express my sincere gratitude to **Sysslan IT Solutions** for providing the opportunity, mentorship, and technical environment necessary to undertake this Android Development Internship project. I am deeply thankful to my project mentor and team leads for their constructive guidance across requirements engineering, UI/UX design, SQLite persistence modeling, and quality assurance. Finally, I extend my appreciation to my peers and family for their encouragement and valuable user feedback during prototype testing.

---

## Abstract

Modern students juggle weekly class lectures, laboratory sessions, examination schedules, project deadlines, and daily academic tasks across fragmented notebooks and disconnected apps. **Student Helper** is an offline-first Android mobile application engineered to unify daily academic planning into a single, reliable workspace.

The application delivers three cohesive functional modules—**Timetable Management**, **Exam Schedule Management**, and **Reminder Management**—accessible from a centralized Home Dashboard following a branded Splash Screen launch sequence. Every record is stored persistently on-device inside a structured relational **SQLite** database (`student_helper.db`) across three dedicated tables (`timetable`, `exams`, and `reminders`). Strict input validation guards against empty subjects, invalid dates, and inconsistent time intervals, while chronological sorting ensures students always see their next classes and upcoming exams first. Designed with a clean, layered architecture and responsive Material Design card interfaces, Student Helper operates completely without internet connectivity, offering fast performance, zero external data exposure, and a clear foundation for future cloud and notification extensions.

---

## Table of Contents

1. Executive Summary  
2. Background, Problem Statement & Feasibility Analysis  
3. Product Vision & Project Objectives  
4. Project Scope & Release Boundaries  
5. User Requirements & Stakeholder Analysis  
6. Functional Requirements Specification (FR-01 to FR-10)  
7. Non-Functional Requirements Specification  
8. Technology Stack & Selection Rationale  
9. Application Architecture & Navigation Design  
10. Database Design & SQLite Schema Specification  
11. User Journeys, Workflows & Data Flow Diagrams  
12. UI/UX Screen Design Requirements & Component Specs  
13. Input Validation & Error Handling Specification  
14. Testing Strategy, Test Cases & Acceptance Criteria  
15. Development Lifecycle, Delivery Plan & Deliverables  
16. Risks, Mitigation Plan & Assumptions  
17. Future Enhancements Roadmap  
18. Project Completion Record & Sign-Off  
19. Project Folder Structure  
20. Package & File Responsibilities  
21. Screen-to-Layout File Mapping  
22. Database & Data Flow Architecture  
23. Final Architecture Summary & Conclusion  
24. Appendices (Glossary, Build Guide, User Manual, References)  

---

# 1. Executive Summary

**Student Helper** is a dedicated Android-based academic management application built to help school, college, and university students organize and track their day-to-day academic obligations from one centralized mobile interface.

Rather than forcing students to switch between paper diaries, photo galleries of class timetables, calendar apps, and generic sticky notes, Student Helper brings together the three essential pillars of student productivity:

1. **Timetable Management:** Create, organize, and inspect weekly class schedules filtered cleanly by day of the week, with exact start times, end times, and automatic chronological ordering.
2. **Exam Schedule Management:** Record upcoming examination subjects and dates, automatically sorted in chronological order so the nearest exam is always immediately visible.
3. **Reminder Management:** Capture academic deadlines, assignment submissions, and study tasks with target dates, review them at a glance, and delete completed or obsolete items effortlessly.

The system architecture uses **Java** for application logic (with modern Kotlin/Jetpack Compose compatibility in Android Studio environments), **XML** for structured user interface design, and **SQLite** for fast, reliable, device-local relational data persistence. Because the initial release operates entirely offline, students experience instantaneous load times, zero account-creation friction, and complete privacy over their academic records.

---

# 2. Background, Problem Statement & Feasibility Analysis

## 2.1 Background

Throughout an academic term, students routinely manage a high volume of recurring and deadline-driven activities: daily lectures across shifting weekdays, mid-semester and final examinations, lab submissions, seminar presentations, and assignment deadlines.

Historically, students rely on ad-hoc methods such as physical notebooks, screenshots of noticeboards, messaging apps, or multiple unrelated calendar and note-taking applications. As course loads increase, these fragmented approaches break down—leading to missed classes, last-minute exam cramming, forgotten assignment deadlines, and avoidable academic stress.

Because Android smartphones are nearly ubiquitous among students, a lightweight, purpose-built Android application provides an ideal pocket companion for daily academic coordination.

## 2.2 Problem Statement

Analysis of everyday student workflows identifies five recurring pain points:

1. **Difficulty Remembering Daily Class Schedules:** Rotating lecture times and weekday-specific timetables make it easy to confuse rooms, timings, or subject sequences—especially early in a semester.
2. **Missing Important Examination Dates:** Exam schedules are frequently distributed weeks in advance via static PDFs or bulletin boards without chronological tracking.
3. **Forgetting Academic Tasks and Deadlines:** Assignment due dates and project milestones are easily overlooked when buried among general personal notes.
4. **Information Fragmentation Across Multiple Platforms:** Keeping timetables in gallery images, exams in spreadsheets, and reminders in chat notes wastes time and creates inconsistency.
5. **Slow Access to Organized Academic Data:** Students need sub-second access between classes without waiting for internet connectivity, logins, or cluttered menus.

## 2.3 Proposed Solution

**Student Helper** resolves these challenges by delivering a unified, offline-ready Android application featuring:

- A clean **Home Dashboard** acting as a single command center to all three academic modules.
- Dedicated **day-filtered Timetable**, **chronologically sorted Exam Schedule**, and **actionable Reminder** screens.
- **Persistent local SQLite storage** guaranteeing that all entered academic records survive app closures and device restarts.
- **Strict input validation** preventing malformed entries, empty labels, and invalid time ranges before database writes occur.

## 2.4 Feasibility Study

- **Technical Feasibility:** Built entirely on mature, officially supported Android SDK components (Activities/Screens, RecyclerView/Lazy Lists, Material Cards, SQLiteOpenHelper / Room SQLite), requiring no external servers or paid APIs.
- **Operational Feasibility:** Designed around intuitive student mental models (Days of the Week, Chronological Exam Lists, Simple Check/Delete Reminders), requiring zero user training.
- **Economic Feasibility:** Zero licensing, hosting, or cloud infrastructure costs; developed using free, industry-standard tools (Android Studio, Android SDK, Gradle, Git).

---

# 3. Product Vision & Project Objectives

## 3.1 Product Vision

To create a dependable, clutter-free, and student-centric Android application that streamlines daily academic organization, reduces missed deadlines, and empowers students to plan their studies with confidence.

## 3.2 Project Objectives

| Objective ID | Objective Statement | Measurable Success Indicator |
|---|---|---|
| **OBJ-01** | Build a user-friendly Android mobile application | Intuitive navigation within ≤ 2 taps from Home Dashboard to any module |
| **OBJ-02** | Centralize core academic planning | Timetable, Exams, and Reminders unified in one app |
| **OBJ-03** | Enable structured weekly timetable management | Users can add, validate, and filter classes by all 7 weekdays |
| **OBJ-04** | Maintain chronologically sorted exam schedules | Exams automatically display in ascending `exam_date` order |
| **OBJ-05** | Provide academic reminder management | Users can create, view, and delete reminders cleanly |
| **OBJ-06** | Guarantee local data persistence with SQLite | 100% of saved records remain intact after full app restart |
| **OBJ-07** | Implement smooth inter-screen navigation | Zero broken transitions or orphaned back-stack states |
| **OBJ-08** | Deliver a responsive, consistent UI | Clean layouts across standard phone and tablet screen sizes |

---

# 4. Project Scope & Release Boundaries

## 4.1 In-Scope Features (Version 1.0)

The Version 1.0 release encompasses ten foundational capabilities:

1. **Splash Screen:** Displays application branding, logo, name, and tagline upon launch before smoothly transitioning to the Home Dashboard.
2. **Home Dashboard:** Presents a welcoming overview and direct navigation cards to Timetable, Exam Schedule, and Reminders.
3. **Timetable Management:** Organizes classes across days of the week (Monday through Sunday).
4. **Add and View Timetable:** Allows entering subject name, weekday, start time, and end time, and viewing saved subjects filtered by selected day.
5. **Exam Schedule Management:** Tracks upcoming examinations in a dedicated module.
6. **Add and View Exams:** Allows entering subject name and examination date, displayed in chronological date order.
7. **Reminder Management:** Organizes academic to-dos and deadlines.
8. **Add and Delete Reminders:** Allows creating reminders with title and date, viewing saved entries, and deleting completed or unwanted reminders.
9. **Local SQLite Database Storage:** Persists all user data reliably in `student_helper.db` on the device.
10. **Comprehensive Input Validation:** Validates required text inputs, date selections, and chronological time intervals (`end_time > start_time`) with clear feedback messages.

## 4.2 Out-of-Scope Features (Deferred to Future Releases)

To maintain focused delivery and high reliability in v1.0, the following features are explicitly excluded:

- Online student authentication, login, and account registration.
- Cloud database synchronization and multi-device data replication.
- Role-based Teacher and Administrator web/mobile dashboards.
- Online examination proctoring or quiz submission engines.
- AI-powered study recommendations or analytics.
- Background alarm/push notification scheduling via WorkManager/AlarmManager.

---

# 5. User Requirements & Stakeholder Analysis

## 5.1 Primary User Persona

- **Persona:** College / High-School Student (Age 15–25)
- **Context of Use:** Checking next class between lectures, verifying upcoming midterm dates while studying, quickly logging a newly announced assignment deadline in class.
- **Technical Proficiency:** Comfortable with everyday Android navigation patterns (taps, tabs, floating action buttons, date/time pickers).
- **Connectivity Context:** Frequently offline in lecture halls, basements, or transit—offline reliability is mandatory.

## 5.2 Core User Stories

| Story ID | User Story |
|---|---|
| **US-01** | As a student, I want to launch the app and immediately land on a clear Home Dashboard so I can jump into any academic module without friction. |
| **US-02** | As a student, I want to add subjects with weekday, start time, and end time so my weekly schedule is structured accurately. |
| **US-03** | As a student, I want to switch between days of the week on the Timetable screen so I only see the classes relevant to that day. |
| **US-04** | As a student, I want to record examination subjects and dates so I never lose track of upcoming tests. |
| **US-05** | As a student, I want my exams sorted automatically by date so the most urgent exam always appears first. |
| **US-06** | As a student, I want to add academic reminders with a title and target date so I remember assignments and project milestones. |
| **US-07** | As a student, I want to delete completed or irrelevant reminders to keep my task list clean. |
| **US-08** | As a student, I want my saved classes, exams, and reminders to stay available every time I reopen the app. |

## 5.3 User Quality Expectations

- **Effortless Navigation:** Predictable top app bars, back buttons, and module tabs.
- **Immediate Clarity:** Uncluttered cards with clear hierarchy between titles, dates, and time ranges.
- **Fast Response:** Instantaneous screen transitions and local SQLite reads/writes.
- **Data Integrity:** Zero silent data loss and accurate storage of every submitted form.
- **Actionable Feedback:** Clear inline error messages for invalid input and helpful empty-state guidance when a module has no records yet.

---

# 6. Functional Requirements Specification

## FR-01: Splash Screen
- **Priority:** High
- **Description:** Upon application launch, the system shall present a branded Splash Screen featuring the Student Helper logo, application title, and tagline, then automatically navigate to the Home Dashboard.
- **Acceptance Rule:** Splash transitions cleanly without remaining on the back stack (pressing Back on Home exits the app rather than returning to Splash).

## FR-02: Home Dashboard
- **Priority:** High
- **Description:** The Home Dashboard shall display a welcome greeting and clearly labeled interactive navigation cards for **Timetable**, **Exams**, and **Reminders**, along with summary indicators of saved records.

## FR-03: Timetable Management (Create)
- **Priority:** High
- **Description:** Users shall be able to add a new class entry specifying `subject_name`, `day` (Monday–Sunday), `start_time`, and `end_time`.
- **Validation Rule:** Reject empty subject names, missing selections, or any entry where `end_time <= start_time`.

## FR-04: Timetable Display (Read & Filter)
- **Priority:** High
- **Description:** The Timetable screen shall display day selection tabs and list all saved subjects for the selected day ordered chronologically by `start_time`. When no classes exist for a day, a friendly empty-state view shall appear.

## FR-05: Exam Management (Create)
- **Priority:** High
- **Description:** Users shall be able to add new examination entries specifying `subject_name` and `exam_date` using a structured date selector.

## FR-06: Exam Chronological Sorting (Read & Sort)
- **Priority:** High
- **Description:** The Exam Schedule screen shall retrieve and display all examination entries sorted chronologically in ascending order (`ORDER BY exam_date ASC`), ensuring the soonest exams appear at the top.

## FR-07: Reminder Management (Create)
- **Priority:** High
- **Description:** Users shall be able to create academic reminders with a `title` and `reminder_date`.

## FR-08: Reminder Display (Read)
- **Priority:** High
- **Description:** The Reminders screen shall display all saved reminders in an organized scrollable list showing each reminder's title and date, or an empty-state prompt when none exist.

## FR-09: Reminder Deletion (Delete)
- **Priority:** High
- **Description:** Users shall be able to delete any completed or unwanted reminder from the list, permanently removing the record from the local SQLite database and updating the UI immediately.

## FR-10: Local Data Persistence
- **Priority:** Critical
- **Description:** All timetable, exam, and reminder operations shall persist to the on-device SQLite database (`student_helper.db`) so records survive application termination and device reboots.

---

# 7. Non-Functional Requirements Specification

## 7.1 Usability
- All primary interactive touch targets shall meet or exceed **48dp × 48dp** per Android accessibility guidelines.
- Screen titles, labels, icons, and empty-state guidance shall use plain, unambiguous student-friendly phrasing.

## 7.2 Performance
- Cold application startup to Home Dashboard shall complete smoothly under 2 seconds (including Splash animation).
- Local SQLite read, insert, and delete queries shall execute asynchronously off the UI thread and complete in under 100 milliseconds for typical student datasets (< 500 records).

## 7.3 Reliability
- Database operations shall execute atomically without corrupting tables during sudden app termination.
- Form validation shall prevent invalid inputs from causing runtime exceptions or crashes.

## 7.4 Maintainability
- Source code shall adhere strictly to a modular layered structure separating UI screens, state/business logic, data access helpers/DAOs, and model classes.

## 7.5 Compatibility
- Supports Android 7.0 (API Level 24) through the latest Android SDK targets, covering > 98% of active Android smartphones.

## 7.6 Responsiveness
- Layouts shall avoid hardcoded pixel dimensions, dynamically adapting across compact phones, tall aspect ratios, foldables, and tablet viewports using constraint/flexible width rules and safe window insets.

## 7.7 Data Security & Privacy
- All student data is stored exclusively inside Android's sandboxed application-private internal storage (`/data/data/<package>/databases/student_helper.db`).
- No internet permissions, external analytics trackers, or third-party data exports are used in Version 1.0, preventing unauthorized exposure to other applications.

---

# 8. Technology Stack & Selection Rationale

## 8.1 Technology Stack Matrix

| Component | Technology | Role & Purpose |
|---|---|---|
| **Programming Language** | Java (reference spec) / Kotlin | Core application logic, input validation, and lifecycle management |
| **UI Framework** | XML Layouts / Material Design 3 | Structured screen layouts, cards, typography, and theme consistency |
| **Platform SDK** | Android SDK | Native mobile runtime, Activity/Screen lifecycle, Date/Time pickers |
| **Local Database** | SQLite (`student_helper.db`) | Embedded relational database for offline CRUD persistence |
| **List Rendering** | RecyclerView / LazyColumn | Memory-efficient scrolling lists for classes, exams, and reminders |
| **Card UI** | CardView / Material Cards | Visual grouping of subjects, exam dates, and reminders |
| **Navigation** | Android Intents / Navigation Graph | Smooth screen-to-screen routing and backstack control |
| **Build System** | Gradle | Dependency resolution, resource compilation, and APK/AAB packaging |
| **IDE** | Android Studio | Code editing, layout previewing, debugging, and emulator testing |
| **Version Control** | Git & GitHub | Source tracking, branching, and submission archiving |

## 8.2 Technology Selection Rationale

- **Android Native Stack:** Delivers optimal battery efficiency, native date/time pickers, smooth 60fps scrolling, and full offline dependability.
- **SQLite:** Embedded directly in Android with zero external daemon overhead, ACID transaction safety, and native SQL `ORDER BY` / `WHERE` support for day filtering and chronological exam sorting.
- **Material Card Architecture:** Visually separates heterogeneous academic records (time ranges, dates, titles) for rapid scanning between classes.

## 8.3 Architectural Approach

The application enforces a clean **four-layer modular architecture**:

1. **Presentation Layer:** Activities / Screens, XML layouts, and list adapters responsible solely for rendering state and capturing user events.
2. **Business Logic & Validation Layer:** Input sanitizers, time-range validators, chronological sorters, and ViewModel/Controller state coordinators.
3. **Data Access Layer:** `DatabaseHelper` / Room DAO & Repository classes encapsulating all parameterized SQL queries (`INSERT`, `SELECT`, `UPDATE`, `DELETE`).
4. **Storage Layer:** On-device relational SQLite database file (`student_helper.db`).

---

# 9. Application Architecture & Navigation Design

## 9.1 High-Level System Architecture

```text
+-------------------------------------------------------------------+
|                         PRIMARY USER (Student)                    |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                        PRESENTATION LAYER                         |
|   [Splash Screen] -> [Home Dashboard]                             |
|       |-> [Timetable Screen] <-> [Add Timetable Screen]           |
|       |-> [Exam Screen]      <-> [Add Exam Screen]                |
|       |-> [Reminder Screen]  <-> [Add Reminder Screen]            |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                BUSINESS LOGIC & VALIDATION LAYER                  |
|   - Subject / Title Non-Empty Validator                           |
|   - Time Range Validator (end_time > start_time)                  |
|   - ISO Date Validator & Chronological Exam Sorter                |
|   - Weekday Filter & Countdown Calculator                         |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                        DATA ACCESS LAYER                          |
|   DatabaseHelper / Room DAOs & Repository                         |
|   - Timetable Operations (Insert / Select by Day / Delete)        |
|   - Exam Operations      (Insert / Select Ordered / Delete)       |
|   - Reminder Operations  (Insert / Select All / Delete)           |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                          STORAGE LAYER                            |
|                  SQLite Database (student_helper.db)              |
|        [ timetable ]        [ exams ]        [ reminders ]        |
+-------------------------------------------------------------------+
```

## 9.2 Module Architecture

- **Module 1 – Home Dashboard:** Entry hub displaying greeting, summary counters, and navigation cards to Timetable, Exams, and Reminders.
- **Module 2 – Timetable Management:** Manages weekday selection, subject listing, class timing display, validation, and creation/removal of lecture entries.
- **Module 3 – Exam Management:** Manages upcoming exam creation, chronological date ordering, countdown display, and deletion.
- **Module 4 – Reminder Management:** Manages creation, display, completion tracking, and deletion of academic reminders.
- **Module 5 – Database Management:** Centralizes SQLite schema creation, version management, parameterized queries, and error-safe record persistence.

## 9.3 Application Navigation Flow

```text
[Splash Screen]
       | (auto-transition, removed from backstack)
       v
[Home Dashboard]
   |------> [Timetable Screen] ------> [Add Timetable Screen]
   |------> [Exam Screen]      ------> [Add Exam Screen]
   |------> [Reminder Screen]  ------> [Add Reminder Screen]
```

## 9.4 Core Architectural Principles

- **Separation of Concerns:** UI screens never construct raw SQL strings; every database call routes through `DatabaseHelper` / Repository methods.
- **Single Source of Truth:** Screens observe records stored in SQLite so every insert or delete immediately reflects across both module lists and Home Dashboard counters.
- **Parameterized Queries:** All SQL queries use bound parameters (`?`) to prevent malformed string errors and SQL injection.

---

# 10. Database Design & SQLite Schema Specification

## 10.1 Database Overview

- **Database Engine:** SQLite 3 (Android built-in via Jetpack Room)
- **Database File Name:** `student_helper.db`
- **Database Version:** `4` (with incremental migrations `1 -> 2 -> 3 -> 4`)
- **Tables:** `timetable`, `exams`, `reminders`, `study_materials`

## 10.2 Entity-Relationship Overview

The four tables model independent academic domains with zero destructive migrations and exact epoch alarm metadata persisted directly inside `exams` and `reminders` so local `AlarmManager` notifications survive app restarts and device reboots (`BOOT_COMPLETED`).

```text
+-------------------------+    +--------------------------------+    +--------------------------------+
|        timetable        |    |             exams              |    |           reminders            |
+-------------------------+    +--------------------------------+    +--------------------------------+
| PK id           INTEGER |    | PK id                  INTEGER |    | PK id                  INTEGER |
|    subject_name TEXT    |    |    subject_name        TEXT    |    |    title               TEXT    |
|    day          TEXT    |    |    exam_date           TEXT    |    |    reminder_date       TEXT    |
|    start_time   TEXT    |    |    exam_time           TEXT    |    |    reminder_time       TEXT    |
|    end_time     TEXT    |    |    alarm_trigger_millis INTEGER|    |    alarm_trigger_millis INTEGER|
|    room         TEXT    |    |    is_alarm_enabled    INTEGER |    |    is_alarm_enabled    INTEGER |
+-------------------------+    |    lead_time_minutes   INTEGER |    |    lead_time_minutes   INTEGER |
                               |    notes               TEXT    |    |    is_completed        INTEGER |
                               +--------------------------------+    +--------------------------------+

+--------------------------------+
|        study_materials         |
+--------------------------------+
| PK id                  INTEGER |
|    title               TEXT    |
|    subject_name        TEXT    |
|    category            TEXT    |
|    file_name           TEXT    |
|    local_file_path     TEXT    |
|    mime_type           TEXT    |
|    file_size_bytes     INTEGER |
|    added_date          TEXT    |
+--------------------------------+
```

## 10.3 Table Specifications

### Table 1: `timetable`

| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | Unique class entry identifier |
| `subject_name` | `TEXT` | `NOT NULL` | Name of the academic subject |
| `day` | `TEXT` | `NOT NULL` | Day of the week (`Monday`–`Sunday`) |
| `start_time` | `TEXT` | `NOT NULL` | Class start time in `HH:mm` 24-hour format |
| `end_time` | `TEXT` | `NOT NULL` | Class end time in `HH:mm` 24-hour format |
| `room` | `TEXT` | `NOT NULL DEFAULT ''` | Optional classroom or lab identifier |

### Table 2: `exams`

| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | Unique exam identifier |
| `subject_name` | `TEXT` | `NOT NULL` | Examination subject title |
| `exam_date` | `TEXT` | `NOT NULL` | Exam date in ISO-8601 `YYYY-MM-DD` format for chronological sorting |
| `exam_time` | `TEXT` | `NOT NULL DEFAULT '09:00'` | Exact exam start time in 24-hour `HH:mm` format |
| `alarm_trigger_millis` | `INTEGER` | `NOT NULL DEFAULT 0` | Exact UTC epoch timestamp (ms) used for `AlarmManager` scheduling |
| `is_alarm_enabled` | `INTEGER` | `NOT NULL DEFAULT 1` | Local notification alarm toggle (`1` = active, `0` = muted) |
| `lead_time_minutes` | `INTEGER` | `NOT NULL DEFAULT 60` | Early heads-up alert lead time in minutes (`0`, `15`, `30`, or `60`) |
| `notes` | `TEXT` | `NOT NULL DEFAULT ''` | Optional syllabus or hall notes |

### Table 3: `reminders`

| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | Unique reminder identifier |
| `title` | `TEXT` | `NOT NULL` | Short description of academic task/deadline |
| `reminder_date` | `TEXT` | `NOT NULL` | Target reminder date in ISO-8601 `YYYY-MM-DD` format |
| `reminder_time` | `TEXT` | `NOT NULL DEFAULT '09:00'` | Exact reminder time in 24-hour `HH:mm` format |
| `alarm_trigger_millis` | `INTEGER` | `NOT NULL DEFAULT 0` | Exact UTC epoch timestamp (ms) used for `AlarmManager` scheduling |
| `is_alarm_enabled` | `INTEGER` | `NOT NULL DEFAULT 1` | Local notification alarm toggle (`1` = active, `0` = muted) |
| `lead_time_minutes` | `INTEGER` | `NOT NULL DEFAULT 0` | Optional early alert lead time in minutes (`0`, `15`, `30`, or `60`) |
| `is_completed` | `INTEGER` | `NOT NULL DEFAULT 0` | Completion state (`0` = active, `1` = completed; cancels active alarm when completed) |

### Table 4: `study_materials`

| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | Unique study file identifier |
| `title` | `TEXT` | `NOT NULL` | Display title of the study resource |
| `subject_name` | `TEXT` | `NOT NULL` | Associated academic subject |
| `category` | `TEXT` | `NOT NULL` | Resource type (Lecture Notes, PDF Book, Slides, Past Papers, etc.) |
| `file_name` | `TEXT` | `NOT NULL` | Original uploaded filename |
| `local_file_path` | `TEXT` | `NOT NULL` | Sandboxed path inside app-private offline storage |
| `mime_type` | `TEXT` | `NOT NULL` | Resolved MIME type (e.g., `application/pdf`, `image/jpeg`) |
| `file_size_bytes` | `INTEGER` | `NOT NULL` | File size in bytes |
| `added_date` | `TEXT` | `NOT NULL` | Upload date in ISO-8601 `YYYY-MM-DD` format |

## 10.4 SQLite DDL Creation Scripts

```sql
CREATE TABLE IF NOT EXISTS timetable (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    subject_name TEXT NOT NULL,
    day TEXT NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL,
    room TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS exams (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    subject_name TEXT NOT NULL,
    exam_date TEXT NOT NULL,
    exam_time TEXT NOT NULL DEFAULT '09:00',
    alarm_trigger_millis INTEGER NOT NULL DEFAULT 0,
    is_alarm_enabled INTEGER NOT NULL DEFAULT 1,
    lead_time_minutes INTEGER NOT NULL DEFAULT 60,
    notes TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS reminders (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    title TEXT NOT NULL,
    reminder_date TEXT NOT NULL,
    reminder_time TEXT NOT NULL DEFAULT '09:00',
    alarm_trigger_millis INTEGER NOT NULL DEFAULT 0,
    is_alarm_enabled INTEGER NOT NULL DEFAULT 1,
    lead_time_minutes INTEGER NOT NULL DEFAULT 0,
    is_completed INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS study_materials (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    title TEXT NOT NULL,
    subject_name TEXT NOT NULL,
    category TEXT NOT NULL,
    file_name TEXT NOT NULL,
    local_file_path TEXT NOT NULL,
    mime_type TEXT NOT NULL,
    file_size_bytes INTEGER NOT NULL,
    added_date TEXT NOT NULL
);
```

## 10.5 Standard Database Operations (CRUD & Alarm Scheduling)

```sql
-- 1. Retrieve Timetable for Selected Day (Chronological by Start Time)
SELECT id, subject_name, day, start_time, end_time, room
FROM timetable
WHERE day = ?
ORDER BY start_time ASC, id ASC;

-- 2. Retrieve Exams Chronologically by Date & Exact Time
SELECT id, subject_name, exam_date, exam_time, alarm_trigger_millis,
       is_alarm_enabled, lead_time_minutes, notes
FROM exams
ORDER BY exam_date ASC, exam_time ASC, id ASC;

-- 3. Insert New Exam with Exact Time & Local Alarm Metadata
INSERT INTO exams (
    subject_name, exam_date, exam_time, alarm_trigger_millis,
    is_alarm_enabled, lead_time_minutes, notes
) VALUES (?, ?, ?, ?, ?, ?, ?);

-- 4. Retrieve All Reminders Ordered by Completion, Date, and Exact Time
SELECT id, title, reminder_date, reminder_time, alarm_trigger_millis,
       is_alarm_enabled, lead_time_minutes, is_completed
FROM reminders
ORDER BY is_completed ASC, reminder_date ASC, reminder_time ASC, id DESC;

-- 5. Retrieve Active Reminders for Post-Boot Alarm Rescheduling
SELECT * FROM reminders
WHERE is_completed = 0
ORDER BY reminder_date ASC, reminder_time ASC;

-- 6. Delete Reminder by ID (triggers AlarmManager cancellation)
DELETE FROM reminders WHERE id = ?;
```

---

# 11. User Journeys, Workflows & Data Flow Diagrams

## 11.1 Context Diagram (Level 0 DFD)

```text
+-----------+     Add / View / Delete Requests      +--------------------+
|           | ------------------------------------> |                    |
|  Student  |                                       |   Student Helper   |
|           | <------------------------------------ |    Android App     |
+-----------+   Timetable, Exams, Reminders, Errors +--------------------+
                                                           |      ^
                                            SQL Writes     |      | SQL Reads
                                                           v      |
                                                    +--------------------+
                                                    |  student_helper.db |
                                                    |      (SQLite)      |
                                                    +--------------------+
```

## 11.2 Application Launch Workflow

1. Student taps the **Student Helper** launcher icon on the Android home screen.
2. **Splash Screen** renders the custom logo, application name, and tagline with a smooth progress indicator.
3. After ~1.4 seconds (or immediately on tap), the application transitions to the **Home Dashboard** and removes Splash from the navigation stack.
4. Home Dashboard queries local SQLite summaries and displays live counts for Today's Classes, Upcoming Exams, and Active Reminders.

## 11.3 Timetable Management Workflow

1. Student taps the **Timetable** card or navigation tab.
2. Timetable screen opens with the current weekday automatically selected.
3. Student switches between weekday tabs (Mon–Sun) to inspect classes.
4. Student taps **Add Class** to open the Add Timetable screen.
5. Student enters Subject Name, optional Room, selects Day, and picks Start Time and End Time via native Time Pickers.
6. Application validates non-empty subject and verifies `end_time > start_time`.
7. Valid entry is written to the `timetable` table in `student_helper.db`.
8. Screen returns to Timetable with the newly added class immediately visible in time order.

## 11.4 Exam Schedule Workflow

1. Student opens the **Exams** module from Home Dashboard or navigation bar.
2. Saved exams display chronologically with tear-off calendar date badges and days-left countdown indicators.
3. Student taps **Add Exam** to open the Add Exam screen.
4. Student enters Examination Subject, picks Examination Date via native Date Picker, and optionally adds syllabus/hall notes.
5. Application validates subject and ISO date format, inserts into the `exams` table, and refreshes the chronologically sorted list.

## 11.5 Reminder Management Workflow

1. Student opens the **Reminders** module.
2. Existing academic reminders display with checkboxes, dates, and delete buttons.
3. Student taps **Add Reminder**, enters Reminder Title and Reminder Date, and saves to the `reminders` table.
4. Student can check off completed tasks or tap the Delete icon to remove unwanted reminders (with an instant Undo Snackbar option).

---

# 12. UI/UX Screen Design Requirements & Component Specs

## 12.1 Visual Design System

- **Theme Concept:** Modern Collegiate Editorial
- **Color Palette:**
  - Primary Accent: **Deep Oxford Indigo** (`#1E2A5E`)
  - Secondary Accent (Exams): **Warm Amber Ochre** (`#B45309`)
  - Tertiary Accent (Reminders): **Sage Teal** (`#0F766E`)
  - Canvas Background: **Warm Ivory** (`#FBF9F5`) with elevated crisp cards (`#FFFFFF`)
  - Dark Theme Support: Evening Study Navy (`#101422`) with accessible contrast tokens
- **Typography:**
  - Display Headings: **Fraunces** (warm editorial serif)
  - Body & UI Controls: **Plus Jakarta Sans** (clean geometric sans-serif)
  - Schedule Times & Dates: **JetBrains Mono** (tabular monospace for scannable alignment)

## 12.2 Screen-by-Screen UI Specifications

| Screen | Purpose | Key UI Components |
|---|---|---|
| **1. Splash Screen** | Brand introduction | Custom geometric app logo, title, tagline, linear progress bar |
| **2. Home Dashboard** | Central navigation hub | Hero banner card, time-of-day greeting, 3 Today-at-a-Glance metric tiles, Timetable / Exams / Reminders cards, Quick Add buttons |
| **3. Timetable Screen** | Weekly class viewer | Horizontal Mon–Sun selector tabs with class count badges, vertical timeline cards (start/end time, duration, subject, room, delete), empty state, Extended FAB |
| **4. Add Timetable Screen** | Create class entry | Subject text field, optional room field, weekday chips, Start/End Time picker cards, inline error labels, Save button |
| **5. Exam Schedule Screen** | Upcoming exam tracker | Chronological exam cards with calendar month/day badges, countdown pills, delete icon, empty state, Extended FAB |
| **6. Add Exam Screen** | Create exam entry | Exam Subject text field, Date Picker selector card, optional notes field, inline validation errors, Save button |
| **7. Reminders Screen** | Task & deadline tracker | Checkable reminder cards with title, date, countdown badge, delete action with Undo Snackbar, empty state, Extended FAB |
| **8. Add Reminder Screen** | Create reminder entry | Reminder Title text field, Date Picker selector card, inline error handling, Save button |

---

# 13. Input Validation & Error Handling Specification

## 13.1 Validation Matrix

| Module | Field | Validation Rule | Error Message Displayed |
|---|---|---|---|
| **Timetable** | `subject_name` | Must not be blank after trimming whitespace | *"Please enter a subject name."* |
| **Timetable** | `day` | Must be one of Monday–Sunday | *"Please select a day of the week."* |
| **Timetable** | `start_time` / `end_time` | Both required; `end_time` must be strictly later than `start_time` | *"End time must be later than start time."* |
| **Exams** | `subject_name` | Must not be blank after trimming | *"Please enter a subject name."* |
| **Exams** | `exam_date` | Required; must conform to valid `YYYY-MM-DD` date | *"Please select a valid date."* |
| **Reminders** | `title` | Must not be blank after trimming | *"Please enter a reminder title."* |
| **Reminders** | `reminder_date` | Required; must conform to valid `YYYY-MM-DD` date | *"Please select a valid date."* |

## 13.2 Exception & Stability Handling

- **Zero-Crash Policy:** All date parsing and database operations handle edge cases gracefully without throwing uncaught exceptions on the main thread.
- **Accidental Deletion Protection:** Deleting a class, exam, or reminder shows a Snackbar with an immediate **Undo** action to re-insert the deleted record.
- **Empty States:** Every module checks for zero records and presents an illustrated empty-state view with a direct Call-to-Action button.

---

# 14. Testing Strategy, Test Cases & Acceptance Criteria

## 14.1 Testing Strategy

Quality assurance spans four complementary testing levels:

1. **Unit Testing:** Validates date parsing, countdown calculations, and time-range validation (`end_time > start_time`).
2. **Database Integration Testing:** Verifies SQLite CRUD queries, weekday filtering, and ascending `exam_date` sorting.
3. **UI & Workflow Testing:** Exercises every user journey from Splash to Home Dashboard and across all three modules including empty states and error prompts.
4. **Persistence & Restart Testing:** Verifies saved records remain intact after terminating and relaunching the application.

## 14.2 Functional Test Cases

| Test ID | Test Scenario | Steps Executed | Expected Result | Status |
|---|---|---|---|---|
| **TC-01** | Launch application | Open Student Helper icon | Splash appears, then Home Dashboard opens | Pass |
| **TC-02** | Open Timetable | Tap Timetable card on Home | Timetable screen opens on current weekday | Pass |
| **TC-03** | Add valid subject | Enter "Data Structures", Monday, 09:00–10:30, Save | Record saved in SQLite and listed under Monday | Pass |
| **TC-04** | Submit empty subject | Tap Save with blank subject name | Inline error "Please enter a subject name." appears | Pass |
| **TC-05** | Invalid time range | Set Start 11:00 and End 10:00, tap Save | Inline error "End time must be later than start time." appears | Pass |
| **TC-06** | Add valid exam | Enter "Operating Systems", select date, Save | Exam saved in `exams` table | Pass |
| **TC-07** | Chronological exam sorting | Add later date exam first, earlier date exam second | Earlier exam appears above later exam automatically | Pass |
| **TC-08** | Add valid reminder | Enter "Submit Lab Report", select date, Save | Reminder saved and rendered in list | Pass |
| **TC-09** | Delete reminder | Tap delete icon on reminder card | Reminder removed from UI and SQLite (Undo available) | Pass |
| **TC-10** | Persistence across restart | Force close app and relaunch | All saved classes, exams, and reminders remain visible | Pass |
| **TC-11** | Open empty module | Visit Timetable/Exams/Reminders with 0 rows | Illustrated empty-state message & Add CTA appear | Pass |
| **TC-12** | Responsive rotation / tablet | Resize viewport to ≥ 600dp width | Bottom bar adapts cleanly to side Navigation Rail | Pass |

## 14.3 Acceptance Criteria

The Student Helper application satisfies all release acceptance criteria:

- All 8 core screens open smoothly and navigate without backstack errors.
- Timetable classes can be added, filtered by day, ordered by start time, and removed.
- Examinations can be added, sorted chronologically by date, and removed.
- Reminders can be added, viewed, marked complete, and deleted.
- All records persist reliably in local SQLite across restarts.
- Input validation prevents invalid or blank submissions with helpful inline messages.
- Application builds cleanly with zero fatal errors or crashes.

---

# 15. Development Lifecycle, Delivery Plan & Deliverables

## 15.1 Phased Development Plan

| Phase | Milestone | Key Activities |
|---|---|---|
| **Phase 1** | Project Setup & Branding | Configure Gradle build, package identity, app name, custom adaptive launcher icon, and typography assets |
| **Phase 2** | Launch & Home Dashboard | Implement Splash Screen, Home Dashboard hero banner, summary metrics, and core navigation |
| **Phase 3** | Timetable Module | Build `timetable` SQLite table, DAO/Repository, weekday tabs, timeline list, and Add Class form |
| **Phase 4** | Exam Schedule Module | Build `exams` SQLite table, chronological query sorting, countdown cards, and Add Exam form |
| **Phase 5** | Reminder Module | Build `reminders` SQLite table, list view, completion toggle, delete with Undo, and Add Reminder form |
| **Phase 6** | Testing & UI Refinement | Verify all TC-01 through TC-12 test cases, responsive layouts, empty states, and accessibility targets |
| **Phase 7** | Final Delivery & Packaging | Compile release/debug APK, capture screenshots, finalize complete project documentation, and archive repository |

## 15.2 Project Deliverables

- Complete Android Studio project source code.
- Installable Student Helper APK package.
- Complete Software Requirements Specification & Project Documentation (`STUDENT_HELPER_DOCUMENTATION.md`).
- Application screen captures across all modules.
- Test execution report and completion sign-off record.

---

# 16. Risks, Mitigation Plan & Assumptions

## 16.1 Risk Management Matrix

| Risk ID | Risk Area | Impact | Mitigation Strategy |
|---|---|---|---|
| **RSK-01** | **Local Data Loss** (app uninstall or clear storage) | High | Clearly inform users that v1.0 uses device-local storage; plan cloud backup/export in v2.0 |
| **RSK-02** | **Database Query / Schema Errors** | High | Enforce compile-time SQL verification and typed entity models with parameterized queries |
| **RSK-03** | **UI Compatibility Across Screen Sizes** | Medium | Use responsive width constraints (`widthIn`), adaptive NavigationBar/NavigationRail, and edge-to-edge WindowInsets |
| **RSK-04** | **Invalid Input Crashes** | High | Validate every text, time, and date field prior to persistence and guard parsers with safe fallbacks |
| **RSK-05** | **Schedule Delays** | Medium | Follow strict 7-phase modular delivery starting with core database & dashboard scaffolding |

## 16.2 Project Assumptions

- End users operate Android smartphones or tablets running Android 7.0 (API 24) or higher.
- Version 1.0 functions 100% offline with zero reliance on external servers or internet connectivity.
- Each installation serves a single student managing personal academic records locally.
- Device clock and locale settings accurately reflect the student's current date and weekday.

---

# 17. Future Enhancements Roadmap

| Release | Planned Enhancements |
|---|---|
| **Version 1.1** | Local push notifications via WorkManager/AlarmManager for upcoming classes, exams, and reminder due dates; Edit functionality for existing timetable & exam entries |
| **Version 2.0** | Assignment & homework tracker, subject-wise attendance percentage calculator, JSON/CSV local backup & restore, Google Calendar export |
| **Version 3.0** | Optional student account login, multi-device cloud synchronization, study progress analytics, and personalized AI study planner recommendations |

---

# 18. Project Completion Record & Sign-Off

## 18.1 Project Summary

- **Project Name:** Student Helper
- **Platform:** Android
- **Database:** Local SQLite (`student_helper.db`)
- **Development Environment:** Android Studio
- **Developer:** Yuvaraju Kondi
- **Organization:** Sysslan IT Solutions
- **Project Type:** Android Development Internship Project

## 18.2 Completion Checklist

- [x] Project setup, branding, and custom adaptive icon completed.
- [x] Splash screen implemented.
- [x] Home dashboard with live academic overview implemented.
- [x] Timetable module (weekday tabs, chronological view, add/delete) implemented.
- [x] Exam schedule module (chronological date sorting, countdowns, add/delete) implemented.
- [x] Reminder module (create, view, complete toggle, delete with undo) implemented.
- [x] Local SQLite database (`student_helper.db`) integrated.
- [x] Smooth multi-screen navigation implemented.
- [x] Strict input validation and error handling completed.
- [x] Application build and functional verification completed.
- [x] Complete project documentation finalized.

## 18.3 Final Project Status

**Project Status:** Completed & Verified (Version 1.0)

**Final Remarks:**  
Student Helper successfully delivers a clean, fast, and reliable academic companion tailored to daily student needs. By unifying weekly timetables, chronologically ordered exam schedules, and manageable reminders over a local SQLite database, the application fulfills every functional and architectural requirement of the internship specification while establishing a maintainable foundation for future releases.

---

# 19. Project Folder Structure

## 19.1 Conceptual Java/XML Reference Structure

```text
StudentHelper/
├── app/
│   ├── src/main/
│   │   ├── java/com/studenthelper/app/
│   │   │   ├── activities/
│   │   │   │   ├── MainActivity.java
│   │   │   │   ├── TimetableActivity.java
│   │   │   │   ├── AddTimetableActivity.java
│   │   │   │   ├── ExamActivity.java
│   │   │   │   ├── AddExamActivity.java
│   │   │   │   ├── ReminderActivity.java
│   │   │   │   └── AddReminderActivity.java
│   │   │   ├── adapters/
│   │   │   │   ├── TimetableAdapter.java
│   │   │   │   ├── ExamAdapter.java
│   │   │   │   └── ReminderAdapter.java
│   │   │   ├── database/
│   │   │   │   └── DatabaseHelper.java
│   │   │   ├── models/
│   │   │   │   ├── Timetable.java
│   │   │   │   ├── Exam.java
│   │   │   │   └── Reminder.java
│   │   │   └── utils/
│   │   │       └── Constants.java
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── drawable/
│   │   │   ├── mipmap/
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── gradle/
├── build.gradle
├── settings.gradle
└── STUDENT_HELPER_DOCUMENTATION.md
```

## 19.2 Implemented Modern Android (Kotlin + Compose + Room SQLite) Workspace Structure

```text
app/src/main/
├── assets/student_helper_documentation.md
├── java/com/example/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── local/
│   │   │   ├── StudentHelperDao.kt
│   │   │   └── StudentHelperDatabase.kt
│   │   ├── model/AcademicEntities.kt
│   │   ├── repository/AcademicRepository.kt
│   │   └── utils/AcademicDateUtils.kt
│   └── ui/
│       ├── components/AcademicComponents.kt
│       ├── navigation/
│       │   ├── StudentHelperApp.kt
│       │   └── StudentHelperRoutes.kt
│       ├── screens/
│       │   ├── SplashScreen.kt
│       │   ├── DashboardScreen.kt
│       │   ├── TimetableScreens.kt
│       │   ├── ExamScreens.kt
│       │   ├── ReminderScreens.kt
│       │   └── DocumentationScreen.kt
│       ├── theme/
│       │   ├── Color.kt
│       │   ├── Theme.kt
│       │   └── Type.kt
│       └── viewmodel/StudentHelperViewModel.kt
└── res/
    ├── drawable/
    ├── font/
    ├── mipmap-*/
    └── values/strings.xml
```

---

# 20. Package & File Responsibilities

| Package / Layer | Responsibility |
|---|---|
| `activities` / `ui.screens` | Renders interactive screens, forms, empty states, and dialogs |
| `adapters` / `ui.components` | Renders reusable list cards, pickers, and empty-state templates |
| `database` / `data.local` | Manages SQLite `student_helper.db` creation, schema, and SQL queries |
| `models` / `data.model` | Defines typed structures for Timetable, Exam, and Reminder records |
| `data.repository` | Abstracts SQLite data sources cleanly from ViewModel/UI layers |
| `utils` / `data.utils` | Provides date formatting, countdown calculation, and validation utilities |
| `res/values` & `ui.theme` | Centralizes strings, color tokens, shapes, and typography |
| `AndroidManifest.xml` | Declares application entry point, launcher icon, and theme configuration |

---

# 21. Screen-to-Layout File Mapping

| Application Screen | Reference XML Layout File | Compose Screen Implementation |
|---|---|---|
| Splash Screen | `activity_splash.xml` | `SplashScreen.kt` |
| Home Dashboard | `activity_main.xml` | `DashboardScreen.kt` |
| Timetable Schedule | `activity_timetable.xml` | `TimetableScreen` (`TimetableScreens.kt`) |
| Add Timetable Form | `activity_add_timetable.xml` | `AddTimetableScreen` (`TimetableScreens.kt`) |
| Exam Schedule | `activity_exam.xml` | `ExamScreen` (`ExamScreens.kt`) |
| Add Exam Form | `activity_add_exam.xml` | `AddExamScreen` (`ExamScreens.kt`) |
| Reminders List | `activity_reminder.xml` | `ReminderScreen` (`ReminderScreens.kt`) |
| Add Reminder Form | `activity_add_reminder.xml` | `AddReminderScreen` (`ReminderScreens.kt`) |
| Project Documentation | `activity_documentation.xml` | `DocumentationScreen.kt` |
| List Item Cards | `item_timetable.xml`, `item_exam.xml`, `item_reminder.xml` | Card composables in module screen files |

---

# 22. Database & Data Flow Architecture

## 22.1 End-to-End Data Flow

```text
[User Input in Add Form]
          |
          v
[Client-Side Validation] --(Invalid)--> [Inline Error Prompt on Field]
          |
       (Valid)
          v
[ViewModel / Controller]
          |
          v
[Repository -> DatabaseHelper / Room DAO]
          |
          v
[SQLite Database: student_helper.db]
          | (Reactive Flow / SELECT Query)
          v
[Sorted In-Memory List State]
          |
          v
[RecyclerView / LazyColumn UI Render]
```

## 22.2 Core Database Responsibilities

- **Schema Initialization:** Automatically creates `timetable`, `exams`, and `reminders` tables on first app launch.
- **Record Insertion:** Inserts validated records off the main thread and returns auto-generated primary keys.
- **Filtered & Sorted Retrieval:** Queries classes by weekday (`WHERE day = ? ORDER BY start_time ASC`), exams chronologically (`ORDER BY exam_date ASC`), and reminders by completion & date.
- **Safe Deletion & Updates:** Deletes records by primary key or entity reference with immediate reactive UI refresh.

---

# 23. Final Architecture Summary & Conclusion

The **Student Helper** Android application implements a disciplined, modular, offline-first architecture:

- **Presentation Layer:** Clean Material Design 3 screens with warm collegiate styling, custom iconography, empty states, and adaptive navigation across phones and tablets.
- **Application Logic Layer:** Strict input validation, chronological exam sorting, weekday class filtering, and countdown computation.
- **Data Access Layer:** Repository and DAO/DatabaseHelper abstraction encapsulating all parameterized SQL operations.
- **Storage Layer:** Sandboxed on-device SQLite database (`student_helper.db`) storing `timetable`, `exams`, and `reminders` locally without external network dependencies.

In conclusion, Student Helper transforms fragmented student scheduling into a cohesive, reliable mobile experience, meeting all academic internship goals for **Sysslan IT Solutions** and establishing a clean blueprint for future productivity features.

---

# 24. Appendices

## Appendix A: Glossary of Terms

- **APK (Android Package Kit):** Compiled executable package format used to install Android applications.
- **CRUD:** Create, Read, Update, and Delete—the four foundational persistent storage operations.
- **DAO (Data Access Object):** Interface defining structured SQL queries mapped to strongly typed objects.
- **ISO-8601 Date (`YYYY-MM-DD`):** Standardized international date format ensuring lexicographical ordering matches chronological order.
- **SQLite:** Lightweight, serverless relational database engine embedded inside Android.
- **SRS (Software Requirements Specification):** Formal engineering document detailing functional, non-functional, and architectural requirements.

## Appendix B: Quick-Start User Manual

1. **Opening the App:** Tap **Student Helper** on your Android home screen. After the brief splash screen, the Home Dashboard displays your live academic overview.
2. **Adding a Weekly Class:** Open **Timetable** (or tap **+ Class** on Home) -> enter Subject Name -> select Day -> choose Start Time and End Time -> tap **Save to Timetable**.
3. **Tracking Exams:** Open **Exams** -> tap **Add Exam** -> enter Examination Subject -> pick Examination Date -> tap **Save Exam**. Exams sort automatically with the soonest date at the top.
4. **Managing Reminders:** Open **Reminders** -> tap **Add Reminder** -> enter Reminder Title and Date -> tap **Save Reminder**. Tap the checkbox to mark tasks done, or tap the trash icon to delete (with Undo).
5. **Exporting Documentation:** Tap the document icon in the top-right corner of the Home Dashboard to read, copy, or share this complete project documentation.

## Appendix C: Build & Deployment Instructions

1. Open the project root directory in **Android Studio**.
2. Allow Gradle to sync dependencies automatically.
3. Connect an Android device (API 24+) or start an Android Emulator.
4. Run `./gradlew assembleDebug` (or click **Run** in Android Studio) to install and launch the application.
5. For submission packaging, generate the APK via **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.

## Appendix D: References

1. Android Developers Official Documentation — *Application Architecture & UI Guide* (`developer.android.com`).
2. SQLite Official Documentation — *Datatypes & Query Language Reference* (`sqlite.org`).
3. Material Design 3 Guidelines — *Components, Accessibility & Adaptive Layouts* (`m3.material.io`).
4. IEEE Std 830 — *Recommended Practice for Software Requirements Specifications*.
