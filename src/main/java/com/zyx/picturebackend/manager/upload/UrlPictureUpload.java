package com.zyx.picturebackend.manager.upload;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.zyx.picturebackend.exception.ErrorCode;
import com.zyx.picturebackend.exception.ThrowUtils;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * 通过 URL 上传图片
 * 该类继承自 PictureUploadTemplate，实现了通过 URL 地址上传图片的功能
 */
@Service
public class UrlPictureUpload extends PictureUploadTemplate {
    /**
     * 校验传入的图片 URL 是否有效
     *
     * @param inputSource 图片 URL 地址
     */
    @Override
    protected void validPicture(Object inputSource) {
        String fileUrl = (String) inputSource;
        // 校验 URL 是否为空，为空则抛出参数错误异常
        ThrowUtils.throwIf(StrUtil.isBlank(fileUrl), ErrorCode.PARAMS_ERROR, "文件地址不能为空");
        // ... 跟之前的校验逻辑保持一致  
    }

    /**
     * 从 URL 中提取原始文件名
     *
     * @param inputSource 图片 URL 地址
     * @return 提取的文件名
     */
    @Override
    protected String getOriginFilename(Object inputSource) {
        String fileUrl = (String) inputSource;
        // 从 URL 中提取文件名  
        return FileUtil.mainName(fileUrl);
    }

    @Override
    protected void processFile(Object inputSource, File file) throws Exception {
        String fileUrl = (String) inputSource;
        // 下载文件到临时目录  
        HttpUtil.downloadFile(fileUrl, file);
    }
}
