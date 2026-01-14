package com.banking.BankingApp.service;

import com.banking.BankingApp.dto.RegisterRequest;
import com.banking.BankingApp.model.Role;
import com.banking.BankingApp.model.User;
import com.banking.BankingApp.repository.RoleRepository;
import com.banking.BankingApp.repository.UserRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final EmailService emailService;
    private final AuditService auditService;

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Transactional
    public User register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(false);
        user.setVerificationCode(generateVerificationCode());
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(15));

        // Assign ROLE_USER default
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("ROLE_USER");
                    return roleRepository.save(role);
                });

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);


        try {
            emailService.sendVerificationEmail(user.getEmail(), user.getVerificationCode());
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send verification email");
        }

        auditService.log(user.getEmail(), "REGISTER", "USER",
                savedUser.getId().toString(), "New user registered");

        return savedUser;
    }

    public User login(String email, String password) {

        authManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));


        User user = getUserByEmail(email);

        if (!user.isEnabled()) {
            throw new RuntimeException("Account not verified");
        }

        auditService.log(user.getEmail(), "LOGIN", "USER",
                user.getId().toString(), "User logged in");

        return user;
    }

    @Transactional
    public void verifyAccount(String email, String verificationCode) {
        User user = getUserByEmail(email);

        if (user.getVerificationCodeExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Verification code expired");
        }

        if (!user.getVerificationCode().equals(verificationCode)) {
            throw new RuntimeException("Invalid verification code");
        }

        user.setEnabled(true);
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);
        userRepository.save(user);

        auditService.log(user.getEmail(), "VERIFY", "USER",
                user.getId().toString(), "Account verified");
    }

    public void resendVerificationCode(String email) {
        User user = getUserByEmail(email);

        if (user.isEnabled()) {
            throw new RuntimeException("Account already verified");
        }

        user.setVerificationCode(generateVerificationCode());
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);

        try {
            emailService.sendVerificationEmail(user.getEmail(), user.getVerificationCode());
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send verification email");
        }
    }

    private String generateVerificationCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }
}