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
import com.mycompany.lifezone.dto.ResponseResult;
import java.util.Optional;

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
        User user = userRepository.findByEmail(req.getEmail());
        if(user == null){
            throw new RuntimeException("Email not found");
        }
        if(!encoder.matches(req.getPassword(), user.getPassword())){
            throw new RuntimeException("Incorrect password");
        }
        return jwtUtil.generateToken(user.getId(), user.getEmail());
    }

    // Business logic for resetting password via security question
    public String resetPassword(ResetPasswordRequest req) {    
        User user = userRepository.findByEmailAndSecurityInfo(req.getEmail(), req.getSecurityQuestion(), req.getSecurityAnswer());
        if(user == null){
            throw new RuntimeException("Security information does not match");
        }
        user.setPassword(encoder.encode(req.getNewPassword()));
        userRepository.updatePassword(user);
        return "Password reset success";
    }

    // Get security question by email (called on first step of password reset)
    public String getSecurityQuestionByEmail(String email) {        
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("Email not found");
        }       
        return user.getSecurityQuestion();
    }
    
    //update username
    public ResponseResult updateName(Long userId, String newName) {
    if(newName == null || newName.isBlank()){
        return ResponseResult.fail("Username cannot be empty");
    }
    if(newName.length() < 2 || newName.length() > 20){
        return ResponseResult.fail("Username length 2-20");
    }
    User user = userRepository.findById(userId);
    if(user == null){
        return ResponseResult.fail("User not found");
    }
    user.setUsername(newName);
    userRepository.updateUsername(user);
    return ResponseResult.ok("Username updated successfully", null);
}
    
}