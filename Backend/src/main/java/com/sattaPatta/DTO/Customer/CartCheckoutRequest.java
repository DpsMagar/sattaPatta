package com.sattaPatta.DTO.Customer;

import com.sattaPatta.Enums.PaymentMethod;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartCheckoutRequest {

    @NotBlank(message = "Full name is required.")
    private String fullName;

    @NotBlank(message = "Mobile number is required.")
    private String mobileNumber;

    @NotBlank(message = "Delivery address is required.")
    private String deliveryAddress;

    private String deliveryNote;

    @NotNull(message = "Payment method is required.")
    private PaymentMethod paymentMethod = PaymentMethod.ESEWA;

    @AssertTrue(message = "You must accept the terms and conditions before checkout.")
    private boolean acceptedTerms;
}
