package nika.tax.reporter.web.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(@RequestParam(value = "logout", required = false) String logout, Model model) {
        // You can set a message in the model to show on the login page if needed
        if (logout != null) {
            // Handle the logout message
        }
        model.addAttribute("pageTitle", "Login");
        return "login";  // Return to your login template
    }
}
