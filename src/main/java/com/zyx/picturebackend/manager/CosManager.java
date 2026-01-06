package com.zyx.picturebackend.manager;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.GetObjectRequest;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.ciModel.persistence.PicOperations;
import com.zyx.picturebackend.config.CosClientConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class CosManager {

    @Resource
    private CosClientConfig cosClientConfig;

    @Resource
    private COSClient cosClient;

    /**
     * 上传对象
     *
     * @param key  唯一键
     * @param file 文件
     */
    public PutObjectResult putObject(String key, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosClientConfig.getBucket(), key,
                file);
        return cosClient.putObject(putObjectRequest);
    }

    /**
     * 下载对象
     *
     * @param key 唯一键
     */
    public COSObject getObject(String key) {
        GetObjectRequest getObjectRequest = new GetObjectRequest(cosClientConfig.getBucket(), key);
        return cosClient.getObject(getObjectRequest);
    }

    /**
     * 上传并解析图片的方法
     *
     * @param key  唯一键
     * @param file 文件
     */
    public PutObjectResult putPictureObject(String key, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosClientConfig.getBucket(), key,
                file);
        // 对图片进行处理（获取基本信息也被视作为一种处理）
        PicOperations picOperations = new PicOperations();
        // 1 表示返回原图信息
        picOperations.setIsPicInfo(1);
        List<PicOperations.Rule> rules = new ArrayList<>();
        //图片压缩（转成webp模式）
        String webpKey = FileUtil.mainName(key) + ".webp";
        PicOperations.Rule compressRule = new PicOperations.Rule();
        compressRule.setRule("imageMogr2/format/webp");
        compressRule.setBucket(cosClientConfig.getBucket());
        compressRule.setFileId(webpKey);
        rules.add(compressRule);
        //缩略图处理，仅对>20KB的图片生效
        if (FileUtil.size(file) > 20 * 1024) {
            PicOperations.Rule thumbnailRule = new PicOperations.Rule();
            thumbnailRule.setBucket(cosClientConfig.getBucket());
            String thumbnailKey = FileUtil.mainName(key) + "_thumbnail" + FileUtil.getSuffix(key);
            thumbnailRule.setFileId(thumbnailKey);
            //缩放规则 /thumbnail/<Width>x<Height> (如果大于原图宽高，则不处理)
            thumbnailRule.setRule(String.format("imageMogr2/thumbnail/%sx%s>", 256, 256));
            rules.add(thumbnailRule);
        }
        // 构造处理参数
        picOperations.setRules(rules);
        putObjectRequest.setPicOperations(picOperations);
        return cosClient.putObject(putObjectRequest);
    }

    /**
     * 删除对象
     */
//    public void deleteObject(String key) throws CosClientException {
//        cosClient.deleteObject(cosClientConfig.getBucket(), key);
//    }
    public void deleteObject(String urlOrKey) throws CosClientException {
        // 提取 key
        String key = extractKeyFromUrl(urlOrKey);

        if (StrUtil.isBlank(key)) {
            throw new IllegalArgumentException("无法从输入中提取有效的 key: " + urlOrKey);
        }

        // 获取配置的 bucket
        String bucket = cosClientConfig.getBucket();

        // 删除文件
        cosClient.deleteObject(bucket, key);
        log.debug("已删除 COS 文件，bucket: {}, key: {}", bucket, key);
    }

    /**
     * 从 URL 中提取 key
     */
    private String extractKeyFromUrl(String url) {
        if (StrUtil.isBlank(url)) {
            return url;
        }

        // 如果看起来不像 URL，直接返回
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return url;
        }

        try {
            // 解析 URL
            URI uri = new URI(url);
            String path = uri.getPath();

            // 移除开头的斜杠
            if (path.startsWith("/")) {
                path = path.substring(1);
            }

            return path;
        } catch (URISyntaxException e) {
            log.warn("解析 URL 失败: {}, 原样返回", url, e);
            return url;
        }
    }
}
