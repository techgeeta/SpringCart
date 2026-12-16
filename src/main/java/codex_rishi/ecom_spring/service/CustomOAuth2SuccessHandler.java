package codex_rishi.ecom_spring.service;

import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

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

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = token.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String imageUrl = oAuth2User.getAttribute("picture");

        User user = userRepository.findByEmail(email);
        Role role;
        if (isAdmin(email)) {
            role = Role.ADMIN;
        } else if (user != null && user.getRole() != null) {
            role = user.getRole();
        } else {
            role = Role.USER;
        }

        try {
            if (user == null) {
                user = User.builder()
                        .email(email)
                        .name(name)
                        .imageUrl(imageUrl)
                        .role(role)
                        .build();
            } else {
                user.setName(name);
                user.setImageUrl(imageUrl);
                user.setRole(role);
            }
            userRepository.save(user);
        } catch (Exception ex) {
            System.err.println("Warning: failed to persist user in success handler: " + ex.getMessage());
        }

        // Redirect based on role
        if (role == Role.ADMIN) {
            response.sendRedirect("/admin-dashboard.html");
        } else if (role == Role.SELLER) {
            response.sendRedirect("/seller-dashboard.html");
        } else {
            response.sendRedirect("/index.html#products");
        }
    }
}
