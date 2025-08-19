package org.example.backend.controllers;

import org.example.backend.services.FileSystemStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.util.Objects;

@RestController
@RequestMapping("/itb-mshop")
@CrossOrigin(origins = {
        "http://localhost:5173/"
})
public class FileController {

    private final FileSystemStorageService storageService;

    public FileController(FileSystemStorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/v2/file/{filename}")
    @ResponseBody
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        Resource file = null;
        String contentType = "application/octet-stream";

        try {
            // ค้นหาไฟล์ที่ตรงกับชื่อที่เข้ามาในโฟลเดอร์เก็บไฟล์
            File directory = new File(storageService.getStorageLocation().toUri());
            if (directory.exists() && directory.isDirectory()) {
                for (File candidateFile : Objects.requireNonNull(directory.listFiles())) {
                    // ตรวจสอบว่าชื่อไฟล์เริ่มต้นด้วยชื่อที่ส่งเข้ามา (ไม่รวมนามสกุล)
                    if (candidateFile.getName().startsWith(filename + ".")) {
                        file = storageService.loadAsResource(candidateFile.getName());
                        // เมื่อหาเจอแล้ว หยุดการวนลูป
                        break;
                    }
                }
            }
            if (file == null || !file.exists() || !file.isReadable()) {
                // ถ้าหาไฟล์ไม่เจอ ให้ส่ง HTTP 404
                return ResponseEntity.notFound().build();
            }

            // ตรวจจับประเภทไฟล์
            contentType = Files.probeContentType(file.getFile().toPath());
        } catch (Exception e) {
            // ในกรณีที่มีปัญหา ให้ส่ง HTTP 500
            return ResponseEntity.status(500).build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, file.getFilename())
                .body(file);
    }


}
