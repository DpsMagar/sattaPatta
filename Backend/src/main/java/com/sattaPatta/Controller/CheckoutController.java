package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Customer.CartCheckoutRequest;
import com.sattaPatta.Services.CartCheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CheckoutController {

    private final CartCheckoutService cartCheckoutService;

    @PostMapping("/checkout/esewa/initiate")
    public String initiateEsewaCheckout(
            @Valid @ModelAttribute("checkoutForm") CartCheckoutRequest checkoutForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.checkoutForm", bindingResult);
            redirectAttributes.addFlashAttribute("checkoutForm", checkoutForm);
            redirectAttributes.addFlashAttribute("errorMessage", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/shoping-cart";
        }

        try {
            CartCheckoutService.EsewaFormData formData = cartCheckoutService.prepareEsewaCheckout(checkoutForm, authentication.getName());
            model.addAttribute("formData", formData);
            return "esewa-redirect";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("checkoutForm", checkoutForm);
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/shoping-cart";
        }
    }

    @GetMapping("/checkout/esewa/success")
    public String esewaSuccess(@RequestParam("data") String data, RedirectAttributes redirectAttributes) {
        try {
            String receiptSessionUuid = cartCheckoutService.completeCheckout(data);
            redirectAttributes.addFlashAttribute("successMessage", "Payment verified successfully.");
            return "redirect:/checkout/receipt/" + receiptSessionUuid;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/shoping-cart";
    }

    @GetMapping("/checkout/esewa/failure")
    public String esewaFailure(
            @RequestParam(value = "transaction_uuid", required = false) String transactionUuid,
            RedirectAttributes redirectAttributes
    ) {
        cartCheckoutService.failCheckout(transactionUuid);
        redirectAttributes.addFlashAttribute("errorMessage", "eSewa payment was cancelled or failed.");
        return "redirect:/shoping-cart";
    }

    @GetMapping("/checkout/receipt/{sessionUuid}")
    public String checkoutReceipt(
            @org.springframework.web.bind.annotation.PathVariable("sessionUuid") String sessionUuid,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            model.addAttribute("receipt", cartCheckoutService.getCheckoutReceipt(sessionUuid, authentication.getName()));
            return "checkout-receipt";
        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/shoping-cart";
        }
    }
}
