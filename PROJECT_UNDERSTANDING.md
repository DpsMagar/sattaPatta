# Project Understanding Report

## Note

This report is based on:

- the proposal PDF file `139_2417740_Dipesh_Paharai_proposal.pdf`
- the current codebase in this repository

I could read the PDF structure locally, but I could not reliably extract the full text content from the PDF in this environment. Because of that, this document is mainly based on the implemented source code and the project naming/content visible in the repository. Where exact proposal wording was not available, the explanation below is an informed interpretation of your project.

## 1. What this project is

Your project is a **digital thrifting / second-hand clothing marketplace platform** called **SattaPatta**.

The core idea appears to be:

- users can register and log in
- users can post clothing/items for sale or donation
- listed items go through an admin verification flow
- customers can browse items by category and collection
- users can add items to cart or favorites
- the platform includes a **token wallet system**
- users can load tokens using **eSewa payment integration**
- an admin panel is used to manage products, orders, users, settings, hero sections, and blog content

In short, this is not just a simple e-commerce app. It is a **managed thrift marketplace** with:

- resale and donation listing support
- moderation/verification
- token-based listing or platform interaction support
- website content management
- admin analytics/dashboard features

## 2. Main objective of the project

From the codebase, the likely project objective is:

> To build an online thrift platform that makes it easier for people to buy, sell, and donate second-hand fashion items in a structured and trusted way.

The project also seems to target these practical goals:

- promote reuse and sustainable fashion
- reduce clothing waste
- provide an organized digital marketplace for thrift items
- create trust through item verification and admin moderation
- support local digital payment through eSewa
- provide administrative control for managing users, products, and platform settings

## 3. Who uses the system

### Customer / Normal user

- creates account
- logs in
- manages own profile
- posts items
- browses items
- adds items to cart
- adds items to favorites
- loads wallet tokens

### Admin

- logs in to admin dashboard
- verifies or rejects product listings
- views dashboard metrics
- manages orders
- manages users
- manages token reports
- updates homepage/about/blog setup content
- updates platform settings

## 4. Technology used in the current implementation

## Backend

- Java 17
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Thymeleaf
- MySQL connector
- JWT authentication

## Frontend

- Next.js
- React
- TypeScript
- Redux Toolkit
- Material UI
- Tailwind tooling

## Payment / integration

- eSewa payment flow for token top-up

## 5. Current project structure

The repository currently contains **two UI directions**:

### A Spring Boot + Thymeleaf website

This includes pages like:

- home page
- product listing
- product detail
- blog
- blog detail
- about
- contact
- cart
- item management
- token loading

### A separate Next.js frontend

This appears focused mainly on:

- admin dashboard
- admin products/orders/users/settings/setup pages
- admin login

So the project is currently a **hybrid architecture**, where:

- the backend serves business logic and some pages directly
- a newer frontend exists separately for admin-side interaction

## 6. Major modules I found in the codebase

### Authentication and authorization

Implemented:

- user registration
- user login
- admin login
- JWT access token and refresh token flow
- role-based access control

### User profile and account

Implemented or partially implemented:

- profile management controller exists
- account edit/profile templates exist
- user roles and account status are modeled

### Product / item listing

Implemented:

- users can create item listings
- item images are supported
- item metadata includes category, gender, type, age, price, description
- item types include sale and donation

### Product moderation / verification

Implemented:

- admin can view products
- admin can approve or reject pending listings
- moderation notes are stored
- item verification records exist

### Marketplace browsing

Implemented:

- home page product display
- product listing page
- product detail view
- collection/category filtering
- quick view API

### Cart and favorites

Implemented:

- add to cart
- remove from cart
- add to favorites
- cart/favorite summary DTOs and repositories

### Wallet and token system

Implemented:

- token wallet model
- token transaction model
- token balance retrieval
- token loading page
- token purchase flow using eSewa

### Payment

Implemented:

- eSewa top-up initiation
- eSewa success/failure callbacks
- payment verification logic
- transaction records

### Admin dashboard

Implemented:

- dashboard overview endpoint
- product listing and moderation endpoints
- order listing and order status actions
- user listing and status updates
- token report listing

### Content management

Implemented:

- blog post models and services
- admin setup pages for hero section
- about section setup
- blog setup
- settings management

## 7. What is already done

Based on the repository, these parts are already done to a meaningful level:

1. Core backend project setup
2. Database entity/repository/service/controller structure
3. User registration and login
4. Admin login and admin role separation
5. JWT-based authentication
6. Product/item data model
7. Item submission flow
8. Admin item verification flow
9. Storefront browsing pages
10. Cart and favorites features
11. Token wallet and token transaction logic
12. eSewa top-up integration
13. Blog/content models and templates
14. Admin dashboard APIs
15. Separate admin frontend pages in Next.js

## 8. What looks partially done

These parts exist, but look like they may still be under development, incomplete, or not fully unified:

### Dual frontend situation

There is both:

- a Thymeleaf frontend
- a Next.js frontend

This usually means the project is in transition. It is not yet fully consolidated into one clean frontend architecture.

### Order / checkout flow

There is admin order handling and transaction logic, but the full customer purchase flow is not clearly complete from the files I checked. Cart exists, but complete checkout and item purchase lifecycle may still need more work.

### User-facing polished flows

Core functions exist, but some pages and flows likely still need:

- validation improvement
- error handling cleanup
- user feedback improvements
- consistent frontend experience

### Testing

Only a small amount of test code is visible. This suggests the project is not yet strongly covered by automated tests.

## 9. What is still to be done

This is the practical to-do list I would derive from the current state:

### A. Finalize the system architecture

- decide whether the final product frontend will be Thymeleaf, Next.js, or both
- remove duplicated UI responsibility
- connect frontend and backend consistently

### B. Complete end-to-end user flows

- confirm full customer checkout flow
- confirm item purchase flow after cart
- confirm donation flow behavior
- confirm what happens after product is approved, sold, removed, or delivered

### C. Improve security and production readiness

- remove debug `System.out.println` statements
- review token/cookie security flags
- validate admin-only endpoints thoroughly
- add stronger input validation
- verify secure secret/config handling

### D. Add testing

- service layer tests
- controller/API tests
- authentication tests
- payment flow tests
- integration tests for product moderation and wallet/token operations

### E. Improve documentation

- setup instructions
- environment variables
- database schema/setup notes
- API documentation
- user/admin workflow documentation

### F. Improve deployment readiness

- production configuration
- database migration strategy
- build/deployment pipeline
- error logging and monitoring

### G. Final year project completion items

If this is for academic submission, you will likely still need:

- final report/documentation
- screenshots of modules
- system architecture diagram
- use case diagram
- ER diagram
- testing report
- conclusion and future enhancement section

## 10. Functional flow of the project

The business flow appears to be:

1. User registers and logs in
2. User loads tokens if needed
3. User posts a thrift item for sale or donation
4. Admin reviews the submitted listing
5. If approved, the item becomes visible in the storefront
6. Customers browse and interact with items
7. Customers add items to cart/favorites
8. Platform tracks transactions, orders, and token-related activity
9. Admin manages operations through dashboard tools

## 11. Strengths of the project

- good separation of backend layers: controller, service, repository, DTO
- admin moderation is a strong trust-building feature
- token wallet concept makes the platform more structured
- eSewa integration makes the project more locally relevant
- content management pages make the platform more realistic than a basic CRUD app
- both customer and admin use cases are considered

## 12. Weak points or risks in the current state

- proposal text could not be fully verified against implementation in this environment
- project appears split between old and new frontend approaches
- some flows may be implemented only partially
- test coverage is limited
- production hardening is not finished
- repository documentation is currently minimal

## 13. Short summary in simple words

Your project is a **thrift marketplace web application** where people can sell, donate, and browse second-hand items. It also includes **admin verification**, **wallet tokens**, **eSewa payment**, **blog/content management**, and an **admin dashboard**.

The project is already beyond a basic student CRUD app. A large part of the core system is built. The main work left is to:

- unify the frontend approach
- complete and verify all end-to-end flows
- improve testing
- harden security
- prepare final documentation and deployment

## 14. Recommended next milestone plan

### Priority 1

- finalize one frontend direction
- verify login, listing, moderation, cart, wallet, and payment flows end to end

### Priority 2

- complete checkout/order lifecycle
- add tests for critical modules
- clean debug code and validation gaps

### Priority 3

- improve UI consistency
- write final technical documentation
- prepare diagrams and report material for submission

## 15. Final conclusion

From what I can understand, your project is a **managed online thrift marketplace** with a stronger feature set than a normal buy/sell app. The important completed areas are authentication, listing management, moderation, admin dashboard APIs, token wallet logic, and eSewa integration. The most important remaining work is system completion, frontend consistency, testing, and submission-quality documentation.
