# Functional Decomposition Diagram

This FDD is based on the actual SattaPatta project modules and shows the main subsystems with their related functions.

```mermaid
flowchart TB
    Root["SattaPatta Thrift Marketplace System"]

    Auth["User and Authentication<br/>Subsystem"]
    Market["Marketplace Listing<br/>Subsystem"]
    OrderPay["Cart, Order and Payment<br/>Subsystem"]
    TokenPromo["Token and Promo Code<br/>Subsystem"]
    Donation["Donation<br/>Subsystem"]
    Admin["Admin Management<br/>Subsystem"]
    Content["Content and Support<br/>Subsystem"]

    Root --> Auth
    Root --> Market
    Root --> OrderPay
    Root --> TokenPromo
    Root --> Donation
    Root --> Admin
    Root --> Content

    Auth --> A1["User Registration"]
    A1 --> A2["User Login"]
    A2 --> A3["Admin Login"]
    A3 --> A4["Email Verification"]
    A4 --> A5["Phone Verification"]
    A5 --> A6["Password Reset"]
    A6 --> A7["Profile Management"]

    Market --> M1["Browse Products"]
    M1 --> M2["View Product Details"]
    M2 --> M3["Create Item Listing"]
    M3 --> M4["Upload Item Images"]
    M4 --> M5["Manage Own Listings"]
    M5 --> M6["Admin Listing Review"]
    M6 --> M7["Approve / Reject Listing"]

    OrderPay --> O1["Add to Cart"]
    O1 --> O2["Add to Favorites"]
    O2 --> O3["Checkout Product"]
    O3 --> O4["eSewa Checkout Payment"]
    O4 --> O5["Order Management"]
    O5 --> O6["Cancellation Request"]
    O6 --> O7["Refund Processing"]

    TokenPromo --> T1["View Token Balance"]
    T1 --> T2["Load Wallet Tokens"]
    T2 --> T3["eSewa / Khalti Token Payment"]
    T3 --> T4["Token Transaction History"]
    T4 --> T5["View Promo Codes"]
    T5 --> T6["Collect Promo Code"]
    T6 --> T7["Use Promo Tokens / Free Listings"]

    Donation --> D1["Submit Donation Request"]
    D1 --> D2["Upload Collection Image"]
    D2 --> D3["Enter Pickup Details"]
    D3 --> D4["View Donation History"]
    D4 --> D5["Admin Review Donation"]
    D5 --> D6["Update Donation Status"]
    D6 --> D7["Assign Reward Tokens"]

    Admin --> AD1["View Dashboard"]
    AD1 --> AD2["Manage Products"]
    AD2 --> AD3["Manage Orders"]
    AD3 --> AD4["Manage Users"]
    AD4 --> AD5["Manage Donations"]
    AD5 --> AD6["Manage Promo Codes"]
    AD6 --> AD7["Manage Settings"]
    AD7 --> AD8["View Reports"]

    Content --> C1["Manage Hero Sections"]
    C1 --> C2["Manage About Page"]
    C2 --> C3["Manage Blog Posts"]
    C3 --> C4["Contact Support"]
    C4 --> C5["Chatbot Support"]
    C5 --> C6["Platform Information"]

    %% Styling similar to the reference FDD
    classDef root fill:#e8e5ff,stroke:#6d5bd0,stroke-width:2px,color:#312e81;
    classDef subsystem fill:#eeeaff,stroke:#b7afea,stroke-width:1.5px,color:#333333;
    classDef function fill:#e7e7e7,stroke:#d1d5db,stroke-width:1.2px,color:#333333;

    class Root root;
    class Auth,Market,OrderPay,TokenPromo,Donation,Admin,Content subsystem;
    class A1,A2,A3,A4,A5,A6,A7,M1,M2,M3,M4,M5,M6,M7,O1,O2,O3,O4,O5,O6,O7,T1,T2,T3,T4,T5,T6,T7,D1,D2,D3,D4,D5,D6,D7,AD1,AD2,AD3,AD4,AD5,AD6,AD7,AD8,C1,C2,C3,C4,C5,C6 function;
```

