/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.dto;

/**
 *
 * @author haiyizhong
 */

import com.mycompany.lifezone.entity.PostType;
import java.math.BigDecimal;

public class PostCreateRequest {
  
    private String title;
    private String description;
    // GIVEAWAY / BUNDLE_SALE / SINGLE_SALE
    private PostType postType;
    // price
    private BigDecimal price;
    // BOOK, BIKE, FURNITURE, ELECTRONIC, OTHER
    private String category;
    private String imageUrl;
    //Graduation Season，Moving，Minimalism，Other
    private String timeTag;

    // getter setter
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public PostType getPostType() { return postType; }
    public void setPostType(PostType postType) { this.postType = postType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getTimeTag() { return timeTag; }
    public void setTimeTag(String timeTag) { this.timeTag = timeTag; }
}
