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
import com.mycompany.lifezone.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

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

}