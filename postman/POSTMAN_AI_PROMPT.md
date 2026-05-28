# Prompt For Postman AI

Create a Postman collection for the SattaPatta Spring Boot backend using subsystem-based folders.

Use this structure:

1. Authentication and Authorization
   - Register, API customer login, customer form login, admin login, refresh token, logout.
   - Save `accessToken`, `refreshToken`, and `adminAccessToken` from login responses when present.
   - Use `Authorization: Bearer {{accessToken}}` for protected `/api/**` customer routes and `Authorization: Bearer {{adminAccessToken}}` for `/api/admin/**`.
   - Use `POST /login` with form fields `phone` and `password` before testing customer website/session routes such as `/account/cart`, `/items/manage`, `/donate`, `/wallet/tokens/load`, and `/checkout/**`.

2. Marketplace Browsing and Listings
   - Public product APIs: `/api/products`, `/api/items/{id}/quick-view`.
   - Customer listing management routes: `/items/manage`, `/items`, `/items/{itemId}/edit`.
   - Use multipart form-data for item creation and update.

3. Cart, Favorites, and Checkout
   - Cart and favorite JSON APIs under `/account`.
   - eSewa checkout routes under `/checkout`.
   - Checkout initiation uses form fields from `CartCheckoutRequest`.

4. Donation and Recycling
   - Donation page, create donation, update donation.
   - Use multipart form-data because donation requests include `collectionImageFile`.

5. Token Wallet and Payments
   - Token loading page.
   - eSewa top-up initiate/success/failure.
   - Khalti top-up initiate/callback.

6. Promo Codes
   - Public promo detail and customer promo collection.
   - Admin promo code CRUD, status update, and report.
   - Admin create/update promo code uses multipart form-data because it may include an image.

7. Chatbot
   - `/chatbot/message` JSON request with `message` and optional `sessionId`.

8. Admin Dashboard and Operations
   - Dashboard overview, products, orders, cancellation requests, refund processing, token reports, donations, donation reports, users.
   - Include PATCH/POST action requests for product moderation, order actions, donation actions, and user status actions.

9. Admin Content Management System
   - Settings API.
   - Hero/about/hero-2/blog setup APIs under `/api/admin/setups`.
   - Use multipart form-data for hero/about/hero-2 image endpoints and JSON for blog setup.

Global behavior:

- Use `{{baseUrl}}` as the host variable.
- Include default variables for IDs: `itemId`, `cartItemId`, `favoriteItemId`, `promoCodeId`, `donationId`, `orderId`, `userId`, `checkoutSessionUuid`.
- Add simple tests to every request:
  - status code is below 500
  - response time is below 3000 ms
  - JSON endpoints should validate that the response body is JSON when the response has a JSON content type.
- For endpoints that redirect or render HTML, accept 2xx and 3xx status codes.
- Group requests by subsystem, not by controller class.
- Add short descriptions explaining whether the endpoint is public, customer-authenticated, or admin-only.

Important backend details:

- API auth endpoints are under `/api/auth`.
- Admin APIs are under `/api/admin` and require an ADMIN or SUPER_ADMIN JWT.
- Public JSON APIs include `GET /api/products` and `GET /api/items/{{itemId}}/quick-view`.
- Customer collection routes are under `/account`, but they are handled by the website/session security chain. In Postman, run the `Customer Form Login - Session Cookie` request first so Postman stores `JSESSIONID`.
- The JWT filter is wired for `/api/**`; do not assume a bearer token alone will authenticate non-API website routes.
- Login responses set cookies and also return token fields in the response body.
