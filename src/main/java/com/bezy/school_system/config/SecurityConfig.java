
package com.bezy.school_system.config;

import com.bezy.school_system.filters.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            UserDetailsService userDetailsService,
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        var provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(passwordEncoder());
        provider.setUserDetailsService(userDetailsService);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManagerBean(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(c ->
                        c.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(c -> c

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // Authentication and registration
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.POST, "/students").permitAll()
                        .requestMatchers(HttpMethod.POST, "/teachers").permitAll()
                        .requestMatchers(HttpMethod.POST, "/principal").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/principal").permitAll()
// Principal account settings
                                .requestMatchers("/principal/me").hasRole("PRINCIPAL")
                                .requestMatchers("/principal/me/**").hasRole("PRINCIPAL")
                                // System settings - principal only
                                .requestMatchers("/system-settings/**").hasRole("PRINCIPAL")
                        // Principal-only API
                                // Principal-only financial APIs
                                .requestMatchers("/api/**").hasRole("PRINCIPAL")
                                .requestMatchers("/fee-structures/**").hasRole("PRINCIPAL")

// Student invoice access must come before principal invoice access
                                .requestMatchers("/invoices/my-invoices").hasRole("STUDENT")
                                .requestMatchers("/invoices/**").hasRole("PRINCIPAL")

// Payment access
                                .requestMatchers("/payments/my-payments").hasRole("STUDENT")
                                .requestMatchers("/payments/**").hasRole("PRINCIPAL")

// Receipt access (we will implement these endpoints)
                                .requestMatchers("/receipts/my-receipts").hasRole("STUDENT")
                                .requestMatchers("/receipts/**").hasRole("PRINCIPAL")
                        // Student-only endpoints
                        .requestMatchers("/students/**").hasRole("STUDENT")

                        // Student can access only their own enrollment endpoint
                        .requestMatchers(
                                HttpMethod.GET,
                                "/enrollments/my-enrollments"
                        ).hasRole("STUDENT")
                        .requestMatchers("/results/student/**").hasRole("STUDENT")
                        .requestMatchers("/attendance/student/**").hasRole("STUDENT")
                        .requestMatchers("/attendance/admin/**").hasRole("PRINCIPAL")
                        .requestMatchers(HttpMethod.GET, "/announcements").hasAnyRole("PRINCIPAL", "TEACHER", "STUDENT")
                        .requestMatchers("/announcements/**").hasRole("PRINCIPAL")
                        .requestMatchers("/activity-logs/**").hasRole("PRINCIPAL")
                        // All enrollment administration is principal-only
                        .requestMatchers(
                                "/enrollments",
                                "/enrollments/**"
                        ).hasRole("PRINCIPAL")


                        .requestMatchers("/teachers/**")
                        .hasAnyRole("TEACHER", "PRINCIPAL")

                        .requestMatchers("/principal/**")
                        .hasRole("PRINCIPAL")

                        .requestMatchers("/assignments/teacher/**")
                        .hasRole("TEACHER")

                        .requestMatchers("/results/teacher/**")
                        .hasRole("TEACHER")
                        .requestMatchers("/attendance/teacher/**").hasRole("TEACHER")

                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .exceptionHandling(c -> {
                    c.authenticationEntryPoint(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                    );

                    c.accessDeniedHandler((request, response, exception) ->
                            response.setStatus(HttpStatus.FORBIDDEN.value())
                    );
                });

        return http.build();
    }
}
