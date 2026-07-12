package nika.tax.reporter.web.controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;


@Controller
public class LogoutController implements LogoutSuccessHandler {

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        // Perform any custom logic here (e.g., logging, cleanup)

        // Clear the authentication
        SecurityContextHolder.clearContext();

        // Redirect to the login page with a logout message
        return "redirect:/login?logout"; // Redirecting to login with logout parameter
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                org.springframework.security.core.Authentication authentication) throws IOException, IOException {
        // Optional: You can customize this method as well
        response.sendRedirect("/login?logout"); // Redirecting after logout
    }
}
