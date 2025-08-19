package com.ticketing.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    //@Bean
    //public PasswordEncoder passwordEncoder() {
     //   return new BCryptPasswordEncoder();
    //}

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Temporary plain text encoder for testing
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return rawPassword.toString();
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return rawPassword.toString().equals(encodedPassword);
            }
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }


    private static final String[] WHITE_LIST_URLs = {
            "/api/auth/**",
            "/api/health",
            "/api-docs/**",
            "/v3/api-docs/**",
            "/v3/api-docs.yaml",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers(WHITE_LIST_URLs).permitAll()
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
                
                // User management - Admin only
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                
                // Ticket endpoints - All authenticated users
                .requestMatchers("/api/tickets/my").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                .requestMatchers("/api/tickets/assigned").hasAnyRole("SUPPORT_AGENT", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/tickets").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/tickets").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/tickets/*").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/tickets/*/assign").hasAnyRole("SUPPORT_AGENT", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/tickets/*/force-assign").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/tickets/*/force-close").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/tickets/**").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                
                // Comments - All authenticated users
                .requestMatchers("/api/tickets/*/comments/**").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                
                // Attachments - All authenticated users
                .requestMatchers("/api/tickets/*/attachments/**").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                .requestMatchers("/api/attachments/**").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                
                // Ratings - All authenticated users
                .requestMatchers("/api/tickets/*/rating/**").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                
                // Dashboard - All authenticated users
                .requestMatchers("/api/dashboard/**").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                
                // Search - All authenticated users
                .requestMatchers("/api/search/**").hasAnyRole("USER", "SUPPORT_AGENT", "ADMIN")
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            );

        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:3000", "https://*.vercel.app"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}