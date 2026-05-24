# Marketplace and Item Listing Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: Product Browsing Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Storefront / Product Page]
    C[Select Collection or Search Products]
    D[Load Verified Available Items]
    E{Items Found?}
    F[Display Product Cards]
    G[Open Product Detail / Quick View]
    H{User Logged In?}
    I[Add to Cart / Favorite]
    J[Prompt Login]
    K[Continue Browsing]
    L([End])

    A --> B --> C --> D --> E
    E -->|No| K --> L
    E -->|Yes| F --> G --> H
    H -->|Yes| I --> K
    H -->|No| J --> K

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef warning fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class A,B,C,D,F,G,I,K,L main;
    class E,H decision;
    class J warning;
```

## Insert Figure: Item Listing Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Manage Items]
    C[Enter Item Details]
    D[Upload Primary Image]
    E{Form Valid?}
    F[Save Item as Pending Verification]
    G[Admin Reviews Listing]
    H{Approved?}
    I{Enough Tokens or Free Listing?}
    J[Apply Listing Charge]
    K[Publish as Verified Item]
    L[Reject / Keep Pending]
    M[Show Error]
    N([End])

    A --> B --> C --> D --> E
    E -->|No| M --> B
    E -->|Yes| F --> G --> H
    H -->|No| L --> N
    H -->|Yes| I
    I -->|No| M
    I -->|Yes| J --> K --> N

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;
    classDef admin fill:#f0fdf4,stroke:#22c55e,stroke-width:2px,color:#111827;

    class A,B,C,D,F,J,K,N main;
    class E,H,I decision;
    class G admin;
    class L,M error;
```

## Insert Figure: Marketplace Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    Guest[Guest]
    User[Registered User]
    Admin[Admin]
    Gateway[eSewa / Khalti]

    subgraph System["SattaPatta Marketplace"]
        Browse([Browse Products])
        ViewDetail([View Product Detail])
        Cart([Use Cart / Favorites])
        Checkout([Checkout])
        ListItem([List Item])
        ManageItems([Manage Own Items])
        Promo([Collect Promo Code])
        Tokens([Load Wallet Tokens])
        Review([Approve / Reject Listings])
    end

    Guest --> Browse
    Guest --> ViewDetail

    User --> Browse
    User --> ViewDetail
    User --> Cart
    User --> Checkout
    User --> ListItem
    User --> ManageItems
    User --> Promo
    User --> Tokens

    Admin --> Review
    Admin --> ManageItems

    Checkout --> Gateway
    Tokens --> Gateway
    ListItem -.->|requires approval| Review
    ListItem -.->|may use| Promo
    ListItem -.->|may use| Tokens

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class Guest,User,Admin actor;
    class Browse,ViewDetail,Cart,Checkout,ListItem,ManageItems,Promo,Tokens,Review usecase;
    class Gateway external;
```

## Insert Figure: Item Listing Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor User
    participant UI as Manage Items Page
    participant C as HomeController
    participant S as CustomerItemService
    participant DB as ItemRepository
    participant Admin as Admin Review
    participant Charge as ListingChargeService
    participant Wallet as Token Wallet

    User->>UI: Fill item form and upload image
    UI->>C: POST /items
    C->>C: Validate form and image

    alt Invalid form
        C-->>UI: Return validation error
        UI-->>User: Show error
    else Valid form
        C->>S: createItem(request)
        S->>DB: Save item as PENDING_VERIFICATION
        DB-->>S: Saved item
        S-->>C: Item submitted
        C-->>UI: Redirect to manage items
        UI-->>User: Show submitted for verification

        Admin->>DB: Review pending item
        Admin->>Charge: Apply approval charge
        Charge->>Wallet: Deduct tokens or apply free listing
        Charge-->>Admin: Charge applied
        Admin->>DB: Mark item VERIFIED
    end
```
