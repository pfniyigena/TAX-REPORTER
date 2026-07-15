package nika.tax.reporter.web.controller.v2;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeControllerV2 {

    @GetMapping("/")
    public String home() {
        return "redirect:/v2/transactions";
    }
    
}
