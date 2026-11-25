/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.controller;

/**
 * 
 * @author haiyizhong
 */

import com.mycompany.lifezone.dto.PostCreateRequest;
import com.mycompany.lifezone.dto.PostDTO;
import com.mycompany.lifezone.dto.PostDetailDTO;
import com.mycompany.lifezone.entity.Favorite;
import com.mycompany.lifezone.entity.Post;
import com.mycompany.lifezone.entity.PostType;
import com.mycompany.lifezone.entity.User;
import com.mycompany.lifezone.repository.FavoriteRepository;
import com.mycompany.lifezone.repository.PostRepository;
import com.mycompany.lifezone.repository.UserRepository;
import com.mycompany.lifezone.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/post")
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final FavoriteRepository favoriteRepository;

    // constructor inject all repositories
    public PostController(PostRepository postRepository,
                          UserRepository userRepository,
                          JwtUtil jwtUtil,
                          FavoriteRepository favoriteRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.favoriteRepository = favoriteRepository;
    }

    // Get all posts for keyword search
    @GetMapping
    public ResponseEntity<List<PostDTO>> getPosts(@RequestParam(required = false) String keyword) {
        List<Post> postList;
        if (keyword != null && !keyword.isBlank()) {
            postList = postRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
        } else {
            postList = postRepository.findAll();
        }
        List<PostDTO> dtoList = postList.stream().map(this::convertToDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    // Get single post
    @GetMapping("/{id}")
    public ResponseEntity<PostDetailDTO> getPostDetail(@PathVariable Long id,
                                                       @RequestHeader(value = "Authorization", required = false) String token) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        PostDetailDTO detailDto = new PostDetailDTO();
        detailDto.setPostId(post.getId());
        detailDto.setTitle(post.getTitle());
        detailDto.setDescription(post.getDescription());
        detailDto.setPostType(post.getPostType().name());
        detailDto.setPrice(post.getPrice());
        detailDto.setCategory(post.getCategory());
        detailDto.setTimeTag(post.getTimeTag());
        detailDto.setImageUrl(post.getImageUrl());
        detailDto.setCreatedAt(post.getCreatedAt());
        detailDto.setSellerId(post.getUserId());

        User seller = userRepository.findById(post.getUserId());
        if (seller != null) {
            detailDto.setSellerName(seller.getUsername());
        }

        Long loginUserId = null;
        // parse token if user send header (logged in)
        if (token != null && !token.isBlank()) {
            String pureToken = token.replace("Bearer ", "");
            Claims claims = jwtUtil.getClaims(pureToken);
            loginUserId = claims.get("userId", Long.class);
        }

        // check current user favorite this post or not
        if (loginUserId != null) {
            Optional<Favorite> favOpt = favoriteRepository.findByUserIdAndPostId(loginUserId, post.getId());
            detailDto.setIsFavorited(favOpt.isPresent());
        } else {
            detailDto.setIsFavorited(null); // visitor, no login
        }

        return ResponseEntity.ok(detailDto);
    }

    // Create new post, require JWT token
    @PostMapping
    public ResponseEntity<PostDTO> createPost(@RequestBody PostCreateRequest createDTO,
                                             @RequestHeader("Authorization") String token) {
        String pureToken = token.replace("Bearer ", "");
        Claims claims = jwtUtil.getClaims(pureToken);
        Long currentUserId = claims.get("userId", Long.class);

        Post post = new Post();
        post.setTitle(createDTO.getTitle());
        post.setDescription(createDTO.getDescription());
        post.setPostType(createDTO.getPostType());
        post.setCategory(createDTO.getCategory());
        post.setImageUrl(createDTO.getImageUrl());
        post.setTimeTag(createDTO.getTimeTag());
        post.setUserId(currentUserId);

        if (PostType.GIVEAWAY.equals(createDTO.getPostType())) {
            post.setPrice(null);
        } else {
            post.setPrice(createDTO.getPrice());
        }

        Post saved = postRepository.save(post);
        return ResponseEntity.ok(convertToDTO(saved));
    }

    // Get posts created by current login user
    @GetMapping("/my")
    public ResponseEntity<List<PostDTO>> getMyPosts(@RequestHeader("Authorization") String token) {
        String pureToken = token.replace("Bearer ", "");
        Claims claims = jwtUtil.getClaims(pureToken);
        Long currentUserId = claims.get("userId", Long.class);
        List<Post> myPosts = postRepository.findByUserId(currentUserId);
        List<PostDTO> dtoList = myPosts.stream().map(this::convertToDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    // Update post, only post owner can edit
    @PutMapping("/{id}")
    public ResponseEntity<PostDTO> updatePost(
            @PathVariable Long id,
            @RequestBody PostCreateRequest updateDTO,
            @RequestHeader("Authorization") String token
    ) {
        String pureToken = token.replace("Bearer ", "");
        Claims claims = jwtUtil.getClaims(pureToken);
        Long currentUserId = claims.get("userId", Long.class);

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // check post ownership
        if (!post.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(403).body(null);
        }

        post.setTitle(updateDTO.getTitle());
        post.setDescription(updateDTO.getDescription());
        post.setPostType(updateDTO.getPostType());
        post.setCategory(updateDTO.getCategory());
        post.setImageUrl(updateDTO.getImageUrl());
        post.setTimeTag(updateDTO.getTimeTag());

        if (PostType.GIVEAWAY.equals(updateDTO.getPostType())) {
            post.setPrice(null);
        } else {
            post.setPrice(updateDTO.getPrice());
        }

        Post updated = postRepository.save(post);
        return ResponseEntity.ok(convertToDTO(updated));
    }

    // Delete post, only owner can delete, related favorite records
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePost(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        String pureToken = token.replace("Bearer ", "");
        Claims claims = jwtUtil.getClaims(pureToken);
        Long currentUserId = claims.get("userId", Long.class);

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!post.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(403).body("No permission to delete");
        }

        // remove all favorite record for this post
        favoriteRepository.deleteAllByPostId(id);
        postRepository.delete(post);
        return ResponseEntity.ok("Post deleted");
    }

    // AI price assessment mock interface, login required
    @PostMapping("/{postId}/ai-assess")
    public ResponseEntity<String> aiAssess(@PathVariable Long postId,
                                           @RequestHeader("Authorization") String token) {
        // verify login status
        String pureToken = token.replace("Bearer ", "");
        jwtUtil.getClaims(pureToken);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // mock ai result, later replace with real ai api call
        String mockResult = """
        test
""";
        return ResponseEntity.ok(mockResult);
    }

    // convert Post entity to simple PostDTO for list page
    private PostDTO convertToDTO(Post post) {
        PostDTO dto = new PostDTO();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setDescription(post.getDescription());
        dto.setPostType(post.getPostType());
        dto.setPrice(post.getPrice());
        dto.setCategory(post.getCategory());
        dto.setImageUrl(post.getImageUrl());
        dto.setTimeTag(post.getTimeTag());
        dto.setUserId(post.getUserId());
        dto.setCreatedAt(post.getCreatedAt());

        User user = userRepository.findById(post.getUserId());
        if (user != null) {
            dto.setUsername(user.getUsername());
        }
        return dto;
    }
    
    
}