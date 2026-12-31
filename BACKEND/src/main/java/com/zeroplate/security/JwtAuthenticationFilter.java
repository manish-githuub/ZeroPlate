package com.zeroplate.security;

import com.zeroplate.entity.User;
import com.zeroplate.repository.UserRepository;
import com.zeroplate.service.JwtService;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.exceptions.JWTVerificationException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        try {
            DecodedJWT decodedJWT = jwtService.validateToken(token);

            String email = decodedJWT.getClaim("email").asString();
            String role = decodedJWT.getClaim("role").asString();
            String subject = decodedJWT.getSubject();
            Integer tokenVersion = decodedJWT.getClaim("tokenVersion").asInt();

            if (email == null || role == null || subject == null) {
                rejectToken(response);
                return;
            }

            long userId;
            try {
                userId = Long.parseLong(subject);
            } catch (NumberFormatException exception) {
                rejectToken(response);
                return;
            }

            Optional<User> user = userRepository.findById(userId);
            int claimedVersion = tokenVersion == null ? 0 : tokenVersion;
            if (user.isEmpty()
                    || !user.get().getEmail().equals(email)
                    || !user.get().getRole().name().equals(role)
                    || user.get().getTokenVersion() != claimedVersion) {
                rejectToken(response);
                return;
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (JWTVerificationException exception) {
            rejectToken(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void rejectToken(HttpServletResponse response) throws IOException {
        SecurityContextHolder.clearContext();
        response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Invalid or expired JWT token");
    }
}