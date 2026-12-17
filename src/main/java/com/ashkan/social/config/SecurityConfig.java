package com.ashkan.social.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import com.ashkan.social.security.SessionRevocationFilter;
import com.ashkan.social.service.UserSessionService;

import java.nio.charset.StandardCharsets;

/** Session-based access control for the web application and its private APIs. */
@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /** Authentication is handled by AuthController/SocialService, not Spring's generated demo login. */
    @Bean
    UserDetailsService sessionOnlyUserDetailsService() {
        return username -> { throw new UsernameNotFoundException("Use Ashkan Social account sign-in."); };
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, UserSessionService sessions) throws Exception {
        return http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, exception) -> {
                    if (request.getRequestURI().startsWith("/api/")) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                        response.getWriter().write("{\"error\":\"Please sign in to continue\"}");
                    } else {
                        response.sendRedirect("/login");
                    }
                }))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/login", "/login.html", "/login-page.html", "/login.css", "/login.js",
                                "/app.css", "/app.js", "/favicon.ico", "/forgot-password.html", "/reset-password.html", "/verify-email.html", "/account-flow.js",
                                "/api/auth/**", "/api/account/password/forgot", "/api/account/password/reset", "/api/account/email/verification/confirm", "/api/health"
                        ).permitAll()
                        .requestMatchers("/h2-console/**").denyAll()
                        .anyRequest().access((authentication, context) -> {
                            var session = context.getRequest().getSession(false);
                            boolean signedIn = session != null && session.getAttribute("userId") instanceof Long;
                            return new AuthorizationDecision(signedIn);
                        }))
                .addFilterBefore(new SessionRevocationFilter(sessions), AnonymousAuthenticationFilter.class)
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .contentTypeOptions(options -> {})
                        .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000)))
                .build();
    }
}
