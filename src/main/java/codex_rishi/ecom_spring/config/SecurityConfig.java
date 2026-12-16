package codex_rishi.ecom_spring.config;

import codex_rishi.ecom_spring.service.CustomOAuth2SuccessHandler;
import codex_rishi.ecom_spring.service.CustomOAuth2UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private CustomOAuth2SuccessHandler successHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .authorizeHttpRequests(auth -> auth
                        // Allow H2 console
                        .requestMatchers("/h2-console/**").permitAll()
                        // Allow all static resources and public APIs
                        .requestMatchers(
                                "/", "/index.html", "/css/**", "/js/**", "/images/**", "/assets/**",
                                "/about.html", "/About.html", "/new-arrivals.html", "/New-Arrivals.html",
                                "/Cart.html", "/cart.html", "/add-product.html",
                                "/update-product.html", "/product-details.html",
                                "/seller-dashboard.html", "/admin-dashboard.html",
                                "/api/products", "/api/products/search", "/api/product/*/image",
                                "/api/New-Arrival", "/api/productdetails/*",
                                "/api/auth/**", "/oauth2/**", "/login/**",
                                "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
                                "/api/user/**", "/api/admin/**"
                        ).permitAll()
                        // Allow product operations
                        .requestMatchers("/api/addproduct", "/api/product/**",
                                       "/api/productupdate/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService)
                        )
                        .successHandler(successHandler)
                        .failureHandler((request, response, exception) -> {
                            System.err.println(">>> OAuth2 Authentication Failure: " + exception.getMessage());
                            exception.printStackTrace();
                            response.sendRedirect("/index.html?authError=" + java.net.URLEncoder.encode(exception.getMessage(), java.nio.charset.StandardCharsets.UTF_8));
                        })
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

}
