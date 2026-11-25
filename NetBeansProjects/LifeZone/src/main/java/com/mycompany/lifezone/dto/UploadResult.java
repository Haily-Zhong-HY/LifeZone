/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.dto;

/**
 *
 * @author haiyizhong
 */


public class UploadResult {
    private String url;
    private String fileName;
    private String message;

    // getter
    public String getUrl() {
        return url;
    }
    // setter
    public void setUrl(String url) {
        this.url = url;
    }

    public String getFileName() {
        return fileName;
    }
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
}