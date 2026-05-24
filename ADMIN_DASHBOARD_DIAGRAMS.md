# Admin Dashboard Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: Admin Dashboard Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    Admin[Admin]
    Super[Super Admin]

    subgraph System["SattaPatta Admin Dashboard"]
        Overview([View Dashboard Overview])
        Products([Manage Products])
        Approve([Approve / Reject Listings])
        Orders([Manage Orders])
        Refunds([Handle Cancellation / Refund])
        Donations([Manage Donations])
        Promos([Manage Promo Codes])
        Users([Manage Users])
        Reports([View Reports])
        Settings([Manage Platform Settings])
    end

    Admin --> Overview
    Admin --> Products
    Admin --> Approve
    Admin --> Orders
    Admin --> Refunds
    Admin --> Donations
    Admin --> Promos
    Admin --> Reports

    Super --> Users
    Super --> Settings
    Super --> Reports

    Products --> Approve
    Orders --> Refunds
    Donations --> Reports
    Promos --> Reports

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;

    class Admin,Super actor;
    class Overview,Products,Approve,Orders,Refunds,Donations,Promos,Users,Reports,Settings usecase;
```

## Insert Figure: Product Approval Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Admin Opens Product List]
    C[Select Pending Listing]
    D[Review Details and Images]
    E{Approve Listing?}
    F[Apply Listing Charge]
    G{Charge Successful?}
    H[Mark Item Verified]
    I[Record Approval Notes]
    J[Mark Item Removed]
    K[Record Rejection Notes]
    L[Show Error]
    M([End])

    A --> B --> C --> D --> E
    E -->|Yes| F --> G
    G -->|Yes| H --> I --> M
    G -->|No| L --> M
    E -->|No| J --> K --> M

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;

    class A,B,C,D,F,H,I,J,K,M main;
    class E,G decision;
    class L error;
```

## Insert Figure: Order Management Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Admin Opens Orders]
    C[Select Order]
    D{Requested Action}
    E[Complete Order]
    F[Approve Cancellation]
    G[Reject Cancellation]
    H[Process Refund]
    I[Update Transaction Status]
    J[Update Item Status]
    K[Save Admin Notes]
    L[Show Updated Order]
    M([End])

    A --> B --> C --> D
    D -->|Complete| E --> I
    D -->|Approve Cancel| F --> I
    D -->|Reject Cancel| G --> I
    D -->|Refund| H --> I
    I --> J --> K --> L --> M

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;

    class A,B,C,E,F,G,H,I,J,K,L,M main;
    class D decision;
```

## Insert Figure: Admin Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor Admin
    participant UI as Admin Dashboard
    participant API as Admin API
    participant Service as Admin Service
    participant DB as Database

    Admin->>UI: Open dashboard
    UI->>API: GET /api/admin/dashboard/overview
    API->>Service: Load overview data
    Service->>DB: Query users, items, orders
    DB-->>Service: Dashboard data
    Service-->>API: Overview response
    API-->>UI: Show metrics

    Admin->>UI: Perform admin action
    UI->>API: PATCH /api/admin/resource/id
    API->>Service: Validate and apply action
    Service->>DB: Update record
    DB-->>Service: Saved result
    Service-->>API: Updated response
    API-->>UI: Refresh admin table
```
