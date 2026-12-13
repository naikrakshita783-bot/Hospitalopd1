// REPLACE THIS LINE with the exact "package ...;" line from your OpdApplication.java
package com.example.opd;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String openHome() {
        return "forward:/index.html";
    }
}
