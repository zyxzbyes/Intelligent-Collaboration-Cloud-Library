package com.zyx.picturebackend.model.dto.picture;

import lombok.Data;


/**
 * 批量抓取图片请求参数
 */
@Data
public class PictureUploadByBatchRequest {

    /**
     * 搜索词
     */
    private String searchText;

    /**
     * 抓取数量
     */
    private Integer count = 10;

    /**
     * 名称前缀
     */
    private String namePrefix;

}
