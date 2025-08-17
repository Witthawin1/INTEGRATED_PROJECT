//package org.example.backend.controllers;
//
//import org.example.backend.services.FileSystemStorageService;
//import org.springframework.core.io.Resource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.nio.file.Files;
//
//@RestController
//@RequestMapping("/files")
//public class FileController2 {
//
//    private final FileSystemStorageService storageService;
//    public FileController2(FileSystemStorageService storageService) {
//        this.storageService = storageService;
//    }
//
//    @GetMapping("/{filename}")
//    @ResponseBody
//    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
//        String[] extensions = {".jpg", ".jpeg", ".png", ".webp", ".gif"};
//        Resource file = null;
//        for (String ext : extensions) {
//            try {
//                file = storageService.loadAsResource(filename + ext);
//                if (file.exists() && file.isReadable()) {
//                    break;
//                }
//            } catch (Exception e) {
//            }
//        }
//        if (file == null || !file.exists() || !file.isReadable()) {
//            return ResponseEntity.notFound().build();
//        }
//        String contentType = "application/octet-stream";
//        try {
//            contentType = Files.probeContentType(file.getFile().toPath());
//        } catch (Exception e) {
//            String lower = file.getFilename().toLowerCase();
//            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) contentType = "image/jpeg";
//            else if (lower.endsWith(".png")) contentType = "image/png";
//            else if (lower.endsWith(".webp")) contentType = "image/webp";
//            else if (lower.endsWith(".gif")) contentType = "image/gif";
//        }
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_TYPE, contentType)
//                .body(file);
//    }
//}
