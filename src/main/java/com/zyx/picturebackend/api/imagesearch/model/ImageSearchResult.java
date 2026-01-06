package com.zyx.picturebackend.api.imagesearch.model;

import lombok.Data;

@Data
public class ImageSearchResult {
    /*
     * 缩略图地址
     */
    private String thumbUrl;

    /*
     * 图片来源地址
     */
    private String fromUrl;

    // 根据实际JSON添加以下字段
    private String url;           // 原图URL
    private String title;         // 标题
    private String width;         // 宽度
    private String height;        // 高度
    private String type;          // 图片类型
    private String from;          // 来源网站
    private String pageUrl;       // 页面URL

    // 添加忽略未知字段的注解（如果使用Jackson）
    // @JsonIgnoreProperties(ignoreUnknown = true)
}