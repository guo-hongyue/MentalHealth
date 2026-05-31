package com.example.mental_health.controller;

import com.example.mental_health.common.Result;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/file")
@CrossOrigin
public class FileUploadController {

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) return Result.error("文件不能为空");

        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        String newFileName = UUID.randomUUID().toString() + ext;

        try {
            // 1. 稳健地保存在项目根目录下的 uploads 文件夹中
            Path folder = Paths.get(System.getProperty("user.dir"), "uploads");
            if (!Files.exists(folder)) {
                Files.createDirectories(folder);
            }
            Path dest = folder.resolve(newFileName);
            file.transferTo(dest.toFile());

            // 🔥 2. 核心绝杀：直接返回后端的绝对真实物理地址（8081端口）！
            // 这样前端 <img src="..."> 会直接向 Tomcat 请求图片，彻底绕过 5174 代理，绝无可能再报 502！
            String absoluteUrl = "http://localhost:8081/api/file/image/" + newFileName;
            return Result.success(absoluteUrl, "200");

        } catch (Exception e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    // 3. 使用 Spring 官方最稳定、最高效的 Resource 接口读取文件
    @GetMapping("/image/{fileName}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        try {
            Path path = Paths.get(System.getProperty("user.dir"), "uploads", fileName);
            Resource resource = new UrlResource(path.toUri());

            if (resource.exists() || resource.isReadable()) {
                // 自动探测图片类型 (png, jpg 等)
                String contentType = Files.probeContentType(path);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}