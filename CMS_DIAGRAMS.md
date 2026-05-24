# CMS and Blog Management Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: CMS Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    Admin[Admin]
    Visitor[Visitor]

    subgraph CMS["SattaPatta CMS"]
        Hero([Manage Hero Section])
        About([Manage About Content])
        HeroTwo([Manage Secondary Hero])
        Blog([Manage Blog Posts])
        Images([Upload Content Images])
        Publish([Publish Website Content])
        View([View Published Pages])
    end

    Admin --> Hero
    Admin --> About
    Admin --> HeroTwo
    Admin --> Blog
    Admin --> Images
    Admin --> Publish

    Visitor --> View
    Publish --> View
    Images --> Hero
    Images --> About
    Images --> Blog

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;

    class Admin,Visitor actor;
    class Hero,About,HeroTwo,Blog,Images,Publish,View usecase;
```

## Insert Figure: Blog Management Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Blog Setup]
    C[Add or Edit Blog Post]
    D[Enter Title, Category and Content]
    E{Upload Image?}
    F[Save Image]
    G[Validate Blog Data]
    H{Valid?}
    I[Save Blog Posts]
    J[Publish to Blog Page]
    K[Show Error]
    L([End])

    A --> B --> C --> D --> E
    E -->|Yes| F --> G
    E -->|No| G
    G --> H
    H -->|No| K --> B
    H -->|Yes| I --> J --> L

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;

    class A,B,C,D,F,G,I,J,L main;
    class E,H decision;
    class K error;
```

## Insert Figure: Content Update Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor Admin
    participant UI as Admin CMS Page
    participant API as AdminSetupController
    participant Service as CMS Service
    participant Storage as Image Storage
    participant DB as Database
    participant Site as Public Website

    Admin->>UI: Edit hero, about, or blog content
    UI->>API: Submit content update
    API->>Service: Validate request

    opt Image uploaded
        Service->>Storage: Save uploaded image
        Storage-->>Service: Image path
    end

    Service->>DB: Save content settings
    DB-->>Service: Saved content
    Service-->>API: Updated response
    API-->>UI: Show success
    Site->>DB: Load published content
    DB-->>Site: Latest hero/about/blog data
```
