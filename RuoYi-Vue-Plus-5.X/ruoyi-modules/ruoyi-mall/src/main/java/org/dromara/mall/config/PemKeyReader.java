package org.dromara.mall.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.dromara.common.core.exception.ServiceException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * PEM 密钥文件读取工具。
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PemKeyReader {

    public static String readPrivateKey(String filePath) {
        return readAndNormalize(
            filePath,
            "-----BEGIN PRIVATE KEY-----",
            "-----END PRIVATE KEY-----"
        );
    }

    public static String readPublicKey(String filePath) {
        return readAndNormalize(
            filePath,
            "-----BEGIN PUBLIC KEY-----",
            "-----END PUBLIC KEY-----"
        );
    }

    private static String readAndNormalize(
        String filePath,
        String beginMarker,
        String endMarker
    ) {
        if (filePath == null || filePath.isBlank()) {
            throw new ServiceException("支付宝密钥文件路径未配置");
        }

        Path path = Path.of(filePath);

        if (!Files.isRegularFile(path)) {
            throw new ServiceException("支付宝密钥文件不存在: " + filePath);
        }

        try {
            return Files.readString(path, StandardCharsets.UTF_8)
                .replace(beginMarker, "")
                .replace(endMarker, "")
                .replaceAll("\\s+", "");
        } catch (IOException exception) {
            throw new ServiceException(
                "读取支付宝密钥文件失败: " + filePath,
                exception
            );
        }
    }

    public static String readKey(String privateKeyPath) {
        return privateKeyPath;
    }
}
