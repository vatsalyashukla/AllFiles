package com.epam.codevalservice.config;

import com.epam.codevalservice.repository.UserRepository;
import com.epam.codevalservice.service.JwtService;
import com.epam.codevalservice.validator.EmailValidator;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.epam.codevalservice.model.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger jwtLogger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final EmailValidator emailValidator;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository,
            EmailValidator emailValidator
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.emailValidator = emailValidator;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtService.parseToken(token);
            String email = claims.get("email", String.class);
            String roleClaim = claims.get("role", String.class);
            if (email != null && roleClaim != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                emailValidator.validateEpamDomain(emailValidator.normalize(email));
                userRepository.findByEmailIgnoreCase(email).ifPresent(foundUser -> {
                    try {
                        UserRole.valueOf(roleClaim);
                    } catch (IllegalArgumentException ignored) {
                        jwtLogger.warn("JWT contains unrecognized role claim '{}' - skipping authentication", roleClaim);
                        return;
                    }
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + roleClaim);
                    UserDetails principal = User.withUsername(foundUser.getEmail())
                            .password(foundUser.getPasswordHash())
                            .authorities(authority)
                            .build();
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            principal.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                });
            }
        } catch (Exception e) {
            jwtLogger.warn("JWT authentication validation failed - continuing unauthenticated. Error: {}", e.getMessage());
            jwtLogger.debug("JWT validation error details", e);
            // Note: Spring Security will reject unauthenticated access to protected endpoints via authorizeHttpRequests()
        }

        filterChain.doFilter(request, response);
    }
}
