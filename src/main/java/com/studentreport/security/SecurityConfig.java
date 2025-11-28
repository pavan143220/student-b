package com.studentreport.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          UserDetailsServiceImpl userDetailsService) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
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

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public auth endpoints
                .requestMatchers("/api/auth/**").permitAll()

                // Users API
                .requestMatchers(HttpMethod.GET, "/api/users/**")
                    .hasAnyAuthority("TEACHER", "STUDENT", "PARENT")
                .requestMatchers(HttpMethod.POST, "/api/users/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.PUT, "/api/users/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasAuthority("TEACHER")

                // Students
                .requestMatchers(HttpMethod.POST, "/api/students/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.PUT, "/api/students/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.DELETE, "/api/students/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.GET, "/api/students/**")
                    .hasAnyAuthority("TEACHER", "STUDENT", "PARENT")

                // Attendance
                .requestMatchers(HttpMethod.POST, "/api/attendance/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.PUT, "/api/attendance/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.DELETE, "/api/attendance/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.GET, "/api/attendance/**")
                    .hasAnyAuthority("TEACHER", "STUDENT", "PARENT")

                // Reports
                .requestMatchers(HttpMethod.POST, "/api/reports/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.PUT, "/api/reports/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.DELETE, "/api/reports/**").hasAuthority("TEACHER")
                .requestMatchers(HttpMethod.GET, "/api/reports/**")
                    .hasAnyAuthority("TEACHER", "STUDENT", "PARENT")

                // Analytics
                .requestMatchers("/api/analytics/**").hasAuthority("TEACHER")

                // Teachers
                .requestMatchers("/api/teachers/**").hasAuthority("TEACHER")

                // Parents
                .requestMatchers("/api/parents/**").hasAnyAuthority("TEACHER", "PARENT")

                // Any other request
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
