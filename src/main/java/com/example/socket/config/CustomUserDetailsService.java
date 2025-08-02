package com.example.socket.config;

import com.example.socket.entity.Credentials;
import com.example.socket.repository.CredentialsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import java.util.Collections;

/**
 * Custom implementation of Spring Security's UserDetailsService.
 * It is responsible for retrieving user authentication and authorization information
 * from the database using the CredentialsRepository.
 */
@Component
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private CredentialsRepository credentialsRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Credentials credentials = credentialsRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // Return a UserDetails object with the username and password hash
        return new User(credentials.getUsername(), credentials.getPassword(), Collections.emptyList());
    }
}