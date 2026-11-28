/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.controller;

/**
 *
 * @author haiyizhong
 */

import com.mycompany.lifezone.dto.UploadResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.ImageIO;
import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UploadController {

    @Value("${upload.path}")
    private String uploadPath; // local folder to save images

    @Value("${upload.access-prefix}")
    private String accessPrefix; // url prefix for frontend

    // --- force load third-party image readers (fix WebP/HEIC errors) ---
    static {
        ImageIO.scanForPlugins();
    }

    @PostMapping("/upload")
    public UploadResult uploadImage(@RequestParam("file") MultipartFile file) {
        UploadResult result = new UploadResult();

        // basic validation: empty, size > 5MB, missing extension
        if (file.isEmpty()) {
            result.setMessage("File is empty");
            return result;
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            result.setMessage("File max 5MB");
            return result;
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            result.setMessage("Invalid file");
            return result;
        }
        int dotIndex = originalName.lastIndexOf(".");
        if (dotIndex == -1) {
            result.setMessage("File has no extension");
            return result;
        }
        
        // allow jpg, jpeg, png, gif only
        String suffix = originalName.substring(dotIndex);
        if (!suffix.equalsIgnoreCase(".jpg") && !suffix.equalsIgnoreCase(".jpeg")
                && !suffix.equalsIgnoreCase(".png") && !suffix.equalsIgnoreCase(".gif")) {
            result.setMessage("Only jpg/png/gif allowed");
            return result;
        }

        // generate random name to avoid conflicts
        String newFileName = UUID.randomUUID() + suffix;
        File saveFile = new File(uploadPath + newFileName);
        if (!saveFile.getParentFile().exists()) {
            saveFile.getParentFile().mkdirs();
        }

        try {
            // --- IMAGE COMPRESSION START ---
            Thumbnails.of(file.getInputStream())
                    .size(1200, 1200)        // max width/height 1200px
                    .keepAspectRatio(true)   // prevent distortion
                    .outputQuality(0.7)      // 70% quality
                    .toFile(saveFile);       // save compressed image
            // --- IMAGE COMPRESSION END ---

            // build response url
            String imageUrl = accessPrefix + "/" + newFileName;
            result.setUrl(imageUrl);
            result.setFileName(newFileName);
            result.setMessage("success");
            
        } catch (Exception e) {
            System.err.println("Image compress error: " + e.getMessage());
            e.printStackTrace();
            
            // fallback: if compression fails, save the original file
            try {
                file.transferTo(saveFile);
                String imageUrl = accessPrefix + "/" + newFileName;
                result.setUrl(imageUrl);
                result.setFileName(newFileName);
                result.setMessage("success");
            } catch (Exception ex) {
                System.err.println("Save original file also failed: " + ex.getMessage());
                ex.printStackTrace();
                result.setMessage("Upload failed");
                result.setUrl(null); // prevent frontend from loading a broken link
            }
        }
        return result;
    }
}