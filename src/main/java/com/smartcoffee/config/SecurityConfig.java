// package com.smartcoffee.config;

// import com.smartcoffee.modules.auth.security.JwtAuthenticationFilter;
// import com.smartcoffee.modules.auth.security.JwtProperties;
// import java.util.Base64;
// import javax.crypto.spec.SecretKeySpec;
// import org.springframework.boot.context.properties.EnableConfigurationProperties;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.Customizer;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.security.oauth2.jwt.JwtDecoder;
// import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// @Configuration
// @EnableConfigurationProperties(JwtProperties.class)
// public class SecurityConfig {

//     @Bean
//     PasswordEncoder passwordEncoder() {
//         return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
//     }

//     @Bean
//     JwtDecoder jwtDecoder(JwtProperties p) {
//         var key = new SecretKeySpec(Base64.getDecoder().decode(p.secret()), "HmacSHA256");
//         return NimbusJwtDecoder.withSecretKey(key).build();
//     }

//     @Bean
//     SecurityFilterChain security(HttpSecurity http, JwtAuthenticationFilter jwt) throws Exception {
//         return http
//             .csrf(c -> c.disable())
//             .cors(Customizer.withDefaults())
//             .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//             .authorizeHttpRequests(a -> a
//                 .requestMatchers("/actuator/health/**", "/api/v1/auth/**")
//                 .permitAll()
//                 .anyRequest()
//                 .authenticated())
//             .addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class)
//             .build();
//     }
// }


package com.smartcoffee.config;

import com.smartcoffee.modules.auth.security.*;
import java.util.Base64;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    JwtDecoder jwtDecoder(JwtProperties p) {
        var key = new SecretKeySpec(Base64.getDecoder().decode(p.secret()), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, JwtAuthenticationFilter jwt) throws Exception {
        return http.csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/actuator/health/**", "/api/v1/auth/**", "/api/v1/stores/**",
                                "/api/v1/categories/**", "/api/v1/products/**")
                        .permitAll().anyRequest().authenticated())
                .addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class).build();
    }
}
