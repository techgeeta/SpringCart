package codex_rishi.ecom_spring.controller;

import codex_rishi.ecom_spring.model.CartItem;
import codex_rishi.ecom_spring.model.Product;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.CartItemRepository;
import codex_rishi.ecom_spring.repository.ProductRepo;
import codex_rishi.ecom_spring.repository.UserRepository;
import codex_rishi.ecom_spring.service.CartService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/cart")
public class Cartcontroller {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductRepo productRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CartItemRepository cartItemRepository;

    // ✅ POST /cart/add
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestParam Long productId,
                              @RequestParam int quantity,
                              @AuthenticationPrincipal OAuth2User oAuth2User) {
        if (oAuth2User == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }
        String email = oAuth2User.getAttribute("email");
        if (email == null) {
            return ResponseEntity.badRequest().body("User email not found in OAuth token");
        }
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        Product product = productRepository.findById(Math.toIntExact(productId))
                .orElse(null);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }

        cartService.addToCart(user, product, quantity);
        CartItem item = cartItemRepository.findByProduct_IdAndUser_Id(productId, user.getId());
        return ResponseEntity.ok(item);
    }

    // ✅ GET /cart
    @GetMapping
    public ResponseEntity<?> getUserCart(@AuthenticationPrincipal OAuth2User oAuth2User) {
        if (oAuth2User == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }
        String email = oAuth2User.getAttribute("email");
        if (email == null) {
            return ResponseEntity.badRequest().body("User email not found in OAuth token");
        }
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        return ResponseEntity.ok(cartService.getCartItemsByUser(user));
    }

    // ✅ DELETE /cart/remove/{productId}
    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<String> removeFromCart(@PathVariable Long productId,  // Changed from int to Long
                                                 @AuthenticationPrincipal OAuth2User oAuth2User) {
        if (oAuth2User == null) {
            return ResponseEntity.badRequest().body("User not authenticated");
        }

        String email = oAuth2User.getAttribute("email");
        if (email == null) {
            return ResponseEntity.badRequest().body("User email not found");
        }

        User user = userRepository.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        try {
            cartService.removeFromCart(user.getId(), productId);  // Removed type casting
            return ResponseEntity.ok("✅ Removed from cart successfully.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to remove item from cart: " + e.getMessage());
        }
    }

    // ✅ GET /cart/role


 
}
