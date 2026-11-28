/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.controller;

/**
 *
 * @author haiyizhong
 */

import com.mycompany.lifezone.entity.Post;
import com.mycompany.lifezone.repository.PostRepository;
import com.mycompany.lifezone.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final PostRepository postRepository;
    private final JwtUtil jwtUtil;

    public AiController(PostRepository postRepository, JwtUtil jwtUtil) {
        this.postRepository = postRepository;
        this.jwtUtil = jwtUtil;
    }

    /**
     * AI price assessment
     */
    @PostMapping("/assess/{postId}")
    public ResponseEntity<String> aiAssess(@PathVariable Long postId,
                                           @RequestHeader("Authorization") String token) {
        // verify login status
        String pureToken = token.replace("Bearer ", "");
        jwtUtil.getClaims(pureToken);
        
        
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // mock ai result, later replace with real ai api call

        String mockResult = String.format("""
                Based on this %s, the market price for similar second-hand items among students is around %s EUR.
                Condition and usage time will affect the final price. You can adjust your price according to local supply and demand.
                """,
                post.getTitle(),
                post.getPrice() == null ? "free giveaway" : post.getPrice()
        );
        return ResponseEntity.ok(mockResult);
    }

    /**
     * AI rewrite & expand description, support user draft
     */
    @PostMapping("/generate-desc")
    public ResponseEntity<String> generateDescription(
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam String postType,
            @RequestParam String draft,
            @RequestParam(required = false) Double price,
            @RequestHeader("Authorization") String token
    ) {
        String pureToken = token.replace("Bearer ", "");
        Claims claims = jwtUtil.getClaims(pureToken);

        String priceText = (price == null) ? "Free giveaway" : price + " EUR";

        String aiResult;
        if (draft.isBlank()) {
            aiResult = "This item is well kept and in good working condition. Suitable for student daily use. Clean and ready for pickup.";
        } else {
            aiResult = draft + "\n\nThis item is maintained carefully and fully functional. It is a cost-effective choice for students. Pickup is available locally.";
        }
        return ResponseEntity.ok(aiResult);
    }
}