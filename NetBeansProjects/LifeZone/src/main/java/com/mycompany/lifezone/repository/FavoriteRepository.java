/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.repository;

/**
 *
 * @author haiyizhong
 */

import com.mycompany.lifezone.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // Find favorite record by user id and post id
    Optional<Favorite> findByUserIdAndPostId(Long userId, Long postId);

    // Get all favourite records of one user (for favourite list page)
    List<Favorite> findByUserId(Long userId);

    // Delete single favourite (user cancel favourite)
    @Transactional
    void deleteByUserIdAndPostId(Long userId, Long postId);

    // Delete all favourites linked to this post (when post owner delete post)
    @Transactional
    void deleteAllByPostId(Long postId);

}