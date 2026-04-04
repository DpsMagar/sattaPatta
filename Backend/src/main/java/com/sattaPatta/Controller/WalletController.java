package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Admin.AdminSettingsResponse;
import com.sattaPatta.Services.CustomerItemService;
import com.sattaPatta.Services.EsewaPaymentService;
import com.sattaPatta.Services.KhaltiPaymentService;
import com.sattaPatta.Services.admin.AdminSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class WalletController {

    private final CustomerItemService customerItemService;
    private final EsewaPaymentService esewaPaymentService;
    private final KhaltiPaymentService khaltiPaymentService;
    private final AdminSettingsService adminSettingsService;

    @GetMapping("/wallet/tokens/load")
    public String loadTokensPage(Model model) {
        AdminSettingsResponse settings = adminSettingsService.getSettings();
        System.out.println(settings);
        int basePack = Math.max(settings.getTokensPerListing(), 1);
        model.addAttribute("totalTokens", customerItemService.getMyTokenBalance());
        model.addAttribute("tokenPrice", Math.max(settings.getTokenPrice(), 1));
        model.addAttribute("tokensPerListing", basePack);
        model.addAttribute("esewaEnabled", settings.isEnableEsewa());
        model.addAttribute("khaltiEnabled", settings.isEnableKhalti());
        model.addAttribute("suggestedPacks", java.util.List.of(
                new TokenPackOption(basePack, basePack * Math.max(settings.getTokenPrice(), 1)),
                new TokenPackOption(basePack * 5, basePack * 5 * Math.max(settings.getTokenPrice(), 1)),
                new TokenPackOption(basePack * 10, basePack * 10 * Math.max(settings.getTokenPrice(), 1))
        ));
        return "load-tokens";
    }

    @PostMapping("/wallet/tokens/esewa/initiate")
    public String initiateEsewaTopUp(
            @RequestParam("tokenCount") int tokenCount,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            EsewaPaymentService.EsewaFormData formData = esewaPaymentService.prepareTopUp(tokenCount, authentication.getName());
            model.addAttribute("formData", formData);
            return "esewa-redirect";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/wallet/tokens/load";
        }
    }

    @GetMapping("/wallet/tokens/esewa/success")
    public String esewaSuccess(@RequestParam("data") String data, RedirectAttributes redirectAttributes) {
        try {
            esewaPaymentService.completeTopUp(data);
            redirectAttributes.addFlashAttribute("successMessage", "Tokens loaded successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/items/manage";
    }

    @GetMapping("/wallet/tokens/esewa/failure")
    public String esewaFailure(
            @RequestParam(value = "transaction_uuid", required = false) String transactionUuid,
            RedirectAttributes redirectAttributes
    ) {
        esewaPaymentService.failTopUp(transactionUuid);
        redirectAttributes.addFlashAttribute("errorMessage", "eSewa payment was cancelled or failed.");
        return "redirect:/items/manage";
    }

    @PostMapping("/wallet/tokens/khalti/initiate")
    public String initiateKhaltiTopUp(
            @RequestParam("tokenCount") int tokenCount,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String paymentUrl = khaltiPaymentService.prepareTopUp(tokenCount, authentication.getName()).paymentUrl();
            return "redirect:" + paymentUrl;
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/wallet/tokens/load";
        }
    }

    @GetMapping("/wallet/tokens/khalti/callback")
    public String khaltiCallback(
            @RequestParam(value = "pidx", required = false) String pidx,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "purchase_order_id", required = false) String purchaseOrderId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            khaltiPaymentService.completeTopUp(pidx, status, purchaseOrderId);
            redirectAttributes.addFlashAttribute("successMessage", "Tokens loaded successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/items/manage";
    }

    public record TokenPackOption(int tokenCount, int totalAmount) {
    }
}
