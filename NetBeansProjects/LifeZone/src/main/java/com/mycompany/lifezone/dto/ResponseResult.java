/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.dto;

/**
 *
 * @author haiyizhong
 */

// unified backend return message
public class ResponseResult {
    // request success or not
    private boolean success;
    // response text message
    private String msg;
    // response data
    private Object data;

    // return success result
    public static ResponseResult ok(String msg, Object data) {
        ResponseResult r = new ResponseResult();
        r.success = true;
        r.msg = msg;
        r.data = data;
        return r;
    }

    // return fail result
    public static ResponseResult fail(String msg) {
        ResponseResult r = new ResponseResult();
        r.success = false;
        r.msg = msg;
        return r;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}