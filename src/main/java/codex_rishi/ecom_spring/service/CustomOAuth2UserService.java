package codex_rishi.ecom_spring.service;


import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.userinfo.*;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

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
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String picture = oAuth2User.getAttribute("picture");

        try {
            User user = userRepository.findByEmail(email);
            Role role;
            if (isAdmin(email)) {
                role = Role.ADMIN;
            } else if (user != null && user.getRole() != null) {
                role = user.getRole();
            } else {
                role = Role.USER;
            }

            if (user == null) {
                user = User.builder()
                        .email(email)
                        .name(name)
                        .imageUrl(picture)
                        .role(role)
                        .build();
            } else {
                user.setName(name); // update info
                user.setImageUrl(picture);
                user.setRole(role); // preserve or promote to admin
            }

            userRepository.save(user);
        } catch (Exception ex) {
            System.err.println("Warning: failed to persist user during OAuth loadUser: " + ex.getMessage());
            ex.printStackTrace();
        }

        return oAuth2User;
    }
}
