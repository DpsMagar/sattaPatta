# Public OTP Mail API

This endpoint lets your Go backend ask SattaPatta to send an OTP email.

The endpoint is public at the Spring Security level, so it does not require a SattaPatta user login or JWT. It still requires a shared API key in the `X-External-Mail-Key` header. Do not call this endpoint directly from a browser/mobile app, and do not expose the key to users.

## Endpoint

```text
POST https://YOUR-SATTA-PATTA-DOMAIN/api/public/mail/otp
Content-Type: application/json
X-External-Mail-Key: Dhune@1234
```

In production, SattaPatta must set this environment variable:

```text
EXTERNAL_OTP_MAIL_API_KEY=Dhune@1234
```

## Request Body

```json
{
  "toEmail": "user@example.com",
  "otp": "123456",
  "recipientName": "John",
  "applicationName": "Friend App",
  "expiresInMinutes": 10
}
```

Fields:

| Field | Required | Notes |
| --- | --- | --- |
| `toEmail` | Yes | Destination email address. |
| `otp` | Yes | 4 to 12 characters. Letters, numbers, and hyphens only. |
| `recipientName` | No | Used in the email greeting. Defaults to `there`. |
| `applicationName` | No | Used in the subject/body. Defaults to `SattaPatta`. |
| `expiresInMinutes` | No | Must be 1 to 60. Defaults to `10`. |

## Success Response

```json
{
  "status": 200,
  "message": "OTP email sent successfully.",
  "data": null,
  "error": null,
  "errors": null
}
```

## Error Responses

Invalid or missing API key:

```json
{
  "status": 401,
  "message": "Unauthorized",
  "data": null,
  "error": null,
  "errors": null
}
```

Validation error example:

```json
{
  "toEmail": "Enter a valid recipient email address"
}
```

Mail/API-key configuration issue:

```json
{
  "message": "External OTP mail API key is not configured."
}
```

## Go Example

```go
package main

import (
	"bytes"
	"encoding/json"
	"fmt"
	"net/http"
	"time"
)

type OTPMailRequest struct {
	ToEmail          string `json:"toEmail"`
	OTP              string `json:"otp"`
	RecipientName    string `json:"recipientName,omitempty"`
	ApplicationName  string `json:"applicationName,omitempty"`
	ExpiresInMinutes int    `json:"expiresInMinutes,omitempty"`
}

func sendOTPEmail() error {
	body := OTPMailRequest{
		ToEmail:          "user@example.com",
		OTP:              "123456",
		RecipientName:    "John",
		ApplicationName:  "Friend App",
		ExpiresInMinutes: 10,
	}

	payload, err := json.Marshal(body)
	if err != nil {
		return err
	}

	req, err := http.NewRequest(
		http.MethodPost,
		"https://YOUR-SATTA-PATTA-DOMAIN/api/public/mail/otp",
		bytes.NewReader(payload),
	)
	if err != nil {
		return err
	}

	req.Header.Set("Content-Type", "application/json")
	req.Header.Set("X-External-Mail-Key", "Dhune@1234")

	client := &http.Client{Timeout: 10 * time.Second}
	res, err := client.Do(req)
	if err != nil {
		return err
	}
	defer res.Body.Close()

	if res.StatusCode < 200 || res.StatusCode >= 300 {
		return fmt.Errorf("otp mail request failed with status %d", res.StatusCode)
	}

	return nil
}
```

## Friend Backend Responsibilities

1. Generate and store the OTP on your side.
2. Send `toEmail`, `otp`, and expiry details to this endpoint.
3. Verify the OTP on your side when the user submits it.
4. Keep `X-External-Mail-Key` only in backend environment variables.
5. Add your own OTP resend limits so one user cannot trigger unlimited emails.
