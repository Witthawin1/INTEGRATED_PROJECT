package org.example.backend.services;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

import jakarta.annotation.PostConstruct;
import org.example.backend.storage.StorageException;
import org.example.backend.storage.StorageFileNotFoundException;
import org.example.backend.storage.StorageProperties;
import org.example.backend.storage.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileSystemStorageService implements StorageService {

    private final Path rootLocation;

    @PostConstruct
    public void initStorage() {
        init();
    }

    @Autowired
    public FileSystemStorageService(StorageProperties properties) {

        if(properties.getLocation().trim().length() == 0){
            throw new StorageException("File upload location can not be Empty.");
        }

        this.rootLocation = Paths.get(properties.getLocation());
    }

    @Override
    public void store(List<MultipartFile> files, Integer id) {
        // 1. ตรวจสอบจำนวนไฟล์ (ตามที่คุยกันก่อนหน้า)
        if (files.size() > 4) {
            throw new StorageException("Cannot upload more than 4 pictures.");
        }

        // ตรวจสอบว่า id ที่รับเข้ามาไม่เป็นค่าว่าง
        if (id == null) {
            throw new IllegalArgumentException("File ID must not be null.");
        }

        // 2. ลูปเพื่อจัดการไฟล์ทีละไฟล์
        for (MultipartFile file : files) {
            // ตรวจสอบว่าไฟล์ว่างเปล่าหรือไม่
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file.");
            }

            // ดึงชื่อไฟล์
            String originalFilename = file.getOriginalFilename();

            // 3. ปรับปรุงการจัดการชื่อไฟล์: เพิ่ม id นำหน้าและจัดการชื่อซ้ำ
            String newFilename = generateUniqueFilename(originalFilename, id);

            // กำหนด Path ปลายทาง
            Path destinationFile = this.rootLocation.resolve(newFilename).normalize().toAbsolutePath();

            // 4. ตรวจสอบความปลอดภัยที่ถูกต้อง
            if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
                throw new StorageException("Cannot store file outside current directory.");
            }

            // 5. บันทึกไฟล์
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile);
            } catch (IOException e) {
                throw new StorageException("Failed to store file: " + newFilename, e);
            }
        }
    }

    // 6. เมธอดช่วยในการสร้างชื่อไฟล์ที่ไม่ซ้ำกัน (ปรับปรุงใหม่)
    private String generateUniqueFilename(String originalFilename, Integer id) {
        String fileNameWithoutExt = originalFilename.substring(0, originalFilename.lastIndexOf("."));
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));

        // สร้างชื่อไฟล์เริ่มต้นด้วย ID
        String baseFilename = id + "-" + fileNameWithoutExt;

        String newFilename = baseFilename + fileExtension;
        Path filePath = this.rootLocation.resolve(newFilename);
        int counter = 1;

        while (Files.exists(filePath)) {
            newFilename = baseFilename + "(" + counter + ")" + fileExtension;
            filePath = this.rootLocation.resolve(newFilename);
            counter++;
        }

        return newFilename;
    }

    @Override
    public Stream<Path> loadAll() {
        try {
            return Files.walk(this.rootLocation, 1)
                    .filter(path -> !path.equals(this.rootLocation))
                    .map(this.rootLocation::relativize);
        }
        catch (IOException e) {
            throw new StorageException("Failed to read stored files", e);
        }

    }

    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    @Override
    public Resource loadAsResource(String filename) {
        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            }
            else {
                throw new StorageFileNotFoundException(
                        "Could not read file: " + filename);

            }
        }
        catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + filename, e);
        }
    }

    @Override
    public void deleteAll() {
        FileSystemUtils.deleteRecursively(rootLocation.toFile());
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        }
        catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }
}