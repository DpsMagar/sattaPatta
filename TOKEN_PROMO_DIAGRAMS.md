# Token and Promo Code Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: Token Purchase Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Load Tokens Page]
    C[View Wallet Balance and Token Price]
    D[Select Token Pack]
    E{Choose Payment Method}
    F[Redirect to eSewa]
    G[Redirect to Khalti]
    H{Payment Success?}
    I[Verify Payment]
    J[Credit Wallet Tokens]
    K[Record Token Transaction]
    L[Show Failure Message]
    M([End])

    A --> B --> C --> D --> E
    E -->|eSewa| F --> H
    E -->|Khalti| G --> H
    H -->|No| L --> M
    H -->|Yes| I --> J --> K --> M

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;

    class A,B,C,D,I,J,K,M main;
    class E,H decision;
    class F,G external;
    class L error;
```

## Insert Figure: Promo Code Claim Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Promo Detail / Enter Code]
    C{Logged In?}
    D[Validate Promo Code]
    E{Active and Available?}
    F{User Limit Reached?}
    G{Promo Type}
    H[Credit Wallet Tokens]
    I[Create Used Promo Claim]
    J[Create Active Free Listing Claim]
    K[Increase Collected Count]
    L[Show Error]
    M([End])

    A --> B --> C
    C -->|No| L --> M
    C -->|Yes| D --> E
    E -->|No| L
    E -->|Yes| F
    F -->|Yes| L
    F -->|No| G
    G -->|Token Credit| H --> I --> K --> M
    G -->|Free Listing| J --> K --> M

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;

    class A,B,D,H,I,J,K,M main;
    class C,E,F,G decision;
    class L error;
```

## Insert Figure: Token and Promo Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    User[Registered User]
    Admin[Admin]
    Gateway[eSewa / Khalti]

    subgraph System["SattaPatta Token and Promo System"]
        ViewWallet([View Wallet Balance])
        TopUp([Buy Tokens])
        VerifyPay([Verify Payment])
        ClaimPromo([Claim Promo Code])
        TokenCredit([Receive Token Credit])
        FreeListing([Receive Free Listing])
        ListItem([Use on Item Listing])
        ManagePromo([Manage Promo Codes])
    end

    User --> ViewWallet
    User --> TopUp
    User --> ClaimPromo
    User --> ListItem

    Admin --> ManagePromo

    TopUp --> Gateway
    Gateway --> VerifyPay
    VerifyPay --> ViewWallet
    ClaimPromo --> TokenCredit
    ClaimPromo --> FreeListing
    TokenCredit --> ViewWallet
    FreeListing --> ListItem
    ManagePromo --> ClaimPromo

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class User,Admin actor;
    class ViewWallet,TopUp,VerifyPay,ClaimPromo,TokenCredit,FreeListing,ListItem,ManagePromo usecase;
    class Gateway external;
```

## Insert Figure: Token Top-Up Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor User
    participant UI as Load Tokens Page
    participant C as WalletController
    participant S as Payment Service
    participant DB as Database
    participant Pay as eSewa / Khalti

    User->>UI: Select token pack
    UI->>C: Initiate token top-up
    C->>S: prepareTopUp(tokenCount)
    S->>DB: Create REQUESTED transaction
    S-->>C: Payment redirect data
    C-->>UI: Redirect to gateway
    UI->>Pay: Complete payment

    alt Payment failed
        Pay-->>C: Failure callback
        C->>S: failTopUp()
        S->>DB: Mark transaction FAILED
        C-->>UI: Show failure message
    else Payment successful
        Pay-->>C: Success callback
        C->>S: completeTopUp()
        S->>Pay: Verify payment
        Pay-->>S: Payment confirmed
        S->>DB: Credit token wallet
        S->>DB: Save token transaction
        C-->>UI: Redirect to items page
        UI-->>User: Show tokens loaded
    end
```
