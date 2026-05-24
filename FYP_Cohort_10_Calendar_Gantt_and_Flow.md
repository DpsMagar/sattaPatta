# FYP Student Calendar - Cohort 10

This document summarizes the important FYP calendar dates for Cohort 10 and provides ready-to-use Mermaid diagrams for a project report. Replace the project-specific module names with your own system features if needed.

## Key Calendar Dates

| Phase | Calendar Activity | Date / Period |
|---|---|---|
| FYP Start | FYP introduction and proposal briefing | July 4, 2025 |
| Title Phase | Title submission deadline | August 1, 2025 |
| Supervisor Phase | Supervisor allocation and MST creation | August 2-5, 2025 |
| Proposal Phase | Proposal and PRF submission deadline | September 5, 2025 |
| Proposal Phase | Proposal defense | September 9-12, 2025 |
| Research Phase | Literature review submission | November 12, 2025 |
| Design Phase | Artefact design and test plan submission | December 26, 2025 |
| Report Phase | Professionalism report section submission | January 23, 2026 |
| Development Phase | Draft report and advanced artefact submission | March 5, 2026 |
| Defense Phase | Internal project defense | April 2-7, 2026 |
| Final Phase | Final report submission | May 18, 2026 |
| Final Phase | Poster presentation / viva | May 19-26, 2026 |
| Final Phase | Poster and code submission | May 27, 2026 |

## Mermaid Gantt Chart

```mermaid
gantt
    title FYP Development Gantt Chart - Cohort 10
    dateFormat  YYYY-MM-DD
    axisFormat  %b %Y
    todayMarker off

    section FYP Initiation
    FYP Orientation and Proposal Briefing        :milestone, m_intro, 2025-07-04, 1d
    Project Title Finalization                   :active, title, 2025-07-09, 2025-08-01
    Title Submission                             :milestone, m_title, 2025-08-01, 1d
    Supervisor Allocation                        :milestone, m_supervisor, 2025-08-02, 1d

    section Proposal Phase
    Proposal Drafting and Supervisor Feedback    :proposal, 2025-08-03, 2025-09-04
    Proposal and PRF Submission                  :milestone, m_proposal_submit, 2025-09-05, 1d
    Proposal Defense                             :crit, proposal_defense, 2025-09-09, 2025-09-12

    section Research and Analysis
    Literature Review                            :lit, 2025-09-13, 2025-11-11
    Milestone 2 - Literature Review Submission   :milestone, m_lit, 2025-11-12, 1d
    Requirement Analysis and System Scope        :req, 2025-09-15, 2025-10-10
    Use Case and Workflow Design                 :workflow, 2025-10-11, 2025-11-05

    section System Design
    System Architecture Design                   :arch, 2025-11-13, 2025-11-25
    Database Schema Design                       :db, 2025-11-18, 2025-12-05
    UI/UX and Wireframe Design                   :ui, 2025-11-20, 2025-12-10
    Test Plan Preparation                        :testplan, 2025-12-11, 2025-12-25
    Milestone 3 - Artefact Design and Test Plan  :milestone, m_design, 2025-12-26, 1d

    section Core System Development
    User Authentication and Role Management      :auth, 2025-12-27, 2026-01-12
    User Dashboard and Profile Module            :dashboard, 2026-01-13, 2026-01-28
    Main Feature Development                     :features, 2026-01-29, 2026-02-22
    Admin Panel and Management Features          :admin, 2026-02-01, 2026-02-22

    section Optional Subsystem
    Subsystem Requirement Analysis               :sub_req, 2026-02-05, 2026-02-12
    Subsystem Module Development                 :sub_dev, after sub_req, 16d
    Subsystem Workflow Implementation            :sub_flow, after sub_dev, 12d
    Subsystem Integration                        :sub_int, after sub_flow, 10d

    section Report and Artefact Progress
    Professionalism Report Section               :prof, 2026-01-12, 2026-01-22
    Milestone 4 - Professionalism Submission     :milestone, m_prof, 2026-01-23, 1d
    Draft Report and Advanced Artefact           :draft, 2026-02-23, 2026-03-04
    Milestone 5 - Draft Report Submission        :milestone, m_draft, 2026-03-05, 1d

    section Integration and Testing
    Backend API Integration                      :api, 2026-03-06, 2026-03-20
    Frontend and Backend Integration             :frontend_backend, after api, 12d
    System Testing and Bug Fixing                :testing, 2026-03-25, 2026-04-10
    Internal Project Defense                     :crit, internal_defense, 2026-04-02, 2026-04-07

    section Final Submission
    Final Report Writing and Refinement          :final_report, 2026-04-08, 2026-05-17
    Final Report Submission                      :milestone, m_final_report, 2026-05-18, 1d
    Poster Presentation and Viva                 :crit, viva, 2026-05-19, 2026-05-26
    Poster and Code Submission                   :milestone, m_code, 2026-05-27, 1d
```

## Project Development Flow

Use this diagram when the report needs to show the flow of the FYP process from title selection to final submission.

```mermaid
flowchart TD
    A([Start FYP]) --> B[FYP Orientation]
    B --> C[Project Title Selection]
    C --> D[Title Submission]
    D --> E[Supervisor Allocation]
    E --> F[Proposal Writing]
    F --> G[Supervisor Feedback]
    G --> H{Proposal Approved?}

    H -->|No| F
    H -->|Yes| I[Proposal and PRF Submission]

    I --> J[Proposal Defense]
    J --> K[Literature Review]
    K --> L[Milestone 2 Submission]

    L --> M[Artefact Design]
    M --> N[Database and System Design]
    N --> O[Test Plan Preparation]
    O --> P[Milestone 3 Submission]

    P --> Q[Core System Development]
    Q --> R[Optional Subsystem Development]
    R --> S[Integration and Testing]

    S --> T[Professionalism Report]
    T --> U[Milestone 4 Submission]

    U --> V[Draft Report and Advanced Artefact]
    V --> W[Milestone 5 Submission]

    W --> X[Internal Project Defense]
    X --> Y[Final Report Writing]
    Y --> Z[Final Report Submission]

    Z --> AA[Poster Presentation / Viva]
    AA --> AB[Poster and Code Submission]
    AB --> AC([End FYP])
```

## Generic System Flow

Use this diagram when the report needs to show how the proposed software system works. Rename the modules according to the actual project.

```mermaid
flowchart TD
    A([Start]) --> B[User Registration / Login]
    B --> C{User Type}

    C -->|User| D[User Dashboard]
    C -->|Admin| E[Admin Dashboard]

    D --> F[Access Main System Features]
    F --> G[Submit Request / Perform Action]
    G --> H[System Validates Input]
    H --> I{Valid Request?}

    I -->|No| J[Show Error Message]
    J --> F

    I -->|Yes| K[Store Data in Database]
    K --> L[Notify Admin / Related User]
    L --> M[Admin Reviews Request]
    M --> N{Approved?}

    N -->|No| O[Reject Request and Notify User]
    N -->|Yes| P[Process Request]
    P --> Q[Update Status]
    Q --> R[Generate Record / Report]

    E --> S[Manage Users]
    E --> T[Manage Requests]
    E --> U[Manage System Content]
    E --> V[View Reports]

    S --> R
    T --> M
    U --> R
    V --> R

    O --> W([End])
    R --> W
```

## How to Customize

1. Replace `Main Feature Development` with your actual project modules.
2. Replace `Optional Subsystem` with any special subsystem in your project.
3. Keep the milestone dates unchanged if your class follows the same Cohort 10 calendar.
4. Use the Gantt chart for timeline planning.
5. Use the flowchart for showing project flow or system workflow.

