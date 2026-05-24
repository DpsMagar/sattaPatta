# SattaPatta Project Description

SattaPatta is a full-stack thrift marketplace and donation platform. The main purpose of the project is to provide an online system where people can reuse, sell, buy, donate, and manage second-hand clothing and related items. The platform combines a customer-facing web application, an admin dashboard, backend APIs, digital payment integrations, token-based listing features, promo code management, donation workflows, and a starter mobile application.

The project is mainly implemented as a Spring Boot backend application. It also contains a Next.js admin frontend and an Expo React Native mobile app foundation. The backend is the core of the system because it handles the database models, customer pages, authentication, business logic, payments, listing management, donation management, promo code logic, admin APIs, and content management.

## What The Project Does

SattaPatta allows users to browse thrift products, view product details, register an account, login, verify their phone and email, list their own items, edit their listings, add products to cart, add products to favorites, checkout using eSewa, donate items for pickup, collect promo codes, and buy wallet tokens through eSewa or Khalti. The token system is used to control listing creation and listing costs. Users can purchase tokens and spend them when listing items. Promo codes can also give users tokens or free listings.

The admin side of the system allows administrators to monitor and control the platform. Admins can view dashboard statistics, approve or reject product listings, manage orders, process cancellations and refunds, manage donation requests, view donation reports, create and manage promo codes, view promo reports, view token reports, manage users, update platform settings, and update public website content such as hero sections, about page content, and blog posts.

The project also includes chatbot support. The chatbot has a backend endpoint for handling user messages and can answer questions related to products, listings, promo codes, and tokens. There is also optional Hugging Face configuration for AI-based message interpretation.

## Technologies Used

The backend uses Java 17 and Spring Boot 4.0.0. It uses Spring Web MVC for web controllers and APIs, Spring Data JPA for database access, Spring Security for authentication and authorization, Spring OAuth2 Client for OAuth login, Spring Validation for validating requests, Spring Mail for sending emails, Thymeleaf for server-rendered customer pages, MySQL Connector/J for MySQL database connectivity, Lombok for reducing boilerplate code, Jackson for JSON handling, and JJWT for generating and validating JWT access and refresh tokens. Admin real-time notifications can be supported through Spring WebSocket with STOMP messaging so that dashboard clients can receive updates without continuously refreshing REST APIs.

The customer-facing web pages use Thymeleaf templates with static frontend assets. The static UI includes Bootstrap, jQuery, Slick carousel, Lightbox2, Select2, Date Range Picker, Magnific Popup, Perfect Scrollbar, SweetAlert, Font Awesome, Material Design Iconic Font, Linearicons, and custom CSS/JavaScript. The backend also contains Tailwind CSS tooling for generating static CSS.

The admin frontend uses Next.js 16, React 19, TypeScript, Tailwind CSS, Material UI, MUI Icons, MUI X Data Grid, Redux Toolkit, RTK Query, React Redux, ESLint, Prettier, and PostCSS. It communicates with the backend through REST APIs, mainly under `/api/admin`.

The mobile app uses Expo 54, Expo Router, React Native, React, TypeScript, React Navigation, Expo Vector Icons, Expo Image, Expo Haptics, Expo Font, Expo Linking, Expo Web Browser, React Native Reanimated, React Native Gesture Handler, React Native Safe Area Context, and React Native Web. At the current stage, the mobile app is mostly a starter Expo application with home, explore, modal, routing, theming, and reusable components. It is prepared for future mobile development but is not yet fully connected to the SattaPatta backend.

The project integrates or prepares integration with eSewa, Khalti, Twilio WhatsApp, email SMTP, OAuth2 providers, and Hugging Face. eSewa is used for product checkout and token top-up. Khalti is used for token wallet top-up. Twilio WhatsApp is configured for OTP delivery. Spring Mail is used for email verification and contact messages. OAuth2 is used for social login/profile completion. Hugging Face is configured as an optional AI service for chatbot interpretation.

## Main Parts Of The Project

The backend contains controllers, services, repositories, models, DTOs, enums, configuration classes, exception handling, helper classes, and security filters. Controllers receive web requests and API requests. Services contain the business logic. Repositories communicate with the database through Spring Data JPA. Models define the database entities. DTOs define request and response objects. Enums define fixed values such as roles, statuses, payment methods, and admin actions. Configuration classes set up security, payment gateways, CORS, converters, OAuth, WhatsApp, and other application-level settings.

The customer website is rendered with Thymeleaf. It includes pages such as home, product listing, product detail, blog, blog detail, about, contact, cart, donation, login, register, profile, account edit, email verification, phone verification, forgot password, reset password, token loading, checkout receipt, OAuth profile completion, and item management.

The admin dashboard is built with Next.js. It includes dashboard overview, products, orders, cancellation requests, refund processing, users, token report, promo codes, promo report, settings, donation requests, pickup pending, donation pending, donation report, hero setup, hero section two setup, about setup, and blog setup.

The mobile app is an Expo-based project. It currently contains starter app screens and reusable components such as themed text, themed view, collapsible sections, external links, haptic tab support, icons, and theme constants.

## User Features

Users can register by providing their account details. The authentication system supports password-based registration and login, phone verification, email verification, password reset through OTP, and OAuth-based login. JWT tokens are used for API authentication, while the customer-facing web application also uses Spring Security behavior for protected web pages.

After logging in, users can manage their account profile. They can view and edit personal information, verify email, and see account-related details. Users can browse products from the public product pages, open product detail pages, and use quick-view functionality. Products contain information such as title, description, price, category, gender, listing type, item age, seller information, and images.

Users can create their own item listings. When creating or editing listings, they can enter title, description, price, category, gender, item age, listing type, and upload images. The listing system supports primary and secondary item images. Listings can be connected to token usage, promo token usage, wallet token usage, and free listing usage. Items also have statuses so that listings can be reviewed and managed.

Users can add products to their cart and remove them from the cart. They can also add products to favorites and remove them from favorites. Cart and favorite data is managed by backend services and stored in the database.

For purchasing items, the project supports checkout through eSewa. The backend prepares eSewa checkout data, redirects the user to the eSewa payment form, handles success and failure callbacks, records transactions, updates payment status, and displays a checkout receipt. Transaction data includes buyer, item, amount, payment method, merchant transaction UUID, gateway reference ID, checkout session UUID, delivery address, delivery note, admin notes, cancellation state, refund state, and transaction status.

Users can submit donation requests. A donation request includes item count, item description, whether the items need washing, whether the donation includes shoes or accessories, collection image, contact name, contact phone, pickup address, city, area, landmark, preferred pickup date, preferred pickup window, notes, status, admin notes, and possible reward tokens. Users can view their donation history and edit donation requests when allowed.

Users can buy wallet tokens. Token top-up is supported through eSewa and Khalti. The token loading page shows token balance, token price, suggested token packs, custom token quantity, payment gateway options, and total price. Tokens can then be used for listing charges. Platform settings control token price, tokens per listing, boost cost, and payment gateway availability.

Users can collect promo codes. Promo codes can provide token value or free listing value. Promo codes have a title, code, description, image, type, total quantity, collected count, per-user limit, validity period, and active status. When users collect promo codes, the system creates promo claims. Promo claims track claimed tokens, remaining tokens, claimed free listings, remaining free listings, expiry time, and claim status.

The platform also includes contact and blog features. Users can submit contact messages, and the system sends messages to the configured support email. Blog posts contain title, excerpt, category, author, publish date, comments label, image, detail paragraphs, quote, tags, and display order.

## User Flows

The project supports multiple user flows depending on whether the person is a guest, registered customer, admin, or super admin.

### Guest User Flow

A guest user can open the SattaPatta website and browse public pages without logging in. The guest can view the home page, browse product listings, open product detail pages, read blog posts, view the about page, open the contact page, and view public promo code details. If the guest wants to list an item, add items to cart, add favorites, collect promo codes, donate items, or checkout, the system requires the user to register or login.

The general guest flow is:

1. User visits the website.
2. User browses public pages such as home, products, blogs, about, and contact.
3. User views product or promo details.
4. User chooses an action that needs an account.
5. System redirects or expects the user to login/register.

### Registration And Login Flow

A new user can create an account through the registration page. The backend stores the user's account details, creates verification codes, and supports phone and email verification. The project also supports OAuth login, where the user may need to complete missing profile details and verify phone number after OAuth authentication.

The normal registration flow is:

1. User opens the register page.
2. User enters required account details.
3. System validates the request.
4. System creates the user account.
5. System creates verification code records.
6. User verifies phone through OTP.
7. User verifies email through email verification code.
8. User can login and access protected customer features.

The login flow is:

1. User opens the login page.
2. User enters phone and password.
3. System validates credentials.
4. System authenticates the user.
5. User can access profile, cart, favorites, listing, donation, token, and checkout features.

The password reset flow is:

1. User opens forgot password page.
2. User enters phone number.
3. System creates and sends password reset OTP.
4. User verifies reset OTP.
5. User enters new password and confirmation.
6. System updates the password.
7. User can login with the new password.

### Account Management Flow

After logging in, users can open their account page. They can view profile details, email verification status, and account information. They can edit profile details and request email verification if their email is not verified.

The account flow is:

1. User logs in.
2. User opens account/profile page.
3. User views account details.
4. User edits profile if needed.
5. User sends email verification code if email is unverified.
6. User enters verification code.
7. System updates verification status.

### Product Browsing Flow

Users can browse items from the product listing page. The system displays available marketplace items with images, categories, listing type, seller, and price information. Users can open product details or quick-view information.

The browsing flow is:

1. User opens product listing page.
2. System loads available products.
3. User views product cards.
4. User opens product detail or quick view.
5. User decides whether to add to cart, add to favorites, or continue browsing.

### Item Listing Flow

Registered users can create item listings. A listing may require tokens, depending on platform settings. The listing can also use promo tokens or free listing benefits if the user has collected promo codes.

The item listing flow is:

1. User logs in.
2. User opens item listing page.
3. User enters title, description, price, category, gender, age, listing type, and other item details.
4. User uploads primary and secondary item images.
5. User selects a promo claim if available.
6. System checks token cost, wallet balance, and promo/free listing benefits.
7. System saves the item.
8. Item enters a status that can be reviewed or managed.
9. Admin can later approve or reject the listing.
10. If approved, listing charge logic can apply token usage.

### Item Management Flow

Users can view and manage their own listed items. They can edit listings and see listing-related token information.

The item management flow is:

1. User logs in.
2. User opens own items or item management page.
3. System shows user's listings and token balance.
4. User edits an item if needed.
5. System updates item information.
6. User can monitor listing status.

### Cart And Checkout Flow

Users can add available products to the cart and checkout using eSewa. The backend prepares payment data, redirects the user to eSewa, handles payment success or failure, updates transaction records, and generates a receipt.

The cart and checkout flow is:

1. User logs in.
2. User browses products.
3. User adds item to cart.
4. User opens cart page.
5. User reviews cart items.
6. User enters checkout/delivery details.
7. User starts eSewa checkout.
8. Backend prepares eSewa payment form data.
9. User is redirected to eSewa.
10. User completes or fails payment on eSewa.
11. eSewa redirects back to the system.
12. Backend validates and completes payment result.
13. System updates transaction status.
14. User sees checkout receipt after successful payment.

### Favorites Flow

Users can save items they are interested in by adding them to favorites.

The favorites flow is:

1. User logs in.
2. User browses products.
3. User adds item to favorites.
4. System stores the favorite item.
5. User opens favorites page.
6. User can remove items from favorites.

### Token Top-Up Flow

Tokens are used for listing charges. Users can load tokens into their wallet through eSewa or Khalti.

The token top-up flow is:

1. User logs in.
2. User opens token loading page.
3. System shows current wallet balance, token price, and tokens per listing.
4. User selects a suggested token pack or enters custom quantity.
5. User chooses eSewa or Khalti.
6. Backend creates a token top-up transaction.
7. User completes payment through the selected gateway.
8. Gateway redirects/calls back to the backend.
9. Backend verifies payment result.
10. System increases user's token wallet balance.
11. Token transaction is stored for reports.

### Promo Code Flow

Promo codes allow users to receive token benefits or free listing benefits. Admins create promo codes, and users collect them while they are active and valid.

The promo code flow is:

1. Admin creates a promo code with type, value, quantity, limit, image, and validity period.
2. User views featured promo codes or opens promo detail page.
3. User collects the promo code.
4. System checks if promo code is active, valid, not exhausted, and within per-user limit.
5. System creates a promo claim for the user.
6. User can use promo tokens or free listings while creating item listings.
7. System tracks claimed, remaining, and used promo benefits.
8. Expired claims are marked as expired when needed.

### Donation Flow

Users can donate items through the platform. The donation system collects item details and pickup information so admins can process the donation.

The donation flow is:

1. User logs in.
2. User opens donation page.
3. User enters item count and item description.
4. User marks whether items need washing.
5. User marks whether shoes or accessories are included.
6. User uploads collection image if available.
7. User enters contact and pickup information.
8. User selects preferred pickup date and pickup window.
9. User submits donation request.
10. System stores donation with initial status.
11. Admin reviews the donation request.
12. Admin updates status, notes, and reward information.
13. User can view donation status from donation history.

### Contact Flow

The contact feature lets users or visitors send messages to the platform support team.

The contact flow is:

1. User opens contact page.
2. User enters name, email, subject, and message.
3. System validates the form.
4. System sends the message to the configured support email.
5. User receives success or error feedback.

### Chatbot Flow

The chatbot allows users to ask questions related to the platform.

The chatbot flow is:

1. User enters a chatbot message.
2. Frontend sends the message to `/chatbot/message`.
3. Backend receives the message.
4. Chatbot service interprets the message.
5. If enabled, Hugging Face interpreter can assist in understanding intent.
6. Chatbot action service prepares a response.
7. User receives chatbot response.

### Admin Login Flow

Admins access the admin dashboard through the Next.js frontend.

The admin login flow is:

1. Admin opens admin login page.
2. Admin enters phone and password.
3. Frontend sends request to `/api/auth/admin/login`.
4. Backend validates credentials and role.
5. Backend returns access token and role information.
6. Frontend stores admin token.
7. Admin is redirected to dashboard.
8. Admin APIs are called with authentication token.

### Admin Dashboard Flow

After login, admins can monitor system activity.

The admin dashboard flow is:

1. Admin logs in.
2. Admin opens dashboard.
3. Frontend calls dashboard overview API.
4. Backend returns summary, recent orders, top categories, and activity information.
5. Admin reviews metrics and navigates to management pages.

### Admin Product Approval Flow

Admins can review listed products and approve or reject them.

The admin product flow is:

1. User creates item listing.
2. Listing appears in admin product management.
3. Admin opens product list.
4. Admin reviews product details, images, seller, and token information.
5. Admin chooses approve or reject.
6. Backend updates item status and review notes.
7. If approved, listing charge can be applied.
8. Product becomes available according to its status.

### Admin Order Flow

Admins manage orders from the order management screen.

The admin order flow is:

1. Customer completes checkout.
2. Transaction/order record is created.
3. Admin opens order management.
4. Admin filters or searches orders.
5. Admin opens order details.
6. Admin completes order, handles cancellation, or processes refund depending on order status.
7. Backend updates transaction status and admin notes.

### Cancellation And Refund Flow

Users can request order cancellation, and admins can approve or reject it. Refund processing is handled separately in the admin dashboard.

The cancellation and refund flow is:

1. User requests cancellation for an order.
2. System marks cancellation as requested.
3. Admin opens cancellation requests.
4. Admin approves or rejects cancellation.
5. If refund is needed, order moves to refund processing.
6. Admin processes refund.
7. Backend updates cancellation and refund status.

### Admin Donation Management Flow

Admins process user donation requests.

The admin donation flow is:

1. User submits donation request.
2. Admin opens donation management.
3. Admin reviews item details and pickup information.
4. Admin updates donation status.
5. Admin adds notes or reward value.
6. Donation can move through requested, pickup pending, donation pending, completed, or rejected states.
7. Admin views donation report for summary information.

### Admin Promo Code Flow

Admins create and manage promo campaigns.

The admin promo flow is:

1. Admin opens promo code management.
2. Admin creates promo code with title, code, description, type, value, quantity, limit, validity, and image.
3. Promo becomes available if active and within valid dates.
4. Users collect promo codes.
5. System tracks promo claims and usage.
6. Admin opens promo report to view issued, used, and remaining benefits.
7. Admin can update or deactivate promo codes.

### Admin User Management Flow

Admins can control user account status.

The admin user flow is:

1. Admin opens users page.
2. System loads registered users.
3. Admin searches or filters users.
4. Admin views user information.
5. Admin activates, suspends, or bans a user.
6. Backend updates account status.

### Admin Settings And Content Flow

Admins can update platform settings and public website content.

The settings and content flow is:

1. Admin opens settings or setup pages.
2. System loads current platform settings or content.
3. Admin edits values such as platform name, support email, token settings, payment settings, contact details, social links, hero text, images, about content, or blog content.
4. Admin saves changes.
5. Backend stores updated settings/content.
6. Public website uses updated content.

## Admin Features

The admin dashboard gives administrators control over the marketplace. Admins can login through the admin login page and receive an access token. The frontend stores admin authentication details and uses them when calling protected backend APIs.

The dashboard overview shows important platform statistics such as total products, pending orders, average order value, recent orders, top categories, and activity information. Admins can use filters and search tools in several dashboard screens.

The admin dashboard can also include WebSocket-based real-time notifications. This feature would allow the backend to push instant alerts to connected admin clients when important admin-side events occur, such as a new product listing awaiting approval, a new order being placed, a cancellation or refund request being submitted, a donation request being created, or a user account requiring attention. It can also notify users when an admin performs an action that affects them, such as approving or rejecting a listing, changing an order status, updating a donation status, processing a refund, or applying reward tokens. In this design, REST APIs continue to handle the actual business operations, while WebSocket is used only for live event delivery and dashboard notification updates.

Admins can manage products and listings. They can view listed products, create products, approve listings, reject listings, and add admin notes. Product approval can also trigger listing token charge logic. Product information includes title, category, seller, listing type, price, status, images, verification notes, reviewed by, reviewed at, listing token cost, promo tokens used, wallet tokens used, and listing charge time.

Admins can manage orders. They can view all orders, inspect order details, complete orders, handle cancellation requests, approve or reject cancellations, process refunds, and add notes. The system separates normal orders, cancellation requests, and refund processing into different admin views.

Admins can manage users. They can list registered users and update user account status. User status actions include activating, suspending, or banning users. Roles include `USER`, `ADMIN`, and `SUPER_ADMIN`.

Admins can manage donations. They can view donation requests, update donation details, apply donation actions, move donations through statuses, and view donation reports. The frontend defines donation statuses such as `REQUESTED`, `PICKUP_PENDING`, `DONATION_PENDING`, `COMPLETED`, and `REJECTED`.

Admins can manage promo codes. They can create promo codes, edit promo codes, activate or deactivate them, upload promo images, set token/free listing benefits, define total quantity, define per-user limit, and set validity periods. Admins can also view promo reports showing issued, remaining, and used promo benefits.

Admins can view token reports. Token reports help track token purchases and token-related transactions. This is important because the platform uses tokens for listing charges and promo rewards.

Admins can manage platform settings. Settings include platform name, support email, maintenance mode, token price, tokens per listing, boost cost, payment gateway enable/disable flags, timezone, log retention days, email error alerts, contact phone numbers, contact address, and social links.

Admins can manage public website content. The content management features include homepage hero section text and images, secondary hero section items, about page story content, about page mission content, about page images, and blog posts. This allows the public website to be updated from the admin dashboard without directly editing code.

## Backend APIs And Routes

The backend exposes REST APIs for authentication, public products, chatbot messages, cart/favorites, and admin operations. Authentication APIs include registration, login, admin login, token refresh, and logout. Public APIs include product listing and item quick view. The chatbot endpoint accepts user messages and returns chatbot responses.

Admin APIs are available under `/api/admin`. They include dashboard overview, product management, promo code management, promo reports, order management, cancellation requests, refund processing, token reports, donation management, donation reports, user management, settings, hero setup, about setup, second hero setup, blog setup, and blog image upload.

For real-time admin notifications, the backend can expose a WebSocket endpoint such as `/ws` and publish messages to admin topics when selected actions are completed. Admin dashboard clients can subscribe to notification channels to receive live alerts, while user-specific notifications can be sent to authenticated user destinations when an admin action changes that user's listing, order, donation, refund, or token status.

The backend also contains MVC routes for customer-facing pages. These include home, product pages, blog pages, about, contact, cart, donation, account, profile editing, checkout, wallet token loading, item listing, item management, OAuth flows, password reset flows, phone verification, and email verification.

## Database Models

The main database entities are `User`, `Item`, `Transaction`, `TokenWallet`, `TokenTransaction`, `PromoCode`, `PromoClaim`, `PromoUsage`, `Donation`, `CartItem`, `FavoriteItem`, `BlogPost`, `PlatformSettings`, `HeroSetupTwoItem`, `ItemVerification`, `EmailVerificationToken`, `PhoneVerificationToken`, `PasswordResetToken`, `StoreSeller`, and `Recycling`.

`User` stores user account information such as email, password, authentication provider, provider ID, username, phone, role, enabled state, email verification, phone verification, and account status.

`Item` stores marketplace listings. It contains seller/user information, title, description, price, category, custom category, gender, status, item age, images, deletion flag, item type, selected promo claim, listing token cost, promo tokens used, wallet tokens used, free listings used, and listing charge time.

`Transaction` stores order and payment information. It connects buyers and items, stores amount, merchant transaction ID, checkout session ID, gateway reference ID, customer name, phone, delivery address, delivery note, admin notes, cancellation request data, refund data, payment method, and transaction status.

`TokenWallet` stores each user's token balance. `TokenTransaction` stores token transaction history. `PromoCode` stores promo definitions. `PromoClaim` stores user promo claims. `PromoUsage` stores promo usage records. `Donation` stores donation requests. `CartItem` and `FavoriteItem` store user cart and favorite collections. `BlogPost` stores blog content. `PlatformSettings` stores configurable platform and content settings.

## Security

The project uses Spring Security. API authentication is handled with JWT tokens. The backend has a JWT authentication filter that reads tokens from requests and sets the authenticated user in Spring Security. Passwords are encoded using Spring Security password encoding. The system supports access tokens, refresh tokens, admin login, normal user login, logout, and protected API routes.

The project also supports phone verification, email verification, password reset OTP, and OAuth2 login. Phone OTP delivery is configured through Twilio WhatsApp. Email verification is handled through Spring Mail. OAuth2 login uses a success handler that checks whether a user needs to complete profile details or phone verification.

For production use, secrets and credentials should be moved out of source code into environment variables or secure configuration. Payment keys, Twilio credentials, JWT secrets, mail credentials, OAuth secrets, and database credentials should not be hardcoded.

## Payment System

The payment system supports eSewa and Khalti. eSewa is used for both product checkout and wallet token top-up. Khalti is used for wallet token top-up. During checkout or top-up, the backend prepares payment data, sends the user to the gateway, handles the callback, checks payment status, updates transaction records, updates token balances when needed, and handles failure cases.

The checkout flow creates and updates transaction data. The token top-up flow increases the user's token wallet balance after a successful payment. Platform settings can enable or disable eSewa, Khalti, and bank transfer options.

## Token And Promo System

The token system is one of the important features of SattaPatta. Users need tokens for listing items. Tokens can be purchased through payment gateways and stored in the user's wallet. The number of tokens required per listing is configurable by the admin. Listing charges can use wallet tokens, promo tokens, or free listing promo benefits.

The promo system allows admins to create promotional campaigns. A promo code can give users token value or free listing count. Promo codes can have limited quantity, per-user claim limits, validity periods, images, descriptions, and active/inactive status. When a user collects a promo code, the system creates a promo claim. The promo claim tracks how many promo tokens or free listings were claimed, how many remain, and whether the claim is active or expired.

## Donation System

The donation system allows users to donate items instead of selling them. Users enter item details, upload a collection image, provide pickup information, and choose a preferred pickup date and time window. Admins can review donation requests, update donation status, write admin notes, and track donation reports. Donation records may also include reward tokens.

This system supports the sustainable fashion goal of the project because it provides an organized way for users to give away reusable items instead of discarding them.

## Chatbot

The backend includes a chatbot message endpoint and services for chatbot responses. The chatbot can respond to user questions related to products, listings, promo codes, and tokens. There is also a Hugging Face interpreter service that can be enabled through configuration for AI-based message interpretation. If Hugging Face is disabled, the chatbot can still use backend rule/action handling.

## Content Management

SattaPatta includes content management features for public website content. Admins can update landing page hero images and headings, secondary hero section items, about page story and mission content, about page images, and blog posts. Blog image upload is also supported. This makes the website more maintainable because public content can be changed through the admin dashboard instead of editing templates manually.

## Testing

The backend currently includes a Spring Boot context load test and an `ItemCategoryTest`. The item category test checks flexible category parsing, including values such as `SHOES`, `Shoe`, `shoe`, `T-Shirt`, and invalid category input. More tests should be added for authentication, JWT handling, product listing, token charge logic, promo claims, checkout, payment callbacks, donation workflows, admin actions, and frontend components.

## Current Status Of The Project

The backend and web/admin features are the most developed parts of the project. The Spring Boot backend contains the core business logic, entities, repositories, controllers, services, security configuration, payment integrations, and Thymeleaf pages. The Next.js admin dashboard contains many admin screens connected to backend APIs. The Expo mobile app exists as a future-ready foundation but is not yet a complete SattaPatta mobile client.

The project also contains many static assets, uploaded images, fonts, and vendor libraries used by the customer-facing website. It includes a web manifest and service worker file, which suggests progressive web app support or preparation.

## Limitations

The mobile app is not fully implemented yet. The visible mobile code is mostly the default Expo starter project. The backend database configuration is not fully visible in the development properties file, so database credentials may be supplied externally or still need to be configured. Some sensitive default values appear in configuration classes and should be moved to secure external configuration before deployment. Test coverage is currently limited. Uploaded images are stored locally, which may not be suitable for production. A cloud storage service would be better for deployment.

## Future Enhancements

Future improvements can include completing the mobile app, adding WebSocket-based real-time admin notifications, adding seller dashboards, improving search and filtering, adding recommendation features, adding image moderation, improving payment verification, adding more automated tests, creating a CI/CD pipeline, moving uploaded files to cloud storage, adding detailed audit logs for admin actions, adding inventory reservation during checkout, and expanding role-based permissions.

## Conclusion

SattaPatta is a complete thrift marketplace project with customer features, admin features, payment integration, donation management, token wallet logic, promo code campaigns, authentication, content management, and reporting. It is suitable for a final-year or academic software project because it covers real-world e-commerce workflows, sustainable fashion goals, secure login, digital payments, admin control, database management, and full-stack development. The strongest parts of the project are the Spring Boot backend, Thymeleaf customer website, Next.js admin dashboard, token-based listing system, donation workflow, promo code system, and payment gateway integration.
