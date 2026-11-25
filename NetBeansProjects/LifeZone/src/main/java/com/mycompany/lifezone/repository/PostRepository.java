/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.repository;

/**
 *
 * @author haiyizhong
 */
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.mycompany.lifezone.entity.Post;


public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    List<Post> findByUserId(Long userId);
}