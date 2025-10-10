package com.server.tonguediagnosisjavabackend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class FileStorageService {
    // 图片存储根目录，硬编码为 Windows 路径
    private static final String STORAGE_ROOT = "D:/tongue-diagnosis-uploads";

    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件为空");
        }
        // 按日期分目录
        LocalDate date = LocalDate.now();
        Path dir = Paths.get(STORAGE_ROOT,
                String.valueOf(date.getYear()),
                String.format("%02d", date.getMonthValue()),
                String.format("%02d", date.getDayOfMonth()));
        Files.createDirectories(dir);
        // 生成唯一文件名
        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.lastIndexOf('.') > 0) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = dir.resolve(filename);
        // 保存文件
        file.transferTo(target.toFile());
        // 返回可访问的 URL 路径（与 WebConfig 的 /uploads/** 映射一致）
        return String.format("/uploads/%d/%02d/%02d/%s",
                date.getYear(), date.getMonthValue(), date.getDayOfMonth(), filename);
    }
}
