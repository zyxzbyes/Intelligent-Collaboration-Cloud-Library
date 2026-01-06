package com.zyx.picturebackend.model.dto.user;

import lombok.Data;

import java.io.Serializable;


/**
 * 用户登录请求
 */
@Data
public class UserLoginRequest implements Serializable {


    private static final long serialVersionUID = 443403989931044412L;
    /**
     * 账号
     */
    private String userAccount;
    /**
     * 密码
     */
    private String userPassword;
}
