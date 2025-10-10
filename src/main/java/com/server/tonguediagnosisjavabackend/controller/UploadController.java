package com.server.tonguediagnosisjavabackend.controller;

import com.server.tonguediagnosisjavabackend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UploadController {
    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestPart("file") MultipartFile file) throws Exception {
        String url = fileStorageService.store(file);
        Map<String, Object> result = new HashMap<>();
        result.put("url", url); // 图片访问路径
        result.put("size", file.getSize());
        result.put("contentType", file.getContentType());
        return result;
    }
}

