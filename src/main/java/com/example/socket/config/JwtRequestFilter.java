package com.example.socket.config;

import com.example.socket.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/**
 * Filter that intercepts incoming HTTP requests to validate the JWT token.
 * This class extends OncePerRequestFilter to ensure it's executed only once per request.
 * It is a crucial part of the security chain, responsible for authenticating users
 * based on the JWT token provided in the request header.
 */
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * This method contains the core logic of the filter. It's called for every incoming HTTP request.
     *
     * @param request The incoming HTTP request.
     * @param response The HTTP response.
     * @param filterChain The filter chain, which allows the request to proceed to the next filter.
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Extract the Authorization header from the request.
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        // 2. Check if the Authorization header exists and starts with "Bearer ".
        // This is the standard format for JWT tokens in headers.
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            // 3. Extract the JWT token by removing the "Bearer " prefix.
            jwt = authorizationHeader.substring(7);
            // 4. Use JwtUtil to extract the username from the token.
            username = jwtUtil.extractUsername(jwt);
        }

        // 5. If a username is found and no authentication is currently set in the SecurityContext,
        // it means the user hasn't been authenticated yet in this request.
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 6. Load user details from the database using the username from the token.
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 7. Validate the JWT token against the user details.
            if (jwtUtil.validateToken(jwt, userDetails)) {
                // 8. If the token is valid, create an Authentication object.
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                // 9. Set the Authentication object in the SecurityContext, which marks the user as authenticated.
                // This allows the request to pass through subsequent security filters.
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
        }
        // 10. Pass the request and response to the next filter in the chain.
        filterChain.doFilter(request, response);
    }
}