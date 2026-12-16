package codex_rishi.ecom_spring.config;

import codex_rishi.ecom_spring.model.Product;
import codex_rishi.ecom_spring.model.Role;
import codex_rishi.ecom_spring.model.User;
import codex_rishi.ecom_spring.repository.ProductRepo;
import codex_rishi.ecom_spring.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepo productRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        try {
            // Alter H2 column type in case it was created with an enum constraint or short varchar
            jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN role VARCHAR(50)");
            jdbcTemplate.execute("ALTER TABLE users ALTER COLUMN image_url VARCHAR(1000)");
        } catch (Exception ignored) {
        }

        try {
            String adminEmail = "soniyajeena11@gmail.com";
            User admin = userRepository.findByEmail(adminEmail);
            if (admin == null) {
                admin = User.builder()
                        .email(adminEmail)
                        .name("Soniya Jeena (Admin)")
                        
                        .role(Role.ADMIN)
                        .build();
                userRepository.save(admin);
            } else if (admin.getRole() != Role.ADMIN) {
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }

            // Seed seller if not present
            if (userRepository.findByEmail("meghauniyal01@gmail.com") == null) {
                User seller = User.builder()
                        .email("meghauniyal01@gmail.com")
                        .name("Megha Uniyal(Store Seller)")
                       
                        .role(Role.SELLER)
                        .build();
                userRepository.save(seller);
            }

            // Seed sample customer if not present
            if (userRepository.findByEmail("geetamehra05@gmailcom") == null) {
                User shopper = User.builder()
                        .email("geetamehra05@gmailcom")
                        .name("Geeta Mehra(Shopper)")
                       
                        .role(Role.USER)
                        .build();
                userRepository.save(shopper);
            }

            // Seed sample products if new cloud database is empty
            if (productRepository.count() == 0) {
                Product p1 = new Product();
                p1.setName("Apple iPhone 16 Pro Max");
                p1.setBrand("Apple");
                p1.setCategory("Electronics");
                p1.setPrice(new BigDecimal("1199.00"));
                p1.setDescription("Latest flagship iPhone with Titanium design and A18 Pro chip.");
                p1.setQuantity(25);
                p1.setReleaseDate(new Date());
                p1.setImage("/images/appleiphone.webp");
                productRepository.save(p1);

                Product p2 = new Product();
                p2.setName("Apple MacBook Pro 14 M3");
                p2.setBrand("Apple");
                p2.setCategory("Laptops");
                p2.setPrice(new BigDecimal("1599.00"));
                p2.setDescription("Liquid Retina XDR display, supercharged by M3 chip.");
                p2.setQuantity(18);
                p2.setReleaseDate(new Date());
                p2.setImage("/images/macbook.jpg");
                productRepository.save(p2);

                Product p3 = new Product();
                p3.setName("Sony WH-1000XM5 Wireless Headphones");
                p3.setBrand("Sony");
                p3.setCategory("Audio");
                p3.setPrice(new BigDecimal("399.99"));
                p3.setDescription("Industry-leading noise cancelling with two processors and 8 microphones.");
                p3.setQuantity(40);
                p3.setReleaseDate(new Date());
                p3.setImage("/images/headphone.webp");
                productRepository.save(p3);

                Product p4 = new Product();
                p4.setName("Samsung Galaxy S24 Ultra");
                p4.setBrand("Samsung");
                p4.setCategory("Electronics");
                p4.setPrice(new BigDecimal("1299.00"));
                p4.setDescription("Galaxy AI, 200MP camera, built-in S Pen, Titanium frame.");
                p4.setQuantity(30);
                p4.setReleaseDate(new Date());
                p4.setImage("/images/Samsung.jpg");
                productRepository.save(p4);
            }
        } catch (Exception e) {
            System.err.println("Notice in DataInitializer: " + e.getMessage());
        }
    }
}
