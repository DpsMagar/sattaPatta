# Notification System Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: Notification Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Platform Event Occurs]
    C[Identify Event Type]
    D{Notification Required?}
    E[Find Target User]
    F[Create Notification Message]
    G{Delivery Channel}
    H[Show In-App Notification]
    I[Send Email / WhatsApp Alert]
    J[Store Notification Record]
    K[User Views Notification]
    L([End])

    A --> B --> C --> D
    D -->|No| L
    D -->|Yes| E --> F --> G
    G -->|In App| H --> J
    G -->|External| I --> J
    J --> K --> L

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class A,B,C,E,F,H,J,K,L main;
    class D,G decision;
    class I external;
```

## Insert Figure: Notification Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    User[User]
    Admin[Admin]
    Gateway[Email / WhatsApp]

    subgraph System["SattaPatta Notification System"]
        Order([Notify Order Placement])
        Sold([Notify Item Sold])
        Payment([Notify Payment Status])
        Listing([Notify Listing Approval])
        Donation([Notify Donation Update])
        Recycling([Notify Recycling Update])
        Promo([Notify Promo Claim])
        Token([Notify Token Transaction])
        View([View Notifications])
        Manage([Manage Notification Events])
    end

    User --> View
    User --> Order
    User --> Sold
    User --> Payment
    User --> Listing
    User --> Donation
    User --> Recycling
    User --> Promo
    User --> Token

    Admin --> Manage
    Manage --> Listing
    Manage --> Donation
    Manage --> Recycling

    Payment --> Gateway
    Donation --> Gateway
    Token --> Gateway

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class User,Admin actor;
    class Order,Sold,Payment,Listing,Donation,Recycling,Promo,Token,View,Manage usecase;
    class Gateway external;
```

## Insert Figure: Order Notification Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor Buyer
    participant UI as Checkout Page
    participant Order as Order / Checkout Service
    participant DB as Database
    participant Notify as Notification Service
    participant Seller
    participant Channel as Email / WhatsApp

    Buyer->>UI: Complete checkout
    UI->>Order: Submit order/payment
    Order->>DB: Save transaction status

    alt Payment failed
        Order->>Notify: Payment failed event
        Notify->>DB: Store buyer notification
        Notify->>Channel: Send failure alert
        Channel-->>Buyer: Payment failed update
    else Payment successful
        Order->>DB: Mark order paid and item sold
        Order->>Notify: Order placed event
        Notify->>DB: Store buyer notification
        Notify-->>Buyer: Order confirmation
        Order->>Notify: Item sold event
        Notify->>DB: Store seller notification
        Notify-->>Seller: Item sold update
    end
```
