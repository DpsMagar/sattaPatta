# Donation and Recycling Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: Donation Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Donation Page]
    C[Fill Donation and Pickup Details]
    D[Upload Collection Image]
    E{Form Valid?}
    F[Save Donation as Requested]
    G[Admin Reviews Request]
    H{Approved?}
    I[Schedule Pickup]
    J[Mark Picked Up]
    K[Mark Donated / Completed]
    L[Credit Reward Tokens]
    M[Reject Request]
    N[Show Error]
    O([End])

    A --> B --> C --> D --> E
    E -->|No| N --> B
    E -->|Yes| F --> G --> H
    H -->|No| M --> O
    H -->|Yes| I --> J --> K --> L --> O

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef admin fill:#f0fdf4,stroke:#22c55e,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;

    class A,B,C,D,F,I,J,K,L,O main;
    class E,H decision;
    class G admin;
    class M,N error;
```

## Insert Figure: Recycling Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Receive Donated Items]
    C[Inspect Item Condition]
    D{Reusable?}
    E[Prepare for Donation / Resale]
    F[Send to Recycling Flow]
    G[Record Recycling Status]
    H[Award Recycling Credits]
    I[Update User Reward History]
    J([End])

    A --> B --> C --> D
    D -->|Yes| E --> I --> J
    D -->|No| F --> G --> H --> I --> J

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef recycle fill:#f0fdf4,stroke:#22c55e,stroke-width:2px,color:#111827;

    class A,B,C,E,I,J main;
    class D decision;
    class F,G,H recycle;
```

## Insert Figure: Donation and Recycling Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    User[Registered User]
    Admin[Admin]
    Recycler[Recycling Partner]

    subgraph System["SattaPatta Donation and Recycling System"]
        Submit([Submit Donation Request])
        Edit([Edit Requested Donation])
        Track([Track Donation Status])
        Review([Review Donation Request])
        Pickup([Manage Pickup])
        Complete([Complete Donation])
        Reward([Credit Reward Tokens])
        Recycle([Record Recycling])
        Report([View Donation Report])
    end

    User --> Submit
    User --> Edit
    User --> Track

    Admin --> Review
    Admin --> Pickup
    Admin --> Complete
    Admin --> Report

    Recycler --> Recycle

    Review --> Pickup
    Pickup --> Complete
    Complete --> Reward
    Complete --> Recycle
    Recycle --> Reward

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class User,Admin actor;
    class Submit,Edit,Track,Review,Pickup,Complete,Reward,Recycle,Report usecase;
    class Recycler external;
```

## Insert Figure: Donation/Recycling Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor User
    participant UI as Donation Page
    participant C as HomeController
    participant S as DonationService
    participant DB as DonationRepository
    participant Admin as Admin Dashboard
    participant Wallet as Token Wallet

    User->>UI: Submit donation request
    UI->>C: POST /donations
    C->>C: Validate form and image

    alt Invalid request
        C-->>UI: Return error
        UI-->>User: Show validation message
    else Valid request
        C->>S: createDonation(request)
        S->>DB: Save REQUESTED donation
        DB-->>S: Donation saved
        S-->>C: Success
        C-->>UI: Redirect to donate page
        UI-->>User: Show submitted request

        Admin->>DB: Review donation
        Admin->>DB: Set PICKUP_PENDING
        Admin->>DB: Set DONATION_PENDING after pickup
        Admin->>DB: Set COMPLETED or REJECTED

        alt Completed
            Admin->>Wallet: Credit reward tokens
            Wallet-->>Admin: Reward saved
        else Recycled
            Admin->>DB: Record recycling status
            Admin->>Wallet: Credit recycling reward
        end
    end
```
