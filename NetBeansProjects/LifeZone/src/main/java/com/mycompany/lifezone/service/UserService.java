/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.service;

/**
 *
 * @author haiyizhong
 */

import com.mycompany.lifezone.dto.LoginRequest;
import com.mycompany.lifezone.dto.RegisterRequest;
import com.mycompany.lifezone.dto.ResetPasswordRequest;
import com.mycompany.lifezone.entity.User;
import com.mycompany.lifezone.repository.UserRepository;
import com.mycompany.lifezone.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
public class UserService {
    // Inject user repository for database operations
    @Autowired
    private UserRepository userRepository;
    // Inject JWT utility to generate login token
    @Autowired
    private JwtUtil jwtUtil;
    // BCrypt encoder for password hashing, plain password will not be stored
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // Business logic for user registration
    public String register(RegisterRequest req) {
        // Simple email format check, must contain @ symbol
        if (!req.getEmail().contains("@")) {
            throw new RuntimeException("Invalid email format");
        }
        // Auto-generate username: prefix User_ + last 5 digits of timestamp, no username input from frontend
        String autoUsername = "User_" + (System.currentTimeMillis() % 100000);

        // Check if this email is already registered
        User existUserByEmail = userRepository.findByEmail(req.getEmail());
        if (existUserByEmail != null) {
            throw new RuntimeException("This email has already been registered");
        }

        // Build new user entity
        User user = new User();
        user.setUsername(autoUsername); // Assign auto-generated username
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword())); // Encode password before saving to database
        user.setSecurityQuestion(req.getSecurityQuestion());
        user.setSecurityAnswer(req.getSecurityAnswer());
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());

        // Insert user record into database
        userRepository.insert(user);
        return "Register success";
    }

    // Business logic for user login
    public String login(LoginRequest req) {
        // Find user record by email
        User user = userRepository.findByEmail(req.getEmail());
        if(user == null){
            throw new RuntimeException("Email not found");
        }
        // Match raw password from frontend with hashed password in database
        if(!encoder.matches(req.getPassword(), user.getPassword())){
            throw new RuntimeException("Incorrect password");
        }
        // Authentication passed, return JWT token to frontend
        return jwtUtil.generateToken(user.getId(), user.getEmail());
    }

    // Business logic for resetting password via security question
    public String resetPassword(ResetPasswordRequest req) {
        // Verify identity by matching email, security question and answer
        User user = userRepository.findByEmailAndSecurityInfo(req.getEmail(), req.getSecurityQuestion(), req.getSecurityAnswer());
        if(user == null){
            throw new RuntimeException("Security information does not match");
        }
        // Encode new password and update database
        user.setPassword(encoder.encode(req.getNewPassword()));
        userRepository.updatePassword(user);
        return "Password reset success";
    }

    // Get security question by email (called on first step of password reset)
    public String getSecurityQuestionByEmail(String email) {
        // Find user by email
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("Email not found");
        }
        // Return security question for frontend display
        return user.getSecurityQuestion();
    }
}