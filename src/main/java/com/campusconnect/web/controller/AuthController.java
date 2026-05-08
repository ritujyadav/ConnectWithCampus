package com.campusconnect.web.controller;

import com.campusconnect.web.entity.User;
import com.campusconnect.web.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String index() { return "index"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {

        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username already taken. Please choose another.");
            return "register";
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "An account with this email already exists.");
            return "register";
        }
        // Validate that the college UUID was actually entered
        if (user.getUuid() == null || user.getUuid().isBlank()) {
            model.addAttribute("error", "College UUID is required.");
            return "register";
        }
        if (userRepository.existsByUuid(user.getUuid())) {
            model.addAttribute("error", "This College UUID is already registered.");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Normalise role: form sends "STUDENT" or "ADMIN" → prefix ROLE_
        String rawRole = user.getRole();
        if (rawRole == null || rawRole.isBlank()) rawRole = "STUDENT";
        user.setRole("ROLE_" + rawRole.toUpperCase().trim());

        userRepository.save(user);
        return "redirect:/login?registered";
    }
}