# Cart, Checkout, and Payment Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: Cart Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Browse Product]
    C[Open Product Detail]
    D{Logged In?}
    E[Add Item to Cart]
    F[View Cart]
    G{Cart Empty?}
    H[Show Cart Items and Total]
    I[Remove Item / Continue Shopping]
    J[Proceed to Checkout]
    K[Redirect to Login]
    L([End])

    A --> B --> C --> D
    D -->|No| K --> L
    D -->|Yes| E --> F --> G
    G -->|Yes| I --> L
    G -->|No| H --> J --> L
    H --> I --> B

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef warning fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class A,B,C,E,F,H,I,J,L main;
    class D,G decision;
    class K warning;
```

## Insert Figure: Checkout Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Shopping Cart]
    C{Available Items?}
    D[Enter Delivery Details]
    E{Form Valid?}
    F[Create Checkout Session]
    G[Redirect to eSewa]
    H{Payment Success?}
    I[Verify Payment]
    J[Mark Items Sold]
    K[Clear Cart and Show Receipt]
    L[Mark Payment Failed]
    M[Show Error]
    N([End])

    A --> B --> C
    C -->|No| M --> N
    C -->|Yes| D --> E
    E -->|No| M
    E -->|Yes| F --> G --> H
    H -->|No| L --> M
    H -->|Yes| I --> J --> K --> N

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class A,B,D,F,I,J,K,N main;
    class C,E,H decision;
    class G external;
    class L,M error;
```

## Insert Figure: Checkout Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    Customer[Customer]
    Gateway[eSewa Gateway]

    subgraph System["SattaPatta Checkout System"]
        AddCart([Add Item to Cart])
        ViewCart([View Cart])
        RemoveCart([Remove Cart Item])
        Checkout([Checkout Cart])
        Pay([Pay Online])
        Verify([Verify Payment])
        Receipt([View Receipt])
        Sold([Mark Items Sold])
    end

    Customer --> AddCart
    Customer --> ViewCart
    Customer --> RemoveCart
    Customer --> Checkout
    Customer --> Receipt

    Checkout --> Pay
    Pay --> Gateway
    Gateway --> Verify
    Verify --> Sold
    Verify --> Receipt

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class Customer actor;
    class AddCart,ViewCart,RemoveCart,Checkout,Pay,Verify,Receipt,Sold usecase;
    class Gateway external;
```

## Insert Figure: Payment Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor Customer
    participant UI as Cart Page
    participant C as CheckoutController
    participant S as CartCheckoutService
    participant DB as Database
    participant Pay as eSewa Gateway

    Customer->>UI: Submit checkout form
    UI->>C: POST /checkout/esewa/initiate
    C->>S: prepareEsewaCheckout()
    S->>DB: Create requested transactions
    S-->>C: Signed eSewa form data
    C-->>UI: Render eSewa redirect form
    UI->>Pay: Redirect payment request

    alt Payment failed
        Pay-->>C: Failure callback
        C->>S: failCheckout()
        S->>DB: Mark transactions FAILED
        C-->>UI: Redirect to cart with error
    else Payment successful
        Pay-->>C: Success callback with data
        C->>S: completeCheckout(data)
        S->>Pay: Verify payment status
        Pay-->>S: Payment COMPLETE
        S->>DB: Mark paid and items SOLD
        S->>DB: Remove purchased cart items
        C-->>UI: Redirect to receipt
        UI-->>Customer: Show checkout receipt
    end
```
