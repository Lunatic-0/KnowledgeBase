package com.ruoyi.material.enums;

/**
 * 文件类型枚举
 */
public enum FileType {
    NOTE("笔记", new String[]{"txt", "md", "doc", "docx"}),
    PDF("PDF", new String[]{"pdf"}),
    IMAGE("图片", new String[]{"jpg", "jpeg", "png", "gif", "bmp", "webp"}),
    VIDEO("视频", new String[]{"mp4", "avi", "mov", "mkv", "flv", "wmv"}),
    LINK("链接", new String[]{});

    private final String label;
    private final String[] extensions;

    FileType(String label, String[] extensions) {
        this.label = label;
        this.extensions = extensions;
    }

    public String getLabel() {
        return label;
    }

    public String[] getExtensions() {
        return extensions;
    }

    public static FileType fromExt(String ext) {
        if (ext == null || ext.trim().isEmpty()) return NOTE;
        String lower = ext.toLowerCase();
        for (FileType type : FileType.values()) {
            for (String e : type.extensions) {
                if (e.equalsIgnoreCase(lower)) {
                    return type;
                }
            }
        }
        return NOTE;
    }
}
