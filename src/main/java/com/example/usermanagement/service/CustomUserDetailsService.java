package com.example.usermanagement.service;

import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public org.springframework.security.core.userdetails.User loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User userFromDatabase = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        String rolesAsCsv = userFromDatabase.getRoles();
        if (rolesAsCsv == null || rolesAsCsv.trim().isEmpty()) {
            rolesAsCsv = "ROLE_USER";
        }

        List<SimpleGrantedAuthority> grantedAuthorities = Arrays.stream(rolesAsCsv.split(","))
                .map(String::trim)
                .filter(roleToken -> !roleToken.isEmpty())
                .map(roleToken -> roleToken.startsWith("ROLE_") ? roleToken : "ROLE_" + roleToken)
                .distinct()
                .map(SimpleGrantedAuthority::new)
                .toList();

        return (org.springframework.security.core.userdetails.User)
                org.springframework.security.core.userdetails.User
                        .withUsername(userFromDatabase.getEmail())
                        .password(userFromDatabase.getPassword())
                        .authorities(grantedAuthorities)
                        .build();
    }
}
