package codex_rishi.ecom_spring.controller;

import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Value("${app.admin.emails:soniyajeena11@gmail.com}")
    private String adminEmailsConfig;

    private boolean isAdmin(String email) {
        if (email == null) return false;
        return Arrays.stream(adminEmailsConfig.split(","))
                .map(String::trim)
                .anyMatch(email::equalsIgnoreCase);
    }

    @GetMapping("/status")
    public ResponseEntity<?> getAuthStatus(HttpSession session) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.getPrincipal() instanceof OAuth2User) {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            String email = oauth2User.getAttribute("email");

            User user = userRepository.findByEmail(email);
            if (user != null) {
                Role role = user.getRole();
                if (isAdmin(email)) {
                    role = Role.ADMIN;
                }
                response.put("authenticated", true);
                response.put("name", user.getName());
                response.put("imageUrl", user.getImageUrl());
                response.put("email", user.getEmail());
                response.put("role", role != null ? role.name() : "USER");
                response.put("isAdmin", role == Role.ADMIN);
                response.put("isSeller", role == Role.SELLER);
                response.put("isUser", role == Role.USER);
                return ResponseEntity.ok(response);
            }
        }

        // Check if demo user is stored in session
        User demoUser = (User) session.getAttribute("CURRENT_USER");
        if (demoUser != null) {
            response.put("authenticated", true);
            response.put("name", demoUser.getName());
            response.put("imageUrl", demoUser.getImageUrl());
            response.put("email", demoUser.getEmail());
            response.put("role", demoUser.getRole() != null ? demoUser.getRole().name() : "USER");
            response.put("isAdmin", demoUser.getRole() == Role.ADMIN);
            response.put("isSeller", demoUser.getRole() == Role.SELLER);
            response.put("isUser", demoUser.getRole() == Role.USER);
            return ResponseEntity.ok(response);
        }

        // Check if role is chosen in session without full login
        String selectedRole = (String) session.getAttribute("SELECTED_ROLE");
        if (selectedRole != null) {
            response.put("authenticated", false);
            response.put("selectedRole", selectedRole);
            response.put("role", selectedRole);
            return ResponseEntity.ok(response);
        }

        response.put("authenticated", false);
        response.put("role", "USER");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/demo-login")
    public ResponseEntity<?> demoLogin(@RequestBody Map<String, String> body, HttpSession session) {
        String roleStr = body.getOrDefault("role", "USER").toUpperCase();
        String email = body.get("email");
        String name = body.getOrDefault("name", "User");

        Role role;
        if ("ADMIN".equalsIgnoreCase(roleStr) || (email != null && isAdmin(email))) {
            role = Role.ADMIN;
            email = "soniyajeena11@gmail.com";
            name = "Soniya (Admin)";
        } else if ("SELLER".equalsIgnoreCase(roleStr)) {
            role = Role.SELLER;
            if (email == null) email = "seller@springcart.com";
            if ("User".equals(name)) name = "Store Seller";
        } else {
            role = Role.USER;
            if (email == null) email = "shopper@springcart.com";
            if ("User".equals(name)) name = "Happy Shopper";
        }

        User user = userRepository.findByEmail(email);
        if (user == null) {
            user = User.builder()
                    .email(email)
                    .name(name)
                    .imageUrl("https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80")
                    .role(role)
                    .build();
            userRepository.save(user);
        } else {
            user.setRole(role);
            userRepository.save(user);
        }

        session.setAttribute("CURRENT_USER", user);
        session.setAttribute("SELECTED_ROLE", role.name());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("email", user.getEmail());
        response.put("name", user.getName());
        response.put("role", role.name());
        response.put("isAdmin", role == Role.ADMIN);
        response.put("isSeller", role == Role.SELLER);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout-demo")
    public ResponseEntity<?> logoutDemo(HttpSession session) {
        session.removeAttribute("CURRENT_USER");
        session.removeAttribute("SELECTED_ROLE");
        return ResponseEntity.ok(Map.of("success", true));
    }
}

