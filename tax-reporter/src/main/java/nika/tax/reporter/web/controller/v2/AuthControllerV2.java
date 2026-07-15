package nika.tax.reporter.web.controller.v2;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthControllerV2 {

    @GetMapping("/v2/login")
    public String login() {
        return "v2/login";
    }
    @GetMapping("/v2/access-denied")
    public String accessDenied() {
        return "v2/access-denied";
    }
}
