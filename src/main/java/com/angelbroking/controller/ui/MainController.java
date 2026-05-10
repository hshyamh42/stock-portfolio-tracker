package com.angelbroking.controller.ui;

import com.angelbroking.entity.User;
import com.angelbroking.service.CurrencyConverterService;
import com.angelbroking.service.CustomUserDetailsService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
public class MainController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    CustomUserDetailsService userService;

    @Autowired
    CurrencyConverterService currencyConverterService;

    @GetMapping("/")
    public String login(HttpServletResponse response, Model model) throws IOException, InterruptedException {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        model.addAttribute("sgdToInr", currencyConverterService.getSGDToInr());
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        // Invalidating session
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }
        return "redirect:/login?logout"; // Redirect to login page with a logout parameter
    }

    @PostMapping("/register")
    public String refreshToken(@RequestParam("username") String username, @RequestParam("password") String password, Model model) {
        if (userService.findByUsername(username) != null) {
            model.addAttribute("error", "Username already exists!");
            return "login";
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        userService.save(user);
        return "redirect:/dashboard";
    }

}
