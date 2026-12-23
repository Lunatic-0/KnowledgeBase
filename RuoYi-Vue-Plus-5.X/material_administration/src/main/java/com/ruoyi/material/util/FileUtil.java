package com.ruoyi.material.util;

import com.ruoyi.material.common.Constants;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件工具，支持路径构造、大小计算、去重、保存、校验
 */
public class FileUtil {
    private static final Logger log = LoggerFactory.getLogger(FileUtil.class);
    private static final long MAX_FILE_SIZE = 500L * 1024 * 1024; // 500MB

    public static Path userBase(String userId) {
        return Paths.get(Constants.FILE_BASE_DIR, userId);
    }

    public static String uniqueStorageName(String userId, String originalName) {
        try {
            Path base = userBase(userId);
            if (!Files.exists(base)) Files.createDirectories(base);
            String candidate = originalName;
            int idx = 1;
            while (Files.exists(base.resolve(candidate))) {
                idx++;
                int dot = originalName.lastIndexOf('.');
                if (dot > 0) {
                    String name = originalName.substring(0, dot);
                    String ext = originalName.substring(dot);
                    candidate = name + "_" + idx + ext;
                } else {
                    candidate = originalName + "_" + idx;
                }
            }
            return candidate;
        } catch (Exception e) {
            log.error("生成唯一文件名失败", e);
            return originalName;
        }
    }

    public static double fileSizeBytes(String userId, String storageName) {
        try {
            Path p = userBase(userId).resolve(storageName);
            if (Files.exists(p)) {
                return Files.size(p);
            }
        } catch (Exception e) {
            log.warn("获取文件大小失败", e);
        }
        return 0D;
    }

    public static String fileExt(String name) {
        if (name == null) return "";
        int dot = name.lastIndexOf('.');
        if (dot > -1 && dot < name.length() - 1) return name.substring(dot + 1);
        return "";
    }

    /**
     * 保存上传文件到指定目录
     */
    public static String saveUploadFile(String userId, MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小超过限制（最大500MB）");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        
        Path userDir = userBase(userId);
        if (!Files.exists(userDir)) {
            Files.createDirectories(userDir);
        }

        String storageName = uniqueStorageName(userId, originalFilename);
        Path filePath = userDir.resolve(storageName);
        file.transferTo(filePath);
        log.info("文件保存成功，userId={}, storageName={}, size={}", userId, storageName, file.getSize());
        return storageName;
    }

    /**
     * 删除文件
     */
    public static boolean deleteFile(String userId, String storageName) {
        try {
            Path p = userBase(userId).resolve(storageName);
            if (Files.exists(p)) {
                Files.delete(p);
                log.info("文件删除成功，userId={}, storageName={}", userId, storageName);
                return true;
            }
        } catch (Exception e) {
            log.error("删除文件失败", e);
        }
        return false;
    }
}
