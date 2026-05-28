# Postman Collections

Use these files for the `dipeshReport.docx` subsystem/API collection:

- `SattaPatta_Subsystems.postman_collection.json`
- `SattaPatta.postman_environment.json`
- `POSTMAN_AI_PROMPT.md`

This collection is organized from the SattaPatta project areas found in the report and backend:

- Authentication and Authorization
- Marketplace Browsing and Listings
- Cart, Favorites, and Checkout
- Donation and Recycling
- Token Wallet and Payments
- Promo Codes
- Chatbot
- Admin Dashboard and Operations
- Admin CMS and Settings

Important auth note:

- Run `Customer Login` to get `accessToken` for API-style tests.
- Run `Customer Form Login - Session Cookie` before customer website/session routes like `/account/cart`, `/items/manage`, `/donate`, `/wallet/tokens/load`, and checkout. If you skip this, Postman may show the HTML login page with `200 OK`.
- Run `Admin Login` before `/api/admin/**` routes.
