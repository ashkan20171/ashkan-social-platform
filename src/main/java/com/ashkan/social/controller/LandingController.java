package com.ashkan.social.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Sends visitors to the sign-in experience and authenticated users to the app. */
@Controller
public class LandingController {
    @GetMapping({"/", "/login"})
    public String landing(HttpSession session) {
        return session.getAttribute("userId") instanceof Long
                ? "redirect:/app.html"
                : "redirect:/login.html";
    }

    @GetMapping("/login.html")
    public String loginPage(HttpSession session) {
        return session.getAttribute("userId") instanceof Long
                ? "redirect:/app.html"
                : "forward:/login-page.html";
    }
}
