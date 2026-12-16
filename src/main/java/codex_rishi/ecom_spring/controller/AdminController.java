package codex_rishi.ecom_spring.controller;

import codex_rishi.ecom_spring.model.Product;
import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.ProductRepo;
import codex_rishi.ecom_spring.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@CrossOrigin
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepo productRepository;

    @Value("${app.admin.emails:soniyajeena11@gmail.com}")
    private String adminEmailsConfig;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        // If users list is empty, make sure admin is present
        if (users.isEmpty()) {
            User admin = User.builder()
                    .email("soniyajeena11@gmail.com")
                    .name("Soniya Jeena (Admin)")
                    .imageUrl("https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150&q=80")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);

            User seller = User.builder()
                    .email("seller@springcart.com")
                    .name("Store Seller")
                    .imageUrl("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80")
                    .role(Role.SELLER)
                    .build();
            userRepository.save(seller);

            User customer = User.builder()
                    .email("shopper@springcart.com")
                    .name("Alex Customer")
                    .imageUrl("https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80")
                    .role(Role.USER)
                    .build();
            userRepository.save(customer);

            users = userRepository.findAll();
        }
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String roleStr = body.get("role");
        if (roleStr == null) {
            return ResponseEntity.badRequest().body("Role must be provided");
        }

        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }

        User user = userOpt.get();
        try {
            Role newRole = Role.valueOf(roleStr.toUpperCase());
            user.setRole(newRole);
            userRepository.save(user);
            return ResponseEntity.ok(user);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid role: " + roleStr);
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }
        User user = userOpt.get();
        if ("soniyajeena11@gmail.com".equalsIgnoreCase(user.getEmail())) {
            return ResponseEntity.badRequest().body("Cannot delete master admin account");
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully", "id", id));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        List<Product> products = productRepository.findAll();
        List<User> users = userRepository.findAll();

        long totalProducts = products.size();
        long totalUsers = users.size();
        long totalSellers = users.stream().filter(u -> u.getRole() == Role.SELLER).count();
        long totalAdmins = users.stream().filter(u -> u.getRole() == Role.ADMIN).count();
        long regularUsers = users.stream().filter(u -> u.getRole() == Role.USER).count();

        BigDecimal totalInventoryValue = BigDecimal.ZERO;
        long lowStockCount = 0;
        for (Product p : products) {
            if (p.getPrice() != null) {
                totalInventoryValue = totalInventoryValue.add(p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity())));
            }
            if (p.getQuantity() <= 5) {
                lowStockCount++;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", totalProducts);
        stats.put("totalUsers", totalUsers);
        stats.put("totalSellers", totalSellers);
        stats.put("totalAdmins", totalAdmins);
        stats.put("regularUsers", regularUsers);
        stats.put("totalInventoryValue", totalInventoryValue);
        stats.put("lowStockCount", lowStockCount);
        stats.put("masterAdminEmail", "soniyajeena11@gmail.com");

        return ResponseEntity.ok(stats);
    }
}
