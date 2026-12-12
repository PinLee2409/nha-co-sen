package com.example.identitypetservice.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String API = "/api/identity-pet";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API chỉ nhận token qua header Authorization, không dùng cookie nên không cần CSRF
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Luật khai báo trước được ưu tiên
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/.well-known/jwks.json", "/actuator/health").permitAll()
                        // Tự kiểm tra khoá nội bộ trong controller; gateway không chuyển đường này ra ngoài
                        .requestMatchers("/internal/**").permitAll()
                        .requestMatchers(HttpMethod.POST, API + "/auth/register", API + "/auth/login",
                                API + "/auth/admin/login").permitAll()

                        // Người dùng đang đăng nhập
                        .requestMatchers(API + "/me/**").authenticated()
                        .requestMatchers(API + "/sitters/me/services/**").hasRole("PET_SITTER")
                        .requestMatchers(API + "/sitters/me/**").authenticated()

                        // Xem công khai
                        .requestMatchers(HttpMethod.GET,
                                API + "/sitters",
                                API + "/sitters/*",
                                API + "/sitters/*/services",
                                API + "/animal-categories",
                                API + "/prices",
                                API + "/animal-categories/*").permitAll()

                        // Quản trị
                        .requestMatchers(API + "/admin/**").hasRole("ADMIN")
                        .requestMatchers(API + "/animal-categories/**", API + "/users/**").hasRole("ADMIN")

                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    // Claim "role" trong token -> quyền ROLE_CUSTOMER / ROLE_PET_SITTER / ROLE_ADMIN
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
