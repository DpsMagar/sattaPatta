package com.sattaPatta.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice(assignableTypes = HomeController.class)
@Controller
public class MvcExceptionHandler {

    @ExceptionHandler(MultipartException.class)
    public String handleMultipartException(
            MultipartException ex,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        String message = "Unable to process the uploaded image. Please try a smaller image file.";

        if (hasCause(ex, "FileCountLimitExceededException")) {
            message = "Donation form submission exceeded the server upload limit. Please try again.";
        }

        if (hasCause(ex, "MaxUploadSizeExceededException")) {
            message = "Uploaded image is too large. Please use an image under 10 MB.";
        }

        redirectAttributes.addFlashAttribute("errorMessage", message);

        String requestUri = request.getRequestURI();
        if (requestUri != null && requestUri.startsWith("/donations")) {
            redirectAttributes.addFlashAttribute("showDonationForm", true);
            return "redirect:/donate";
        }

        return "redirect:/";
    }

    private boolean hasCause(Throwable throwable, String simpleName) {
        Throwable current = throwable;
        while (current != null) {
            if (simpleName.equals(current.getClass().getSimpleName())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
