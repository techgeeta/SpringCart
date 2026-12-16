package codex_rishi.ecom_spring.controller;

import codex_rishi.ecom_spring.model.Product;
import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.ProductRepo;
import codex_rishi.ecom_spring.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepo productRepository;

    @InjectMocks
    private AdminController adminController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllUsers() {
        User u1 = User.builder().id(1L).email("soniyajeena11@gmail.com").role(Role.ADMIN).build();
        User u2 = User.builder().id(2L).email("seller@springcart.com").role(Role.SELLER).build();
        when(userRepository.findAll()).thenReturn(List.of(u1, u2));

        ResponseEntity<List<User>> response = adminController.getAllUsers();
        assertEquals(200, response.getStatusCode().value());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void testUpdateUserRole() {
        User u = User.builder().id(2L).email("user@springcart.com").role(Role.USER).build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(u));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<?> response = adminController.updateUserRole(2L, Map.of("role", "SELLER"));
        assertEquals(200, response.getStatusCode().value());
        assertEquals(Role.SELLER, u.getRole());
    }

    @Test
    void testDeleteMasterAdminProtected() {
        User admin = User.builder().id(1L).email("soniyajeena11@gmail.com").role(Role.ADMIN).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        ResponseEntity<?> response = adminController.deleteUser(1L);
        assertEquals(400, response.getStatusCode().value());
        verify(userRepository, never()).deleteById(1L);
    }

    @Test
    void testGetStats() {
        Product p = new Product();
        p.setPrice(BigDecimal.valueOf(100));
        p.setQuantity(2);
        when(productRepository.findAll()).thenReturn(List.of(p));

        User admin = User.builder().id(1L).email("soniyajeena11@gmail.com").role(Role.ADMIN).build();
        when(userRepository.findAll()).thenReturn(List.of(admin));

        ResponseEntity<Map<String, Object>> res = adminController.getStats();
        assertEquals(200, res.getStatusCode().value());
        assertEquals(1L, res.getBody().get("totalProducts"));
        assertEquals("soniyajeena11@gmail.com", res.getBody().get("masterAdminEmail"));
    }
}
