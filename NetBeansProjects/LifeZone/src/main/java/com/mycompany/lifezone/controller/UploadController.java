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

import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UploadController {

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.access-prefix}")
    private String accessPrefix;

    @PostMapping("/upload")
public UploadResult uploadImage(@RequestParam("file") MultipartFile file) {
    UploadResult result = new UploadResult();

    if (file.isEmpty()) {
        result.setMessage("File is empty");
        return result;
    }
    String originalName = file.getOriginalFilename();
    if (originalName == null) {
        result.setMessage("Invalid file");
        return result;
    }
    String suffix = originalName.substring(originalName.lastIndexOf("."));
    if (!suffix.equalsIgnoreCase(".jpg") && !suffix.equalsIgnoreCase(".jpeg")
            && !suffix.equalsIgnoreCase(".png") && !suffix.equalsIgnoreCase(".gif")) {
        result.setMessage("Only jpg/png/gif allowed");
        return result;
    }

    String newFileName = UUID.randomUUID() + suffix;
    File saveFile = new File(uploadPath + newFileName);
    if (!saveFile.getParentFile().exists()) {
        saveFile.getParentFile().mkdirs();
    }

    try {
        // Compression: max side length 1200px, quality 0.7 
        Thumbnails.of(file.getInputStream())
                .size(1200, 1200)
                .keepAspectRatio(true)
                .outputQuality(0.7)
                .toFile(saveFile);

        String imageUrl = accessPrefix + "/" + newFileName;
        result.setUrl(imageUrl);
        result.setFileName(newFileName);
        result.setMessage("success");
    } catch (Exception e) {
        e.printStackTrace();
        result.setMessage("Upload failed");
    }
    return result;
}
}
