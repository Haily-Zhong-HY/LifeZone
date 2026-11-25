/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.controller;

/**
 *
 * @author haiyizhong
 */
import com.mycompany.lifezone.dto.PostDTO;
import com.mycompany.lifezone.entity.Favorite;
import com.mycompany.lifezone.entity.Post;
import com.mycompany.lifezone.entity.User;
import com.mycompany.lifezone.repository.FavoriteRepository;
import com.mycompany.lifezone.repository.PostRepository;
import com.mycompany.lifezone.repository.UserRepository;
import com.mycompany.lifezone.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Haiyi Zhong
 */
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public FavoriteController(FavoriteRepository favoriteRepository,
                              PostRepository postRepository,
                              UserRepository userRepository,
                              JwtUtil jwtUtil) {
        this.favoriteRepository = favoriteRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    // Add favorite 
    @PostMapping("/{postId}")
    public ResponseEntity<?> addFavorite(
            @PathVariable Long postId,
            @RequestHeader("Authorization") String token
    ) {
        Long userId = jwtUtil.getUserId(token);
        User user = userRepository.findById(userId);
        if(user == null){
            throw new RuntimeException("User not found");
        }
        Optional<Post> postOpt = postRepository.findById(postId);
        if(postOpt.isEmpty()){
            throw new RuntimeException("Post not found");
        }
        Post post = postOpt.get();

        if (favoriteRepository.findByUserIdAndPostId(userId, postId).isPresent()) {
            return ResponseEntity.badRequest().body("Already favorited");
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setPost(post);
        favoriteRepository.save(favorite);
        return ResponseEntity.ok("Favorite success");
    }

    // Cancel favorite 
    @DeleteMapping("/{postId}")
    public ResponseEntity<?> removeFavorite(
            @PathVariable Long postId,
            @RequestHeader("Authorization") String token
    ) {
        Long userId = jwtUtil.getUserId(token);
        favoriteRepository.deleteByUserIdAndPostId(userId, postId);
        return ResponseEntity.ok("Cancel favorite success");
    }

    //get all favorite posts (for My.html)
    @GetMapping
    public ResponseEntity<List<PostDTO>> getUserFavorites(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserId(token);
        List<Favorite> favoriteList = favoriteRepository.findByUserId(userId);

        List<PostDTO> dtoList = favoriteList.stream()
                .map(fav -> {
                    Post p = fav.getPost();
                    PostDTO dto = new PostDTO();
                    dto.setId(p.getId());
                    dto.setTitle(p.getTitle());
                    dto.setDescription(p.getDescription());
                    dto.setPrice(p.getPrice());
                    dto.setCategory(p.getCategory());
                    dto.setPostType(p.getPostType());
                    dto.setImageUrl(p.getImageUrl());
                    dto.setTimeTag(p.getTimeTag());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }
}