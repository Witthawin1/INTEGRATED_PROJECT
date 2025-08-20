package org.example.backend.services;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Stream;

import jakarta.annotation.PostConstruct;
import org.example.backend.dtos.SaleItemImageDTO;
import org.example.backend.dtos.SaleItemImageRequest;
import org.example.backend.exceptions.StorageException;
import org.example.backend.exceptions.StorageFileNotFoundException;
import org.example.backend.storage.StorageProperties;
import org.example.backend.storage.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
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
        if (id == null) {
            throw new IllegalArgumentException("File ID must not be null.");
        }

        int existingFilesCount = getExistingFileCount(id);

        // ตรวจสอบว่าจำนวนไฟล์ทั้งหมด (ไฟล์เดิม + ไฟล์ใหม่) ไม่เกิน 4
        if (existingFilesCount + files.size() > 4) {
            throw new StorageException("Cannot upload more than 4 pictures for ID: " + id);
        }

        // ลูปเพื่อจัดการไฟล์ทีละไฟล์
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file.");
            }

            String fileExtension = getFileExtension(file.getOriginalFilename());

            // หาเลขลำดับไฟล์ที่ว่างถัดไป และเพิ่มจำนวนไฟล์ที่มีอยู่แล้ว
            int nextFileNumber = ++existingFilesCount;
            String newFilename = id + "." + nextFileNumber + fileExtension;

            Path destinationFile = this.rootLocation.resolve(newFilename).normalize().toAbsolutePath();

            if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
                throw new StorageException("Cannot store file outside current directory.");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile);
            } catch (IOException e) {
                throw new StorageException("Failed to store file: " + newFilename, e);
            }
        }
    }

    // เพิ่มเมธอดนี้ในคลาส StorageService.java
    public List<SaleItemImageDTO> getSaleItemImages(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("File ID must not be null.");
        }

        List<SaleItemImageDTO> images = new ArrayList<>();

        try (Stream<Path> stream = Files.list(this.rootLocation)) {
            stream.filter(path -> {
                        String fileName = path.getFileName().toString();
                        // ใช้ Regular Expression เพื่อกรองชื่อไฟล์ที่ตรงกับรูปแบบ "id.number.ext"
                        return fileName.matches("^" + id + "\\.[1-4]\\..+");
                    })
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(path -> {
                        String fileName = path.getFileName().toString();
                        // ดึงเลขลำดับจากชื่อไฟล์
                        int imageViewOrder = Integer.parseInt(fileName.split("\\.")[1]);

                        SaleItemImageDTO imageDto = new SaleItemImageDTO();
                        imageDto.setFileName(fileName);
                        imageDto.setImageViewOrder(imageViewOrder);
                        images.add(imageDto);
                    });
        } catch (IOException e) {
            System.err.println("Error listing files for ID " + id + ": " + e.getMessage());
        }

        return images;
    }

    // เมธอดช่วยในการหานามสกุลไฟล์
    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex != -1) {
            return fileName.substring(lastDotIndex);
        }
        return "";
    }

    // เมธอดช่วยนับจำนวนไฟล์ที่มีอยู่แล้วสำหรับ ID ที่กำหนด
    private int getExistingFileCount(Integer id) {
        try {
            long count = Files.list(this.rootLocation)
                    .filter(path -> path.getFileName().toString().startsWith(id + "."))
                    .count();
            return (int) count;
        } catch (IOException e) {
            return 0;
        }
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
    @Override
    public void storeSingle(MultipartFile file, Integer id, Integer order) {
        if (file.isEmpty()) {
            throw new StorageException("Failed to store empty file for order " + order);
        }
        try {
            Files.list(rootLocation)
                    .filter(path -> path.getFileName().toString().startsWith(id + "." + order + "."))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new StorageException("Failed to delete file: " + path, e);
                        }
                    });
            String filename = id + "." + order + "." + file.getOriginalFilename();
            Path destinationFile = rootLocation.resolve(Paths.get(filename)).normalize().toAbsolutePath();

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            throw new StorageException("Failed to store file for id " + id + " order " + order, e);
        }
    }

    public List<SaleItemImageDTO> loadImagesBySaleItemId(Integer saleItemId) {
        try (Stream<Path> stream = Files.list(rootLocation)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .filter(fileName -> fileName.startsWith(saleItemId + "."))
                    .map(fileName -> {
                        String[] parts = fileName.split("\\.", 3);
                        int order = Integer.parseInt(parts[1]);
                        SaleItemImageDTO dto = new SaleItemImageDTO();
                        dto.setFileName(fileName);
                        dto.setImageViewOrder(order);
                        return dto;
                    })
                    .sorted(Comparator.comparing(SaleItemImageDTO::getImageViewOrder))
                    .toList();
        } catch (IOException e) {
            throw new StorageException("Failed to load images for item " + saleItemId, e);
        }
    }

    public Path getStorageLocation() {
        return this.rootLocation;
    }
    @Override
    public void deleteByItemId(Integer id) {
        try {
            Files.list(rootLocation)
                    .filter(path -> path.getFileName().toString().startsWith(id + "."))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new StorageException("Failed to delete file: " + path, e);
                        }
                    });
        } catch (IOException e) {
            throw new StorageException("Failed to delete files for item ID: " + id, e);
        }
    }

    @Override
    public void deleteFileByOrder(Integer id, Integer order) {
        try {
            Files.list(rootLocation)
                    .filter(path -> path.getFileName().toString().startsWith(id + "." + order  + "."))
                    .forEach(path -> {
                        try { Files.deleteIfExists(path); }
                        catch (IOException e) { throw new StorageException("Failed to delete file: " + path, e); }
                    });
            Files.list(rootLocation)
                    .filter(path -> {
                        String[] parts = path.getFileName().toString().split("\\.");
                        return parts.length >= 3
                                && parts[0].equals(id.toString())
                                && Integer.parseInt(parts[1]) > order;
                    })
                    .sorted(Comparator.comparingInt(p -> Integer.parseInt(p.getFileName().toString().split("\\.")[1])))
                    .forEach(path -> {
                        String[] parts = path.getFileName().toString().split("\\.", 3);
                        int currentOrder = Integer.parseInt(parts[1]);
                        String newFileName = id + "." + (currentOrder - 1) + "." + parts[2];
                        try {
                            Files.move(path, rootLocation.resolve(newFileName), StandardCopyOption.REPLACE_EXISTING);
                        } catch (IOException e) {
                            throw new StorageException("Failed to reorder file: " + path, e);
                        }
                    });

        } catch (IOException e) {
            throw new StorageException("Failed to delete files for order " + order, e);
        }
    }

    @Override
    public void renameFileOrder(Integer id, List<SaleItemImageRequest> imageInfos) {
        Map<Integer, Integer> desired = new LinkedHashMap<>();
        for (SaleItemImageRequest req : imageInfos) {
            String status = req.getStatus() == null ? "" : req.getStatus().trim();
            if (!"MOVE".equalsIgnoreCase(status)) continue;
            String[] fnParts = req.getFileName().split("\\.");
            if (fnParts.length < 2) {
                throw new StorageException("Invalid payload fileName: " + req.getFileName());
            }
            int sourceOrder = Integer.parseInt(fnParts[1]);
            int targetOrder = req.getOrder();
            desired.put(targetOrder, sourceOrder);
        }
        if (desired.isEmpty()) return;
        Map<Integer, Path> byOrder = new HashMap<>();
        try (java.util.stream.Stream<Path> stream = Files.list(rootLocation)) {
            stream.forEach(p -> {
                String name = p.getFileName().toString();
                if (!name.startsWith(id + ".")) return;
                String[] parts = name.split("\\.", 3);
                if (parts.length < 3) return;
                try {
                    int ord = Integer.parseInt(parts[1]);
                    byOrder.put(ord, p);
                } catch (NumberFormatException ignored) {}
            });
        } catch (IOException e) {
            throw new StorageException("Failed to list storage", e);
        }
        Map<Path, Path> tempToFinal = new LinkedHashMap<>();

        try {
            for (Map.Entry<Integer, Integer> e : desired.entrySet()) {
                int targetOrder = e.getKey();
                int sourceOrder = e.getValue();

                if (sourceOrder == targetOrder) continue;

                Path src = byOrder.get(sourceOrder);
                if (src == null) {
                    throw new StorageException(
                            "File not found for id=" + id + " and order=" + sourceOrder);
                }
                String[] parts = src.getFileName().toString().split("\\.", 3);
                String suffix = parts[2];

                Path temp = rootLocation.resolve("tmp-" + UUID.randomUUID() + "." + suffix);
                Files.move(src, temp, StandardCopyOption.REPLACE_EXISTING);

                Path finalTarget = rootLocation.resolve(id + "." + targetOrder + "." + suffix);
                tempToFinal.put(temp, finalTarget);
            }
            for (Map.Entry<Path, Path> e : tempToFinal.entrySet()) {
                Files.move(e.getKey(), e.getValue(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException io) {
            throw new StorageException("Failed to reorder files for sale item " + id, io);
        }
    }

}