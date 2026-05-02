# SattaPatta Chatbot Integration

## Goal

Integrate a customer-facing chatbot into the project that:

- understands natural language using a Hugging Face LLM
- converts user messages into structured intent data
- uses backend logic and database queries for real answers
- never relies on the LLM as the source of truth for products, wallet balance, promo rules, or listing rules

The chatbot should act as an interpreter and response assistant, not as the business-logic engine.

## Core Principle

Use Hugging Face as the interpreter layer.

The LLM should:

- detect the user intent
- extract filters and entities
- normalize vague wording such as `affordable`, `cheap`, `newest`, `men jackets`

The backend should:

- search products
- read wallet data
- read promo data
- explain listing/token rules
- return trusted structured results

## Recommended Scope For V1

Support these chatbot intents first:

1. `product_search`
2. `promo_help`
3. `listing_help`
4. `token_help`
5. `general_faq`

Optional later:

6. `order_help`
7. `donation_help`
8. `account_help`

## Example Queries

### Product Search

- `list out affordable jackets`
- `show women jackets under 3000`
- `cheap men accessories`
- `new arrivals for women`

### Promo Help

- `how do promo codes work`
- `what happens when I collect a token promo`
- `does free listing consume tokens`

### Listing Help

- `how many tokens do I need to list`
- `is listing free if I have free listing promo`

### Token Help

- `how do tokens work`
- `how can I load tokens`

## High-Level Architecture

### 1. Frontend Chat Widget

Add a chat launcher and chat panel to the customer-facing storefront layout.

Suggested placement:

- inject into `Backend/src/main/resources/templates/layout.html`
- or add inside `Backend/src/main/resources/templates/fragments/footer.html`

The widget should include:

- floating launcher button
- chat panel/modal
- message list
- text input
- send button
- loading state
- structured product result cards

### 2. Chat API Endpoint

Backend endpoint:

`POST /api/chatbot/message`

Request:

```json
{
  "message": "list out affordable jackets",
  "sessionId": "optional-session-id"
}
```

Response:

```json
{
  "reply": "Here are some affordable jackets you may like.",
  "intent": "product_search",
  "products": [
    {
      "id": 12,
      "name": "Black Denim Jacket",
      "priceDisplay": "NPR 2200",
      "image": "/images/uploads/jacket.jpg",
      "detailUrl": "/product-detail?id=12"
    }
  ],
  "suggestions": [
    "Show cheaper jackets",
    "Show women jackets",
    "Show latest jackets"
  ]
}
```

## Backend Components

### DTOs

Suggested DTOs:

- `ChatbotMessageRequest`
- `ChatbotMessageResponse`
- `ChatbotProductCardDto`
- `ChatbotInterpreterResult`

### Services

Suggested services:

- `ChatbotService`
- `HuggingFaceInterpreterService`
- `ChatbotActionService`

Responsibilities:

#### `HuggingFaceInterpreterService`

- send the user message to Hugging Face
- enforce a strict structured output format
- parse returned JSON

#### `ChatbotActionService`

- route actions by intent
- call product search logic
- return promo/listing/token help text
- assemble result payload

#### `ChatbotService`

- orchestration layer
- call interpreter
- validate interpreter output
- call action handler
- return final response DTO

## Hugging Face Role

Hugging Face should only produce structured interpretation.

Example interpreter result:

```json
{
  "intent": "product_search",
  "category": "JACKET",
  "gender": null,
  "price_tier": "AFFORDABLE",
  "min_price": null,
  "max_price": null,
  "sort": "PRICE_ASC",
  "question_topic": null
}
```

## Interpreter Schema

Use a constrained schema.

Suggested fields:

- `intent`
- `category`
- `gender`
- `price_tier`
- `min_price`
- `max_price`
- `sort`
- `question_topic`
- `confidence`

Suggested enum-style values:

### Intent

- `product_search`
- `promo_help`
- `listing_help`
- `token_help`
- `general_faq`
- `unknown`

### Price Tier

- `affordable`
- `mid_range`
- `premium`

### Sort

- `price_asc`
- `price_desc`
- `newest`
- `relevance`

### Question Topic

- `promo_types`
- `free_listing`
- `token_credit`
- `listing_cost`
- `wallet_tokens`
- `load_tokens`

## Product Search Strategy

For product-search intent:

1. interpreter extracts filters
2. backend maps vague terms to actual rules
3. backend queries verified non-deleted items
4. response is formatted for chat

### Mapping Rules

Example:

- `affordable` -> `maxPrice = 2500`
- `cheap` -> `sort = price_asc`
- `new arrivals` -> `sort = newest`

These values should stay in backend logic, not in the model.

## Product Query Notes For This Codebase

Relevant existing pieces:

- `Backend/src/main/java/com/sattaPatta/Repositories/ItemRepository.java`
- `Backend/src/main/java/com/sattaPatta/Models/ProductView.java`
- `Backend/src/main/java/com/sattaPatta/Controller/HomeController.java`

The chatbot product search should reuse existing storefront product visibility rules:

- verified items only
- non-deleted items only
- avoid returning seller’s own products if that rule should match storefront behavior

## Promo / Listing / Token Answering

For non-search intents, backend should return controlled help text.

Examples:

### `promo_help`

Return explanation of:

- token-credit promo
- free-listing promo
- what happens on collection

### `listing_help`

Return explanation of:

- listing token cost
- when token deduction happens
- free-listing behavior

### `token_help`

Return explanation of:

- what tokens are
- where to load them
- how listing cost uses them

These answers should be generated from backend-controlled templates or curated text, not fully free-form model output.

## Frontend Response Types

The chat UI should handle at least:

### Text-only reply

For:

- promo help
- token help
- listing help

### Text + product cards

For:

- product search

Each product card should show:

- image
- name
- price
- detail link

## Suggested File Additions

### Backend

- `Controller/ChatbotController.java`
- `DTO/Customer/ChatbotMessageRequest.java`
- `DTO/Customer/ChatbotMessageResponse.java`
- `DTO/Customer/ChatbotProductCardDto.java`
- `DTO/Customer/ChatbotInterpreterResult.java`
- `Services/ChatbotService.java`
- `Services/HuggingFaceInterpreterService.java`
- `Services/ChatbotActionService.java`
- `Config/HuggingFaceProperties.java`

### Frontend / Templates

- chat widget markup in `layout.html` or `fragments/footer.html`
- JS logic embedded in footer fragment or separate static JS file

## Suggested Config

Add config properties to:

`Backend/src/main/resources/application.properties`

Example:

```properties
huggingface.api-key=
huggingface.model-url=https://api-inference.huggingface.co/models/<your-model>
huggingface.enabled=true
```

## Prompting Strategy

The interpreter prompt should be strict.

Example instruction shape:

- classify the user message
- extract only known fields
- return JSON only
- do not explain
- do not add extra keys

Example system-style instruction:

```text
You are an interpreter for an e-commerce thrift platform.
Return only valid JSON.
Classify the user request into one supported intent.
Extract only the supported fields.
If unknown, set intent to "unknown".
```

## Fallback Behavior

If Hugging Face fails:

- return a safe fallback message
- avoid hallucinating product data
- optionally use rule-based keyword fallback for common product search

Example fallback:

- if message contains `jacket`, `cheap`, `women`, `men`, detect basic search locally

This is useful if HF is slow or unavailable.

## V1 Constraints

For the first version:

- no long-term memory
- no vector database
- no agentic toolchain
- no automatic order/account actions
- no open-ended business rule generation

Keep it deterministic.

## Security / Safety

- never expose private order/account data without authentication
- never let the model decide token balances
- never let the model invent promo eligibility
- sanitize and validate all interpreter output
- cap product result counts

## Good V1 User Experience

User asks:

`list out affordable jackets`

Flow:

1. frontend sends message to chatbot endpoint
2. backend gets interpreter result
3. backend maps `affordable` to a price threshold
4. backend queries products
5. chatbot returns natural reply + product cards

User asks:

`what happens when I collect a token promo`

Flow:

1. interpreter returns `promo_help`
2. backend returns trusted explanation

## Implementation Order

1. add chatbot DTOs
2. add Hugging Face config and interpreter service
3. add chatbot action service
4. add chatbot controller endpoint
5. add product search mapping
6. add storefront chat widget
7. add frontend response rendering
8. test with real sample prompts

## Sample Acceptance Checks

### Product Search

- `list out affordable jackets`
- `show women jackets under 3000`
- `new men items`

### Help Queries

- `how do promo codes work`
- `what is free listing promo`
- `how many tokens do I need to list`
- `how do I load tokens`

### Failure Cases

- nonsense input
- partial requests
- unsupported requests

Expected behavior:

- ask clarification if needed
- no fake product or wallet claims

## Recommendation

Start with:

- Hugging Face interpreter
- backend intent router
- product search
- promo/listing/token help
- simple customer-side floating chat

That is the best first version for this project.
