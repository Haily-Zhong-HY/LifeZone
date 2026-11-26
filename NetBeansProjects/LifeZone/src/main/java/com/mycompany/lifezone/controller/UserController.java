/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.controller;

/**
 *
 * @author haiyizhong
 */

import com.mycompany.lifezone.dto.GetQuestionRequest;
import com.mycompany.lifezone.dto.LoginRequest;
import com.mycompany.lifezone.dto.RegisterRequest;
import com.mycompany.lifezone.dto.ResetPasswordRequest;
import com.mycompany.lifezone.dto.ResponseResult;
import com.mycompany.lifezone.dto.UpdateNameRequest;
import com.mycompany.lifezone.entity.User;
import com.mycompany.lifezone.repository.UserRepository;
import com.mycompany.lifezone.service.UserService;
import com.mycompany.lifezone.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/user")   // all endpoints below start with /api/user
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;

    // User register interface
    @PostMapping("/register")
    public ResponseResult register(@RequestBody RegisterRequest registerRequest) {
        try {
            String token = userService.register(registerRequest);
            return ResponseResult.ok("Register success", token);
        } catch (Exception e) {
            return ResponseResult.fail(e.getMessage());
        }
    }

    // User login interface
    @PostMapping("/login")
    public ResponseResult login(@RequestBody LoginRequest loginRequest) {
        try {
            String token = userService.login(loginRequest);
            return ResponseResult.ok("Login success", token);
        } catch (Exception e) {
            return ResponseResult.fail(e.getMessage());
        }
    }

    // Reset password interface
    @PostMapping("/reset-password")
    public ResponseResult resetPassword(@RequestBody ResetPasswordRequest resetRequest) {
        try {
            userService.resetPassword(resetRequest);
            return ResponseResult.ok("Password reset success", null);
        } catch (Exception e) {
            return ResponseResult.fail(e.getMessage());
        }
    }

    // Get security question by user email
    @PostMapping("/getQuestion")
    public ResponseResult getQuestion(@RequestBody GetQuestionRequest req) {
        try {
            String question = userService.getSecurityQuestionByEmail(req.getEmail());
            return ResponseResult.ok("success", question);
        } catch (Exception e) {
            return ResponseResult.fail(e.getMessage());
        }
    }

    @PutMapping("/update-name")
    public ResponseResult updateUserName(
            @Valid @RequestBody UpdateNameRequest req,
            @RequestHeader("Authorization") String authHeader
    ) {
    try {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.getUserId(token);

        User user = userRepository.findById(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // set new name
        user.setUsername(req.getName());
        // update sql
        userRepository.updateUsername(user);

        return ResponseResult.ok("Name updated successfully", null);
    } catch (Exception e) {
        return ResponseResult.fail(e.getMessage());
    }
}

    // get current login user info
    @GetMapping("/me")
    public ResponseResult getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtUtil.getUserId(token);
            User user = userRepository.findById(userId);
            if (user == null) {
                throw new RuntimeException("User not found");
            }
            return ResponseResult.ok("success", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "email", user.getEmail()
            ));
        } catch (Exception e) {
            return ResponseResult.fail(e.getMessage());
        }
    }
}