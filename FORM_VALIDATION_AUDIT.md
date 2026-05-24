# Form Validation Audit

This file lists form validation and required-field UI gaps found in the SattaPatta project. It is only an audit document; no implementation changes have been made yet.

## Summary

The project already has a good start on backend validation for several customer flows, especially registration, contact, donations, item listing, and checkout. However, validation is inconsistent across the application.

The main missing pieces are:

- Mandatory fields are usually not marked with a visible red asterisk `*`.
- Several required fields rely only on backend validation and do not have frontend `required` attributes.
- Some number fields use `type="number"` and `min`, but still allow browser input such as `e`, `-`, or decimals until submission.
- Some phone fields have frontend pattern validation, but the backend only checks length or does not validate the format.
- Admin forms often call `handleSave` or `handleSubmit` directly instead of using native form validation.
- Many admin DTO validations use default messages like `must not be blank` instead of user-friendly messages.
- The Next.js API helper displays raw JSON error bodies instead of clean field messages.
- The Next.js register page does not match the backend registration DTO because the backend requires `email`, but the frontend register page does not collect or send it.

## Customer-Facing Forms

### Register Form

File: `Backend/src/main/resources/templates/register.html`

Current positives:

- Username, email, phone, password, confirm password, and terms checkbox have `required`.
- Phone uses a 10-digit pattern.
- Backend `RegisterRequest` has strong validation for username, phone, email, password, and confirm password.

Gaps:

- Required labels do not show a red asterisk.
- Phone input uses `type="tel"` and `pattern`, but users can still type letters until submit. Add `inputmode="numeric"` and a small JS/input sanitizer if the requirement is to prevent letters while typing.
- Password rules are enforced by backend, but the form does not visibly tell users that password must include uppercase, lowercase, and number.
- Terms checkbox is required on frontend, but there is no backend field in `RegisterRequest` to verify terms acceptance server-side.

Related backend:

- `Backend/src/main/java/com/sattaPatta/DTO/Security/RegisterRequest.java:9`
- `Backend/src/main/java/com/sattaPatta/DTO/Security/RegisterRequest.java:13`
- `Backend/src/main/java/com/sattaPatta/DTO/Security/RegisterRequest.java:20`
- `Backend/src/main/java/com/sattaPatta/DTO/Security/RegisterRequest.java:24`
- `Backend/src/main/java/com/sattaPatta/DTO/Security/RegisterRequest.java:32`

### Login Form

Files:

- `Backend/src/main/resources/templates/login.html`
- `Backend/src/main/java/com/sattaPatta/DTO/Security/AuthRequest.java`
- `Backend/src/main/java/com/sattaPatta/Controller/AuthController.java`

Gaps:

- Required labels do not show red asterisks.
- Backend API login request is not validated with Bean Validation.
- `AuthRequest` has no `@NotBlank`, `@Pattern`, or password requirement.
- `AuthController.login` and `AuthController.adminLogin` do not use `@Valid`.
- Phone input has frontend pattern in the Thymeleaf login form, but backend API login can still receive blank or invalid phone values.

Relevant lines:

- `Backend/src/main/java/com/sattaPatta/DTO/Security/AuthRequest.java:7`
- `Backend/src/main/java/com/sattaPatta/DTO/Security/AuthRequest.java:8`
- `Backend/src/main/java/com/sattaPatta/Controller/AuthController.java:53`
- `Backend/src/main/java/com/sattaPatta/Controller/AuthController.java:66`

### Account Edit Form

File: `Backend/src/main/resources/templates/account-edit.html`

Gaps:

- Username, email, and phone are required by backend, but the template inputs do not have `required`.
- Required labels do not show red asterisks.
- Backend `ProfileUpdateRequest` uses default messages because annotations do not define custom messages.
- Backend phone validation only uses `@Size(max = 20)`, not a phone number pattern.
- Frontend phone input has a 10-digit pattern, but backend does not enforce the same rule.

Relevant lines:

- `Backend/src/main/resources/templates/account-edit.html:14`
- `Backend/src/main/resources/templates/account-edit.html:21`
- `Backend/src/main/resources/templates/account-edit.html:31`
- `Backend/src/main/java/com/sattaPatta/DTO/Profile/ProfileUpdateRequest.java:11`
- `Backend/src/main/java/com/sattaPatta/DTO/Profile/ProfileUpdateRequest.java:15`
- `Backend/src/main/java/com/sattaPatta/DTO/Profile/ProfileUpdateRequest.java:20`

### Item Listing Form

File: `Backend/src/main/resources/templates/items-manage.html`

Current positives:

- Backend `AddItemRequest` validates title, category, description, price, item type, gender, item age, and size limits.
- Edit listing form has `required` and `maxlength` on several fields.
- Price and item age use `type="number"` and `min="0"`.

Gaps:

- Create-listing form fields do not show red asterisks.
- Create-listing form fields such as title, category, description, gender, item type, and price are backend-required but do not have frontend `required` in the create form.
- Title has backend max 120, but create form does not have `maxlength="120"`.
- Description has backend max 1000, but create form does not have `maxlength="1000"`.
- Custom category has backend max 100, but create and edit inputs do not have `maxlength="100"`.
- Price and item age are `Integer` fields in backend. Browser number inputs can still allow decimal or exponent text in some browsers. Add `step="1"`, `inputmode="numeric"`, and input sanitization if letters/decimals must be prevented while typing.
- Primary/secondary image fields accept images on the frontend, but `AddItemRequest` does not validate file type or file size. The service layer should enforce image MIME type and max upload size.
- `@Min(value = 0, message = "Price must be positive")` allows zero; the message says positive. Either allow zero and change message to "Price cannot be negative", or require `@Min(1)` for sell listings.

Relevant lines:

- `Backend/src/main/resources/templates/items-manage.html:68`
- `Backend/src/main/resources/templates/items-manage.html:74`
- `Backend/src/main/resources/templates/items-manage.html:89`
- `Backend/src/main/resources/templates/items-manage.html:95`
- `Backend/src/main/resources/templates/items-manage.html:104`
- `Backend/src/main/resources/templates/items-manage.html:112`
- `Backend/src/main/resources/templates/items-manage.html:118`
- `Backend/src/main/resources/templates/items-manage.html:124`
- `Backend/src/main/resources/templates/items-manage.html:130`
- `Backend/src/main/java/com/sattaPatta/DTO/Item/AddItemRequest.java:16`
- `Backend/src/main/java/com/sattaPatta/DTO/Item/AddItemRequest.java:20`
- `Backend/src/main/java/com/sattaPatta/DTO/Item/AddItemRequest.java:26`
- `Backend/src/main/java/com/sattaPatta/DTO/Item/AddItemRequest.java:30`
- `Backend/src/main/java/com/sattaPatta/DTO/Item/AddItemRequest.java:34`
- `Backend/src/main/java/com/sattaPatta/DTO/Item/AddItemRequest.java:37`
- `Backend/src/main/java/com/sattaPatta/DTO/Item/AddItemRequest.java:40`

### Donation Form

File: `Backend/src/main/resources/templates/donate.html`

Current positives:

- Backend `DonationRequest` validates item count, item description, washing choice, contact details, pickup address, city, area, pickup date, pickup time, and note lengths.
- Item count uses `type="number"` and `min="1"`.
- Pickup date is validated server-side with `@FutureOrPresent`.

Gaps:

- Mandatory donation fields do not show red asterisks.
- Many required backend fields do not have frontend `required`: item count, needs washing, item description, contact name, contact phone, city, area, pickup address, pickup date, and pickup window.
- Item count should use `step="1"`, `inputmode="numeric"`, and optionally JS sanitization to prevent non-integer input while typing.
- Contact phone has frontend pattern, but backend only checks `@Size(max = 30)` and does not enforce a phone pattern.
- Preferred pickup date has backend future/present validation, but frontend does not set `min` to today.
- Textareas/inputs should include `maxlength` matching backend sizes: description 1200, contact name 120, pickup address 500, city 80, area 120, landmark 160, notes 800.
- Image upload accepts `image/*`, but backend DTO does not validate image type or file size.
- `hasShoesOrAccessories` is optional in backend, but if it is a mandatory UI choice, add backend `@NotNull` and frontend `required`.

Relevant lines:

- `Backend/src/main/resources/templates/donate.html:44`
- `Backend/src/main/resources/templates/donate.html:50`
- `Backend/src/main/resources/templates/donate.html:68`
- `Backend/src/main/resources/templates/donate.html:75`
- `Backend/src/main/resources/templates/donate.html:81`
- `Backend/src/main/resources/templates/donate.html:87`
- `Backend/src/main/resources/templates/donate.html:103`
- `Backend/src/main/resources/templates/donate.html:109`
- `Backend/src/main/resources/templates/donate.html:115`
- `Backend/src/main/resources/templates/donate.html:121`
- `Backend/src/main/resources/templates/donate.html:127`
- `Backend/src/main/resources/templates/donate.html:133`
- `Backend/src/main/resources/templates/donate.html:144`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:17`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:21`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:25`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:32`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:36`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:40`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:44`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:48`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:55`
- `Backend/src/main/java/com/sattaPatta/DTO/Donation/DonationRequest.java:60`

### Checkout Form

File: `Backend/src/main/resources/templates/shoping-cart.html`

Current positives:

- Full name, mobile number, delivery address, and payment method have frontend `required`.
- Backend `CartCheckoutRequest` validates full name, mobile number, delivery address, payment method, and accepted terms.
- Mobile number has frontend pattern.

Gaps:

- Mandatory checkout labels do not show red asterisks.
- Backend mobile number has only `@NotBlank`; it does not enforce the 10-digit phone format used by the UI.
- Delivery note has no backend or frontend length limit.
- The "Note" input near cart update area appears to have no `name`, so it may not submit any value.
- Phone input should use `inputmode="numeric"` and input sanitization if letters must be prevented while typing.

Relevant lines:

- `Backend/src/main/resources/templates/shoping-cart.html:62`
- `Backend/src/main/resources/templates/shoping-cart.html:116`
- `Backend/src/main/resources/templates/shoping-cart.html:125`
- `Backend/src/main/resources/templates/shoping-cart.html:141`
- `Backend/src/main/resources/templates/shoping-cart.html:150`
- `Backend/src/main/resources/templates/shoping-cart.html:158`
- `Backend/src/main/java/com/sattaPatta/DTO/Customer/CartCheckoutRequest.java:12`
- `Backend/src/main/java/com/sattaPatta/DTO/Customer/CartCheckoutRequest.java:15`
- `Backend/src/main/java/com/sattaPatta/DTO/Customer/CartCheckoutRequest.java:18`
- `Backend/src/main/java/com/sattaPatta/DTO/Customer/CartCheckoutRequest.java:23`
- `Backend/src/main/java/com/sattaPatta/DTO/Customer/CartCheckoutRequest.java:26`

### Contact Form

File: `Backend/src/main/resources/templates/contact.html`

Current positives:

- Backend `ContactMessageRequest` validates name, email, and message.
- Template displays field-level errors.

Gaps:

- Required labels do not show red asterisks.
- Required fields do not appear to have frontend `required`.
- Name, email, and message should have frontend `maxlength` values matching backend limits.
- Email field uses `type="email"`, which is good, but backend validation remains the main protection.

Relevant lines:

- `Backend/src/main/resources/templates/contact.html:59`
- `Backend/src/main/resources/templates/contact.html:67`
- `Backend/src/main/resources/templates/contact.html:76`
- `Backend/src/main/java/com/sattaPatta/DTO/Contact/ContactMessageRequest.java:13`
- `Backend/src/main/java/com/sattaPatta/DTO/Contact/ContactMessageRequest.java:17`
- `Backend/src/main/java/com/sattaPatta/DTO/Contact/ContactMessageRequest.java:22`

### Token Top-Up Form

Files:

- `Backend/src/main/resources/templates/load-tokens.html`
- `Backend/src/main/java/com/sattaPatta/Controller/WalletController.java`
- `Backend/src/main/java/com/sattaPatta/Services/EsewaPaymentService.java`
- `Backend/src/main/java/com/sattaPatta/Services/KhaltiPaymentService.java`

Current positives:

- Backend services reject token counts less than or equal to zero.

Gaps:

- `tokenCount` is accepted as raw `@RequestParam int` instead of a validated request object.
- The custom token count input uses `type="number"` and `min="1"`, but should also use `step="1"`, `inputmode="numeric"`, and input sanitization for integer-only entry.
- There is no visible field-level validation message next to the token quantity input.
- Token quantity should probably have a maximum limit to avoid accidental huge top-up requests.

Relevant lines:

- `Backend/src/main/resources/templates/load-tokens.html:55`
- `Backend/src/main/java/com/sattaPatta/Controller/WalletController.java:46`
- `Backend/src/main/java/com/sattaPatta/Controller/WalletController.java:84`
- `Backend/src/main/java/com/sattaPatta/Services/EsewaPaymentService.java:51`
- `Backend/src/main/java/com/sattaPatta/Services/KhaltiPaymentService.java:46`

## Next.js Admin/Auth Forms

### Next.js Admin Login Page

File: `FrontEnd/frontend/src/app/login/page.tsx`

Gaps:

- Required labels do not show red asterisks.
- Phone input is plain text with `required`, but no `pattern`, `maxLength`, `inputMode`, or numeric-only restriction.
- Backend admin login uses the unvalidated `AuthRequest`.
- Error messages are page-level only, not field-level.

Relevant lines:

- `FrontEnd/frontend/src/app/login/page.tsx:71`
- `FrontEnd/frontend/src/app/login/page.tsx:72`
- `FrontEnd/frontend/src/app/login/page.tsx:82`
- `Backend/src/main/java/com/sattaPatta/Controller/AuthController.java:66`

### Next.js Register Page

File: `FrontEnd/frontend/src/app/register/page.tsx`

Major mismatch:

- Backend `RegisterRequest` requires `email`.
- Next.js register page does not collect email and sends only `{ username, phone, password, confirmPassword }`.
- The RTK Query `authApi.register` type also lacks email.

Gaps:

- Required labels do not show red asterisks.
- Phone input has no `pattern`, `maxLength`, `inputMode`, or numeric-only prevention.
- Password only checks match on frontend. It does not show/enforce the backend uppercase/lowercase/number rule before submit.
- Errors are page-level only, not field-level.

Relevant lines:

- `FrontEnd/frontend/src/app/register/page.tsx:35`
- `FrontEnd/frontend/src/app/register/page.tsx:68`
- `FrontEnd/frontend/src/app/register/page.tsx:79`
- `FrontEnd/frontend/src/app/register/page.tsx:92`
- `FrontEnd/frontend/src/app/register/page.tsx:104`
- `FrontEnd/frontend/src/store/authApi.ts:16`
- `Backend/src/main/java/com/sattaPatta/DTO/Security/RegisterRequest.java:20`

## Admin Dashboard Forms

### Add Product Modal

File: `FrontEnd/frontend/src/components/admin/addProductModal.tsx`

Current positives:

- Several fields use `required`.
- Price and item age use `type="number"` and `min={0}`.

Gaps:

- Required labels do not show red asterisks.
- Number fields should use `step={1}`, `inputMode="numeric"`, and sanitization if only whole numbers are allowed.
- Backend `AdminCreateProductRequest` uses `Integer` for price and item age, so decimals or exponent-style input may produce poor API errors.
- Backend `AdminCreateProductRequest.gender` is not `@NotNull`, but frontend marks gender as required. Backend and frontend rules should match.
- Seller phone has no backend pattern validation.
- Admin DTO validations use default messages because most annotations do not include `message`.
- Image/file validation is not clearly present for admin-created products if image upload is intended.

Relevant lines:

- `FrontEnd/frontend/src/components/admin/addProductModal.tsx:237`
- `FrontEnd/frontend/src/components/admin/addProductModal.tsx:250`
- `FrontEnd/frontend/src/components/admin/addProductModal.tsx:278`
- `FrontEnd/frontend/src/components/admin/addProductModal.tsx:305`
- `FrontEnd/frontend/src/components/admin/addProductModal.tsx:322`
- `FrontEnd/frontend/src/components/admin/addProductModal.tsx:346`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreateProductRequest.java:15`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreateProductRequest.java:19`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreateProductRequest.java:25`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreateProductRequest.java:29`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreateProductRequest.java:36`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreateProductRequest.java:39`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreateProductRequest.java:41`

### Promo Code Form

File: `FrontEnd/frontend/src/app/admin/promocodes/page.tsx`

Current positives:

- Numeric fields use `type="number"` and `min={1}`.
- Backend service validates promo type-specific values and invalid validity windows.

Gaps:

- Required labels do not show red asterisks.
- Inputs do not appear to use `required` attributes even though backend requires code, title, promo type, per-user limit, and type-specific values.
- Number inputs should use `step={1}`, `inputMode="numeric"`, and sanitization for whole-number values.
- Backend DTO messages are default for most fields.
- Frontend should validate token value only when promo type is `TOKEN_CREDIT` and free listing count only when promo type is `FREE_LISTING`.
- Frontend should validate `validUntil` is after `validFrom` before submit.
- Description should have `maxLength={500}` to match backend.
- Promo code should have `maxLength={64}` and title should have `maxLength={120}`.

Relevant lines:

- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:196`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:204`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:212`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:221`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:245`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:255`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:265`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:275`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:284`
- `FrontEnd/frontend/src/app/admin/promocodes/page.tsx:292`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreatePromoCodeRequest.java:17`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreatePromoCodeRequest.java:21`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreatePromoCodeRequest.java:28`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreatePromoCodeRequest.java:31`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreatePromoCodeRequest.java:34`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreatePromoCodeRequest.java:37`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminCreatePromoCodeRequest.java:40`
- `Backend/src/main/java/com/sattaPatta/Services/admin/AdminPromoCodeService.java:164`
- `Backend/src/main/java/com/sattaPatta/Services/admin/AdminPromoCodeService.java:175`

### Admin Settings Form

File: `FrontEnd/frontend/src/app/admin/settings/page.tsx`

Gaps:

- Required labels do not show red asterisks.
- Inputs are saved through a button click, not a native `<form>`, so browser required validation is not used.
- Backend requires platform name, support email, and default timezone, but frontend inputs do not show required markers or field-level messages.
- `supportEmail` is only `@NotBlank` on backend; it should also have `@Email`.
- Numeric settings use `type="number"` and `min={0}`, but should use `step={1}`, `inputMode="numeric"`, and integer sanitization.
- Contact phone fields have no frontend or backend phone pattern.
- URL fields have no frontend `type="url"` and no backend URL validation.
- Backend validation messages are default.

Relevant lines:

- `FrontEnd/frontend/src/app/admin/settings/page.tsx:92`
- `FrontEnd/frontend/src/app/admin/settings/page.tsx:100`
- `FrontEnd/frontend/src/app/admin/settings/page.tsx:121`
- `FrontEnd/frontend/src/app/admin/settings/page.tsx:131`
- `FrontEnd/frontend/src/app/admin/settings/page.tsx:141`
- `FrontEnd/frontend/src/app/admin/settings/page.tsx:198`
- `FrontEnd/frontend/src/app/admin/settings/page.tsx:206`
- `FrontEnd/frontend/src/app/admin/settings/page.tsx:227`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminSettingsRequest.java:10`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminSettingsRequest.java:13`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminSettingsRequest.java:18`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminSettingsRequest.java:21`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminSettingsRequest.java:24`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminSettingsRequest.java:31`

### Hero/About/Blog Setup Forms

Files:

- `FrontEnd/frontend/src/app/admin/setups/hero/page.tsx`
- `FrontEnd/frontend/src/app/admin/setups/hero-2/page.tsx`
- `FrontEnd/frontend/src/app/admin/setups/about/page.tsx`
- `FrontEnd/frontend/src/app/admin/setups/blog/page.tsx`

Gaps:

- Required fields do not show red asterisks.
- Inputs are saved by button click handlers, not native forms, so browser required validation is not used.
- Backend DTOs use `@NotBlank` but mostly default messages.
- Frontend does not show field-level validation messages before submit.
- Blog fields do not have frontend `required` or `maxLength` limits, even though backend requires many fields.
- Image uploads accept images on the frontend, and backend checks MIME type in `AdminSettingsService`, but no visible max file size rule is documented or enforced in the DTO.

Relevant lines:

- `FrontEnd/frontend/src/app/admin/setups/hero/page.tsx:118`
- `FrontEnd/frontend/src/app/admin/setups/hero/page.tsx:126`
- `FrontEnd/frontend/src/app/admin/setups/hero/page.tsx:134`
- `FrontEnd/frontend/src/app/admin/setups/hero/page.tsx:142`
- `FrontEnd/frontend/src/app/admin/setups/hero-2/page.tsx:113`
- `FrontEnd/frontend/src/app/admin/setups/hero-2/page.tsx:121`
- `FrontEnd/frontend/src/app/admin/setups/about/page.tsx:130`
- `FrontEnd/frontend/src/app/admin/setups/about/page.tsx:134`
- `FrontEnd/frontend/src/app/admin/setups/about/page.tsx:156`
- `FrontEnd/frontend/src/app/admin/setups/blog/page.tsx:215`
- `FrontEnd/frontend/src/app/admin/setups/blog/page.tsx:219`
- `FrontEnd/frontend/src/app/admin/setups/blog/page.tsx:223`
- `FrontEnd/frontend/src/app/admin/setups/blog/page.tsx:227`
- `FrontEnd/frontend/src/app/admin/setups/blog/page.tsx:231`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/HeroSetupRequest.java:10`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/HeroSetupRequest.java:13`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AboutSetupRequest.java:10`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/BlogPostItemRequest.java:11`

### Admin Donation Edit Form

File: `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx`

Gaps:

- Editable fields do not show required markers.
- Contact phone has no frontend pattern/max length.
- Reward uses `type="number"` and `min="0"`, but should use `step="1"` and integer sanitization.
- Admin donation update backend validates only reward minimum and admin notes length. It does not validate contact phone, contact name length, city length, area length, pickup address length, pickup date future/present, or pickup window.
- Field-level validation messages are not shown.

Relevant lines:

- `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx:254`
- `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx:255`
- `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx:256`
- `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx:257`
- `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx:259`
- `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx:261`
- `FrontEnd/frontend/src/components/admin/donations/DonationAdminPage.tsx:263`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminDonationUpdateRequest.java:14`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminDonationUpdateRequest.java:17`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminDonationUpdateRequest.java:20`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminDonationUpdateRequest.java:21`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/AdminDonationUpdateRequest.java:27`

### Admin Product/Order/User Action Forms

Files:

- `FrontEnd/frontend/src/app/admin/products/page.tsx`
- `FrontEnd/frontend/src/app/admin/orders/page.tsx`
- `FrontEnd/frontend/src/app/admin/page.tsx`
- `FrontEnd/frontend/src/app/admin/users/page.tsx`

Current positives:

- Product rejection and order actions have some custom checks for admin notes.
- Backend services also validate unsupported actions.

Gaps:

- Action DTOs use default validation messages.
- `notes` fields do not have max length limits.
- Field-level validation is limited; errors are mostly page-level.
- User action select has no visible required marker.

Relevant lines:

- `FrontEnd/frontend/src/app/admin/products/page.tsx:111`
- `FrontEnd/frontend/src/app/admin/orders/page.tsx:110`
- `FrontEnd/frontend/src/app/admin/page.tsx:110`
- `FrontEnd/frontend/src/app/admin/users/page.tsx:204`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/ProductActionRequest.java:9`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/OrderActionRequest.java:9`
- `Backend/src/main/java/com/sattaPatta/DTO/Admin/UserStatusUpdateRequest.java:9`

## Backend Validation Gaps

### Add Bean Validation To AuthRequest

`AuthRequest` should validate:

- `phone`: required and valid phone pattern.
- `password`: required.

Then `AuthController.login` and `AuthController.adminLogin` should use `@Valid`.

Files:

- `Backend/src/main/java/com/sattaPatta/DTO/Security/AuthRequest.java`
- `Backend/src/main/java/com/sattaPatta/Controller/AuthController.java`

### Align Phone Validation Everywhere

Use a consistent backend phone pattern, probably the same as registration:

```text
^(98|97|96)\d{8}$
```

Apply it to:

- Profile update phone.
- Checkout mobile number.
- Donation contact phone.
- Admin donation contact phone.
- Admin product seller phone.
- OAuth phone request objects if converted from raw `@RequestParam`.

### Replace Raw @RequestParam Forms With Request DTOs

Several flows accept raw request parameters instead of validated request objects:

- OTP verification.
- Forgot password.
- Reset password.
- OAuth complete profile.
- OAuth phone verification.
- Token top-up.

These should be moved to small DTOs with `@NotBlank`, `@Pattern`, `@Size`, `@Min`, and friendly messages where appropriate.

### Add Friendly Messages To Admin DTOs

Most admin DTOs use annotations without `message`, producing generic validation text. Add explicit messages for:

- `AdminCreateProductRequest`
- `AdminCreatePromoCodeRequest`
- `AdminSettingsRequest`
- `HeroSetupRequest`
- `HeroSetupTwoItemRequest`
- `AboutSetupRequest`
- `BlogPostItemRequest`
- `OrderActionRequest`
- `ProductActionRequest`
- `UserStatusUpdateRequest`

### Add Upload Validation

Some upload services check MIME type for admin setup and promo images, but validation should be standardized:

- Allowed MIME types: `image/jpeg`, `image/png`, `image/webp`.
- Maximum file size.
- Required/optional status per form.
- Friendly error messages.

This applies to:

- Item primary/secondary images.
- Donation collection image.
- Promo image.
- Hero images.
- About page images.
- Blog images.

## Frontend/UI Requirements To Apply Globally

For every mandatory field:

- Add a visible red asterisk next to the label.
- Keep `required` on the input/select/textarea where possible.
- Show field-level validation messages below the field.
- Keep page-level/server-level errors for unexpected failures.

For numeric fields:

- Use `type="number"` only if acceptable for the browser behavior.
- Add `min`, `max` where relevant, and `step="1"` for integers.
- Add `inputmode="numeric"` for numeric-only fields.
- Add input sanitization if users must not be able to type letters, `e`, `+`, `-`, or decimal values.
- Keep backend `@Min`, `@Max`, and integer type checks.

For phone/OTP fields:

- Use `type="tel"`.
- Add `inputmode="numeric"`.
- Add `maxlength`.
- Add `pattern`.
- Add backend `@Pattern`.
- Add frontend sanitization to strip non-digits while typing.

For text fields:

- Match frontend `maxlength` to backend `@Size`.
- Use custom messages that mention the actual limit.

For date fields:

- Use frontend `min` for future/present requirements.
- Keep backend `@FutureOrPresent`.

For Next.js admin API errors:

- Update `apiFetch`/`apiJson` to parse JSON error responses.
- If backend returns field errors like `{ "title": "Title is required" }`, show field-level errors where possible.
- If backend returns `{ "message": "..." }`, show that message cleanly instead of the raw JSON string.

## Recommended Implementation Priority

1. Add red asterisks and required markers for the main customer forms: register, login, account edit, item listing, donation, checkout, contact, token top-up.
2. Add `AuthRequest` backend validation and `@Valid` in login/admin-login APIs.
3. Align all phone validation rules between frontend and backend.
4. Add frontend `required`, `maxlength`, `step`, `inputmode`, and numeric sanitization to customer forms.
5. Fix the Next.js register page mismatch by adding the missing email field or removing the unused page.
6. Add admin DTO friendly validation messages.
7. Add admin form field-level validation and required markers.
8. Improve API error parsing in the Next.js admin frontend.
9. Standardize file upload validation and limits.
