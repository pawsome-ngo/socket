package com.example.socket.service;

import com.example.socket.entity.Credentials;
import com.example.socket.entity.Role;
import com.example.socket.entity.User;
import com.example.socket.entity.UserRole;
import com.example.socket.repository.CredentialsRepository;
import com.example.socket.repository.RoleRepository;
import com.example.socket.repository.UserRoleRepository;
import com.example.socket.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CredentialsRepository credentialsRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    public User signup(User user, String username, String password) {
        if (credentialsRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (userRepository.findByPhoneNumber(user.getPhoneNumber()).isPresent()) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        userRepository.save(user);

        Credentials credentials = new Credentials();
        credentials.setUser(user);
        credentials.setUsername(username);
        credentials.setPasswordHash(passwordEncoder.encode(password));
        credentials.setIsAuthorized(false); // New users are not authorized by default
        credentialsRepository.save(credentials);

        // Assign a default role (e.g., MEMBER) to the new user
        Role defaultRole = roleRepository.findByName(Role.RoleName.MEMBER)
                .orElseThrow(() -> new IllegalStateException("Default role 'MEMBER' not found."));

        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(defaultRole);
        userRoleRepository.save(userRole);

        return user;
    }

    public void authenticate(String username, String password) {
        Optional<Credentials> credentials = credentialsRepository.findByUsername(username);
        if (credentials.isEmpty() || !credentials.get().getIsAuthorized()) {
            throw new IllegalStateException("User is not authorized or credentials invalid.");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
    }
}