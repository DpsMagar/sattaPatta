# Authentication Diagrams

These compact Mermaid diagrams are designed for Mermaid Live Editor screenshots and should fit better on a single screen before pasting into MS Word.

## Insert Figure: Authentication Activity Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","primaryTextColor":"#111827","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":28,"rankSpacing":35}}}%%
flowchart TD
    A([Start])
    B[Open Login / Register]
    C{Choose Auth Method}
    D[Register / Login Details]
    E{Valid Details?}
    F[Send / Verify OTP]
    G[Google OAuth]
    H{Admin Login?}
    I{Admin Role?}
    J[Generate JWT / Session]
    K[Redirect to Dashboard / Storefront]
    L[Show Error]
    M([End])

    A --> B --> C
    C -->|Normal Auth| D --> E
    C -->|Google OAuth| G --> F
    E -->|No| L --> B
    E -->|Yes| F --> H
    H -->|No| J
    H -->|Yes| I
    I -->|No| L
    I -->|Yes| J
    J --> K --> M

    classDef main fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef decision fill:#ffffff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef error fill:#fff1f1,stroke:#dc2626,stroke-width:2px,color:#111827;

    class A,M,B,D,F,G,J,K main;
    class C,E,H,I decision;
    class L error;
```

## Insert Figure: Authentication Use Case Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"13px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111","edgeLabelBackground":"#d9d9d9"},"flowchart":{"curve":"linear","nodeSpacing":30,"rankSpacing":35}}}%%
flowchart LR
    Customer[Customer]
    Admin[Admin]

    subgraph System["SattaPatta Authentication System"]
        Register([Register])
        Login([Login])
        Verify([Verify OTP])
        OAuth([Google OAuth Login])
        Reset([Reset Password])
        Refresh([Refresh Token])
        Logout([Logout])
        AdminLogin([Admin Login])
    end

    Google[Google OAuth]
    Twilio[Twilio WhatsApp OTP]
    Mail[SMTP Email]

    Customer --> Register
    Customer --> Login
    Customer --> OAuth
    Customer --> Reset
    Customer --> Logout

    Admin --> AdminLogin
    Admin --> Refresh
    Admin --> Logout

    Register -.-> Verify
    OAuth -.-> Verify
    Reset --> Twilio
    Verify --> Twilio
    Reset --> Mail
    OAuth --> Google

    classDef actor fill:#ffffff,stroke:#111827,stroke-width:2px,color:#111827;
    classDef usecase fill:#eaf2ff,stroke:#2563eb,stroke-width:2px,color:#111827;
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#111827;

    class Customer,Admin actor;
    class Register,Login,Verify,OAuth,Reset,Refresh,Logout,AdminLogin usecase;
    class Google,Twilio,Mail external;
```

## Insert Figure: Authentication Class Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","primaryColor":"#eaf2ff","primaryBorderColor":"#2563eb","lineColor":"#111111"}}}%%
classDiagram
    direction LR

    class AuthController {
        +register()
        +login()
        +adminLogin()
        +refresh()
        +logout()
    }

    class CustomerAuthController {
        +register()
        +verifyPhone()
        +resetPassword()
    }

    class OAuthController {
        +completeProfile()
        +verifyPhone()
    }

    class AuthService {
        +register()
        +login()
        +loginAdmin()
        +verifyPhone()
        +verifyEmail()
        +resetPassword()
    }

    class JwtService {
        +generateAccessToken()
        +generateRefreshToken()
        +isTokenValid()
    }

    class JwtAuthenticationFilter {
        +filterRequest()
    }

    class User {
        +id
        +phone
        +email
        +role
        +status
    }

    class PhoneVerificationToken {
        +token
        +expiresAt
    }

    class EmailVerificationToken {
        +token
        +expiresAt
    }

    class PasswordResetToken {
        +token
        +expiresAt
    }

    AuthController --> AuthService
    CustomerAuthController --> AuthService
    OAuthController --> AuthService
    AuthService --> JwtService
    AuthService --> User
    JwtAuthenticationFilter --> JwtService
    User "1" --> "0..*" PhoneVerificationToken
    User "1" --> "0..*" EmailVerificationToken
    User "1" --> "0..*" PasswordResetToken

```

## Insert Figure: Login Sequence Diagram

```mermaid
%%{init: {"theme":"base","themeVariables":{"fontFamily":"Arial","fontSize":"12px","background":"#ffffff","actorBkg":"#ffffff","actorBorder":"#111827","activationBkgColor":"#eaf2ff","activationBorderColor":"#2563eb","signalColor":"#111111","signalTextColor":"#111827","noteBkgColor":"#d9d9d9"}}}%%
sequenceDiagram
    actor User
    participant UI as Login UI
    participant C as AuthController
    participant S as AuthService
    participant DB as UserRepository
    participant JWT as JwtService

    User->>UI: Enter phone and password
    UI->>C: POST /login
    C->>S: Validate credentials
    S->>DB: Find user by phone
    DB-->>S: User record

    alt Invalid credentials
        S-->>C: Authentication failed
        C-->>UI: 401 Unauthorized
        UI-->>User: Show error
    else Valid credentials
        S->>JWT: Generate access token
        S->>JWT: Generate refresh token
        JWT-->>S: Tokens
        S-->>C: Auth response
        C-->>UI: Tokens / cookies
        UI-->>User: Redirect to page
    end
```
