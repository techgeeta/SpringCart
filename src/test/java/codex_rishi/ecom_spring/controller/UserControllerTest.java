package codex_rishi.ecom_spring.controller;

import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OAuth2User oAuth2User;

    @InjectMocks
    private UserController userController;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        session = new MockHttpSession();
        ReflectionTestUtils.setField(userController, "adminEmailsConfig", "soniyajeena11@gmail.com");
    }

    @Test
    void testGetUserRole_adminEmailReturnsAdmin() {
        when(oAuth2User.getAttribute("email")).thenReturn("soniyajeena11@gmail.com");

        ResponseEntity<String> response = userController.getUserRole(oAuth2User, session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("ROLE_ADMIN", response.getBody());
    }

    @Test
    void testGetUserRole_sellerUser() {
        when(oAuth2User.getAttribute("email")).thenReturn("seller@springcart.com");
        User user = User.builder().email("seller@springcart.com").role(Role.SELLER).build();
        when(userRepository.findByEmail("seller@springcart.com")).thenReturn(user);

        ResponseEntity<String> response = userController.getUserRole(oAuth2User, session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("ROLE_SELLER", response.getBody());
    }

    @Test
    void testSelectRole_seller() {
        ResponseEntity<?> response = userController.selectRole(Map.of("role", "SELLER"), null, session);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("SELLER", session.getAttribute("SELECTED_ROLE"));
    }

    @Test
    void testSelectRole_adminRestricted() {
        // Unauthenticated non-admin trying to select ADMIN should be forbidden (403)
        ResponseEntity<?> response = userController.selectRole(Map.of("role", "ADMIN"), null, session);

        assertEquals(403, response.getStatusCode().value());
    }
}
