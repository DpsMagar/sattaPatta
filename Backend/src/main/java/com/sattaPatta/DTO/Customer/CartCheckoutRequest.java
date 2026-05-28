package com.sattaPatta.DTO.Customer;

import com.sattaPatta.Enums.PaymentMethod;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CartCheckoutRequest {

    @NotBlank(message = "Full name is required.")
    private String fullName;

    @NotBlank(message = "Mobile number is required.")
    @Pattern(regexp = "^(98|97|96)\\d{8}$", message = "Enter a valid 10-digit mobile number.")
    private String mobileNumber;

    @NotBlank(message = "Delivery address is required.")
    private String deliveryAddress;

    @Size(max = 1000, message = "Delivery note must be 1000 characters or less.")
    private String deliveryNote;

    @NotNull(message = "Payment method is required.")
    private PaymentMethod paymentMethod = PaymentMethod.KHALTI;

    @AssertTrue(message = "You must accept the terms and conditions before checkout.")
    private boolean acceptedTerms;
}
