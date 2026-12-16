package codex_rishi.ecom_spring.controller;

import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/user")
public class UserController {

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

    @GetMapping("/role")
    public ResponseEntity<String> getUserRole(@AuthenticationPrincipal OAuth2User oAuth2User, HttpSession session) {
        if (oAuth2User != null) {
            String email = oAuth2User.getAttribute("email");
            if (email != null) {
                if (isAdmin(email)) {
                    return ResponseEntity.ok("ROLE_ADMIN");
                }
                User user = userRepository.findByEmail(email);
                if (user != null && user.getRole() != null) {
                    return ResponseEntity.ok("ROLE_" + user.getRole().name());
                }
            }
        }

        // Check demo session
        User sessionUser = (User) session.getAttribute("CURRENT_USER");
        if (sessionUser != null && sessionUser.getRole() != null) {
            return ResponseEntity.ok("ROLE_" + sessionUser.getRole().name());
        }

        String selectedRole = (String) session.getAttribute("SELECTED_ROLE");
        if (selectedRole != null) {
            return ResponseEntity.ok("ROLE_" + selectedRole.toUpperCase());
        }

        return ResponseEntity.ok("ROLE_USER");
    }

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal OAuth2User oAuth2User, HttpSession session) {
        Map<String, Object> res = new HashMap<>();

        if (oAuth2User != null) {
            String email = oAuth2User.getAttribute("email");
            String name = oAuth2User.getAttribute("name");
            String picture = oAuth2User.getAttribute("picture");

            User user = userRepository.findByEmail(email);
            Role role = isAdmin(email) ? Role.ADMIN : (user != null && user.getRole() != null ? user.getRole() : Role.USER);

            res.put("authenticated", true);
            res.put("email", email);
            res.put("name", name);
            res.put("imageUrl", picture);
            res.put("role", role.name());
            res.put("isAdmin", role == Role.ADMIN);
            res.put("isSeller", role == Role.SELLER);
            res.put("isUser", role == Role.USER);
            return ResponseEntity.ok(res);
        }

        User sessionUser = (User) session.getAttribute("CURRENT_USER");
        if (sessionUser != null) {
            res.put("authenticated", true);
            res.put("email", sessionUser.getEmail());
            res.put("name", sessionUser.getName());
            res.put("imageUrl", sessionUser.getImageUrl());
            res.put("role", sessionUser.getRole().name());
            res.put("isAdmin", sessionUser.getRole() == Role.ADMIN);
            res.put("isSeller", sessionUser.getRole() == Role.SELLER);
            res.put("isUser", sessionUser.getRole() == Role.USER);
            return ResponseEntity.ok(res);
        }

        String selectedRole = (String) session.getAttribute("SELECTED_ROLE");
        res.put("authenticated", false);
        res.put("role", selectedRole != null ? selectedRole : "USER");
        res.put("isAdmin", "ADMIN".equalsIgnoreCase(selectedRole));
        res.put("isSeller", "SELLER".equalsIgnoreCase(selectedRole));
        res.put("isUser", !"SELLER".equalsIgnoreCase(selectedRole) && !"ADMIN".equalsIgnoreCase(selectedRole));
        return ResponseEntity.ok(res);
    }

    @PostMapping("/select-role")
    public ResponseEntity<?> selectRole(@RequestBody Map<String, String> body,
                                        @AuthenticationPrincipal OAuth2User oAuth2User,
                                        HttpSession session) {
        String roleStr = body.getOrDefault("role", "USER").toUpperCase();
        Role targetRole;

        if ("ADMIN".equals(roleStr)) {
            // Only soniyajeena11@gmail.com can become ADMIN
            String email = oAuth2User != null ? oAuth2User.getAttribute("email") : null;
            if (email == null) {
                User u = (User) session.getAttribute("CURRENT_USER");
                if (u != null) email = u.getEmail();
            }
            if (email == null || !isAdmin(email)) {
                return ResponseEntity.status(403).body(Map.of(
                        "success", false,
                        "message", "Admin access is restricted to soniyajeena11@gmail.com"
                ));
            }
            targetRole = Role.ADMIN;
        } else if ("SELLER".equals(roleStr)) {
            targetRole = Role.SELLER;
        } else {
            targetRole = Role.USER;
        }

        session.setAttribute("SELECTED_ROLE", targetRole.name());

        // If authenticated, update user in database
        if (oAuth2User != null) {
            String email = oAuth2User.getAttribute("email");
            User user = userRepository.findByEmail(email);
            if (user != null) {
                // If user is admin email, they remain admin
                if (!isAdmin(email)) {
                    user.setRole(targetRole);
                    userRepository.save(user);
                }
            }
        } else {
            User sessionUser = (User) session.getAttribute("CURRENT_USER");
            if (sessionUser != null) {
                if (!isAdmin(sessionUser.getEmail())) {
                    sessionUser.setRole(targetRole);
                    userRepository.save(sessionUser);
                }
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "role", targetRole.name(),
                "redirect", targetRole == Role.ADMIN ? "/admin-dashboard.html" : (targetRole == Role.SELLER ? "/seller-dashboard.html" : "/index.html#products")
        ));
    }
}
