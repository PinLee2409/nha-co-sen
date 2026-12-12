package com.example.bookingservice.config;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API chỉ nhận token qua header Authorization nên không cần CSRF
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        // Tự kiểm tra khoá nội bộ trong controller; gateway không chuyển đường này ra ngoài
                        .requestMatchers("/internal/**").permitAll()
                        // Khoá tạm API đánh giá: chưa kiểm tra ai được sửa, xoá, và trả cả đơn (tên, số điện thoại khách).
                        // Mở lại khi đã phân quyền và trả DTO thay vì entity.
                        .requestMatchers("/api/reviews", "/api/reviews/**").denyAll()
                        .requestMatchers("/api/bookings/admin", "/api/bookings/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/bookings/jobs", "/api/bookings/*/accept", "/api/bookings/*/reject")
                        .hasRole("PET_SITTER")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    // Kiểm tra chữ ký bằng khoá công khai do identity phát
    @Bean
    public JwtDecoder jwtDecoder(@Value("${identity.jwks-uri}") String jwksUri) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwksUri)
                .restOperations(new RestTemplate(HttpTimeouts.factory(HttpTimeouts.READ)))
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("identity-pet-service"));
        return decoder;
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
